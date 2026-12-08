package com.example.studentpsychologicalsupport.push

import android.content.Context
import com.example.studentpsychologicalsupport.data.local.SessionManager
import com.example.studentpsychologicalsupport.data.remote.NetworkModule
import com.example.studentpsychologicalsupport.data.remote.api.DeviceTokenApiService
import com.example.studentpsychologicalsupport.data.remote.dto.RegisterDeviceTokenRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.UnregisterDeviceTokenRequestDto
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

/**
 * Đồng bộ FCM device token với Backend (SE1-36).
 * Tuyệt đối KHÔNG log token. Nếu thiếu google-services.json (Firebase chưa init), bỏ qua an toàn.
 */
class FcmTokenSyncManager(
    private val apiService: DeviceTokenApiService = NetworkModule.deviceTokenApiService,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val tokenProvider: suspend () -> String? = { fetchFirebaseTokenSafely() }
) {

    suspend fun syncCurrentToken(sessionManager: SessionManager?): Result<Unit> = withContext(ioDispatcher) {
        val accessToken = sessionManager?.getAccessToken()
        if (accessToken.isNullOrBlank()) {
            return@withContext Result.success(Unit)
        }
        val fcmToken = tokenProvider()
        if (fcmToken.isNullOrBlank()) {
            return@withContext Result.success(Unit)
        }
        syncToken(fcmToken, sessionManager)
    }

    suspend fun fetchCurrentTokenOrNull(): String? = withContext(ioDispatcher) {
        try {
            tokenProvider()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Throwable) {
            null
        }
    }

    suspend fun syncToken(fcmToken: String, sessionManager: SessionManager?): Result<Unit> = withContext(ioDispatcher) {
        val accessToken = sessionManager?.getAccessToken()
        if (accessToken.isNullOrBlank() || fcmToken.isBlank()) {
            return@withContext Result.success(Unit)
        }
        try {
            val response = apiService.registerToken(
                authorization = "Bearer $accessToken",
                request = RegisterDeviceTokenRequestDto(fcmToken = fcmToken.trim(), platform = "ANDROID")
            )
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Không thể đồng bộ token thiết bị (${response.code()})"))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Gỡ token khi đăng xuất. Nếu lỗi mạng hoặc 401 vẫn trả Result để caller tiếp tục xóa phiên cục bộ.
     */
    suspend fun unregisterCurrentToken(sessionManager: SessionManager?): Result<Unit> = withContext(ioDispatcher) {
        val accessToken = sessionManager?.getAccessToken()
        if (accessToken.isNullOrBlank()) {
            return@withContext Result.success(Unit)
        }
        val fcmToken = tokenProvider()
        if (fcmToken.isNullOrBlank()) {
            return@withContext Result.success(Unit)
        }
        try {
            val response = apiService.unregisterToken(
                authorization = "Bearer $accessToken",
                request = UnregisterDeviceTokenRequestDto(fcmToken = fcmToken.trim())
            )
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Gỡ token thiết bị thất bại (${response.code()})"))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    companion object {
        fun isFirebaseAvailable(context: Context): Boolean {
            return try {
                FirebaseApp.getApps(context).isNotEmpty()
            } catch (_: Exception) {
                false
            }
        }

        private suspend fun fetchFirebaseTokenSafely(): String? {
            return try {
                FirebaseApp.getInstance()
                suspendCancellableCoroutine { cont ->
                    FirebaseMessaging.getInstance().token
                        .addOnSuccessListener { token ->
                            if (cont.isActive) cont.resume(token)
                        }
                        .addOnFailureListener {
                            if (cont.isActive) cont.resume(null)
                        }
                }
            } catch (_: Exception) {
                null
            }
        }
    }
}
