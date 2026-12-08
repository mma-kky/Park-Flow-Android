package com.example.model

import java.text.NumberFormat
import java.util.Locale

const val MALL_NAME = "Park Flow"
const val APP_TAGLINE = "Parkir Mudah, Perjalanan Lancar."
const val ARRIVAL_DEADLINE_MINUTES = 30

enum class VehicleType(val label: String, val databaseValue: String) {
    // MOTOR remains for reading older database rows; new app flows only support cars.
    CAR("Mobil", "mobil"),
    MOTOR("Motor", "motor");

    companion object {
        fun fromDatabase(value: String): VehicleType =
            entries.firstOrNull { it.databaseValue == value.lowercase(Locale.ROOT) }
                ?: error("Jenis kendaraan dari database tidak dikenal.")
    }
}

enum class FloorId(
    val code: String,
    val title: String,
    val subtitle: String
) {
    B1(
        code = "B1",
        title = "Basement 1 (B1)",
        subtitle = "Akses dekat lobi utama & eskalator"
    ),
    B2(
        code = "B2",
        title = "Basement 2 (B2)",
        subtitle = "Area parkir luas & akses lift tengah"
    )
}

enum class SlotStatus(val label: String) {
    AVAILABLE("Tersedia"),
    OCCUPIED("Terisi"),
    RESERVED("Dipesan"),
    UNAVAILABLE("Tidak Tersedia")
}

enum class BookingStatus(val label: String) {
    RESERVED("Menunggu Kedatangan"),
    PARKED("Sedang Parkir"),
    COMPLETED("Selesai"),
    CANCELLED("Dibatalkan"),
    EXPIRED("Kedaluwarsa")
}

enum class HistoryFilter(val label: String) {
    ALL("Semua"),
    COMPLETED("Selesai"),
    CANCELLED("Dibatalkan"),
    EXPIRED("Kedaluwarsa")
}

enum class PaymentMethod(val label: String, val badgeLabel: String, val subtitle: String) {
    CASH("Tunai di lokasi", "Tunai • Bayar di Akhir", "Dibayar tunai ke petugas parkir saat keluar")
}

enum class SystemStateScenario(
    val title: String,
    val description: String
) {
    NO_VEHICLES(
        title = "Tambahkan mobil",
        description = "Simpan nomor polisi mobilmu sebelum memesan tempat parkir di $MALL_NAME."
    ),
    MALL_CLOSED(
        title = "Parkir Mall Sedang Tutup",
        description = "Layanan reservasi parkir $MALL_NAME sedang di luar jam operasional. Parkir dibuka kembali pukul 09.00 WIB."
    ),
    FLOOR_CLOSED(
        title = "Lantai Penuh atau Ditutup",
        description = "Lantai parkir yang dipilih sedang penuh atau ditutup sementara untuk pemeliharaan. Silakan pilih lantai lain."
    ),
    NO_SLOTS_AVAILABLE(
        title = "Slot Parkir Habis",
        description = "Semua slot parkir mobil sedang terisi. Coba pilih lantai lain atau periksa kembali beberapa saat lagi."
    ),
    NO_ACTIVE_BOOKING(
        title = "Belum Ada Tiket Aktif",
        description = "Kamu belum memiliki reservasi atau sesi parkir aktif saat ini. Pesan slot parkir sebelum tiba di $MALL_NAME."
    ),
    NO_HISTORY(
        title = "Belum Ada Riwayat Parkir",
        description = "Riwayat pemesanan dan transaksi parkirmu di $MALL_NAME akan muncul di sini."
    ),
    NO_INTERNET(
        title = "Koneksi Internet Terputus",
        description = "Periksa koneksi internet perangkatmu, lalu muat ulang halaman untuk memperbarui ketersediaan slot."
    ),
    BOOKING_FAILED(
        title = "Pemesanan Gagal Diproses",
        description = "Terjadi gangguan sementara saat mengonfirmasi reservasi. Silakan coba beberapa saat lagi."
    ),
    SLOT_CONFLICT(
        title = "Slot Baru Saja Dipesan",
        description = "Maaf, slot yang kamu pilih baru saja dipesan pengemudi lain. Silakan pilih slot hijau lainnya pada denah."
    ),
    LOADING(
        title = "Memuat Data Parkir...",
        description = "Sedang menyinkronkan ketersediaan lantai dan slot di $MALL_NAME."
    )
}

data class UserProfile(
    val id: String,
    val fullName: String,
    val username: String,
    val phoneNumber: String,
    val email: String = ""
)

data class Vehicle(
    val id: String,
    val type: VehicleType = VehicleType.CAR,
    val plateNumber: String,
    val brand: String,
    val modelOrNickname: String,
    val hourlyRate: Int = 0
) {
    val displayName: String
        get() = listOf(brand.trim(), modelOrNickname.trim())
            .filter { it.isNotEmpty() }
            .joinToString(" ")
            .ifEmpty { "Mobil Pribadi" }

    val rateFormatted: String
        get() = if (hourlyRate <= 0) "Tarif belum tersedia" else formatRupiah(hourlyRate) + "/jam"
}

data class ParkingSlot(
    val id: String,
    val floor: FloorId,
    val rowLabel: String,
    val numberInRow: Int,
    val vehicleType: VehicleType,
    val status: SlotStatus,
    val slotCode: String = "",
    val positionX: Int = 0,
    val positionY: Int = 0,
    val hourlyRate: Int = 0
)

data class ParkingLocation(val id: Int, val name: String, val address: String)

data class ParkingCatalog(
    val location: ParkingLocation,
    val floors: List<FloorId>,
    val floorNames: Map<FloorId, String>,
    val activeFloors: Set<FloorId>,
    val slots: List<ParkingSlot>,
    val hourlyRates: Map<VehicleType, Int>,
    val isLocationActive: Boolean
)

data class FloorSummary(
    val floor: FloorId,
    val totalSlots: Int,
    val availableSlots: Int,
    val occupiedSlots: Int,
    val reservedSlots: Int,
    val isClosed: Boolean = false
) {
    val occupancyFraction: Float
        get() = if (totalSlots == 0) 0f else (occupiedSlots + reservedSlots).toFloat() / totalSlots.toFloat()
}

data class ActiveBooking(
    val id: String,
    val bookingCode: String,
    val mallName: String = MALL_NAME,
    val floor: FloorId,
    val floorName: String = floor.title,
    val slotId: String,
    val slotCode: String = slotId,
    val vehicle: Vehicle,
    val status: BookingStatus,
    val paymentMethod: PaymentMethod = PaymentMethod.CASH,
    val reservedAtLabel: String,
    val arrivalDeadlineLabel: String,
    val remainingArrivalSeconds: Int,
    val checkInTimeLabel: String? = null,
    val parkingDurationSeconds: Int = 0,
    val hourlyRate: Int = vehicle.hourlyRate,
    val parkingStatus: String? = null,
    val arrivalDeadlineEpochMillis: Long? = null,
    val checkInEpochMillis: Long? = null
) {
    val parkingStatusLabel: String
        get() = when (parkingStatus?.lowercase(Locale.ROOT)) {
            "berlangsung" -> "Berlangsung"
            "selesai" -> "Selesai"
            null -> "Belum ada sesi parkir"
            else -> parkingStatus
        }

    val estimatedCost: Int
        get() {
            if (status != BookingStatus.PARKED) return hourlyRate
            val billableHours = ((parkingDurationSeconds.coerceAtLeast(1) + 3599) / 3600).coerceAtLeast(1)
            return billableHours * hourlyRate
        }
}

data class ParkingTransaction(
    val transactionNumber: String?,
    val bookingCode: String,
    val mallName: String = MALL_NAME,
    val floor: FloorId,
    val slotId: String,
    val vehicleName: String,
    val vehicleType: VehicleType,
    val plateNumber: String,
    val dateLabel: String,
    val checkInTimeLabel: String,
    val checkOutTimeLabel: String,
    val totalDurationLabel: String,
    val hourlyRate: Int,
    val finalPayment: Int,
    val paymentMethod: String?,
    val paymentStatus: String?,
    val parkingStatus: String?,
    val status: BookingStatus
) {
    val isPaid: Boolean
        get() = paymentStatus.equals("lunas", ignoreCase = true)

    val hasTransaction: Boolean
        get() = transactionNumber != null

    val paymentMethodLabel: String
        get() = when (paymentMethod?.lowercase(Locale.ROOT)) {
            "tunai" -> "Tunai di lokasi"
            null -> "—"
            else -> paymentMethod
        }

    val paymentStatusLabel: String
        get() = when (paymentStatus?.lowercase(Locale.ROOT)) {
            "belum_bayar" -> "Belum Bayar"
            "lunas" -> "Lunas"
            null -> "Belum ada transaksi"
            else -> paymentStatus
        }

    val parkingStatusLabel: String
        get() = when (parkingStatus?.lowercase(Locale.ROOT)) {
            "berlangsung" -> "Berlangsung"
            "selesai" -> "Selesai"
            null -> "Belum ada sesi parkir"
            else -> parkingStatus
        }
}

fun formatRupiah(amount: Int): String {
    val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))
    return "Rp${formatter.format(amount)}"
}

fun formatTimerMmSs(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}

fun formatDurationHhMmSs(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val hours = safe / 3600
    val mins = (safe % 3600) / 60
    val secs = safe % 60
    return String.format(Locale.US, "%02d:%02d:%02d", hours, mins, secs)
}
