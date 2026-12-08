package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.SessionManager
import com.example.data.repository.AuthRepository
import com.example.data.repository.AuthRepositoryImpl
import com.example.data.repository.AuthResult
import com.example.data.repository.ParkFlowRepository
import com.example.data.repository.ParkFlowRepositoryImpl
import com.example.data.remote.SupabaseConfig
import com.example.data.remote.SupabaseDataClient
import com.example.model.ActiveBooking
import com.example.model.BookingStatus
import com.example.model.FloorId
import com.example.model.FloorSummary
import com.example.model.HistoryFilter
import com.example.model.ParkingCatalog
import com.example.model.ParkingSlot
import com.example.model.ParkingTransaction
import com.example.model.PaymentMethod
import com.example.model.SlotStatus
import com.example.model.UserProfile
import com.example.model.Vehicle
import com.example.model.VehicleType
import kotlinx.coroutines.delay
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import java.util.Locale
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.auth.auth

data class ParkFlowUiState(
    val isAuthenticated: Boolean = false,
    val isAuthInitializing: Boolean = true,
    val user: UserProfile = UserProfile(id = "", fullName = "", username = "", phoneNumber = ""),
    val vehicles: List<Vehicle> = emptyList(),
    val selectedVehicleId: String? = null,
    val selectedFloor: FloorId = FloorId.B1,
    val viewingFloorInLayout: FloorId = FloorId.B1,
    val selectedSlotId: String? = null,
    val selectedPaymentMethod: PaymentMethod = PaymentMethod.CASH,
    val catalog: ParkingCatalog? = null,
    val slots: List<ParkingSlot> = emptyList(),
    val activeBooking: ActiveBooking? = null,
    val recentlyExpiredBookingCode: String? = null,
    val recentlyExpiredSlotId: String? = null,
    val history: List<ParkingTransaction> = emptyList(),
    val selectedHistoryFilter: HistoryFilter = HistoryFilter.ALL,
    val selectedTransaction: ParkingTransaction? = null,
    val isLoadingSkeleton: Boolean = false,
    val isBookingSubmitting: Boolean = false,
    val dataError: String? = null,
    val toastMessage: String? = null
) {
    val selectedVehicle: Vehicle?
        get() = vehicles.firstOrNull { it.id == selectedVehicleId } ?: vehicles.firstOrNull()

    val selectedSlot: ParkingSlot?
        get() = slots.firstOrNull { it.id == selectedSlotId }

    val locationName: String
        get() = catalog?.location?.name.orEmpty()

    val isMallParkingOpen: Boolean
        get() = catalog?.isLocationActive == true

    val isNetworkAvailable: Boolean
        get() = dataError == null

    fun floorSummary(floor: FloorId, vehicleType: VehicleType? = selectedVehicle?.type): FloorSummary {
        val floorSlots = slots.filter { it.floor == floor && (vehicleType == null || it.vehicleType == vehicleType) }
        val isClosed = catalog?.let { !it.isLocationActive || floor !in it.activeFloors } ?: true
        return FloorSummary(
            floor = floor,
            totalSlots = floorSlots.size,
            availableSlots = if (isClosed) 0 else floorSlots.count { it.status == SlotStatus.AVAILABLE },
            occupiedSlots = floorSlots.count { it.status == SlotStatus.OCCUPIED },
            reservedSlots = floorSlots.count { it.status == SlotStatus.RESERVED },
            isClosed = isClosed
        )
    }

    val filteredHistory: List<ParkingTransaction>
        get() = when (selectedHistoryFilter) {
            HistoryFilter.ALL -> history
            HistoryFilter.COMPLETED -> history.filter { it.status == BookingStatus.COMPLETED }
            HistoryFilter.CANCELLED -> history.filter { it.status == BookingStatus.CANCELLED }
            HistoryFilter.EXPIRED -> history.filter { it.status == BookingStatus.EXPIRED }
        }
}

class ParkFlowViewModel(application: Application) : AndroidViewModel(application) {
    private val authRepository: AuthRepository = AuthRepositoryImpl()
    private val parkFlowRepository: ParkFlowRepository = ParkFlowRepositoryImpl()
    private var timerStarted = false
    private var expiryRequestInProgress = false

    private val _uiState = MutableStateFlow(ParkFlowUiState())
    val uiState: StateFlow<ParkFlowUiState> = _uiState.asStateFlow()

    init {
        SessionManager(application)
        viewModelScope.launch {
            SupabaseConfig.client.auth.sessionStatus.collect { status ->
                when (status) {
                    SessionStatus.Initializing -> _uiState.update { it.copy(isAuthInitializing = true) }
                    is SessionStatus.Authenticated -> {
                        val wasSignedIn = _uiState.value.isAuthenticated
                        _uiState.update { it.copy(isAuthenticated = true, isAuthInitializing = false) }
                        if (!wasSignedIn) {
                            refreshAllSupabaseData()
                            startLiveTimers()
                        }
                    }
                    is SessionStatus.NotAuthenticated -> {
                        val wasSignedIn = _uiState.value.isAuthenticated
                        _uiState.update { it.copy(isAuthenticated = false, isAuthInitializing = false) }
                        if (wasSignedIn) _uiState.value = ParkFlowUiState(isAuthInitializing = false)
                    }
                    is SessionStatus.RefreshFailure -> {
                        _uiState.value = ParkFlowUiState(
                            isAuthInitializing = false,
                            dataError = "Sesi Supabase berakhir. Masuk kembali untuk melanjutkan."
                        )
                    }
                }
            }
        }
    }

    fun refreshAllSupabaseData() {
        if (!authRepository.isAuthenticated()) return
        if (_uiState.value.isLoadingSkeleton) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingSkeleton = true, dataError = null) }
            val errors = mutableListOf<String>()
            try {
                coroutineScope {
                    val expireDeferred = async { parkFlowRepository.expireBookings() }
                    val profileDeferred = async { parkFlowRepository.refreshUserProfile() }
                    val catalogDeferred = async { parkFlowRepository.fetchCatalog() }
                    val vehiclesDeferred = async { parkFlowRepository.fetchVehicles() }
                    val activeBookingDeferred = async { parkFlowRepository.fetchActiveBooking() }
                    val historyDeferred = async { parkFlowRepository.fetchHistoryTransactions() }

                    expireDeferred.await().exceptionOrNull()?.let {
                        errors += it.message ?: "Gagal memeriksa booking kedaluwarsa."
                    }

                    profileDeferred.await().fold(
                        onSuccess = { profile ->
                            _uiState.update { it.copy(user = profile) }
                        },
                        onFailure = { errors += it.message ?: "Gagal memuat profil." }
                    )

                    catalogDeferred.await().fold(
                        onSuccess = { catalog ->
                            _uiState.update { current ->
                                val firstActiveFloor = catalog.activeFloors.minByOrNull { it.ordinal }
                                val selectedFloor = current.selectedFloor.takeIf { it in catalog.activeFloors }
                                    ?: firstActiveFloor ?: current.selectedFloor
                                val layoutFloor = current.viewingFloorInLayout.takeIf { it in catalog.activeFloors }
                                    ?: selectedFloor
                                current.copy(
                                    catalog = catalog,
                                    slots = catalog.slots,
                                    selectedFloor = selectedFloor,
                                    viewingFloorInLayout = layoutFloor,
                                    selectedSlotId = current.selectedSlotId?.takeIf { id ->
                                        catalog.slots.any { it.id == id && it.status == SlotStatus.AVAILABLE }
                                    }
                                )
                            }
                        },
                        onFailure = { errors += it.message ?: "Gagal memuat lokasi parkir." }
                    )

                    vehiclesDeferred.await().fold(
                        onSuccess = { vehicles ->
                            _uiState.update { current ->
                                current.copy(
                                    vehicles = vehicles,
                                    selectedVehicleId = current.selectedVehicleId
                                        ?.takeIf { id -> vehicles.any { it.id == id } }
                                        ?: vehicles.firstOrNull()?.id
                                )
                            }
                        },
                        onFailure = { errors += it.message ?: "Gagal memuat kendaraan." }
                    )

                    activeBookingDeferred.await().fold(
                        onSuccess = { booking ->
                            val expired = _uiState.value.activeBooking?.takeIf {
                                it.status == BookingStatus.RESERVED && booking == null
                            }
                            _uiState.update { current ->
                                current.copy(
                                    activeBooking = booking,
                                    recentlyExpiredBookingCode = expired?.bookingCode
                                        ?: current.recentlyExpiredBookingCode,
                                    recentlyExpiredSlotId = expired?.slotCode
                                        ?: current.recentlyExpiredSlotId
                                )
                            }
                        },
                        onFailure = { errors += it.message ?: "Gagal memuat booking aktif." }
                    )

                    historyDeferred.await().fold(
                        onSuccess = { transactions -> _uiState.update { it.copy(history = transactions) } },
                        onFailure = { errors += it.message ?: "Gagal memuat riwayat parkir." }
                    )
                }
            } finally {
                _uiState.update {
                    it.copy(
                        isLoadingSkeleton = false,
                        dataError = errors.takeIf { items -> items.isNotEmpty() }?.distinct()?.joinToString("\n")
                    )
                }
            }
        }
    }

    private fun startLiveTimers() {
        if (timerStarted) return
        timerStarted = true
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                val booking = _uiState.value.activeBooking ?: continue
                when (booking.status) {
                    BookingStatus.RESERVED -> {
                        val deadline = booking.arrivalDeadlineEpochMillis ?: continue
                        val remaining = ((deadline - SupabaseDataClient.serverNowEpochMillis()) / 1000L)
                            .coerceAtLeast(0).toInt()
                        _uiState.update { state ->
                            state.copy(activeBooking = state.activeBooking?.copy(remainingArrivalSeconds = remaining))
                        }
                        if (remaining == 0) expireActiveBooking()
                    }
                    BookingStatus.PARKED -> {
                        val checkIn = booking.checkInEpochMillis ?: continue
                        val duration = ((SupabaseDataClient.serverNowEpochMillis() - checkIn) / 1000L)
                            .coerceAtLeast(0).toInt()
                        _uiState.update { state ->
                            state.copy(activeBooking = state.activeBooking?.copy(parkingDurationSeconds = duration))
                        }
                    }
                    else -> Unit
                }
            }
        }
    }

    fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message) }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    suspend fun login(email: String, password: String): AuthResult {
        val result = authRepository.login(email, password)
        when (result) {
            is AuthResult.Success -> {
                _uiState.update { it.copy(isAuthenticated = true, user = result.user) }
                _uiState.update { it.copy(isAuthInitializing = false) }
                showToast(result.message)
                refreshAllSupabaseData()
                startLiveTimers()
            }
            is AuthResult.Error -> showToast(result.message)
            is AuthResult.EmailVerificationRequired -> Unit
        }
        return result
    }

    suspend fun register(
        email: String,
        fullName: String,
        username: String,
        phone: String,
        password: String
    ): AuthResult {
        val result = authRepository.register(email, fullName, username, phone, password)
        when (result) {
            is AuthResult.Success -> {
                _uiState.update {
                    ParkFlowUiState(
                        isAuthenticated = true,
                        isAuthInitializing = false,
                        user = result.user,
                        isLoadingSkeleton = true
                    )
                }
                showToast(result.message)
                refreshAllSupabaseData()
                startLiveTimers()
            }
            is AuthResult.EmailVerificationRequired -> showToast("Tautan verifikasi telah diminta untuk " + result.email + ".")
            is AuthResult.Error -> showToast(result.message)
        }
        return result
    }

    fun logout() {
        viewModelScope.launch {
            try {
                authRepository.logout()
                _uiState.value = ParkFlowUiState(isAuthInitializing = false)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Throwable) {
                showToast(error.message ?: "Gagal mengakhiri sesi Supabase. Coba lagi.")
            }
        }
    }

    suspend fun updateProfile(fullName: String, phone: String): Result<UserProfile> {
        val result = authRepository.updateProfile(fullName, phone)
        result.onSuccess { profile ->
            _uiState.update { it.copy(user = profile) }
        }
        return result
    }

    suspend fun updateEmail(email: String): Result<UserProfile> {
        val result = authRepository.updateEmail(email)
        result.onSuccess { profile ->
            _uiState.update { it.copy(user = profile) }
        }
        return result
    }

    fun setPaymentMethod(method: PaymentMethod) {
        if (method != PaymentMethod.CASH) return
        _uiState.update { it.copy(selectedPaymentMethod = PaymentMethod.CASH) }
    }

    suspend fun changePassword(newPassword: String): Result<Boolean> = authRepository.updatePassword(newPassword)

    fun selectVehicle(vehicleId: String) {
        val chosen = _uiState.value.vehicles.firstOrNull { it.id == vehicleId } ?: return
        _uiState.update { state ->
            state.copy(
                selectedVehicleId = vehicleId,
                selectedSlotId = state.selectedSlotId?.takeIf { id ->
                    state.slots.any { it.id == id && it.vehicleType == chosen.type }
                }
            )
        }
    }

    suspend fun addVehicle(type: VehicleType, plateNumber: String, brand: String, modelOrNickname: String): Result<Vehicle> {
        val result = parkFlowRepository.addVehicle(type, plateNumber, brand, modelOrNickname)
        result.onSuccess { vehicle ->
            _uiState.update { state ->
                state.copy(
                    vehicles = state.vehicles + vehicle,
                    selectedVehicleId = vehicle.id,
                    selectedSlotId = null
                )
            }
        }
        return result
    }

    suspend fun updateVehicle(
        vehicleId: String,
        type: VehicleType,
        plateNumber: String,
        brand: String,
        modelOrNickname: String
    ): Result<Boolean> {
        val result = parkFlowRepository.updateVehicle(vehicleId, type, plateNumber, brand, modelOrNickname)
        result.onSuccess {
            parkFlowRepository.fetchVehicles().onSuccess { vehicles ->
                _uiState.update { state -> state.copy(vehicles = vehicles, selectedSlotId = null) }
            }
        }
        return result
    }

    fun deleteVehicle(vehicleId: String) {
        viewModelScope.launch {
            parkFlowRepository.deleteVehicle(vehicleId).fold(
                onSuccess = {
                    parkFlowRepository.fetchVehicles().onSuccess { vehicles ->
                        _uiState.update { state ->
                            state.copy(
                                vehicles = vehicles,
                                selectedVehicleId = state.selectedVehicleId?.takeIf { id -> vehicles.any { it.id == id } }
                                    ?: vehicles.firstOrNull()?.id,
                                selectedSlotId = null
                            )
                        }
                    }
                    showToast("Kendaraan berhasil dihapus.")
                },
                onFailure = { showToast(it.message ?: "Kendaraan tidak dapat dihapus.") }
            )
        }
    }

    fun selectFloor(floor: FloorId) {
        val current = _uiState.value
        if (current.catalog != null && floor !in current.catalog.activeFloors && current.activeBooking?.floor != floor) return
        _uiState.update { state ->
            state.copy(
                selectedFloor = floor,
                viewingFloorInLayout = floor,
                selectedSlotId = state.selectedSlotId?.takeIf { id -> state.slots.any { it.id == id && it.floor == floor } }
            )
        }
    }

    fun switchLayoutFloor(floor: FloorId) = selectFloor(floor)

    fun selectSlot(slot: ParkingSlot) {
        val state = _uiState.value
        val vehicle = state.selectedVehicle ?: run {
            showToast("Tambahkan kendaraan sebelum memilih slot.")
            return
        }
        if (slot.vehicleType != vehicle.type) {
            showToast("Slot " + slot.slotCode + " hanya untuk " + slot.vehicleType.label + ".")
            return
        }
        if (slot.status != SlotStatus.AVAILABLE || slot.hourlyRate <= 0) {
            showToast("Slot " + slot.slotCode + " tidak tersedia untuk dipesan.")
            return
        }
        _uiState.update {
            it.copy(
                selectedSlotId = if (it.selectedSlotId == slot.id) null else slot.id,
                selectedFloor = slot.floor,
                viewingFloorInLayout = slot.floor
            )
        }
    }

    suspend fun confirmBooking(): Result<ActiveBooking> {
        val state = _uiState.value
        if (state.isBookingSubmitting) {
            return Result.failure(Exception("Booking sedang dikirim ke Supabase."))
        }
        if (state.activeBooking != null) {
            return Result.failure(Exception("Akun ini sudah memiliki booking aktif."))
        }
        val slot = state.selectedSlot ?: return Result.failure(Exception("Pilih slot tersedia terlebih dahulu."))
        val vehicle = state.selectedVehicle ?: return Result.failure(Exception("Pilih kendaraan terlebih dahulu."))
        if (vehicle.plateNumber.isBlank()) return Result.failure(Exception("Nomor polisi kendaraan belum tersedia."))

        _uiState.update { it.copy(isBookingSubmitting = true) }
        val result = parkFlowRepository.createBooking(vehicle.id, slot.id)
        result.onSuccess { booking ->
            _uiState.update {
                it.copy(
                    activeBooking = booking,
                    selectedSlotId = null,
                    isBookingSubmitting = false
                )
            }
            showToast("Booking " + booking.bookingCode + " dikonfirmasi oleh Supabase.")
            refreshAllSupabaseData()
        }.onFailure { error ->
            _uiState.update { it.copy(isBookingSubmitting = false, selectedSlotId = null) }
            showToast(error.message ?: "RPC Supabase gagal membuat booking.")
            refreshAllSupabaseData()
        }
        return result
    }

    fun cancelActiveBooking() {
        val booking = _uiState.value.activeBooking ?: return
        if (booking.status != BookingStatus.RESERVED) return
        viewModelScope.launch {
            parkFlowRepository.cancelBooking(booking.id).fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            activeBooking = null,
                            recentlyExpiredBookingCode = null,
                            recentlyExpiredSlotId = null
                        )
                    }
                    refreshAllSupabaseData()
                    showToast("Permintaan pembatalan " + booking.bookingCode + " diproses oleh Supabase.")
                },
                onFailure = { showToast(it.message ?: "Gagal membatalkan booking melalui Supabase.") }
            )
        }
    }

    fun expireActiveBooking() {
        val booking = _uiState.value.activeBooking ?: return
        if (booking.status != BookingStatus.RESERVED) return
        if (expiryRequestInProgress) return
        expiryRequestInProgress = true
        viewModelScope.launch {
            try {
                parkFlowRepository.expireBookings().fold(
                    onSuccess = {
                        parkFlowRepository.fetchActiveBooking().fold(
                            onSuccess = { active ->
                                if (active == null) {
                                    _uiState.update {
                                        it.copy(
                                            activeBooking = null,
                                            recentlyExpiredBookingCode = booking.bookingCode,
                                            recentlyExpiredSlotId = booking.slotCode
                                        )
                                    }
                                } else {
                                    _uiState.update { it.copy(activeBooking = active) }
                                }
                                refreshAllSupabaseData()
                            },
                            onFailure = { showToast(it.message ?: "Gagal memeriksa status kedaluwarsa dari Supabase.") }
                        )
                    },
                    onFailure = { showToast(it.message ?: "RPC kedaluwarsa gagal diproses.") }
                )
            } finally {
                expiryRequestInProgress = false
            }
        }
    }

    fun setHistoryFilter(filter: HistoryFilter) {
        _uiState.update { it.copy(selectedHistoryFilter = filter) }
    }

    fun openTransactionDetail(transaction: ParkingTransaction) {
        _uiState.update { it.copy(selectedTransaction = transaction) }
    }

    fun selectTransactionForDetail(transaction: ParkingTransaction) = openTransactionDetail(transaction)
}
