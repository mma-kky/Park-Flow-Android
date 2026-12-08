package com.example.data.repository

import com.example.data.remote.SupabaseDataClient
import com.example.model.ActiveBooking
import com.example.model.ParkingCatalog
import com.example.model.ParkingTransaction
import com.example.model.UserProfile
import com.example.model.Vehicle
import com.example.model.VehicleType
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

internal fun supabaseErrorMessage(error: Throwable): String {
    val messages = generateSequence(error) { it.cause }
        .mapNotNull { it.message?.trim()?.takeIf(String::isNotBlank) }
        .toList()

    for (raw in messages) {
        val start = raw.indexOf('{')
        val end = raw.lastIndexOf('}')
        if (start < 0 || end <= start) continue

        val payload = runCatching {
            Json.parseToJsonElement(raw.substring(start, end + 1)).jsonObject
        }.getOrNull() ?: continue
        for (field in listOf("message", "error_description", "error", "details")) {
            val value = runCatching { payload[field]?.jsonPrimitive?.contentOrNull }
                .getOrNull()
                ?.trim()
                ?.takeIf(String::isNotBlank)
            if (value != null) return value
        }
    }

    return messages.firstOrNull() ?: "Permintaan Supabase gagal."
}

interface ParkFlowRepository {
    suspend fun refreshUserProfile(): Result<UserProfile>
    suspend fun updateUserProfile(fullName: String, phone: String): Result<Boolean>
    suspend fun fetchVehicles(): Result<List<Vehicle>>
    suspend fun addVehicle(type: VehicleType, plateNumber: String, brand: String, model: String): Result<Vehicle>
    suspend fun updateVehicle(vehicleId: String, type: VehicleType, plateNumber: String, brand: String, model: String): Result<Boolean>
    suspend fun deleteVehicle(vehicleId: String): Result<Boolean>
    suspend fun fetchCatalog(): Result<ParkingCatalog>
    suspend fun expireBookings(): Result<Boolean>
    suspend fun createBooking(vehicleId: String, slotId: String): Result<ActiveBooking>
    suspend fun cancelBooking(bookingId: String): Result<Boolean>
    suspend fun fetchActiveBooking(): Result<ActiveBooking?>
    suspend fun fetchHistoryTransactions(): Result<List<ParkingTransaction>>
}

class ParkFlowRepositoryImpl : ParkFlowRepository {
    private suspend fun <T> request(block: suspend () -> T): Result<T> = try {
        Result.success(block())
    } catch (error: CancellationException) {
        throw error
    } catch (error: Throwable) {
        Result.failure(Exception(supabaseErrorMessage(error), error))
    }

    override suspend fun refreshUserProfile() = request { SupabaseDataClient.fetchUserProfile() }

    override suspend fun updateUserProfile(fullName: String, phone: String) = request {
        SupabaseDataClient.updateUserProfile(fullName, phone)
    }

    override suspend fun fetchVehicles() = request { SupabaseDataClient.fetchVehicles() }

    override suspend fun addVehicle(type: VehicleType, plateNumber: String, brand: String, model: String) = request {
        SupabaseDataClient.addVehicle(type, plateNumber, brand, model)
    }

    override suspend fun updateVehicle(
        vehicleId: String,
        type: VehicleType,
        plateNumber: String,
        brand: String,
        model: String
    ) = request {
        val id = vehicleId.toIntOrNull() ?: error("ID kendaraan tidak valid.")
        SupabaseDataClient.updateVehicle(id, type, plateNumber, brand, model)
    }

    override suspend fun deleteVehicle(vehicleId: String) = request {
        val id = vehicleId.toIntOrNull() ?: error("ID kendaraan tidak valid.")
        SupabaseDataClient.deleteVehicle(id)
    }

    override suspend fun fetchCatalog() = request { SupabaseDataClient.fetchParkingCatalog() }

    override suspend fun expireBookings() = request {
        SupabaseDataClient.expireBookings()
        true
    }

    override suspend fun createBooking(vehicleId: String, slotId: String) = request {
        val vehicle = vehicleId.toIntOrNull() ?: error("Kendaraan tidak valid.")
        val slot = slotId.toIntOrNull() ?: error("Slot parkir tidak valid.")
        SupabaseDataClient.createBooking(vehicle, slot)
    }

    override suspend fun cancelBooking(bookingId: String) = request {
        val id = bookingId.toIntOrNull() ?: error("ID booking tidak valid.")
        SupabaseDataClient.cancelBooking(id)
        true
    }

    override suspend fun fetchActiveBooking() = request { SupabaseDataClient.fetchActiveBooking() }

    override suspend fun fetchHistoryTransactions() = request { SupabaseDataClient.fetchHistoryTransactions() }
}

