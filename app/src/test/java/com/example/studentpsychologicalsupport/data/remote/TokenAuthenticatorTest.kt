package com.example.studentpsychologicalsupport.data.remote

import com.example.studentpsychologicalsupport.data.local.SessionManager
import com.example.studentpsychologicalsupport.data.remote.api.TokenRefreshApiService
import com.example.studentpsychologicalsupport.data.remote.dto.RefreshTokenRequestDto
import com.example.studentpsychologicalsupport.domain.model.AuthTokens
import com.example.studentpsychologicalsupport.domain.model.UserSession
import com.example.studentpsychologicalsupport.navigation.Routes
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.Dispatcher
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicInteger

class TokenAuthenticatorTest {

    private val server = MockWebServer()
    private val refreshCalls = AtomicInteger()
    private var refreshStatus = 200
    private val session = SessionManager(mutableMapOf()).apply {
        saveSession(UserSession(1, "23520001", "Sinh vien", "23520001", "STUDENT", AuthTokens("old", "r-old", "Bearer")))
    }

    @Before
    fun startServer() {
        server.dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse = when {
                request.path == "/api/v1/auth/refresh" -> {
                    refreshCalls.incrementAndGet()
                    assertTrue(request.body.readUtf8().contains("r-old"))
                    MockResponse().setResponseCode(refreshStatus).setBody(
                        """{"code":1000,"data":{"accessToken":"new","refreshToken":"r-new","userId":1,"username":"23520001"}}"""
                    )
                }
                request.getHeader("Authorization") == "Bearer new" -> MockResponse().setBody("ok")
                else -> MockResponse().setResponseCode(401)
            }
        }
        server.start()
    }

    @After
    fun stopServer() = server.shutdown()

    private fun client(endSessionOnReject: Boolean = true): OkHttpClient {
        val api = Retrofit.Builder().baseUrl(server.url("/")).addConverterFactory(GsonConverterFactory.create())
            .build().create(TokenRefreshApiService::class.java)
        return OkHttpClient.Builder().authenticator(
            TokenAuthenticator({ session }, endSessionOnReject) { api.refresh(RefreshTokenRequestDto(it)).execute() }
        ).build()
    }

    private fun OkHttpClient.status(): Int = newCall(
        Request.Builder().url(server.url("/api/v1/sos")).header("Authorization", "Bearer old").build()
    ).execute().use { it.code }

    @Test
    fun expiredToken_isRefreshedAndRequestRetried() {
        assertEquals(200, client().status())
        assertEquals("new", session.getAccessToken())
        assertEquals("r-new", session.getRefreshToken())
        assertEquals("23520001", session.getSession()?.studentCode)
    }

    @Test
    fun parallelRequestsOnTwoClients_refreshOnlyOnce() {
        val clients = listOf(client(), client(endSessionOnReject = false))
        val pool = Executors.newFixedThreadPool(8)
        val codes = pool.invokeAll((0 until 8).map { i -> Callable { clients[i % 2].status() } }).map { it.get() }
        pool.shutdown()
        assertEquals(List(8) { 200 }, codes)
        assertEquals(1, refreshCalls.get())
    }

    @Test
    fun rejectedRefresh_endsSessionExceptForSos() {
        refreshStatus = 401
        assertEquals(401, client(endSessionOnReject = false).status())
        assertFalse(session.sessionExpired.value)
        assertEquals("old", session.getAccessToken())

        assertEquals(401, client().status())
        assertTrue(session.sessionExpired.value)
        assertNull(session.getSession())
    }

    @Test
    fun serverErrorWhileRefreshing_keepsSessionAndFailsLikeNetworkError() {
        refreshStatus = 503
        assertThrows(IOException::class.java) { client().status() }
        assertEquals("old", session.getAccessToken())
        assertFalse(session.sessionExpired.value)
    }

    @Test
    fun startRoute_followsSavedRole() {
        assertEquals(Routes.Auth.ROOT, Routes.startFor(null))
        assertEquals(Routes.Student.ROOT, Routes.startFor("STUDENT"))
        assertEquals(Routes.Contact.ROOT, Routes.startFor("CONTACT"))
    }
}
