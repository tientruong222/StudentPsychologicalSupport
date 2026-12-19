package com.example.studentpsychologicalsupport.data.repository

import com.example.studentpsychologicalsupport.data.local.SessionManager
import com.example.studentpsychologicalsupport.data.remote.NetworkModule
import com.example.studentpsychologicalsupport.data.remote.api.AppointmentApiService
import com.example.studentpsychologicalsupport.data.remote.api.AuthApiService
import com.example.studentpsychologicalsupport.data.remote.api.RatingApiService
import com.example.studentpsychologicalsupport.data.remote.api.SupportApiService
import com.example.studentpsychologicalsupport.domain.model.AuthTokens
import com.example.studentpsychologicalsupport.domain.model.UserSession
import com.example.studentpsychologicalsupport.ui.components.computeAvatarInitials
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class PostReviewImprovementsTest {

    private lateinit var server: MockWebServer
    private lateinit var sessionManager: SessionManager
    private lateinit var retrofit: Retrofit

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        sessionManager = SessionManager(mutableMapOf())
        sessionManager.saveSession(
            UserSession(
                userId = 10,
                username = "23520001",
                fullName = "Nguyen Van An",
                studentCode = "23520001",
                role = "STUDENT",
                tokens = AuthTokens("access-token", "refresh-token")
            )
        )
        retrofit = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @After
    fun tearDown() {
        NetworkModule.setBaseUrl("http://10.0.2.2:8080/")
        server.shutdown()
    }

    @Test
    fun resolveMediaUrl_handlesRelativeAndAbsoluteAndBlank() {
        NetworkModule.setBaseUrl("http://10.0.2.2:8080/")
        assertNull(NetworkModule.resolveMediaUrl(null))
        assertNull(NetworkModule.resolveMediaUrl("   "))
        assertEquals(
            "http://10.0.2.2:8080/api/v1/users/5/avatar?v=123",
            NetworkModule.resolveMediaUrl("/api/v1/users/5/avatar?v=123")
        )
        assertEquals(
            "https://cdn.example.com/a.jpg",
            NetworkModule.resolveMediaUrl("https://cdn.example.com/a.jpg")
        )
    }

    @Test
    fun computeAvatarInitials_buildsDynamicInitials() {
        assertEquals("U", computeAvatarInitials(null))
        assertEquals("U", computeAvatarInitials("   "))
        assertEquals("A", computeAvatarInitials("An"))
        assertEquals("NA", computeAvatarInitials("Nguyễn Văn An"))
        assertEquals("PT", computeAvatarInitials("Phạm Quang Thịnh"))
    }

    @Test
    fun getAvailableCounselors_sortsAssignedFirstAndMapsRatingFields() = runBlocking {
        server.enqueue(
            MockResponse().setBody(
                """
                {
                  "code": 200,
                  "message": "OK",
                  "data": [
                    {
                      "availabilityId": 1,
                      "counselorId": 2,
                      "counselorName": "Chuyên viên B",
                      "specialization": "Cảm xúc",
                      "startTime": "2026-12-21T09:00:00",
                      "endTime": "2026-12-21T10:00:00",
                      "location": "P.201",
                      "counselorAvatarUrl": "/api/v1/users/2/avatar?v=1",
                      "assignedToCurrentStudent": false,
                      "averageRating": 4.2,
                      "ratingCount": 5
                    },
                    {
                      "availabilityId": 2,
                      "counselorId": 3,
                      "counselorName": "Chuyên viên A",
                      "specialization": "Học tập",
                      "startTime": "2026-12-21T10:00:00",
                      "endTime": "2026-12-21T11:00:00",
                      "location": "P.202",
                      "counselorAvatarUrl": "/api/v1/users/3/avatar?v=2",
                      "assignedToCurrentStudent": true,
                      "averageRating": 4.9,
                      "ratingCount": 12
                    }
                  ]
                }
                """.trimIndent()
            )
        )
        val repo = RemoteSupportRepository(
            supportApiService = retrofit.create(SupportApiService::class.java),
            sessionManager = sessionManager,
            appointmentApiService = retrofit.create(AppointmentApiService::class.java),
            ioDispatcher = Dispatchers.Unconfined
        )

        val result = repo.getAvailableCounselors().getOrThrow()
        assertEquals(2, result.size)
        assertEquals("3", result[0].id)
        assertTrue(result[0].assignedToCurrentStudent)
        assertEquals(4.9, result[0].averageRating ?: 0.0, 0.001)
        assertEquals(12L, result[0].ratingCount)
        assertEquals("/api/v1/users/3/avatar?v=2", result[0].avatarUrl)
        assertFalse(result[1].assignedToCurrentStudent)
    }

    @Test
    fun getSupportRequests_mapsLoopAndRatingFields() = runBlocking {
        server.enqueue(
            MockResponse().setBody(
                """
                {
                  "code": 200,
                  "message": "OK",
                  "data": [
                    {
                      "requestId": 42,
                      "requestCode": "YC-42",
                      "source": "NORMAL",
                      "issueGroup": "ACADEMIC",
                      "description": "Khó tập trung ôn thi",
                      "status": "CLOSED",
                      "statusNote": "Yêu cầu đã hoàn tất",
                      "assignedCounselorName": "ThS. Phạm Quang Thịnh",
                      "resolutionNote": "Đã tư vấn kỹ thuật Pomodoro và hẹn theo dõi lại.",
                      "closedAt": "2026-12-19T14:00:00",
                      "isFalseSos": false,
                      "canRate": true,
                      "myRatingStars": null,
                      "createdAt": "2026-12-19T09:00:00"
                    },
                    {
                      "requestId": 43,
                      "requestCode": "CB-43",
                      "source": "COUNSELOR_INITIATED",
                      "description": "Cảnh báo từ chuyên viên",
                      "status": "CLOSED",
                      "statusNote": "Yêu cầu đã hoàn tất",
                      "assignedCounselorName": "ThS. Phạm Quang Thịnh",
                      "resolutionNote": "Hoàn tất",
                      "isFalseSos": false,
                      "canRate": true,
                      "createdAt": "2026-12-19T10:00:00"
                    }
                  ]
                }
                """.trimIndent()
            )
        )
        val repo = RemoteSupportRepository(
            supportApiService = retrofit.create(SupportApiService::class.java),
            sessionManager = sessionManager,
            appointmentApiService = retrofit.create(AppointmentApiService::class.java),
            ioDispatcher = Dispatchers.Unconfined
        )

        val list = repo.getSupportRequests().getOrThrow()
        assertEquals(2, list.size)
        val item = list[0]
        assertEquals("NORMAL", item.source)
        assertEquals("ThS. Phạm Quang Thịnh", item.assignedCounselorName)
        assertEquals("Đã tư vấn kỹ thuật Pomodoro và hẹn theo dõi lại.", item.resolutionNote)
        assertTrue(item.canRate)
        assertNull(item.myRatingStars)

        val manual = list[1]
        assertEquals("COUNSELOR_INITIATED", manual.source)
        assertEquals("Cảnh báo từ chuyên viên", manual.category)
        assertFalse(manual.canRate)
    }

    @Test
    fun submitRating_postsExpectedBodyAndParsesConflict() = runBlocking {
        server.enqueue(
            MockResponse().setBody(
                """
                {
                  "code": 201,
                  "message": "Cảm ơn bạn đã gửi đánh giá",
                  "data": {
                    "ratingId": 7,
                    "targetType": "APPOINTMENT",
                    "targetId": 99,
                    "stars": 5,
                    "comment": "Rất tận tâm"
                  }
                }
                """.trimIndent()
            )
        )
        server.enqueue(
            MockResponse().setResponseCode(409).setBody(
                """{"code": 8001, "message": "Bạn đã đánh giá mục này rồi."}"""
            )
        )

        val repo = RemoteRatingRepository(
            ratingApiService = retrofit.create(RatingApiService::class.java),
            sessionManager = sessionManager,
            ioDispatcher = Dispatchers.Unconfined
        )

        val ok = repo.submitRating("APPOINTMENT", 99, 5, "  Rất tận tâm  ").getOrThrow()
        assertEquals(5, ok.stars)
        val req1 = server.takeRequest()
        assertEquals("POST", req1.method)
        assertEquals("/api/v1/ratings", req1.path)
        assertTrue(req1.body.readUtf8().contains("\"targetType\":\"APPOINTMENT\""))

        val dup = repo.submitRating("APPOINTMENT", 99, 5, null)
        assertTrue(dup.isFailure)
        assertEquals("Bạn đã đánh giá mục này rồi.", dup.exceptionOrNull()?.message)
    }

    @Test
    fun avatarUploadAndDelete_updateSessionManager() = runBlocking {
        server.enqueue(
            MockResponse().setBody(
                """
                {
                  "code": 200,
                  "message": "Đã cập nhật ảnh đại diện",
                  "data": { "avatarUrl": "/api/v1/users/10/avatar?v=555" }
                }
                """.trimIndent()
            )
        )
        server.enqueue(
            MockResponse().setBody(
                """{"code": 200, "message": "Đã xóa ảnh đại diện", "data": null}"""
            )
        )

        val repo = RemoteAuthRepository(
            apiService = retrofit.create(AuthApiService::class.java),
            sessionManager = sessionManager,
            ioDispatcher = Dispatchers.Unconfined
        )

        val newUrl = repo.uploadAvatar(byteArrayOf(1, 2, 3), "image/png", "avatar.png").getOrThrow()
        assertEquals("/api/v1/users/10/avatar?v=555", newUrl)
        assertEquals("/api/v1/users/10/avatar?v=555", sessionManager.getSession()?.avatarUrl)
        val uploadReq = server.takeRequest()
        assertEquals("POST", uploadReq.method)
        assertEquals("/api/v1/auth/me/avatar", uploadReq.path)
        assertTrue(uploadReq.body.readUtf8().contains("name=\"file\""))

        repo.deleteAvatar().getOrThrow()
        assertNull(sessionManager.getSession()?.avatarUrl)
        val deleteReq = server.takeRequest()
        assertEquals("DELETE", deleteReq.method)
        assertEquals("/api/v1/auth/me/avatar", deleteReq.path)
    }
}
