package com.example.studentpsychologicalsupport.data.repository

import com.example.studentpsychologicalsupport.data.remote.api.AuthApiService
import com.example.studentpsychologicalsupport.data.remote.dto.ApiResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.RegisterRequestDto
import com.google.gson.JsonParser
import com.sun.net.httpserver.HttpServer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
            override suspend fun register(request: RegisterRequestDto): Response<ApiResponseDto<String?>> = throw error
            override suspend fun studentLogin(request: com.example.studentpsychologicalsupport.data.remote.dto.StudentLoginRequestDto): Response<ApiResponseDto<com.example.studentpsychologicalsupport.data.remote.dto.LoginResponseDto>> = throw error
            override suspend fun logout(request: com.example.studentpsychologicalsupport.data.remote.dto.LogoutRequestDto): Response<ApiResponseDto<Void?>> = throw error
        },
        ioDispatcher = Dispatchers.Unconfined
    )

    private suspend fun RemoteAuthRepository.registerSample() =
        register(" 21520001 ", " 21520001@GM.UIT.EDU.VN ", "MatKhau@123")

    @Test
    fun register_created_sendsBackendContractAndReturnsServerMessage() = runBlocking {
        val repository = repositoryRespondingWith(
            201,
            """{"code":200,"message":"Đăng ký tài khoản sinh viên thành công!"}"""
        )

        val result = repository.registerSample()

        assertEquals("Đăng ký tài khoản sinh viên thành công!", result.getOrThrow())
        assertEquals("POST", requestMethod)
        assertEquals("/api/v1/auth/register", requestPath)
        val body = JsonParser.parseString(requestBody).asJsonObject
        assertEquals("21520001", body["username"].asString)
        assertEquals("21520001", body["studentCode"].asString)
        assertEquals("21520001@gm.uit.edu.vn", body["email"].asString)
        assertEquals("MatKhau@123", body["password"].asString)
        assertFalse(body.has("fullName"))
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
}
