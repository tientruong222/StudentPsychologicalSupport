package com.example.studentpsychologicalsupport.data.repository

import com.example.studentpsychologicalsupport.data.local.SessionManager
import com.example.studentpsychologicalsupport.data.remote.api.ContactAlertApiService
import com.example.studentpsychologicalsupport.data.remote.api.ContactApiService
import com.example.studentpsychologicalsupport.domain.model.AlertResponseChoice
import com.example.studentpsychologicalsupport.domain.model.AuthTokens
import com.example.studentpsychologicalsupport.domain.model.UserRole
import com.example.studentpsychologicalsupport.domain.model.UserSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class RemoteContactAlertRepositoryTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var repository: RemoteSafeContactRepository

    @Before
    fun setUp() {
        mockWebServer = MockWebServer()
        mockWebServer.start()
        val retrofit = Retrofit.Builder()
            .baseUrl(mockWebServer.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val sessionManager = SessionManager(mutableMapOf())
        sessionManager.saveSession(
            UserSession(
                userId = 21,
                username = "0901111111",
                fullName = "Phụ huynh A",
                studentCode = null,
                role = "CONTACT",
                tokens = AuthTokens(
                    accessToken = "contact-jwt",
                    refreshToken = "contact-refresh"
                )
            )
        )

        repository = RemoteSafeContactRepository(
            apiService = retrofit.create(ContactApiService::class.java),
            alertApiService = retrofit.create(ContactAlertApiService::class.java),
            sessionManager = sessionManager,
            ioDispatcher = Dispatchers.Unconfined
        )
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun getAlerts_mapsLinkedStudentAndAlerts() = runBlocking {
        mockWebServer.enqueue(
            MockResponse().setResponseCode(200).setBody(
                """
                {
                  "code": 200,
                  "message": "OK",
                  "data": {
                    "linkedStudents": [
                      {"contactId": 11, "studentFullName": "Nguyễn Văn A", "relationship": "Mẹ", "priority": 1, "isVerified": true, "alertPermission": true}
                    ],
                    "activeAlerts": [
                      {"alertId": 501, "requestCode": "SOS-20261127-AAA", "studentName": "Nguyễn Văn A", "triggeredAt": "2026-11-27T10:30:00", "closed": false, "noResponse": true, "statusText": "Chưa phản hồi"}
                    ],
                    "pastAlerts": []
                  }
                }
                """.trimIndent()
            )
        )

        val result = repository.getAlerts(UserRole.CONTACT)

        assertTrue(result.isSuccess)
        val data = result.getOrThrow()
        assertEquals("Nguyễn Văn A", data.studentName)
        assertEquals("Liên hệ chính", data.roleTitle)
        assertEquals(1, data.activeAlerts.size)
        assertEquals("Chưa phản hồi", data.activeAlerts[0].statusText)
    }

    @Test
    fun getEmergencyAlert_mapsDetailAndNullLocationWhenHidden() = runBlocking {
        mockWebServer.enqueue(
            MockResponse().setResponseCode(200).setBody(
                """
                {
                  "code": 200,
                  "message": "OK",
                  "data": {
                    "alertId": 501,
                    "requestCode": "SOS-20261127-AAA",
                    "studentName": "Nguyễn Văn A",
                    "counselorInCharge": "ThS. Lan",
                    "triggeredAt": "2026-11-27T10:30:00",
                    "closed": false,
                    "noResponse": false,
                    "statusText": "Đã xác nhận",
                    "latitude": null,
                    "longitude": null
                  }
                }
                """.trimIndent()
            )
        )

        val result = repository.getEmergencyAlert("501", UserRole.CONTACT)

        assertTrue(result.isSuccess)
        val alert = result.getOrThrow()
        assertEquals("501", alert.id)
        assertEquals("ThS. Lan", alert.counselorInCharge)
        assertNull(alert.location)
    }

    @Test
    fun respondToAlert_andAcknowledgeAlert_sendExpectedActions() = runBlocking {
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody("""{"code":200,"message":"OK"}"""))
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody("""{"code":200,"message":"OK"}"""))

        val r1 = repository.respondToAlert("501", AlertResponseChoice.CAN_SUPPORT, UserRole.CONTACT)
        val r2 = repository.acknowledgeAlert("501", UserRole.CONTACT)

        assertTrue(r1.isSuccess)
        assertTrue(r2.isSuccess)
        val req1 = mockWebServer.takeRequest()
        val req2 = mockWebServer.takeRequest()
        assertTrue(req1.body.readUtf8().contains("CAN_HELP"))
        assertTrue(req2.body.readUtf8().contains("ACKNOWLEDGED"))
    }

    @Test
    fun getAlerts_when401_returnsFriendlyErrorWithoutCrash() = runBlocking {
        mockWebServer.enqueue(MockResponse().setResponseCode(401).setBody("""{"code":401,"message":"Unauthorized"}"""))

        val result = repository.getAlerts(UserRole.CONTACT)

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("hết hạn") == true)
    }

    @Test
    fun getEmergencyAlert_mapsFourTierPhoneRoutingAndFalseSos() = runBlocking {
        mockWebServer.enqueue(
            MockResponse().setResponseCode(200).setBody(
                """
                {
                  "code": 200,
                  "message": "OK",
                  "data": {
                    "alertId": 502,
                    "requestCode": "SOS-20261207-BBB",
                    "studentName": "Trần Thị B",
                    "counselorInCharge": "ThS. Minh (Đang phụ trách)",
                    "counselorPhone": "0909111222",
                    "phoneSource": "ASSIGNED_COUNSELOR",
                    "counselorAssigned": true,
                    "falseSos": true,
                    "triggeredAt": "2026-12-07T09:15:00",
                    "closed": true,
                    "noResponse": false,
                    "statusText": "Đính chính: bấm nhầm (đã an toàn)"
                  }
                }
                """.trimIndent()
            )
        )

        val result = repository.getEmergencyAlert("502", UserRole.CONTACT)

        assertTrue(result.isSuccess)
        val alert = result.getOrThrow()
        assertEquals("0909111222", alert.counselorPhone)
        assertEquals("ASSIGNED_COUNSELOR", alert.phoneSource)
        assertEquals(true, alert.isCounselorAssigned)
        assertEquals(true, alert.isFalseSos)
        assertEquals(true, alert.isClosed)
    }
}
