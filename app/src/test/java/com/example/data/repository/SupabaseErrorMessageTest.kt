package com.example.data.repository

import org.junit.Assert.assertEquals
import org.junit.Test

class SupabaseErrorMessageTest {
    @Test
    fun extractsMessageFromPostgrestJsonError() {
        val error = IllegalStateException(
            """{"code":"P0001","details":null,"hint":null,"message":"Pemesanan tidak dapat dibatalkan"}"""
        )

        assertEquals("Pemesanan tidak dapat dibatalkan", supabaseErrorMessage(error))
    }

    @Test
    fun extractsMessageWhenJsonIsWrappedByExceptionText() {
        val error = IllegalStateException(
            "Request failed: {\"code\":\"42501\",\"message\":\"Authentication required\"}"
        )

        assertEquals("Authentication required", supabaseErrorMessage(error))
    }
}
