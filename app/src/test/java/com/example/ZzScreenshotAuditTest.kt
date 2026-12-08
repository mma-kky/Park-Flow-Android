package com.example

// TEMPORARY visual-audit harness (renders screens with fake in-memory state, no network).
// Delete after the audit.

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.data.repository.AuthResult
import com.example.model.*
import com.example.ui.components.ParkFlowBottomBar
import com.example.ui.screens.*
import com.example.ui.theme.ParkFlowTheme
import com.example.viewmodel.ParkFlowUiState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35])
class ZzScreenshotAuditTest {
    @get:Rule val rule = createComposeRule()

    private val outDir = File(System.getProperty("pf.shots") ?: "build/pf-shots")

    private val car = Vehicle("v1", VehicleType.CAR, "D 1234 ABC", "Toyota", "Avanza", 5000)
    private val motor = Vehicle("v2", VehicleType.MOTOR, "D 5678 XYZ", "Honda", "Vario", 2000)
    private val user = UserProfile("u1", "Nadia Putri Ramadhani", "nadiapr", "081234567890", "nadia@example.com")

    private fun slots(): List<ParkingSlot> {
        val list = mutableListOf<ParkingSlot>()
        for (floor in FloorId.entries) {
            for (row in 0..1) for (n in 1..8) {
                val label = if (row == 0) "A" else "B"
                val st = when ((n + row * 3 + floor.ordinal) % 5) { 0 -> SlotStatus.OCCUPIED; 3 -> SlotStatus.RESERVED; else -> SlotStatus.AVAILABLE }
                list += ParkingSlot("${floor.code}-$label$n", floor, label, n, VehicleType.CAR, st,
                    "$label$n", positionX = n - 1, positionY = row * 3, hourlyRate = 5000)
            }
            for (n in 1..6) {
                list += ParkingSlot("${floor.code}-M$n", floor, "M", n, VehicleType.MOTOR,
                    if (n % 3 == 0) SlotStatus.OCCUPIED else SlotStatus.AVAILABLE, "M$n", positionX = n - 1, positionY = 5, hourlyRate = 2000)
            }
        }
        return list
    }

    private fun state(): ParkFlowUiState {
        val s = slots()
        return ParkFlowUiState(
            isAuthenticated = true, isAuthInitializing = false, user = user,
            vehicles = listOf(car, motor), selectedVehicleId = "v1",
            catalog = ParkingCatalog(
                ParkingLocation(1, "Bandung Electronic Center", "Jl. Purnawarman No. 13-15, Bandung"),
                listOf(FloorId.B1, FloorId.B2), mapOf(FloorId.B1 to "Basement 1", FloorId.B2 to "Basement 2"),
                setOf(FloorId.B1, FloorId.B2), s, mapOf(VehicleType.CAR to 5000, VehicleType.MOTOR to 2000), true
            ),
            slots = s, selectedSlotId = "B1-A2",
            history = listOf(
                tx("PF-8K2Q1M", BookingStatus.COMPLETED, "lunas", 15000),
                tx("PF-77ZXQ2", BookingStatus.CANCELLED, null, 0),
                tx("PF-1A2B3C", BookingStatus.EXPIRED, null, 0),
            )
        )
    }

    private fun tx(code: String, st: BookingStatus, pay: String?, total: Int) = ParkingTransaction(
        if (pay != null) "TRX-20261207-001" else null, code, floor = FloorId.B1, slotId = "A2",
        vehicleName = "Toyota Avanza", vehicleType = VehicleType.CAR, plateNumber = "D 1234 ABC",
        dateLabel = "7 Des 2026", checkInTimeLabel = "10.15", checkOutTimeLabel = "13.05",
        totalDurationLabel = "2 jam 50 menit", hourlyRate = 5000, finalPayment = total,
        paymentMethod = if (pay != null) "tunai" else null, paymentStatus = pay,
        parkingStatus = if (pay != null) "selesai" else null, status = st
    )

    private fun booking(status: BookingStatus) = ActiveBooking(
        "b1", "PF-8K2Q1M", floor = FloorId.B1, floorName = "Basement 1", slotId = "B1-A2", slotCode = "A2",
        vehicle = car, status = status, reservedAtLabel = "7 Des 2026, 10.02", arrivalDeadlineLabel = "10.32 WIB",
        remainingArrivalSeconds = 1325, checkInTimeLabel = if (status == BookingStatus.PARKED) "10.15 WIB" else null,
        parkingDurationSeconds = 5025, parkingStatus = if (status == BookingStatus.PARKED) "berlangsung" else null
    )

    @Composable
    private fun WithBar(route: String, content: @Composable () -> Unit) {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f)) { content() }
            ParkFlowBottomBar(currentRoute = route, hasActiveBooking = true, onNavigate = {})
        }
    }

    private fun screens(): List<Pair<String, @Composable () -> Unit>> {
        val st = state()
        val withBooking = st.copy(activeBooking = booking(BookingStatus.RESERVED))
        val parked = st.copy(activeBooking = booking(BookingStatus.PARKED))
        val ok: suspend (String, String) -> AuthResult = { _, _ -> AuthResult.Error("x") }
        return listOf(
            "01_welcome" to { WelcomeScreen({}, {}) },
            "02_login" to { LoginScreen(ok, {}, {}) },
            "03_register" to { RegisterScreen({ _, _, _, _, _ -> AuthResult.Error("x") }, {}, {}) },
            "04_home" to { WithBar("home") { HomeScreen(st, {}, {}, {}, {}, {}, {}, {}, {}) } },
            "05_home_booking" to { WithBar("home") { HomeScreen(withBooking, {}, {}, {}, {}, {}, {}, {}, {}) } },
            "06_home_loading" to { WithBar("home") { HomeScreen(st.copy(isLoadingSkeleton = true, catalog = null, slots = emptyList()), {}, {}, {}, {}, {}, {}, {}, {}) } },
            "07_home_error" to { WithBar("home") { HomeScreen(st.copy(dataError = "Koneksi terputus"), {}, {}, {}, {}, {}, {}, {}, {}) } },
            "08_my_vehicles" to { MyVehiclesScreen(st.vehicles, "v1", false, null, {}, {}, {}, {}, {}, {}) },
            "09_add_vehicle" to { AddEditVehicleScreen(null, mapOf(VehicleType.CAR to 5000, VehicleType.MOTOR to 2000), false, {}, { _, _, _, _ -> Result.success(true) }) },
            "10_select_vehicle" to { SelectVehicleScreen(st.vehicles, "v1", false, null, {}, {}, {}, {}, {}) },
            "11_select_floor" to { SelectFloorScreen(st, {}, {}, {}) },
            "12_parking_layout" to { ParkingLayoutScreen(st, {}, {}, {}, {}) },
            "13_booking_confirm" to { BookingConfirmationScreen(st, {}, {}, {}, { Result.failure(Exception()) }, {}, {}) },
            "14_booking_success" to { BookingSuccessScreen(booking(BookingStatus.RESERVED), {}, {}) },
            "15_ticket" to { WithBar("ticket") { TicketTabScreen(withBooking, {}, {}, {}, {}, {}) } },
            "16_ticket_empty" to { WithBar("ticket") { TicketTabScreen(st, {}, {}, {}, {}, {}) } },
            "17_active_parking" to { WithBar("ticket") { TicketTabScreen(parked, {}, {}, {}, {}, {}) } },
            "18_booking_expired" to { BookingExpiredScreen("PF-8K2Q1M", "A2", {}, {}) },
            "19_history" to { WithBar("history") { ParkingHistoryScreen(st.history, HistoryFilter.ALL, st.locationName, false, null, {}, {}, {}, {}) } },
            "20_history_empty" to { WithBar("history") { ParkingHistoryScreen(emptyList(), HistoryFilter.ALL, st.locationName, false, null, {}, {}, {}, {}) } },
            "21_transaction_detail" to { TransactionDetailScreen(st.history.first(), {}, {}) },
            "22_profile" to { WithBar("profile") { ProfileScreen(st, {}, {}, {}, {}, {}) } },
            "23_edit_profile" to { EditProfileScreen(user, {}, { _, _ -> Result.success(true) }) },
            "24_change_email" to { ChangeEmailScreen(user.email, {}, { Result.success(user) }) },
            "25_change_password" to { ChangePasswordScreen({}, { Result.success(true) }, {}) },
        )
    }

    private fun shoot(size: String) {
        val dir = File(outDir, size).apply { mkdirs() }
        val all = screens()
        var index by androidx.compose.runtime.mutableIntStateOf(0)
        rule.setContent {
            ParkFlowTheme { androidx.compose.runtime.key(index) { all[index].second() } }
        }
        for (i in all.indices) {
            index = i
            rule.mainClock.advanceTimeBy(1500)
            rule.waitForIdle()
            val bmp = rule.onRoot().captureToImage().asAndroidBitmap()
            File(dir, all[i].first + ".png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    @Test @Config(qualifiers = "w360dp-h800dp-xhdpi") fun s360x800() = shoot("360x800")
    @Test @Config(qualifiers = "w393dp-h852dp-xhdpi") fun s393x852() = shoot("393x852")
    @Test @Config(qualifiers = "w412dp-h915dp-xhdpi") fun s412x915() = shoot("412x915")
    @Test @Config(qualifiers = "w360dp-h800dp-xhdpi", fontScale = 1.3f) fun s360x800_font130() = shoot("360x800_font130")
}
