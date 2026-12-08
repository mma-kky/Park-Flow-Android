package com.example.data.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant

class SupabaseTimestampTest {
    @Test
    fun parsesUtcTimestamp() {
        assertEquals(
            Instant.parse("2026-12-07T02:10:00Z"),
            SupabaseDataClient.parseInstant("2026-12-07T02:10:00Z")
        )
    }

    @Test
    fun parsesOffsetTimestamp() {
        assertEquals(
            Instant.parse("2026-12-07T02:10:00Z"),
            SupabaseDataClient.parseInstant("2026-12-07T09:10:00+07:00")
        )
    }

    @Test
    fun treatsTimezoneLessTimestampAsJakartaTime() {
        assertEquals(
            Instant.parse("2026-12-07T02:10:00Z"),
            SupabaseDataClient.parseInstant("2026-12-07 09:10:00")
        )
    }

    @Test
    fun returnsNullForMissingTimestamp() {
        assertNull(SupabaseDataClient.parseInstant(null))
    }
}
