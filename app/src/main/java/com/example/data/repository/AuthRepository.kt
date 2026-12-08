package com.example.data.repository

import com.example.data.remote.SupabaseAuthClient
import com.example.data.remote.SupabaseConfig
import com.example.data.remote.SupabaseDataClient
import com.example.model.UserProfile
import io.github.jan.supabase.auth.auth

interface AuthRepository {
    fun isAuthenticated(): Boolean
    suspend fun login(email: String, password: String): AuthResult
    suspend fun register(
        email: String,
        fullName: String,
        username: String,
        phone: String,
        password: String
    ): AuthResult
    suspend fun logout()
    suspend fun updateProfile(fullName: String, phone: String): Result<UserProfile>
    suspend fun updateEmail(email: String): Result<UserProfile>
    suspend fun updatePassword(newPassword: String): Result<Boolean>
}

sealed interface AuthResult {
    data class Success(val user: UserProfile, val message: String) : AuthResult
    data class EmailVerificationRequired(val email: String) : AuthResult
    data class Error(val message: String) : AuthResult
}

class AuthRepositoryImpl : AuthRepository {
    override fun isAuthenticated(): Boolean =
        SupabaseConfig.client.auth.currentSessionOrNull() != null

    override suspend fun login(email: String, password: String): AuthResult = try {
        require(email.trim().contains("@")) { "Masukkan alamat email yang valid." }
        SupabaseAuthClient.signIn(email, password)
        val user = try {
            SupabaseDataClient.fetchUserProfile()
        } catch (error: Throwable) {
            SupabaseAuthClient.signOut()
            throw error
        }
        AuthResult.Success(user, "Selamat datang kembali, ${user.fullName}!")
    } catch (error: Throwable) {
        AuthResult.Error(friendlyAuthMessage(error))
    }

    override suspend fun register(
        email: String,
        fullName: String,
        username: String,
        phone: String,
        password: String
    ): AuthResult = try {
        require(email.trim().contains("@")) { "Masukkan alamat email yang valid." }
        SupabaseAuthClient.signUp(email, fullName, username, phone, password)
        if (!isAuthenticated()) {
            AuthResult.EmailVerificationRequired(email.trim())
        } else {
            val user = try {
                SupabaseDataClient.fetchUserProfile()
            } catch (error: Throwable) {
                SupabaseAuthClient.signOut()
                throw error
            }
            AuthResult.Success(user, "Akun dibuat. Profil berhasil dimuat dari Supabase.")
        }
    } catch (error: Throwable) {
        AuthResult.Error(friendlyAuthMessage(error))
    }

    override suspend fun logout() {
        SupabaseAuthClient.signOut()
    }

    override suspend fun updateProfile(fullName: String, phone: String): Result<UserProfile> =
        runCatching {
            SupabaseDataClient.updateUserProfile(fullName, phone)
            SupabaseDataClient.fetchUserProfile()
        }

    override suspend fun updateEmail(email: String): Result<UserProfile> = runCatching {
        val normalizedEmail = email.trim()
        require(normalizedEmail.contains("@")) { "Masukkan alamat email yang valid." }
        require(isAuthenticated()) { "Sesi berakhir. Masuk kembali untuk mengubah email." }
        SupabaseAuthClient.updateEmail(normalizedEmail)
        SupabaseDataClient.fetchUserProfile()
    }

    override suspend fun updatePassword(newPassword: String): Result<Boolean> = runCatching {
        require(isAuthenticated()) { "Sesi berakhir. Masuk kembali untuk mengubah kata sandi." }
        SupabaseAuthClient.updatePassword(newPassword)
        true
    }

    private fun friendlyAuthMessage(error: Throwable): String {
        val raw = supabaseErrorMessage(error)
        return when {
            raw.contains("email not confirmed", ignoreCase = true) ->
                "Email belum dikonfirmasi. Buka tautan verifikasi dari Supabase, lalu masuk kembali."
            raw.contains("invalid login credentials", ignoreCase = true) ->
                "Email atau kata sandi tidak cocok."
            raw.contains("already registered", ignoreCase = true) ||
                raw.contains("already exists", ignoreCase = true) ->
                "Email ini sudah terdaftar. Silakan masuk."
            raw.contains("password should be at least", ignoreCase = true) ->
                "Kata sandi minimal 6 karakter."
            raw.contains("parkflow_user_id", ignoreCase = true) ->
                "Akun Auth belum terhubung ke profil pengguna. Admin perlu mengatur parkflow_user_id pada app_metadata."
            raw.isNotBlank() -> raw
            else -> "Permintaan autentikasi ke Supabase gagal."
        }
    }
}

