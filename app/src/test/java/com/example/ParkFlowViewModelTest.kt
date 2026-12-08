package com.example

import com.example.model.BookingStatus
import com.example.model.FloorId
import com.example.model.ParkingCatalog
import com.example.model.ParkingLocation
import com.example.model.ParkingSlot
import com.example.model.ParkingTransaction
import com.example.model.PaymentMethod
import com.example.model.SlotStatus
import com.example.model.UserProfile
import com.example.model.VehicleType
import com.example.viewmodel.ParkFlowUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ParkFlowViewModelTest {

    @Test
    fun freshStateWaitsForAuthAndContainsNoSimulatedRecords() {
        val state = ParkFlowUiState()

        assertFalse(state.isAuthenticated)
        assertTrue(state.isAuthInitializing)
        assertTrue(state.vehicles.isEmpty())
        assertTrue(state.slots.isEmpty())
        assertTrue(state.history.isEmpty())
        assertNull(state.activeBooking)
    }

    @Test
    fun databaseVehicleValuesMapToSupportedTypes() {
        assertEquals(VehicleType.CAR, VehicleType.fromDatabase("mobil"))
        assertEquals(VehicleType.MOTOR, VehicleType.fromDatabase("motor"))
        assertTrue(runCatching { VehicleType.fromDatabase("pesawat") }.isFailure)
    }

    @Test
    fun floorSummaryCountsOnlySupabaseCatalogSlotsForSelectedVehicleType() {
        val carAvailable = slot("1", VehicleType.CAR, SlotStatus.AVAILABLE)
        val carReserved = slot("2", VehicleType.CAR, SlotStatus.RESERVED)
        val motorAvailable = slot("3", VehicleType.MOTOR, SlotStatus.AVAILABLE)
        val catalog = ParkingCatalog(
            location = ParkingLocation(1, "BEC", "Bandung"),
            floors = listOf(FloorId.B1),
            floorNames = mapOf(FloorId.B1 to "B1"),
            activeFloors = setOf(FloorId.B1),
            slots = listOf(carAvailable, carReserved, motorAvailable),
            hourlyRates = mapOf(VehicleType.CAR to 5000, VehicleType.MOTOR to 2000),
            isLocationActive = true
        )

        val summary = ParkFlowUiState(catalog = catalog, slots = catalog.slots)
            .floorSummary(FloorId.B1, VehicleType.CAR)

        assertEquals(2, summary.totalSlots)
        assertEquals(1, summary.availableSlots)
        assertEquals(0, summary.occupiedSlots)
        assertEquals(1, summary.reservedSlots)
        assertFalse(summary.isClosed)
    }

    @Test
    fun onlyCashIsAvailableForParkingPayment() {
        assertEquals(listOf(PaymentMethod.CASH), PaymentMethod.entries)
    }

    @Test
    fun userProfileExposesEmailField() {
        val profile = UserProfile(
            id = "7",
            fullName = "Pengguna Park Flow",
            username = "pengguna",
            phoneNumber = "081234567890",
            email = "pengguna@example.test"
        )

        assertEquals("pengguna@example.test", profile.email)
    }

    @Test
    fun paidStatusComesFromTransactionRatherThanCompletedBooking() {
        val unpaid = transaction(paymentStatus = "belum_bayar", bookingStatus = BookingStatus.COMPLETED)
        val paid = transaction(paymentStatus = "lunas", bookingStatus = BookingStatus.COMPLETED)

        assertFalse(unpaid.isPaid)
        assertEquals("Belum Bayar", unpaid.paymentStatusLabel)
        assertTrue(paid.isPaid)
        assertEquals("Lunas", paid.paymentStatusLabel)
    }

    @Test
    fun bookingsWithoutTransactionDoNotShowInventedPayment() {
        val transaction = transaction(
            transactionNumber = null,
            paymentMethod = null,
            paymentStatus = null,
            bookingStatus = BookingStatus.CANCELLED
        )

        assertFalse(transaction.hasTransaction)
        assertFalse(transaction.isPaid)
        assertEquals("—", transaction.paymentMethodLabel)
        assertEquals("Belum ada transaksi", transaction.paymentStatusLabel)
    }

    private fun slot(id: String, type: VehicleType, status: SlotStatus) = ParkingSlot(
        id = id,
        floor = FloorId.B1,
        rowLabel = "A",
        numberInRow = id.toInt(),
        vehicleType = type,
        status = status,
        slotCode = "B1-A$id",
        positionX = id.toInt() - 1,
        positionY = 0
    )

    private fun transaction(
        transactionNumber: String? = "12",
        paymentMethod: String? = "tunai",
        paymentStatus: String? = "lunas",
        bookingStatus: BookingStatus = BookingStatus.COMPLETED
    ) = ParkingTransaction(
        transactionNumber = transactionNumber,
        bookingCode = "PF-TEST",
        floor = FloorId.B1,
        slotId = "B1-A1",
        vehicleName = "Mobil",
        vehicleType = VehicleType.CAR,
        plateNumber = "D 1234 PF",
        dateLabel = "07 Des 2026",
        checkInTimeLabel = "10:00 WIB",
        checkOutTimeLabel = "11:00 WIB",
        totalDurationLabel = "1 jam",
        hourlyRate = 5000,
        finalPayment = 5000,
        paymentMethod = paymentMethod,
        paymentStatus = paymentStatus,
        parkingStatus = "selesai",
        status = bookingStatus
    )
}
