package com.example.studentpsychologicalsupport.data.repository

import com.example.studentpsychologicalsupport.data.local.SessionManager
import com.example.studentpsychologicalsupport.data.remote.api.NotificationApiService
import com.example.studentpsychologicalsupport.domain.model.AuthTokens
import com.example.studentpsychologicalsupport.domain.model.UserSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class RemoteNotificationRepositoryTest {

    private fun createSessionManager(): SessionManager {
        return SessionManager(mutableMapOf()).apply {
            saveSession(
                UserSession(
                    userId = 201,
                    username = "21522648",
                    fullName = "Nguyen Huu Tinh",
                    studentCode = "21522648",
                    role = "STUDENT",
                    tokens = AuthTokens(accessToken = "jwt-token", refreshToken = "rt", tokenType = "Bearer")
                )
            )
        }
    }

    @Test
    fun getMyNotifications_markAsRead_andMarkAllAsRead_hitCorrectEndpoints() = runBlocking {
        val server = MockWebServer()
        server.start()
        try {
            server.enqueue(
                MockResponse().setResponseCode(200).setBody(
                    """
                    {
                      "code": 200,
                      "message": "Thành công",
                      "data": {
                        "unreadCount": 1,
                        "items": [
                          {
                            "notificationId": 15,
                            "appointmentId": 88,
                            "type": "APPOINTMENT",
                            "title": "Lịch hẹn tham vấn đã được xác nhận",
                            "body": "Lịch hẹn lúc 09:00 ngày 10/12/2026 đã được xác nhận.",
                            "status": "SENT",
                            "isRead": false,
                            "createdAt": "2026-12-04T16:10:00"
                          }
                        ]
                      }
                    }
                    """.trimIndent()
                )
            )
            server.enqueue(
                MockResponse().setResponseCode(200).setBody(
                    """
                    {
                      "code": 200,
                      "message": "Thành công",
                      "data": {
                        "notificationId": 15,
                        "appointmentId": 88,
                        "type": "APPOINTMENT",
                        "title": "Lịch hẹn tham vấn đã được xác nhận",
                        "body": "Lịch hẹn lúc 09:00 ngày 10/12/2026 đã được xác nhận.",
                        "status": "SENT",
                        "isRead": true,
                        "createdAt": "2026-12-04T16:10:00",
                        "readAt": "2026-12-04T16:15:00"
                      }
                    }
                    """.trimIndent()
                )
            )
            server.enqueue(
                MockResponse().setResponseCode(200).setBody("""{"code": 200, "message": "OK", "data": null}""")
            )

            val api = Retrofit.Builder()
                .baseUrl(server.url("/"))
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(NotificationApiService::class.java)

            val repo = RemoteNotificationRepository(
                notificationApiService = api,
                sessionManager = createSessionManager(),
                ioDispatcher = Dispatchers.Unconfined
            )

            val inbox = repo.getMyNotifications().getOrThrow()
            assertEquals(1, inbox.unreadCount)
            assertEquals(1, inbox.items.size)
            assertEquals(15, inbox.items[0].id)
            assertEquals(88, inbox.items[0].appointmentId)
            assertFalse(inbox.items[0].isRead)
            assertEquals("16:10 04/12/2026", inbox.items[0].createdAtText)

            val listReq = server.takeRequest()
            assertEquals("GET", listReq.method)
            assertEquals("/api/v1/students/me/notifications", listReq.path)
            assertEquals("Bearer jwt-token", listReq.getHeader("Authorization"))

            val marked = repo.markAsRead(15).getOrThrow()
            assertTrue(marked.isRead)
            val markReq = server.takeRequest()
            assertEquals("PATCH", markReq.method)
            assertEquals("/api/v1/students/me/notifications/15/read", markReq.path)

            assertTrue(repo.markAllAsRead().isSuccess)
            val readAllReq = server.takeRequest()
            assertEquals("PATCH", readAllReq.method)
            assertEquals("/api/v1/students/me/notifications/read-all", readAllReq.path)
        } finally {
            server.shutdown()
        }
    }

    @Test
    fun getMyNotifications_serverError_parsesBackendMessage() = runBlocking {
        val server = MockWebServer()
        server.start()
        try {
            server.enqueue(
                MockResponse().setResponseCode(404).setBody(
                    """{"code": 4013, "message": "Không tìm thấy thông báo", "data": null}"""
                )
            )
            val api = Retrofit.Builder()
                .baseUrl(server.url("/"))
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(NotificationApiService::class.java)
            val repo = RemoteNotificationRepository(api, createSessionManager(), Dispatchers.Unconfined)

            val result = repo.markAsRead(999)
            assertTrue(result.isFailure)
            assertEquals("Không tìm thấy thông báo", result.exceptionOrNull()?.message)
        } finally {
            server.shutdown()
        }
    }
}
