package com.example.studentpsychologicalsupport.data.repository

import com.example.studentpsychologicalsupport.data.local.SessionManager
import com.example.studentpsychologicalsupport.data.remote.api.AuthApiService
import com.example.studentpsychologicalsupport.data.remote.dto.ApiResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.ContactLoginRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.ContactRegisterRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.LoginResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.LogoutRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.RegisterRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.RegisterResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.VerifyRegistrationRequestDto
import com.example.studentpsychologicalsupport.domain.model.ConsentScopes
import com.example.studentpsychologicalsupport.data.remote.dto.StudentLoginRequestDto
import com.google.gson.JsonParser
import com.sun.net.httpserver.HttpServer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.net.InetSocketAddress
import java.net.UnknownHostException

/**
 * Chạy Retrofit thật với máy chủ HTTP cục bộ, phản hồi theo AuthController/GlobalExceptionHandler của Backend.
 */
class RemoteAuthRepositoryTest {

    private val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
    private var requestPath: String? = null
    private var requestMethod: String? = null
    private var requestBody: String? = null

    @After
    fun tearDown() {
        server.stop(0)
    }

    private fun repositoryRespondingWith(status: Int, json: String): RemoteAuthRepository {
        server.createContext("/") { exchange ->
            requestPath = exchange.requestURI.path
            requestMethod = exchange.requestMethod
            requestBody = exchange.requestBody.readBytes().decodeToString()
            val bytes = json.toByteArray()
            exchange.responseHeaders.add("Content-Type", "application/json")
            exchange.sendResponseHeaders(status, bytes.size.toLong())
            exchange.responseBody.use { it.write(bytes) }
        }
        server.start()

        val api = Retrofit.Builder()
            .baseUrl("http://127.0.0.1:${server.address.port}/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AuthApiService::class.java)
        return RemoteAuthRepository(apiService = api, ioDispatcher = Dispatchers.Unconfined)
    }

    private fun repositoryThrowing(error: Exception) = RemoteAuthRepository(
        apiService = object : AuthApiService {
            override suspend fun register(request: RegisterRequestDto): Response<ApiResponseDto<RegisterResponseDto>> = throw error
            override suspend fun verifyRegistration(request: VerifyRegistrationRequestDto): Response<ApiResponseDto<LoginResponseDto>> = throw error
            override suspend fun studentLogin(request: StudentLoginRequestDto): Response<ApiResponseDto<LoginResponseDto>> = throw error
            override suspend fun contactLogin(request: ContactLoginRequestDto): Response<ApiResponseDto<LoginResponseDto>> = throw error
            override suspend fun contactRegister(request: ContactRegisterRequestDto): Response<ApiResponseDto<LoginResponseDto>> = throw error
            override suspend fun logout(request: LogoutRequestDto): Response<ApiResponseDto<Void?>> = throw error
        },
        ioDispatcher = Dispatchers.Unconfined
    )

    private suspend fun RemoteAuthRepository.registerSample() =
        register(" 21520001 ", " 21520001@GM.UIT.EDU.VN ")

    @Test
    fun register_codeSent_sendsBackendContractWithoutPassword() = runBlocking {
        val repository = repositoryRespondingWith(
            200,
            """{"code":200,"message":"Đã gửi mã xác minh tới email trường","data":{"email":"21520001@gm.uit.edu.vn","codeExpiresAt":"2026-11-04T10:10:00","resendAvailableAt":"2026-11-04T10:01:00"}}"""
        )

        val result = repository.registerSample()

        assertEquals("21520001@gm.uit.edu.vn", result.getOrThrow().email)
        assertEquals("POST", requestMethod)
        assertEquals("/api/v1/auth/register", requestPath)
        val body = JsonParser.parseString(requestBody).asJsonObject
        assertEquals("21520001", body["studentCode"].asString)
        assertEquals("21520001@gm.uit.edu.vn", body["email"].asString)
        // Mật khẩu chỉ gửi ở bước xác minh OTP
        assertFalse(body.has("password"))
        assertFalse(body.has("username"))
        assertFalse(body.has("fullName"))
    }

    @Test
    fun register_resendTooSoon_returnsServerMessage() = runBlocking {
        val repository = repositoryRespondingWith(
            429,
            """{"code":2016,"message":"Vui lòng đợi 42 giây trước khi yêu cầu mã xác minh mới"}"""
        )

        assertEquals(
            "Vui lòng đợi 42 giây trước khi yêu cầu mã xác minh mới",
            repository.registerSample().exceptionOrNull()?.message
        )
    }

    @Test
    fun verifyRegistration_sendsOtpPasswordConsentsAndSavesSession() = runBlocking {
        val sessionManager = SessionManager(mutableMapOf())
        SessionManager.setInstanceForTesting(sessionManager)
        try {
            val repository = repositoryRespondingWith(
                200,
                """{"code":200,"message":"Kích hoạt tài khoản thành công","data":{"accessToken":"acc","tokenType":"Bearer","expiresIn":900,"refreshToken":"ref","userId":12,"username":"21520001","fullName":"Nguyễn Văn A","role":"STUDENT","emailVerified":true,"missingConsents":[]}}"""
            )

            val session = repository.verifyRegistration(
                " 21520001@gm.uit.edu.vn ", "123456", "MatKhau@123", ConsentScopes.ALL
            ).getOrThrow()

            assertEquals("/api/v1/auth/register/verify", requestPath)
            val body = JsonParser.parseString(requestBody).asJsonObject
            assertEquals("21520001@gm.uit.edu.vn", body["email"].asString)
            assertEquals("123456", body["otp"].asString)
            assertEquals("MatKhau@123", body["password"].asString)
            assertEquals("MatKhau@123", body["confirmPassword"].asString)
            assertEquals(4, body["consentScopes"].asJsonArray.size())
            assertEquals(12, session.userId)
            assertEquals("acc", sessionManager.getAccessToken())
        } finally {
            SessionManager.setInstanceForTesting(null)
        }
    }

    @Test
    fun verifyRegistration_wrongCode_returnsServerMessageAndKeepsLoggedOut() = runBlocking {
        val sessionManager = SessionManager(mutableMapOf())
        SessionManager.setInstanceForTesting(sessionManager)
        try {
            val repository = repositoryRespondingWith(
                400,
                """{"code":3004,"message":"Mã OTP không chính xác hoặc đã hết hạn"}"""
            )

            val result = repository.verifyRegistration("a@gm.uit.edu.vn", "000000", "MatKhau@123", ConsentScopes.ALL)

            assertEquals("Mã OTP không chính xác hoặc đã hết hạn", result.exceptionOrNull()?.message)
            assertFalse(sessionManager.isLoggedIn())
        } finally {
            SessionManager.setInstanceForTesting(null)
        }
    }

    @Test
    fun register_validationError_returnsFieldMessage() = runBlocking {
        val repository = repositoryRespondingWith(
            400,
            """{"code":1002,"message":"Dữ liệu đầu vào không hợp lệ","data":{"email":"Email không đúng định dạng"}}"""
        )

        assertEquals("Email không đúng định dạng", repository.registerSample().exceptionOrNull()?.message)
    }

    @Test
    fun register_alreadyRegistered_returnsServerMessage() = runBlocking {
        val repository = repositoryRespondingWith(
            409,
            """{"code":2015,"message":"Mã sinh viên hoặc email này đã đăng ký tài khoản"}"""
        )

        assertEquals(
            "Mã sinh viên hoặc email này đã đăng ký tài khoản",
            repository.registerSample().exceptionOrNull()?.message
        )
    }

    @Test
    fun register_noNetwork_returnsFriendlyMessage() = runBlocking {
        val result = repositoryThrowing(UnknownHostException("Unable to resolve host")).registerSample()

        assertEquals(
            "Không thể kết nối đến máy chủ Backend. Vui lòng kiểm tra địa chỉ mạng.",
            result.exceptionOrNull()?.message
        )
    }

    @Test
    fun register_cancelled_propagatesCancellation() = runBlocking {
        var cancelled = false
        try {
            repositoryThrowing(CancellationException("cleared")).registerSample()
        } catch (_: CancellationException) {
            cancelled = true
        }
        assertTrue(cancelled)
    }

    @Test
    fun studentLogin_success_savesAccessTokenInSessionManager() = runBlocking {
        val testSessionManager = SessionManager(mutableMapOf())
        val repository = RemoteAuthRepository(
            apiService = object : AuthApiService {
                override suspend fun register(request: RegisterRequestDto): Response<ApiResponseDto<RegisterResponseDto>> = throw NotImplementedError()
                override suspend fun verifyRegistration(request: VerifyRegistrationRequestDto): Response<ApiResponseDto<LoginResponseDto>> = throw NotImplementedError()
                override suspend fun studentLogin(request: StudentLoginRequestDto): Response<ApiResponseDto<LoginResponseDto>> {
                    val loginData = LoginResponseDto(
                        accessToken = "mock_jwt_access_token_12345",
                        refreshToken = "mock_jwt_refresh_token_67890",
                        tokenType = "Bearer",
                        expiresIn = 86400,
                        userId = 1,
                        username = "21520001",
                        fullName = "Nguyễn Văn A",
                        studentCode = "21520001",
                        role = "STUDENT"
                    )
                    return Response.success(ApiResponseDto(code = 200, message = "Đăng nhập thành công", data = loginData))
                }
                override suspend fun contactLogin(request: ContactLoginRequestDto): Response<ApiResponseDto<LoginResponseDto>> = throw NotImplementedError()
                override suspend fun contactRegister(request: ContactRegisterRequestDto): Response<ApiResponseDto<LoginResponseDto>> = throw NotImplementedError()
                override suspend fun logout(request: LogoutRequestDto): Response<ApiResponseDto<Void?>> = throw NotImplementedError()
            },
            sessionManager = testSessionManager,
            ioDispatcher = Dispatchers.Unconfined
        )

        val result = repository.studentLogin("21520001", "MatKhau@123")

        assertTrue(result.isSuccess)
        val token = testSessionManager.getAccessToken()
        assertNotNull(token)
        assertEquals("mock_jwt_access_token_12345", token)
        assertFalse(token.isNullOrBlank())
    }

    @Test
    fun studentLogin_success_lazilyResolvesGlobalSessionManagerWhenNotExplicitlyProvided() = runBlocking {
        val testSessionManager = SessionManager(mutableMapOf())
        SessionManager.setInstanceForTesting(testSessionManager)

        try {
            // Khởi tạo không truyền sessionManager (sessionManager = null) để kiểm tra lazy resolution
            val repository = RemoteAuthRepository(
                apiService = object : AuthApiService {
                    override suspend fun register(request: RegisterRequestDto): Response<ApiResponseDto<RegisterResponseDto>> = throw NotImplementedError()
                override suspend fun verifyRegistration(request: VerifyRegistrationRequestDto): Response<ApiResponseDto<LoginResponseDto>> = throw NotImplementedError()
                    override suspend fun studentLogin(request: StudentLoginRequestDto): Response<ApiResponseDto<LoginResponseDto>> {
                        val loginData = LoginResponseDto(
                            accessToken = "lazy_resolved_access_token_999",
                            refreshToken = "lazy_resolved_refresh_token_999",
                            tokenType = "Bearer",
                            expiresIn = 86400,
                            userId = 1,
                            username = "21520001",
                            fullName = "Nguyễn Văn A",
                            studentCode = "21520001",
                            role = "STUDENT"
                        )
                        return Response.success(ApiResponseDto(code = 200, message = "Đăng nhập thành công", data = loginData))
                    }
                    override suspend fun contactLogin(request: ContactLoginRequestDto): Response<ApiResponseDto<LoginResponseDto>> = throw NotImplementedError()
                    override suspend fun contactRegister(request: ContactRegisterRequestDto): Response<ApiResponseDto<LoginResponseDto>> = throw NotImplementedError()
                    override suspend fun logout(request: LogoutRequestDto): Response<ApiResponseDto<Void?>> = throw NotImplementedError()
                },
                ioDispatcher = Dispatchers.Unconfined
            )

            val result = repository.studentLogin("21520001", "MatKhau@123")

            assertTrue(result.isSuccess)
            val token = testSessionManager.getAccessToken()
            assertNotNull(token)
            assertEquals("lazy_resolved_access_token_999", token)
            assertFalse(token.isNullOrBlank())
        } finally {
            SessionManager.setInstanceForTesting(null)
        }
    }

    @Test
    fun contactRegister_sendsInvitationCodeAndSavesContactSession() = runBlocking {
        val sessionManager = SessionManager(mutableMapOf())
        SessionManager.setInstanceForTesting(sessionManager)
        try {
            val repository = repositoryRespondingWith(
                201,
                """{"code":201,"message":"Đăng ký tài khoản thành công","data":{"accessToken":"acc-contact","tokenType":"Bearer","expiresIn":900,"refreshToken":"ref-contact","userId":40,"username":"0912345678","fullName":null,"role":"CONTACT"}}"""
            )

            val session = repository.contactRegister(" 0912345678 ", "482913", "MatKhau123", "MatKhau123").getOrThrow()

            assertEquals("POST", requestMethod)
            assertEquals("/api/v1/auth/contact/register", requestPath)
            val body = JsonParser.parseString(requestBody).asJsonObject
            assertEquals("0912345678", body["phoneNumber"].asString)
            assertEquals("482913", body["invitationCode"].asString)
            assertEquals("MatKhau123", body["password"].asString)
            assertEquals("MatKhau123", body["confirmPassword"].asString)
            assertEquals("CONTACT", session.role)
            assertEquals("acc-contact", sessionManager.getAccessToken())
        } finally {
            SessionManager.setInstanceForTesting(null)
        }
    }

    @Test
    fun contactRegister_wrongCode_returnsServerMessage() = runBlocking {
        val repository = repositoryRespondingWith(
            400,
            """{"code":2031,"message":"Mã lời mời không đúng hoặc đã hết hạn"}"""
        )

        assertEquals(
            "Mã lời mời không đúng hoặc đã hết hạn",
            repository.contactRegister("0912345678", "000000", "MatKhau123", "MatKhau123").exceptionOrNull()?.message
        )
    }
}
