package com.example.studentpsychologicalsupport.core

import com.example.studentpsychologicalsupport.data.local.EmergencyHotlineStore
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PhoneDialerHelperTest {

    @After
    fun tearDown() {
        EmergencyHotlineStore.clearForTesting()
    }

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

    @Test
    fun emergencyHotlineStore_cachesLiveHotlineAndFallsBackTo115() = kotlinx.coroutines.runBlocking {
        assertEquals("115", EmergencyContacts.getEffectiveEmergencyNumber())

        val fakeApi = object : com.example.studentpsychologicalsupport.data.remote.api.PublicConfigApiService {
            override suspend fun getEmergencyHotline() = retrofit2.Response.success(
                com.example.studentpsychologicalsupport.data.remote.dto.ApiResponseDto(
                    code = 200,
                    message = "OK",
                    data = com.example.studentpsychologicalsupport.data.remote.api.PublicHotlineDto(
                        unitName = "Phòng Tâm lý UIT",
                        emergencyPhone = "028 3725 2002",
                        fallbackEmergencyPhone = "115"
                    )
                )
            )
        }

        EmergencyHotlineStore.refreshFromBackend(fakeApi)

        assertEquals("02837252002", EmergencyContacts.getEffectiveEmergencyNumber())
        assertEquals("Phòng Tâm lý UIT", EmergencyHotlineStore.getCachedUnitName())
    }
}
