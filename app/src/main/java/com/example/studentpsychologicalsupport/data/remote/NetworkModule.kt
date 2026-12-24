package com.example.studentpsychologicalsupport.data.remote

import com.example.studentpsychologicalsupport.data.local.SessionManager
import com.example.studentpsychologicalsupport.data.remote.api.AuthApiService
import com.example.studentpsychologicalsupport.data.remote.api.SosApiService
import com.example.studentpsychologicalsupport.data.remote.api.SupportApiService
import com.example.studentpsychologicalsupport.data.remote.api.TokenRefreshApiService
import com.example.studentpsychologicalsupport.data.remote.dto.RefreshTokenRequestDto
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Singleton quản lý cấu hình kết nối mạng Retrofit tới Backend Spring Boot.
 */
object NetworkModule {

    /**
     * Địa chỉ Backend:
     * - Android Emulator dùng: "http://10.0.2.2:8080/"
     * - Thiết bị thật dùng IP mạng nội bộ (hoặc URL server triển khai)
     */
    private const val DEFAULT_BASE_URL = "http://10.0.2.2:8080/"

    @Volatile
    private var baseUrl: String = DEFAULT_BASE_URL

    fun setBaseUrl(url: String) {
        baseUrl = if (url.endsWith("/")) url else "$url/"
        retrofitInstance = null
        sosRetrofitInstance = null
    }

    /**
     * Chuyển đường dẫn ảnh tương đối (ví dụ `/api/v1/users/1/avatar?v=...`) thành URL đầy đủ theo [baseUrl].
     */
    fun resolveMediaUrl(path: String?): String? {
        val trimmed = path?.trim().orEmpty()
        if (trimmed.isEmpty()) return null
        if (trimmed.startsWith("http://", ignoreCase = true) || trimmed.startsWith("https://", ignoreCase = true)) {
            return trimmed
        }
        return "${baseUrl.trimEnd('/')}/${trimmed.trimStart('/')}"
    }

    private val loggingInterceptor by lazy {
        HttpLoggingInterceptor().apply {
            // Không dùng BODY: request chứa dữ liệu nhạy cảm
            level = HttpLoggingInterceptor.Level.BASIC
        }
    }

    /** Client làm mới token: không gắn authenticator, hạn chờ ngắn hơn 10 giây của SOS. */
    private val refreshHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .callTimeout(8, TimeUnit.SECONDS)
            .build()
    }

    private fun tokenAuthenticator(endSessionOnReject: Boolean) = TokenAuthenticator(
        sessionManager = SessionManager::getInstanceOrNull,
        endSessionOnReject = endSessionOnReject
    ) { refreshToken ->
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(refreshHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TokenRefreshApiService::class.java)
            .refresh(RefreshTokenRequestDto(refreshToken))
            .execute()
    }

    private val okHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .authenticator(tokenAuthenticator(endSessionOnReject = true))
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    /**
     * Client riêng cho SOS với hạn chờ 10 giây theo yêu cầu NFR SOS (không đổi timeout chung 15s).
     */
    private val sosOkHttpClient by lazy {
        okHttpClient.newBuilder()
            .authenticator(tokenAuthenticator(endSessionOnReject = false))
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .callTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    @Volatile
    private var retrofitInstance: Retrofit? = null

    @Volatile
    private var sosRetrofitInstance: Retrofit? = null

    private fun getRetrofit(): Retrofit {
        return retrofitInstance ?: synchronized(this) {
            retrofitInstance ?: Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .also { retrofitInstance = it }
        }
    }

    private fun getSosRetrofit(): Retrofit {
        return sosRetrofitInstance ?: synchronized(this) {
            sosRetrofitInstance ?: Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(sosOkHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .also { sosRetrofitInstance = it }
        }
    }

    val authApiService: AuthApiService by lazy {
        getRetrofit().create(AuthApiService::class.java)
    }

    val supportApiService: SupportApiService by lazy {
        getRetrofit().create(SupportApiService::class.java)
    }

    val appointmentApiService: com.example.studentpsychologicalsupport.data.remote.api.AppointmentApiService by lazy {
        getRetrofit().create(com.example.studentpsychologicalsupport.data.remote.api.AppointmentApiService::class.java)
    }

    val sosApiService: SosApiService by lazy {
        getSosRetrofit().create(SosApiService::class.java)
    }

    val studentProfileApiService: com.example.studentpsychologicalsupport.data.remote.api.StudentProfileApiService by lazy {
        getRetrofit().create(com.example.studentpsychologicalsupport.data.remote.api.StudentProfileApiService::class.java)
    }

    val surveyApiService: com.example.studentpsychologicalsupport.data.remote.api.SurveyApiService by lazy {
        getRetrofit().create(com.example.studentpsychologicalsupport.data.remote.api.SurveyApiService::class.java)
    }

    val contactApiService: com.example.studentpsychologicalsupport.data.remote.api.ContactApiService by lazy {
        getRetrofit().create(com.example.studentpsychologicalsupport.data.remote.api.ContactApiService::class.java)
    }

    val deviceTokenApiService: com.example.studentpsychologicalsupport.data.remote.api.DeviceTokenApiService by lazy {
        getRetrofit().create(com.example.studentpsychologicalsupport.data.remote.api.DeviceTokenApiService::class.java)
    }

    val contactAlertApiService: com.example.studentpsychologicalsupport.data.remote.api.ContactAlertApiService by lazy {
        getRetrofit().create(com.example.studentpsychologicalsupport.data.remote.api.ContactAlertApiService::class.java)
    }

    val notificationApiService: com.example.studentpsychologicalsupport.data.remote.api.NotificationApiService by lazy {
        getRetrofit().create(com.example.studentpsychologicalsupport.data.remote.api.NotificationApiService::class.java)
    }

    val publicConfigApiService: com.example.studentpsychologicalsupport.data.remote.api.PublicConfigApiService by lazy {
        getRetrofit().create(com.example.studentpsychologicalsupport.data.remote.api.PublicConfigApiService::class.java)
    }

    val studentConsentApiService: com.example.studentpsychologicalsupport.data.remote.api.StudentConsentApiService by lazy {
        getRetrofit().create(com.example.studentpsychologicalsupport.data.remote.api.StudentConsentApiService::class.java)
    }

    val ratingApiService: com.example.studentpsychologicalsupport.data.remote.api.RatingApiService by lazy {
        getRetrofit().create(com.example.studentpsychologicalsupport.data.remote.api.RatingApiService::class.java)
    }
}
