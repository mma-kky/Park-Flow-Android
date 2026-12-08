package com.example.data.remote

import android.os.SystemClock
import com.example.model.ActiveBooking
import com.example.model.BookingStatus
import com.example.model.FloorId
import com.example.model.ParkingCatalog
import com.example.model.ParkingLocation
import com.example.model.ParkingSlot
import com.example.model.ParkingTransaction
import com.example.model.PaymentMethod
import com.example.model.SlotStatus
import com.example.model.UserProfile
import com.example.model.Vehicle
import com.example.model.VehicleType
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.rpc
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.time.Instant
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

object SupabaseDataClient {
    private val client get() = SupabaseConfig.client

    private data class ServerClockSync(val serverEpochMillis: Long, val elapsedRealtimeMillis: Long)

    @Volatile
    private var serverClockSync: ServerClockSync? = null

    /** Uses Supabase's HTTP Date header, then advances it with the device's monotonic clock. */
    fun serverNowEpochMillis(): Long {
        val sync = serverClockSync ?: return System.currentTimeMillis()
        return sync.serverEpochMillis +
            (SystemClock.elapsedRealtime() - sync.elapsedRealtimeMillis).coerceAtLeast(0L)
    }

    private fun syncServerClock(dateHeader: String?) {
        val serverEpochMillis = dateHeader?.let { value ->
            runCatching {
                ZonedDateTime.parse(value, DateTimeFormatter.RFC_1123_DATE_TIME).toInstant().toEpochMilli()
            }.getOrNull()
        } ?: return
        serverClockSync = ServerClockSync(serverEpochMillis, SystemClock.elapsedRealtime())
    }

    @Serializable
    private data class ProfileRow(
        @SerialName("id_user") val id: Int,
        @SerialName("nama") val fullName: String,
        val username: String,
        @SerialName("no_hp") val phone: String? = null,
        val role: String,
        @SerialName("id_location") val locationId: Int? = null,
        @SerialName("email")
        val email: String? = null
    )

    @Serializable
    private data class LocationRow(
        @SerialName("id_location") val id: Int,
        @SerialName("nama_lokasi") val name: String,
        val alamat: String,
        val status: String
    )

    @Serializable
    private data class FloorRow(
        @SerialName("id_floor") val id: Int,
        @SerialName("id_location") val locationId: Int,
        @SerialName("nama_lantai") val name: String,
        val status: String
    )

    @Serializable
    private data class SlotRow(
        @SerialName("id_slot") val id: Int,
        @SerialName("id_floor") val floorId: Int,
        @SerialName("kode_slot") val code: String,
        @SerialName("jenis_kendaraan") val vehicleType: String,
        @SerialName("status_slot") val status: String,
        @SerialName("posisi_x") val x: Int,
        @SerialName("posisi_y") val y: Int
    )

    @Serializable
    private data class RateRow(
        @SerialName("jenis_kendaraan") val vehicleType: String,
        @SerialName("tarif_per_jam") val hourlyRate: Double
    )

    @Serializable
    private data class VehicleRow(
        @SerialName("id_vehicle") val id: Int,
        @SerialName("id_user") val userId: Int,
        @SerialName("plat_nomor") val plate: String,
        @SerialName("jenis_kendaraan") val type: String,
        val merk: String? = null
    )

    @Serializable
    private data class VehicleIdRow(@SerialName("id_vehicle") val id: Int)

    @Serializable
    private data class BookingRow(
        @SerialName("id_booking") val id: Int,
        @SerialName("id_vehicle") val vehicleId: Int,
        @SerialName("id_slot") val slotId: Int,
        @SerialName("kode_booking") val code: String,
        @SerialName("waktu_booking") val bookedAt: String,
        @SerialName("batas_kedatangan") val arrivalDeadline: String,
        @SerialName("status_booking") val status: String
    )

    @Serializable
    private data class SessionRow(
        @SerialName("id_session") val id: Int,
        @SerialName("id_booking") val bookingId: Int,
        @SerialName("waktu_masuk") val checkIn: String,
        @SerialName("waktu_keluar") val checkOut: String? = null,
        @SerialName("tarif_per_jam") val hourlyRate: Double,
        @SerialName("status_parkir") val status: String
    )

    @Serializable
    private data class TransactionRow(
        @SerialName("id_transaction") val id: Int,
        @SerialName("id_session") val sessionId: Int,
        @SerialName("total_bayar") val total: Double,
        @SerialName("metode_bayar") val paymentMethod: String,
        @SerialName("waktu_bayar") val paidAt: String? = null,
        @SerialName("status_bayar") val status: String
    )

    private fun backendUserId(): Int {
        val user = client.auth.currentUserOrNull()
            ?: error("Sesi Supabase tidak ditemukan. Silakan masuk kembali.")
        return user.appMetadata?.get("parkflow_user_id")?.jsonPrimitive?.intOrNull
            ?: error("Akun belum memiliki pemetaan parkflow_user_id dari Supabase.")
    }

    @Volatile
    private var cachedProfileRow: Pair<Int, ProfileRow>? = null

    @Volatile
    private var cachedRateMap: Pair<Int, Map<VehicleType, Int>>? = null

    fun clearCache() {
        cachedProfileRow = null
        cachedRateMap = null
    }

    private suspend fun profileRow(forceRefresh: Boolean = false): ProfileRow {
        val id = backendUserId()
        if (!forceRefresh) {
            cachedProfileRow?.let { (cachedId, profile) ->
                if (cachedId == id) return profile
            }
        }
        val response = client.from("users").select(
            columns = Columns.list("id_user", "nama", "username", "no_hp", "role", "id_location", "email")
        ) {
            filter { eq("id_user", id) }
        }
        syncServerClock(response.headers["Date"])
        val rows = response.decodeList<ProfileRow>()
        val profile = rows.singleOrNull()
            ?: error("Profil pengguna tidak ditemukan atau tidak dapat diakses.")
        if (!profile.role.equals("pengendara", ignoreCase = true)) {
            error("Aplikasi Park Flow hanya tersedia untuk akun pengendara.")
        }
        cachedProfileRow = id to profile
        return profile
    }

    suspend fun fetchUserProfile(): UserProfile {
        val row = profileRow(forceRefresh = true)
        return UserProfile(
            id = row.id.toString(),
            fullName = row.fullName,
            username = row.username,
            phoneNumber = row.phone.orEmpty(),
            email = row.email.orEmpty()
        )
    }

    suspend fun updateUserProfile(fullName: String, phone: String): Boolean {
        val id = profileRow().id
        val updated = client.from("users").update(
            buildJsonObject {
                put("nama", fullName.trim())
                put("no_hp", phone.trim())
            }
        ) {
            select(columns = Columns.list("id_user", "nama", "username", "no_hp", "role", "id_location", "email"))
            filter { eq("id_user", id) }
        }.decodeList<ProfileRow>()
        check(updated.isNotEmpty()) { "Profil tidak berubah. Periksa izin akun di Supabase." }
        cachedProfileRow = null
        return true
    }

    private suspend fun vehicleRows(): List<VehicleRow> {
        val id = profileRow().id
        return client.from("vehicles").select(
            columns = Columns.list("id_vehicle", "id_user", "plat_nomor", "jenis_kendaraan", "merk")
        ) {
            filter { eq("id_user", id) }
        }.decodeList<VehicleRow>().sortedBy { it.id }
    }

    private fun VehicleRow.toVehicle(rateByType: Map<VehicleType, Int>) = Vehicle(
        id = id.toString(),
        type = VehicleType.fromDatabase(type),
        plateNumber = plate,
        brand = merk.orEmpty().trim().substringBefore(" ").ifBlank {
            if (merk.isNullOrBlank()) "Kendaraan" else merk.trim()
        },
        modelOrNickname = merk.orEmpty().trim().substringAfter(" ", "").trim(),
        hourlyRate = rateByType[VehicleType.fromDatabase(type)] ?: 0
    )

    suspend fun fetchVehicles(): List<Vehicle> {
        val profile = profileRow()
        val rates = fetchRateMap(resolveLocationId(profile.locationId))
        return vehicleRows()
            .map { it.toVehicle(rates) }
            .filter { it.type == VehicleType.CAR }
    }

    suspend fun addVehicle(
        type: VehicleType,
        plateNumber: String,
        brand: String,
        model: String
    ): Vehicle {
        require(type == VehicleType.CAR) { "Park Flow saat ini hanya mendukung mobil." }
        val profile = profileRow()
        val userId = profile.id
        val inserted = client.from("vehicles").insert(
            buildJsonObject {
                put("id_user", userId)
                put("plat_nomor", plateNumber.trim().uppercase(Locale.ROOT))
                put("jenis_kendaraan", type.databaseValue)
                put("merk", listOf(brand.trim(), model.trim()).filter { it.isNotBlank() }.joinToString(" "))
            }
        ) {
            select()
        }.decodeSingle<VehicleRow>()
        val rates = fetchRateMap(resolveLocationId(profile.locationId))
        return inserted.toVehicle(rates)
    }

    suspend fun updateVehicle(
        vehicleId: Int,
        type: VehicleType,
        plateNumber: String,
        brand: String,
        model: String
    ): Boolean {
        require(type == VehicleType.CAR) { "Park Flow saat ini hanya mendukung mobil." }
        val updated = client.from("vehicles").update(
            buildJsonObject {
                put("plat_nomor", plateNumber.trim().uppercase(Locale.ROOT))
                put("jenis_kendaraan", type.databaseValue)
                put("merk", listOf(brand.trim(), model.trim()).filter { it.isNotBlank() }.joinToString(" "))
            }
        ) {
            select()
            filter { eq("id_vehicle", vehicleId) }
        }.decodeList<VehicleRow>()
        check(updated.isNotEmpty()) { "Kendaraan tidak berubah. Periksa kepemilikan kendaraan." }
        return true
    }

    suspend fun deleteVehicle(vehicleId: Int): Boolean {
        val deleted = client.from("vehicles").delete {
            select(columns = Columns.list("id_vehicle"))
            filter { eq("id_vehicle", vehicleId) }
        }.decodeList<VehicleIdRow>()
        check(deleted.isNotEmpty()) { "Kendaraan tidak ditemukan atau tidak diizinkan untuk dihapus." }
        return true
    }

    private suspend fun resolveLocationId(profileLocationId: Int?): Int {
        if (profileLocationId != null) return profileLocationId

        val activeLocations = client.from("parking_locations").select(
            columns = Columns.list("id_location", "nama_lokasi", "alamat", "status")
        ).decodeList<LocationRow>().filter { it.status.equals("aktif", ignoreCase = true) }

        return activeLocations.singleOrNull()?.id
            ?: error("Profil belum menunjuk lokasi parkir dan lokasi aktif tidak tunggal.")
    }

    private suspend fun fetchRateMap(locationId: Int): Map<VehicleType, Int> {
        cachedRateMap?.let { (cachedLoc, map) ->
            if (cachedLoc == locationId) return map
        }
        val rates = client.from("parking_rates").select(
            columns = Columns.list("jenis_kendaraan", "tarif_per_jam")
        ) {
            filter { eq("id_location", locationId) }
        }.decodeList<RateRow>()
        val map = rates.associate { VehicleType.fromDatabase(it.vehicleType) to it.hourlyRate.toInt() }
        cachedRateMap = locationId to map
        return map
    }

    suspend fun fetchParkingCatalog(): ParkingCatalog {
        val profile = profileRow()
        val locationId = resolveLocationId(profile.locationId)
        val location = client.from("parking_locations").select(
            columns = Columns.list("id_location", "nama_lokasi", "alamat", "status")
        ) {
            filter { eq("id_location", locationId) }
        }.decodeList<LocationRow>().singleOrNull()
            ?: error("Lokasi parkir akun tidak ditemukan.")
        check(location.status.equals("aktif", ignoreCase = true)) {
            "Lokasi parkir " + location.name + " sedang tidak aktif."
        }
        val floorRows = client.from("parking_floors").select(
            columns = Columns.list("id_floor", "id_location", "nama_lantai", "status")
        ) {
            filter { eq("id_location", locationId) }
        }.decodeList<FloorRow>()
        val floorMap = floorRows.mapNotNull { row ->
            val key = when {
                row.name.contains("B1", ignoreCase = true) -> FloorId.B1
                row.name.contains("B2", ignoreCase = true) -> FloorId.B2
                else -> null
            }
            key?.let { it to row }
        }.toMap()
        val activeFloorMap = floorMap.filterValues { it.status.equals("aktif", ignoreCase = true) }
        check(activeFloorMap.isNotEmpty()) { "Belum ada lantai aktif di lokasi ini." }

        val rateMap = fetchRateMap(locationId)
        val activeFloorIds = activeFloorMap.values.map { it.id }
        val rawSlots = client.from("parking_slots").select(
            columns = Columns.list(
                "id_slot", "id_floor", "kode_slot", "jenis_kendaraan",
                "status_slot", "posisi_x", "posisi_y"
            )
        ) {
            filter { isIn("id_floor", activeFloorIds) }
        }.decodeList<SlotRow>()

        val floorById = activeFloorMap.entries.associate { (floorId, floorRow) -> floorRow.id to floorId }
        val slots = rawSlots
            .filter { it.vehicleType.equals(VehicleType.CAR.databaseValue, ignoreCase = true) }
            .mapNotNull { row ->
                val floor = floorById[row.floorId] ?: return@mapNotNull null
                val suffix = row.code.substringAfter("-", row.code)
                val rowLabel = suffix.firstOrNull()?.toString() ?: "A"
                val number = suffix.drop(1).toIntOrNull() ?: row.x + 1
                val type = VehicleType.fromDatabase(row.vehicleType)
                ParkingSlot(
                    id = row.id.toString(),
                    floor = floor,
                    rowLabel = rowLabel,
                    numberInRow = number,
                    vehicleType = type,
                    status = when (row.status.lowercase(Locale.ROOT)) {
                        "kosong" -> SlotStatus.AVAILABLE
                        "dipesan" -> SlotStatus.RESERVED
                        "terisi" -> SlotStatus.OCCUPIED
                        else -> SlotStatus.UNAVAILABLE
                    },
                    slotCode = row.code,
                    positionX = row.x,
                    positionY = row.y,
                    hourlyRate = rateMap[type] ?: 0
                )
            }.sortedWith(compareBy<ParkingSlot> { it.floor.ordinal }.thenBy { it.positionY }.thenBy { it.positionX })

        return ParkingCatalog(
            location = ParkingLocation(location.id, location.name, location.alamat),
            floors = activeFloorMap.keys.sortedBy { it.ordinal },
            floorNames = floorMap.mapValues { it.value.name },
            activeFloors = activeFloorMap.keys,
            slots = slots,
            hourlyRates = rateMap.filterKeys { it == VehicleType.CAR },
            isLocationActive = true
        )
    }

    suspend fun expireBookings() {
        val response = client.postgrest.rpc("parkflow_expire_bookings")
        syncServerClock(response.headers["Date"])
    }

    suspend fun createBooking(vehicleId: Int, slotId: Int): ActiveBooking {
        val response = client.postgrest.rpc(
            "parkflow_create_booking",
            buildJsonObject {
                put("p_id_vehicle", vehicleId)
                put("p_id_slot", slotId)
            }
        )
        syncServerClock(response.headers["Date"])
        val booking = response.decodeAs<BookingRow>()
        return booking.toActiveBooking(vehicleRows())
    }

    suspend fun cancelBooking(bookingId: Int) {
        val response = client.postgrest.rpc(
            "parkflow_cancel_booking",
            buildJsonObject { put("p_id_booking", bookingId) }
        )
        syncServerClock(response.headers["Date"])
        val cancelled = response.decodeAs<BookingRow>()
        check(bookingStatus(cancelled.status) == BookingStatus.CANCELLED) {
            "Supabase belum mengembalikan status pembatalan yang valid."
        }
    }

    private suspend fun bookingsForVehicles(rows: List<VehicleRow>): List<BookingRow> {
        if (rows.isEmpty()) return emptyList()
        val vehicleIds = rows.map { it.id }
        val response = client.from("bookings").select(
            columns = Columns.list(
                "id_booking", "id_vehicle", "id_slot", "kode_booking",
                "waktu_booking", "batas_kedatangan", "status_booking"
            )
        ) {
            filter { isIn("id_vehicle", vehicleIds) }
        }
        syncServerClock(response.headers["Date"])
        return response.decodeList<BookingRow>()
            .sortedByDescending { parseInstant(it.bookedAt) ?: Instant.EPOCH }
    }

    private suspend fun slotFor(id: Int): Pair<SlotRow, FloorRow> {
        val slot = client.from("parking_slots").select(
            columns = Columns.list(
                "id_slot", "id_floor", "kode_slot", "jenis_kendaraan",
                "status_slot", "posisi_x", "posisi_y"
            )
        ) {
            filter { eq("id_slot", id) }
        }.decodeList<SlotRow>().singleOrNull() ?: error("Slot booking tidak ditemukan.")
        val floor = client.from("parking_floors").select(
            columns = Columns.list("id_floor", "id_location", "nama_lantai", "status")
        ) {
            filter { eq("id_floor", slot.floorId) }
        }.decodeList<FloorRow>().singleOrNull() ?: error("Lantai slot tidak ditemukan.")
        return slot to floor
    }

    private suspend fun sessionsFor(bookingId: Int): List<SessionRow> {
        val response = client.from("parking_sessions").select(
            columns = Columns.list(
                "id_session", "id_booking", "waktu_masuk", "waktu_keluar",
                "tarif_per_jam", "status_parkir"
            )
        ) {
            filter { eq("id_booking", bookingId) }
        }
        syncServerClock(response.headers["Date"])
        return response.decodeList<SessionRow>()
    }

    private suspend fun transactionFor(sessionId: Int): TransactionRow? =
        client.from("transactions").select(
            columns = Columns.list(
                "id_transaction", "id_session", "total_bayar",
                "metode_bayar", "waktu_bayar", "status_bayar"
            )
        ) {
            filter { eq("id_session", sessionId) }
        }.decodeList<TransactionRow>().singleOrNull()

    private fun bookingStatus(value: String): BookingStatus? = when (value.lowercase(Locale.ROOT)) {
        "dipesan" -> BookingStatus.RESERVED
        "digunakan" -> BookingStatus.PARKED
        "selesai" -> BookingStatus.COMPLETED
        "dibatalkan" -> BookingStatus.CANCELLED
        "kedaluwarsa" -> BookingStatus.EXPIRED
        else -> null
    }

    private suspend fun BookingRow.toActiveBooking(vehicleRows: List<VehicleRow>): ActiveBooking {
        val vehicleRow = vehicleRows.firstOrNull { it.id == vehicleId }
            ?: error("Kendaraan untuk booking aktif tidak ditemukan.")
        val (slotRow, floorRow) = slotFor(slotId)
        val location = client.from("parking_locations").select(
            columns = Columns.list("id_location", "nama_lokasi", "alamat", "status")
        ) {
            filter { eq("id_location", floorRow.locationId) }
        }.decodeList<LocationRow>().singleOrNull() ?: error("Lokasi booking tidak ditemukan.")
        val rates = fetchRateMap(floorRow.locationId)
        val type = VehicleType.fromDatabase(vehicleRow.type)
        val session = sessionsFor(id).firstOrNull()
        val bookingState = bookingStatus(status) ?: error("Status booking tidak dikenal.")
        if (bookingState == BookingStatus.PARKED && !session?.status.equals("berlangsung", ignoreCase = true)) {
            error("Booking berstatus digunakan, tetapi sesi parkir aktif belum ditemukan.")
        }
        val currentStatus = if (session?.status.equals("berlangsung", ignoreCase = true)) BookingStatus.PARKED else bookingState
        val hourlyRate = session?.hourlyRate?.toInt() ?: rates[type] ?: 0
        val checkIn = session?.checkIn?.let(::parseInstant)
        val deadline = parseInstant(arrivalDeadline)
        val now = Instant.ofEpochMilli(serverNowEpochMillis())

        return ActiveBooking(
            id = id.toString(),
            bookingCode = code,
            mallName = location.name,
            floor = if (floorRow.name.contains("B2", true)) FloorId.B2 else FloorId.B1,
            floorName = floorRow.name,
            slotId = slotRow.id.toString(),
            slotCode = slotRow.code,
            vehicle = vehicleRow.toVehicle(rates),
            status = currentStatus,
            paymentMethod = PaymentMethod.CASH,
            reservedAtLabel = formatTime(bookedAt),
            arrivalDeadlineLabel = formatTime(arrivalDeadline),
            remainingArrivalSeconds = if (deadline == null) 0 else (deadline.epochSecond - now.epochSecond).coerceAtLeast(0).toInt(),
            checkInTimeLabel = checkIn?.let { formatTime(it.toString()) },
            parkingDurationSeconds = checkIn?.let { (now.epochSecond - it.epochSecond).coerceAtLeast(0).toInt() } ?: 0,
            hourlyRate = hourlyRate,
            parkingStatus = session?.status,
            arrivalDeadlineEpochMillis = deadline?.toEpochMilli(),
            checkInEpochMillis = checkIn?.toEpochMilli()
        )
    }

    suspend fun fetchActiveBooking(): ActiveBooking? {
        val vehicleRows = vehicleRows()
        if (vehicleRows.isEmpty()) return null
        val booking = bookingsForVehicles(vehicleRows).firstOrNull {
            bookingStatus(it.status) in setOf(BookingStatus.RESERVED, BookingStatus.PARKED)
        } ?: return null

        return booking.toActiveBooking(vehicleRows)
    }

    suspend fun fetchHistoryTransactions(): List<ParkingTransaction> {
        val rows = vehicleRows()
        if (rows.isEmpty()) return emptyList()
        val profile = profileRow()
        val locationId = resolveLocationId(profile.locationId)
        val rates = fetchRateMap(locationId)
        val locationName = client.from("parking_locations").select(
            columns = Columns.list("id_location", "nama_lokasi", "alamat", "status")
        ) {
            filter { eq("id_location", locationId) }
        }.decodeList<LocationRow>().singleOrNull()?.name
            ?: error("Lokasi untuk riwayat tidak ditemukan.")
        val vehicleById = rows.associateBy { it.id }
        val historyBookings = bookingsForVehicles(rows).filter {
            bookingStatus(it.status) in setOf(BookingStatus.COMPLETED, BookingStatus.CANCELLED, BookingStatus.EXPIRED)
        }
        if (historyBookings.isEmpty()) return emptyList()

        // Batch fetch slots & floors for all history bookings
        val slotIds = historyBookings.map { it.slotId }.distinct()
        val rawSlots = client.from("parking_slots").select(
            columns = Columns.list("id_slot", "id_floor", "kode_slot", "jenis_kendaraan", "status_slot", "posisi_x", "posisi_y")
        ) {
            filter { isIn("id_slot", slotIds) }
        }.decodeList<SlotRow>()
        val slotById = rawSlots.associateBy { it.id }

        val floorIds = rawSlots.map { it.floorId }.distinct()
        val rawFloors = client.from("parking_floors").select(
            columns = Columns.list("id_floor", "id_location", "nama_lantai", "status")
        ) {
            filter { isIn("id_floor", floorIds) }
        }.decodeList<FloorRow>()
        val floorById = rawFloors.associateBy { it.id }

        // Batch fetch sessions for all history bookings
        val bookingIds = historyBookings.map { it.id }
        val rawSessions = client.from("parking_sessions").select(
            columns = Columns.list("id_session", "id_booking", "waktu_masuk", "waktu_keluar", "tarif_per_jam", "status_parkir")
        ) {
            filter { isIn("id_booking", bookingIds) }
        }.decodeList<SessionRow>()
        val sessionByBookingId = rawSessions.associateBy { it.bookingId }

        // Batch fetch transactions for all sessions
        val sessionIds = rawSessions.map { it.id }
        val rawTransactions = if (sessionIds.isNotEmpty()) {
            client.from("transactions").select(
                columns = Columns.list("id_transaction", "id_session", "total_bayar", "metode_bayar", "waktu_bayar", "status_bayar")
            ) {
                filter { isIn("id_session", sessionIds) }
            }.decodeList<TransactionRow>()
        } else emptyList()
        val transactionBySessionId = rawTransactions.associateBy { it.sessionId }

        val result = mutableListOf<ParkingTransaction>()
        for (booking in historyBookings) {
            val vehicle = vehicleById[booking.vehicleId] ?: continue
            val slot = slotById[booking.slotId] ?: continue
            val floor = floorById[slot.floorId] ?: continue
            val status = bookingStatus(booking.status) ?: continue
            val session = sessionByBookingId[booking.id]
            val transaction = session?.let { transactionBySessionId[it.id] }
            val type = VehicleType.fromDatabase(vehicle.type)
            result += ParkingTransaction(
                transactionNumber = transaction?.id?.toString(),
                bookingCode = booking.code,
                mallName = locationName,
                floor = if (floor.name.contains("B2", true)) FloorId.B2 else FloorId.B1,
                slotId = slot.code,
                vehicleName = vehicle.merk?.takeIf { it.isNotBlank() } ?: vehicle.type.replaceFirstChar { it.titlecase(Locale.ROOT) },
                vehicleType = type,
                plateNumber = vehicle.plate,
                dateLabel = formatDate(transaction?.paidAt ?: session?.checkOut ?: booking.bookedAt),
                checkInTimeLabel = session?.let { formatTime(it.checkIn) } ?: "—",
                checkOutTimeLabel = session?.checkOut?.let(::formatTime) ?: "—",
                totalDurationLabel = session?.let(::durationLabel) ?: "—",
                hourlyRate = session?.hourlyRate?.toInt() ?: rates[type] ?: 0,
                finalPayment = transaction?.total?.toInt() ?: 0,
                paymentMethod = transaction?.paymentMethod,
                paymentStatus = transaction?.status,
                parkingStatus = session?.status,
                status = status
            )
        }
        return result
    }

    private fun durationLabel(session: SessionRow): String {
        val start = parseInstant(session.checkIn) ?: return "—"
        val end = session.checkOut?.let(::parseInstant) ?: return "—"
        val minutes = ((end.epochSecond - start.epochSecond).coerceAtLeast(0) / 60)
        val hours = minutes / 60
        val remaining = minutes % 60
        return when {
            hours > 0 && remaining > 0 -> "$hours jam $remaining menit"
            hours > 0 -> "$hours jam"
            else -> "$remaining menit"
        }
    }

    internal fun parseInstant(value: String?): Instant? {
        val timestamp = value?.trim()?.takeIf(String::isNotEmpty) ?: return null
        return runCatching { Instant.parse(timestamp) }.getOrNull()
            ?: runCatching { OffsetDateTime.parse(timestamp).toInstant() }.getOrNull()
            ?: runCatching {
                LocalDateTime.parse(timestamp.replace(' ', 'T'))
                    .atZone(ZoneId.of("Asia/Jakarta"))
                    .toInstant()
            }.getOrNull()
    }

    private fun formatTime(value: String): String =
        parseInstant(value)?.let {
            DateTimeFormatter.ofPattern("HH:mm 'WIB'", Locale.forLanguageTag("id-ID"))
                .withZone(ZoneId.of("Asia/Jakarta"))
                .format(it)
        } ?: "—"

    private fun formatDate(value: String?): String =
        parseInstant(value)?.let {
            DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.forLanguageTag("id-ID"))
                .withZone(ZoneId.of("Asia/Jakarta"))
                .format(it)
        } ?: "—"
}
