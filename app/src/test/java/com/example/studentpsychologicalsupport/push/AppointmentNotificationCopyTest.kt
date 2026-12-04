package com.example.studentpsychologicalsupport.push

import com.example.studentpsychologicalsupport.R
import org.junit.Assert.assertEquals
import org.junit.Test

class AppointmentNotificationCopyTest {

    @Test
    fun resolveResources_mapsKnownAndFallbackStatuses() {
        val confirmed = AppointmentNotificationCopy.resolveResources("CONFIRMED")
        assertEquals(R.string.notification_appointment_confirmed_title, confirmed.titleRes)
        assertEquals(R.string.notification_appointment_confirmed_body, confirmed.bodyRes)

        val kept = AppointmentNotificationCopy.resolveResources("kept")
        assertEquals(R.string.notification_appointment_kept_title, kept.titleRes)

        val rejected = AppointmentNotificationCopy.resolveResources("REJECTED")
        assertEquals(R.string.notification_appointment_cancelled_title, rejected.titleRes)

        val cancelled = AppointmentNotificationCopy.resolveResources("CANCELLED")
        assertEquals(R.string.notification_appointment_cancelled_title, cancelled.titleRes)

        val unknown = AppointmentNotificationCopy.resolveResources("OTHER")
        assertEquals(R.string.notification_appointment_default_title, unknown.titleRes)

        val blank = AppointmentNotificationCopy.resolveResources(null)
        assertEquals(R.string.notification_appointment_default_body, blank.bodyRes)
    }
}
