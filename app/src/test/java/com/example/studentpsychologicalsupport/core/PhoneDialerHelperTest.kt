package com.example.studentpsychologicalsupport.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PhoneDialerHelperTest {

    @Test
    fun sanitizePhone_rejectsBlankPlaceholderAndShortStrings() {
        assertNull(PhoneDialerHelper.sanitizePhone(null))
        assertNull(PhoneDialerHelper.sanitizePhone("   "))
        assertNull(PhoneDialerHelper.sanitizePhone("TODO_PROVIDE_BY_OWNER"))
        assertNull(PhoneDialerHelper.sanitizePhone("todo_provide_by_owner"))
        assertNull(PhoneDialerHelper.sanitizePhone("12"))
    }

    @Test
    fun sanitizePhone_normalizesFormattedAndEmergencyNumbers() {
        assertEquals("0901234567", PhoneDialerHelper.sanitizePhone("090 123-4567"))
        assertEquals("+84901234567", PhoneDialerHelper.sanitizePhone("+84 (90) 123.4567"))
        assertEquals("115", PhoneDialerHelper.sanitizePhone("115"))
    }

    @Test
    fun resolveCallablePhone_prefersPrimaryThenFallbackThen115() {
        assertEquals(
            "0909888777",
            PhoneDialerHelper.resolveCallablePhone("0909-888-777", "02838221122")
        )
        assertEquals(
            "02838221122",
            PhoneDialerHelper.resolveCallablePhone("TODO_PROVIDE_BY_OWNER", "0283-822-1122")
        )
        assertEquals(
            EmergencyContacts.NATIONAL_EMERGENCY_AMBULANCE_NUMBER,
            PhoneDialerHelper.resolveCallablePhone(null, "TODO_PROVIDE_BY_OWNER")
        )
    }
}
