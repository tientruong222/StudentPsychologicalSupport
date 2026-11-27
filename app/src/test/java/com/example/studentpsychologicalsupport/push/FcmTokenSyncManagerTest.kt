package com.example.studentpsychologicalsupport.push

import com.example.studentpsychologicalsupport.data.local.SessionManager
import com.example.studentpsychologicalsupport.data.remote.api.DeviceTokenApiService
import com.example.studentpsychologicalsupport.domain.model.AuthTokens
import com.example.studentpsychologicalsupport.domain.model.UserSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class FcmTokenSyncManagerTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var apiService: DeviceTokenApiService
    private lateinit var sessionManager: SessionManager

    @Before
    fun setUp() {
        mockWebServer = MockWebServer()
        mockWebServer.start()
        apiService = Retrofit.Builder()
            .baseUrl(mockWebServer.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(DeviceTokenApiService::class.java)

        sessionManager = SessionManager(mutableMapOf())
        sessionManager.saveSession(
            UserSession(
                userId = 10,
                username = "0901234567",
                fullName = "Người liên hệ",
                studentCode = null,
                role = "CONTACT",
                tokens = AuthTokens(
                    accessToken = "jwt-access-token",
                    refreshToken = "jwt-refresh-token"
                )
            )
        )
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun syncCurrentToken_sendsPutRequestWithBearerToken() = runBlocking {
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody("""{"code":200,"message":"OK"}"""))
        val manager = FcmTokenSyncManager(
            apiService = apiService,
            ioDispatcher = Dispatchers.Unconfined,
            tokenProvider = { "fcm-device-token-abc" }
        )

        val result = manager.syncCurrentToken(sessionManager)

        assertTrue(result.isSuccess)
        val recorded = mockWebServer.takeRequest()
        assertEquals("PUT", recorded.method)
        assertEquals("/api/v1/devices/token", recorded.path)
        assertEquals("Bearer jwt-access-token", recorded.getHeader("Authorization"))
        assertTrue(recorded.body.readUtf8().contains("fcm-device-token-abc"))
    }

    @Test
    fun unregisterCurrentToken_sendsPostUnregisterWithoutTokenInUrl() = runBlocking {
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody("""{"code":200,"message":"OK"}"""))
        val manager = FcmTokenSyncManager(
            apiService = apiService,
            ioDispatcher = Dispatchers.Unconfined,
            tokenProvider = { "fcm-device-token-abc" }
        )

        val result = manager.unregisterCurrentToken(sessionManager)

        assertTrue(result.isSuccess)
        val recorded = mockWebServer.takeRequest()
        assertEquals("POST", recorded.method)
        assertEquals("/api/v1/devices/token/unregister", recorded.path)
        assertTrue(recorded.body.readUtf8().contains("fcm-device-token-abc"))
    }

    @Test
    fun unregisterCurrentToken_when401_returnsFailureGracefullyWithoutThrowing() = runBlocking {
        mockWebServer.enqueue(MockResponse().setResponseCode(401).setBody("""{"code":401,"message":"Unauthorized"}"""))
        val manager = FcmTokenSyncManager(
            apiService = apiService,
            ioDispatcher = Dispatchers.Unconfined,
            tokenProvider = { "fcm-device-token-abc" }
        )

        val result = manager.unregisterCurrentToken(sessionManager)

        assertTrue(result.isFailure)
    }
}
