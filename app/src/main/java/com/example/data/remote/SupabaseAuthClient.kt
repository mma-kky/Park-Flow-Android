package com.example.data.remote

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

object SupabaseAuthClient {
    private val auth get() = SupabaseConfig.client.auth

    suspend fun signUp(
        email: String,
        fullName: String,
        username: String,
        phone: String,
        password: String
    ) {
        auth.signUpWith(
            Email,
            redirectUrl = "parkflow://auth/callback"
        ) {
            this.email = email.trim()
            this.password = password
            data = buildJsonObject {
                put("username", username.trim())
                put("full_name", fullName.trim())
                put("phone_number", phone.trim())
            }
        }
    }

    suspend fun signIn(email: String, password: String) {
        auth.signInWith(Email) {
            this.email = email.trim()
            this.password = password
        }
    }

    suspend fun signOut() {
        auth.signOut()
    }

    suspend fun updatePassword(password: String) {
        auth.updateUser {
            this.password = password
        }
    }

    suspend fun updateEmail(email: String) {
        auth.updateUser {
            this.email = email.trim()
        }
    }
}
