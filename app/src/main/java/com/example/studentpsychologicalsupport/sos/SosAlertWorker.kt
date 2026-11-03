package com.example.studentpsychologicalsupport.sos

import android.content.Context
import androidx.work.*
import com.example.studentpsychologicalsupport.data.local.SessionManager
import com.example.studentpsychologicalsupport.data.local.SosPendingStorage
import com.example.studentpsychologicalsupport.data.remote.NetworkModule
import com.example.studentpsychologicalsupport.data.remote.dto.TriggerSosRequestDto
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

/**
 * Worker gửi lại cảnh báo SOS khi có mạng (WorkManager theo ARCHITECTURE.md mục 10).
 * - Sử dụng ExistingWorkPolicy.KEEP để không tạo lặp tác vụ khi đã có lượt chờ.
 * - Tái sử dụng cùng một idempotencyKey đã lưu bền vững.
 * - Kiểm tra cửa sổ hiệu lực: nếu quá hạn thì hủy và dọn sạch dữ liệu (bao gồm tọa độ).
 * - Xóa sạch dữ liệu khi gửi thành công hoặc gặp lỗi không thể thử lại (401/4xx).
 */
class SosAlertWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val storage = SosPendingStorage.getInstance(applicationContext)
        val pending = storage.getPendingSos() ?: return Result.success()

        // 1. Kiểm tra cửa sổ hiệu lực
        if (storage.isExpired(pending)) {
            storage.clearPendingSos()
            return Result.success()
        }

        // 2. Kiểm tra token
        val sessionManager = SessionManager.getInstance(applicationContext)
        val token = sessionManager.getAccessToken()
        if (token.isNullOrBlank()) {
            // Không có phiên hợp lệ: dừng worker để sinh viên gọi trực tiếp
            storage.clearPendingSos()
            return Result.failure()
        }

        // 3. Chuẩn bị DTO gửi lại với đúng idempotencyKey và tọa độ ban đầu
        val isoFormatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply {
            timeZone = TimeZone.getDefault()
        }
        val triggeredAtStr = isoFormatter.format(Date(pending.triggeredAt))

        val requestDto = TriggerSosRequestDto(
            idempotencyKey = pending.idempotencyKey,
            latitude = pending.latitude,
            longitude = pending.longitude,
            triggeredAt = triggeredAtStr
        )

        return try {
            val response = NetworkModule.sosApiService.triggerSos("Bearer $token", requestDto)
            if (response.isSuccessful && response.body()?.data != null) {
                // Thành công: xóa sạch dữ liệu hàng đợi
                storage.clearPendingSos()
                Result.success()
            } else {
                val code = response.code()
                if (code == 401 || (code in 400..499 && code != 408)) {
                    // Lỗi 4xx (không thể tự thử lại): xóa dữ liệu
                    storage.clearPendingSos()
                    Result.failure()
                } else {
                    // Lỗi 5xx hoặc tạm thời: xếp hàng thử lại
                    Result.retry()
                }
            }
        } catch (_: Exception) {
            // Lỗi mạng hoặc IO: WorkManager sẽ backoff thử lại
            Result.retry()
        }
    }

    companion object {
        const val WORK_NAME = "sos_alert_sync_worker"

        fun enqueue(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val workRequest = OneTimeWorkRequestBuilder<SosAlertWorker>()
                .setConstraints(constraints)
                .setBackoffCriteria(
                    BackoffPolicy.EXPONENTIAL,
                    10,
                    TimeUnit.SECONDS
                )
                .build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                WORK_NAME,
                ExistingWorkPolicy.KEEP,
                workRequest
            )
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
    }
}
