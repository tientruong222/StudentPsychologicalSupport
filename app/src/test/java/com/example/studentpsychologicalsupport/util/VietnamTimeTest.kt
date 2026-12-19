package com.example.studentpsychologicalsupport.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant
import java.time.LocalDateTime
import java.util.TimeZone

class VietnamTimeTest {

    @Test
    fun formatEpochAsIsoLocal_alwaysUsesVietnamTimeEvenWhenDeviceIsUtc() {
        val original = TimeZone.getDefault()
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
            val utcInstant = Instant.parse("2026-12-19T13:25:30Z")
            assertEquals("2026-12-19T20:25:30", VietnamTime.formatEpochAsIsoLocal(utcInstant.toEpochMilli()))
        } finally {
            TimeZone.setDefault(original)
        }
    }

    @Test
    fun parseToLocalDateTime_handlesOffsetAndOffsetLessStringsConsistently() {
        val original = TimeZone.getDefault()
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
            val fromUtc = VietnamTime.parseToLocalDateTime("2026-12-19T07:31:00Z")
            val fromLocal = VietnamTime.parseToLocalDateTime("2026-12-19T14:31:00.123456")
            val fromDateOnly = VietnamTime.parseToLocalDateTime("2026-12-19")

            assertEquals(LocalDateTime.of(2026, 12, 19, 14, 31, 0), fromUtc)
            assertEquals(LocalDateTime.of(2026, 12, 19, 14, 31, 0, 123_456_000), fromLocal)
            assertEquals(LocalDateTime.of(2026, 12, 19, 0, 0), fromDateOnly)
            assertEquals("14:31 19/12/2026", VietnamTime.formatDisplayDateTime("2026-12-19T07:31:00Z"))
            assertEquals("14:31 19/12/2026", VietnamTime.formatDisplayDateTime("2026-12-19T14:31:00"))
            assertEquals("19/12/2026", VietnamTime.formatDisplayDate("2026-12-18T18:00:00Z"))
            assertNull(VietnamTime.formatDisplayDateTime("   "))
        } finally {
            TimeZone.setDefault(original)
        }
    }
}
