package com.example.studentpsychologicalsupport.data.repository

import com.example.studentpsychologicalsupport.data.local.LocationCoordinates
import com.example.studentpsychologicalsupport.data.local.PendingSos
import com.example.studentpsychologicalsupport.data.local.SessionManager
import com.example.studentpsychologicalsupport.data.local.SosPendingStorage
import com.example.studentpsychologicalsupport.data.remote.api.SosApiService
import com.example.studentpsychologicalsupport.domain.model.NetworkSosException
import com.example.studentpsychologicalsupport.domain.model.SosStatus
import com.example.studentpsychologicalsupport.domain.model.UnauthorizedSosException
import com.example.studentpsychologicalsupport.domain.model.UserRole
import com.example.studentpsychologicalsupport.domain.model.UserSession
import com.example.studentpsychologicalsupport.ui.screens.sosfailed.SosFailedViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class RemoteSosRepositoryTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var sosApiService: SosApiService
    private lateinit var sessionManager: SessionManager
    private lateinit var pendingStorage: SosPendingStorage
    private var workerEnqueuedCount = 0

    @Before
    fun setUp() {
        mockWebServer = MockWebServer()
        mockWebServer.start()

        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(2, TimeUnit.SECONDS)
            .readTimeout(2, TimeUnit.SECONDS)
            .build()

        sosApiService = Retrofit.Builder()
            .baseUrl(mockWebServer.url("/"))
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SosApiService::class.java)

        val sessionMap = mutableMapOf<String, Any?>()
        sessionManager = SessionManager(sessionMap)
        sessionManager.saveSession(
            UserSession(
                userId = 101,
                username = "21520001",
                fullName = "Trương Tiến",
                studentCode = "21520001",
                role = "STUDENT",
                tokens = com.example.studentpsychologicalsupport.domain.model.AuthTokens(
                    accessToken = "valid-test-access-token",
                    refreshToken = "valid-refresh-token"
                )
            )
        )

        val pendingMap = mutableMapOf<String, Any?>()
        pendingStorage = SosPendingStorage(pendingMap)
        workerEnqueuedCount = 0
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun triggerSos_success_200_clearsPendingStorageAndReturnsEvent() = runBlocking {
        val jsonResponse = """
            {
                "code": 201,
                "message": "Kích hoạt tín hiệu SOS thành công",
                "data": {
                    "requestId": 999,
                    "requestCode": "SOS-20261103-ABC123",
                    "status": "PENDING",
                    "source": "STUDENT_SOS",
                    "latitude": 10.8700,
                    "longitude": 106.8030,
                    "primaryContactName": "Nguyễn Văn B",
                    "primaryContactPhone": "0987654321",
                    "createdAt": "2026-11-03T18:30:00"
                }
            }
        """.trimIndent()

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(201)
                .setHeader("Content-Type", "application/json")
                .setBody(jsonResponse)
        )

        val repository = RemoteSosRepository(
            sosApiService = sosApiService,
            explicitSessionManager = sessionManager,
            explicitPendingStorage = pendingStorage,
            onEnqueueWorker = { workerEnqueuedCount++ },
            ioDispatcher = Dispatchers.Unconfined
        )

        val result = repository.triggerSos(UserRole.STUDENT)

        assertTrue(result.isSuccess)
        val event = result.getOrNull()
        assertNotNull(event)
        assertEquals("999", event?.id)
        assertEquals("SOS-20261103-ABC123", event?.eventCode)
        assertEquals(SosStatus.SENT, event?.status)
        assertEquals("Nguyễn Văn B", event?.primaryContactName)
        assertEquals("0987654321", event?.primaryContactPhone)
        assertEquals("18:30 03/11/2026", event?.timestamp)

        // Storage phải được dọn sạch sau khi gửi thành công
        assertNull(pendingStorage.getPendingSos())
        assertEquals(0, workerEnqueuedCount)

        // Kiểm tra request gửi đúng auth header
        val recordedRequest = mockWebServer.takeRequest()
        assertEquals("/api/v1/sos/trigger", recordedRequest.path)
        assertEquals("Bearer valid-test-access-token", recordedRequest.getHeader("Authorization"))
    }

    @Test
    fun sosFailedScreen_leavesOnlyAfterServerConfirmsAutoResend() = runBlocking {
        val repository = RemoteSosRepository(
            sosApiService = sosApiService,
            explicitSessionManager = sessionManager,
            explicitPendingStorage = pendingStorage,
            ioDispatcher = Dispatchers.Unconfined
        )
        val viewModel = SosFailedViewModel(repository = repository, dispatcher = Dispatchers.Unconfined)
        fun enqueue(data: String) = mockWebServer.enqueue(
            MockResponse().setHeader("Content-Type", "application/json")
                .setBody("""{"code":200,"message":"OK","data":$data}""")
        )

        // Còn trong hàng đợi: chưa hỏi máy chủ, vẫn "Chưa gửi được"
        pendingStorage.savePendingSos(PendingSos(idempotencyKey = "key-1"))
        assertNull(withTimeoutOrNull(100L) { viewModel.awaitAutoResend(10L) })
        assertEquals(0, mockWebServer.requestCount)
        assertFalse(viewModel.uiState.value.isSuccess)

        // Hàng đợi trống vì SOS quá hạn/bị từ chối: máy chủ không có SOS thì không báo đã gửi
        pendingStorage.clearPendingSos()
        enqueue("null")
        assertNull(repository.findAutoResentSos())

        // Worker đã gửi xong: tự chuyển trạng thái
        enqueue("""{"requestId":7,"requestCode":"SOS-7","status":"PENDING","source":"STUDENT_SOS","createdAt":"2026-12-26T17:10:37"}""")
        withTimeout(5_000L) { viewModel.awaitAutoResend(10L) }
        assertTrue(viewModel.uiState.value.isSuccess)
        assertEquals("SOS-7", viewModel.uiState.value.event?.eventCode)
    }

    @Test
    fun triggerSos_sessionExpired_401_returnsUnauthorizedSosExceptionWithoutLogout() = runBlocking {
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(401)
                .setHeader("Content-Type", "application/json")
                .setBody("""{"code": 1002, "message": "Chưa xác thực, vui lòng đăng nhập"}""")
        )

        val repository = RemoteSosRepository(
            sosApiService = sosApiService,
            explicitSessionManager = sessionManager,
            explicitPendingStorage = pendingStorage,
            onEnqueueWorker = { workerEnqueuedCount++ },
            ioDispatcher = Dispatchers.Unconfined
        )

        val result = repository.triggerSos(UserRole.STUDENT)

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is UnauthorizedSosException)

        // Session cục bộ KHÔNG bị xóa để giữ ứng dụng ở trạng thái gọi khẩn cấp
        assertNotNull(sessionManager.getAccessToken())
        assertEquals(0, workerEnqueuedCount)
    }

    @Test
    fun triggerSos_networkFailure_enqueuesWorkerAndStoresPending() = runBlocking {
        // Tắt server mô phỏng mất kết nối mạng
        mockWebServer.shutdown()

        val repository = RemoteSosRepository(
            sosApiService = sosApiService,
            explicitSessionManager = sessionManager,
            explicitPendingStorage = pendingStorage,
            onEnqueueWorker = { workerEnqueuedCount++ },
            ioDispatcher = Dispatchers.Unconfined
        )

        val result = repository.triggerSos(UserRole.STUDENT)

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is NetworkSosException)

        // Worker được kích hoạt để gửi lại khi có mạng
        assertEquals(1, workerEnqueuedCount)

        // Tín hiệu SOS được lưu bền trong storage
        val stored = pendingStorage.getPendingSos()
        assertNotNull(stored)
        assertNotNull(stored?.idempotencyKey)
    }

    @Test
    fun triggerSos_reusesSameIdempotencyKeyOnRetry() = runBlocking {
        // Đã có 1 SOS đang chờ với key cố định
        val fixedKey = "existing-uuid-key-9999"
        pendingStorage.savePendingSos(
            PendingSos(
                idempotencyKey = fixedKey,
                latitude = 10.5,
                longitude = 106.5,
                triggeredAt = System.currentTimeMillis()
            )
        )

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody("""{"code": 200, "data": {"requestId": 888, "requestCode": "SOS-RETRY", "status": "PENDING"}}""")
        )

        val repository = RemoteSosRepository(
            sosApiService = sosApiService,
            explicitSessionManager = sessionManager,
            explicitPendingStorage = pendingStorage,
            ioDispatcher = Dispatchers.Unconfined
        )

        val result = repository.retrySos(UserRole.STUDENT)

        assertTrue(result.isSuccess)

        val recordedRequest = mockWebServer.takeRequest()
        val requestBody = recordedRequest.body.readUtf8()
        assertTrue(requestBody.contains(fixedKey))
        assertTrue(requestBody.contains("10.5"))
    }

    @Test
    fun getSosEvent_activeSos_returnsMappedDomainEvent() = runBlocking {
        val jsonResponse = """
            {
                "code": 200,
                "data": {
                    "requestId": 777,
                    "requestCode": "SOS-ACTIVE-1",
                    "status": "ACKNOWLEDGED",
                    "createdAt": "2026-11-03T18:00:00",
                    "primaryContactName": "Mẹ"
                }
            }
        """.trimIndent()

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(jsonResponse)
        )

        val repository = RemoteSosRepository(
            sosApiService = sosApiService,
            explicitSessionManager = sessionManager,
            explicitPendingStorage = pendingStorage,
            ioDispatcher = Dispatchers.Unconfined
        )

        val result = repository.getSosEvent("CURRENT_SOS", UserRole.STUDENT)

        assertTrue(result.isSuccess)
        val event = result.getOrNull()
        assertNotNull(event)
        assertEquals("777", event?.id)
        assertEquals("SOS-ACTIVE-1", event?.eventCode)
        assertEquals("Mẹ", event?.primaryContactName)
    }

    @Test
    fun getSosEvent_needRecontactWithoutCounselor_doesNotShowAcknowledged() = runBlocking {
        fun body(extra: String) = """{"code":200,"data":{"requestId":778,"requestCode":"SOS-NR","status":"NEED_RECONTACT"$extra}}"""
        listOf(""","acknowledged":false""", ""","acknowledged":true""", "").forEach {
            mockWebServer.enqueue(MockResponse().setResponseCode(200).setHeader("Content-Type", "application/json").setBody(body(it)))
        }
        val repository = RemoteSosRepository(
            sosApiService = sosApiService,
            explicitSessionManager = sessionManager,
            explicitPendingStorage = pendingStorage,
            ioDispatcher = Dispatchers.Unconfined
        )
        suspend fun intakeStep() = repository.getSosEvent("CURRENT_SOS", UserRole.STUDENT).getOrThrow().timelineSteps[1]

        // Báo người liên hệ lỗi: NEED_RECONTACT nhưng chưa ai nhận -> bước tiếp nhận vẫn đang chờ
        intakeStep().let { assertFalse(it.isCompleted); assertTrue(it.isCurrent) }
        // Đã có chuyên viên phụ trách
        intakeStep().let { assertTrue(it.isCompleted); assertFalse(it.isCurrent) }
        // BE cũ không có trường acknowledged: NEED_RECONTACT không được coi là đã tiếp nhận
        intakeStep().let { assertFalse(it.isCompleted) }
    }

    @Test
    fun getSosEvent_contactStatusFollowsActualDelivery() = runBlocking {
        fun body(extra: String) = """{"code":200,"data":{"requestId":779,"requestCode":"SOS-DL","status":"PENDING","primaryContactName":"Me"$extra}}"""
        listOf(""","primaryContactDelivery":"DELIVERED"""", ""","primaryContactDelivery":"FAILED"""", "").forEach {
            mockWebServer.enqueue(MockResponse().setResponseCode(200).setHeader("Content-Type", "application/json").setBody(body(it)))
        }
        val repository = RemoteSosRepository(
            sosApiService = sosApiService,
            explicitSessionManager = sessionManager,
            explicitPendingStorage = pendingStorage,
            ioDispatcher = Dispatchers.Unconfined
        )
        suspend fun status() = repository.getSosEvent("CURRENT_SOS", UserRole.STUDENT).getOrThrow().primaryContactStatus

        assertEquals("Đã báo qua ứng dụng", status())
        // Gửi lỗi: không được ghi "đã báo"
        assertEquals("Chưa báo được, chuyên viên sẽ liên hệ", status())
        // BE cũ không có trường: chỉ hiện tên, không khẳng định gì
        assertNull(status())
    }

    @Test
    fun getSosEvent_withoutActiveSos_failsInsteadOfReturningFakeData() = runBlocking {
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setHeader("Content-Type", "application/json")
            .setBody("""{"code":200,"data":null}"""))
        mockWebServer.enqueue(MockResponse().setResponseCode(500).setHeader("Content-Type", "application/json")
            .setBody("""{"code":9999,"message":"Lỗi hệ thống"}"""))
        val repository = RemoteSosRepository(
            sosApiService = sosApiService,
            explicitSessionManager = sessionManager,
            explicitPendingStorage = pendingStorage,
            ioDispatcher = Dispatchers.Unconfined
        )

        val ended = repository.getSosEvent("CURRENT_SOS", UserRole.STUDENT)
        assertTrue(ended.isFailure)
        assertEquals(NO_ACTIVE_SOS_MESSAGE, ended.exceptionOrNull()?.message)

        val serverError = repository.getSosEvent("CURRENT_SOS", UserRole.STUDENT)
        assertTrue(serverError.isFailure)
        assertEquals("Lỗi hệ thống", serverError.exceptionOrNull()?.message)

        sessionManager.clearSession()
        assertTrue(repository.getSosEvent("CURRENT_SOS", UserRole.STUDENT).exceptionOrNull() is UnauthorizedSosException)
    }

    @Test
    fun triggerSos_outOfHoursTrue_mapsToOffHoursStatus() = runBlocking {
        val jsonResponse = """
            {
                "code": 201,
                "message": "Đã ghi nhận SOS ngoài giờ",
                "data": {
                    "requestId": 888,
                    "requestCode": "SOS-20261208-OOH1",
                    "status": "PENDING",
                    "source": "STUDENT_SOS",
                    "outOfHours": true,
                    "createdAt": "2026-12-08T22:15:00"
                }
            }
        """.trimIndent()

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(201)
                .setHeader("Content-Type", "application/json")
                .setBody(jsonResponse)
        )

        val repository = RemoteSosRepository(
            sosApiService = sosApiService,
            explicitSessionManager = sessionManager,
            explicitPendingStorage = pendingStorage,
            ioDispatcher = Dispatchers.Unconfined
        )

        val result = repository.triggerSos(UserRole.STUDENT)

        assertTrue(result.isSuccess)
        val event = result.getOrNull()
        assertEquals(SosStatus.OFF_HOURS, event?.status)
        assertNotNull(event?.nextShiftTime)
        assertEquals("22:15 08/12/2026", event?.timestamp)
    }

    // ---------- Gửi bổ sung vị trí khi lần bấm SOS chưa kịp có GPS ----------

    private fun sosOk() = MockResponse()
        .setResponseCode(201)
        .setHeader("Content-Type", "application/json")
        .setBody("""{"code":201,"message":"OK","data":{"requestId":999,"requestCode":"SOS-1","status":"PENDING","source":"STUDENT_SOS","createdAt":"2026-12-14T15:48:00"}}""")

    @Test
    fun triggerSos_withoutGps_sendsLateLocationWithNewKey() = runBlocking {
        mockWebServer.enqueue(sosOk())
        mockWebServer.enqueue(sosOk())

        val result = coroutineScope {
            RemoteSosRepository(
                sosApiService = sosApiService,
                explicitSessionManager = sessionManager,
                explicitPendingStorage = pendingStorage,
                onEnqueueWorker = { workerEnqueuedCount++ },
                ioDispatcher = Dispatchers.Unconfined,
                backgroundScope = this,
                lateLocationProvider = { LocationCoordinates(10.87, 106.80) }
            ).triggerSos(UserRole.STUDENT)
        } // coroutineScope chờ cả lần gửi bổ sung chạy xong

        assertTrue(result.isSuccess)
        assertEquals(2, mockWebServer.requestCount)
        val first = mockWebServer.takeRequest().body.readUtf8()
        val late = mockWebServer.takeRequest().body.readUtf8()
        assertFalse(first.contains("\"latitude\":10.87"))
        assertTrue(late.contains("\"latitude\":10.87"))
        assertTrue(late.contains("\"longitude\":106.8"))
        val key = Regex("\"idempotencyKey\":\"([^\"]+)\"")
        assertNotEquals(key.find(first)?.groupValues?.get(1), key.find(late)?.groupValues?.get(1))
    }

    @Test
    fun triggerSos_lateGpsUnavailable_sendsOnlyOnce() = runBlocking {
        mockWebServer.enqueue(sosOk())

        coroutineScope {
            RemoteSosRepository(
                sosApiService = sosApiService,
                explicitSessionManager = sessionManager,
                explicitPendingStorage = pendingStorage,
                ioDispatcher = Dispatchers.Unconfined,
                backgroundScope = this,
                lateLocationProvider = { null }
            ).triggerSos(UserRole.STUDENT)
        }

        assertEquals(1, mockWebServer.requestCount)
    }

    @Test
    fun triggerSos_mapsNextServiceWindowAndMisclickReported() = runBlocking {
        val jsonResponse = """
            {
                "code": 201,
                "message": "OK",
                "data": {
                    "requestId": 890,
                    "requestCode": "SOS-20261215-OOH2",
                    "status": "PENDING",
                    "source": "STUDENT_SOS",
                    "outOfHours": true,
                    "nextServiceWindow": "08:00 ngày mai (Thứ 4)",
                    "serviceHoursDisplay": "Thứ 2: 08:00–17:00 · Thứ 4 – Thứ 6: 08:00–17:00",
                    "misclickReported": true,
                    "createdAt": "2026-12-15T06:00:00"
                }
            }
        """.trimIndent()
        mockWebServer.enqueue(MockResponse().setResponseCode(201).setHeader("Content-Type", "application/json").setBody(jsonResponse))

        val event = RemoteSosRepository(
            sosApiService = sosApiService,
            explicitSessionManager = sessionManager,
            explicitPendingStorage = pendingStorage,
            ioDispatcher = Dispatchers.Unconfined
        ).triggerSos(UserRole.STUDENT).getOrThrow()

        assertEquals("08:00 ngày mai (Thứ 4)", event.nextShiftTime)
        assertTrue(event.isCancelled)
    }
}
