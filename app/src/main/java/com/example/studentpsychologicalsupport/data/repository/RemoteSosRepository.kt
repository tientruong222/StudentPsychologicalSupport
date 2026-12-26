package com.example.studentpsychologicalsupport.data.repository

import android.content.Context
import com.example.studentpsychologicalsupport.data.fake.FakeSosRepository
import com.example.studentpsychologicalsupport.data.local.EmergencyHotlineStore
import com.example.studentpsychologicalsupport.data.local.LocationCoordinates
import com.example.studentpsychologicalsupport.data.local.LocationHelper
import com.example.studentpsychologicalsupport.data.local.LocationPrivacyStore
import com.example.studentpsychologicalsupport.data.local.PendingSos
import com.example.studentpsychologicalsupport.data.local.SessionManager
import com.example.studentpsychologicalsupport.data.local.SosPendingStorage
import com.example.studentpsychologicalsupport.data.remote.NetworkModule
import com.example.studentpsychologicalsupport.data.remote.api.SosApiService
import com.example.studentpsychologicalsupport.data.remote.dto.ApiResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.SosResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.TriggerSosRequestDto
import com.example.studentpsychologicalsupport.domain.model.*
import com.example.studentpsychologicalsupport.domain.repository.SosRepository
import com.example.studentpsychologicalsupport.sos.SosAlertWorker
import com.example.studentpsychologicalsupport.util.VietnamTime
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.*


/** Chờ GPS tối đa bao lâu để gửi bổ sung vị trí khi lần bấm SOS chưa kịp có tọa độ */
internal const val LATE_LOCATION_TIMEOUT_MS = 20_000L

/** Sống ngoài ViewModel: sinh viên rời màn hình SOS thì việc gửi bổ sung vị trí vẫn tiếp tục */
private val sosLateLocationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

internal const val NO_ACTIVE_SOS_MESSAGE = "Không có tín hiệu SOS nào đang hoạt động. Sự kiện có thể đã kết thúc."

/**
 * Triển khai Remote của [SosRepository] kết nối với Backend Spring Boot (SE1-69).
 * - Resolve SessionManager và SosPendingStorage lười (lazy getter) với Context để không bị null token.
 * - Idempotency: Giữ nguyên khóa duy nhất cho mọi lần thử lại cho đến khi thành công hoặc hết hạn.
 * - Ngoại lệ 401: Trả về [UnauthorizedSosException] để UI không điều hướng về màn hình đăng nhập.
 * - Ngoại lệ mạng: Xếp hàng tự gửi lại qua [SosAlertWorker] với ExistingWorkPolicy.KEEP.
 * - Tọa độ: Nhận từ LocationHelper (tối đa 2s, không chặn) và xóa sạch khi hoàn tất.
 *   Nếu 2s chưa có GPS, sau khi SOS gửi thành công sẽ tiếp tục chờ vị trí (tối đa 20s) rồi gửi bổ sung:
 *   backend chỉ cập nhật tọa độ cho SOS đang mở, không tạo sự kiện mới.
 * - Hỗ trợ kiểm tra active SOS và hủy SOS trực tiếp lên backend.
 */
class RemoteSosRepository(
    private val sosApiService: SosApiService = NetworkModule.sosApiService,
    private val explicitSessionManager: SessionManager? = null,
    private val explicitPendingStorage: SosPendingStorage? = null,
    private val locationHelper: LocationHelper? = null,
    private val context: Context? = null,
    private val onEnqueueWorker: (() -> Unit)? = null,
    private val fallbackRepository: SosRepository = FakeSosRepository(),
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val gson: Gson = Gson(),
    private val backgroundScope: CoroutineScope = sosLateLocationScope,
    /** Thay LocationHelper trong test; null thì dùng [locationHelper] */
    private val lateLocationProvider: (suspend (Long) -> LocationCoordinates?)? = null
) : SosRepository {

    private val sessionManager: SessionManager?
        get() = explicitSessionManager ?: (context?.let { SessionManager.getInstance(it) } ?: SessionManager.getInstanceOrNull())

    private val pendingStorage: SosPendingStorage?
        get() = explicitPendingStorage ?: (context?.let { SosPendingStorage.getInstance(it) } ?: SosPendingStorage.getInstanceOrNull())

    override suspend fun triggerSos(role: UserRole): Result<SosEvent> = withContext(ioDispatcher) {
        if (role != UserRole.STUDENT) {
            return@withContext Result.failure(SecurityException("Chỉ sinh viên mới có quyền sử dụng tính năng SOS khẩn cấp."))
        }

        try {
            // 1. Kiểm tra phiên đăng nhập
            val token = sessionManager?.getAccessToken()
            if (token.isNullOrBlank()) {
                return@withContext Result.failure(UnauthorizedSosException())
            }

            // 2. Xác định hoặc tái sử dụng thông tin SOS đang chờ gửi
            val existingPending = pendingStorage?.getPendingSos()
            val pending = if (existingPending != null && !pendingStorage!!.isExpired(existingPending)) {
                existingPending
            } else {
                // Lấy vị trí nhanh (tối đa 2s, chỉ khi sinh viên đang cho phép chia sẻ vị trí SOS)
                val coords: LocationCoordinates? = if (LocationPrivacyStore.shouldAttachLocationOnSos()) {
                    try {
                        locationHelper?.getCurrentLocation(2000L)
                    } catch (_: Exception) {
                        null
                    }
                } else {
                    null
                }
                val newPending = PendingSos(
                    idempotencyKey = UUID.randomUUID().toString(),
                    latitude = coords?.latitude,
                    longitude = coords?.longitude,
                    triggeredAt = System.currentTimeMillis()
                )
                pendingStorage?.savePendingSos(newPending)
                newPending
            }

            // 3. Chuẩn bị DTO gửi lên server (luôn theo giờ Việt Nam GMT+7)
            val triggeredAtStr = VietnamTime.formatEpochAsIsoLocal(pending.triggeredAt)

            val requestDto = TriggerSosRequestDto(
                idempotencyKey = pending.idempotencyKey,
                latitude = pending.latitude,
                longitude = pending.longitude,
                triggeredAt = triggeredAtStr
            )

            val authHeader = "Bearer $token"
            val response = sosApiService.triggerSos(authHeader, requestDto)

            if (response.isSuccessful && response.body()?.data != null) {
                // Gửi thành công: xóa dữ liệu chờ và tọa độ
                pendingStorage?.clearPendingSos()
                val dto = response.body()!!.data!!
                if (pending.latitude == null || pending.longitude == null) {
                    sendLateLocation(authHeader, triggeredAtStr)
                }
                Result.success(mapDtoToDomain(dto))
            } else {
                val code = response.code()
                if (code == 401) {
                    // Không đăng xuất toàn app, báo lỗi 401 riêng để UI giữ nguyên trạng thái gọi
                    Result.failure(UnauthorizedSosException())
                } else if (code in 400..499 && code != 408) {
                    // Lỗi client không thể tự thử lại
                    pendingStorage?.clearPendingSos()
                    val errorMsg = parseErrorMessage(response.errorBody()?.string(), code)
                    Result.failure(Exception(errorMsg))
                } else {
                    // Lỗi máy chủ 5xx hoặc timeout: xếp hàng WorkManager
                    enqueueWorkerSafe()
                    Result.failure(NetworkSosException())
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: UnauthorizedSosException) {
            Result.failure(e)
        } catch (e: IOException) {
            // Mất mạng: xếp hàng WorkManager
            enqueueWorkerSafe()
            Result.failure(NetworkSosException())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Lần bấm SOS chưa kịp có GPS (máy vừa bật vị trí, trong nhà...): chờ thêm rồi gửi bổ sung để
     * chuyên viên và người liên hệ thấy vị trí. Không có vị trí hoặc lỗi thì bỏ qua, SOS đã gửi xong.
     */
    private fun sendLateLocation(authHeader: String, triggeredAtStr: String) {
        if (lateLocationProvider == null && locationHelper == null) return
        if (!LocationPrivacyStore.shouldAttachLocationOnSos()) return
        backgroundScope.launch {
            try {
                val coords = (lateLocationProvider?.invoke(LATE_LOCATION_TIMEOUT_MS)
                    ?: locationHelper?.getCurrentLocation(LATE_LOCATION_TIMEOUT_MS)) ?: return@launch
                // Khóa mới: khóa cũ đã gắn với lần gửi không có tọa độ. SOS đang mở nên backend chỉ cập nhật vị trí
                sosApiService.triggerSos(
                    authHeader,
                    TriggerSosRequestDto(
                        idempotencyKey = UUID.randomUUID().toString(),
                        latitude = coords.latitude,
                        longitude = coords.longitude,
                        triggeredAt = triggeredAtStr
                    )
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Gửi bổ sung vị trí là phụ, không làm ảnh hưởng luồng SOS
            }
        }
    }

    override suspend fun retrySos(role: UserRole): Result<SosEvent> {
        // Tái sử dụng triggerSos: tự động dùng lại idempotencyKey và dữ liệu đã lưu
        return triggerSos(role)
    }

    override suspend fun getSosEvent(eventId: String, role: UserRole): Result<SosEvent> = withContext(ioDispatcher) {
        if (role != UserRole.STUDENT) {
            return@withContext Result.failure(SecurityException("Chỉ sinh viên mới có quyền sử dụng tính năng SOS khẩn cấp."))
        }

        // Không trả dữ liệu giả khi không lấy được SOS thật: sinh viên sẽ tưởng sự kiện vẫn đang được xử lý.
        try {
            val token = sessionManager?.getAccessToken()
            if (token.isNullOrBlank()) return@withContext Result.failure(UnauthorizedSosException())
            val response = sosApiService.getActiveSos("Bearer $token")
            val dto = response.body()?.data
            when {
                response.isSuccessful && dto != null -> Result.success(mapDtoToDomain(dto))
                response.isSuccessful -> Result.failure(Exception(NO_ACTIVE_SOS_MESSAGE))
                response.code() == 401 -> Result.failure(UnauthorizedSosException())
                else -> Result.failure(Exception(parseErrorMessage(response.errorBody()?.string(), response.code())))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: IOException) {
            Result.failure(Exception("Không thể kết nối máy chủ để tải trạng thái SOS. Vui lòng kiểm tra mạng."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Kiểm tra nhanh xem sinh viên hiện tại có tín hiệu SOS nào đang hoạt động trên server không.
     */
    suspend fun checkActiveSos(): Result<SosEvent?> = withContext(ioDispatcher) {
        try {
            val token = sessionManager?.getAccessToken()
            if (token.isNullOrBlank()) return@withContext Result.success(null)
            val authHeader = "Bearer $token"
            val response = sosApiService.getActiveSos(authHeader)
            if (response.isSuccessful) {
                val data = response.body()?.data
                if (data != null) {
                    Result.success(mapDtoToDomain(data))
                } else {
                    Result.success(null)
                }
            } else {
                Result.success(null)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            Result.success(null)
        }
    }

    /**
     * SOS mà [SosAlertWorker] đã tự gửi lại xong; null nếu chưa.
     * Hàng đợi trống chưa đủ để kết luận: worker cũng xóa hàng đợi khi SOS quá hạn hoặc bị từ chối (FR-29).
     */
    suspend fun findAutoResentSos(): SosEvent? =
        if (pendingStorage?.getPendingSos() != null) null else checkActiveSos().getOrNull()

    override suspend fun sendSupplementaryNote(
        eventId: String,
        note: String,
        role: UserRole
    ): Result<Unit> = withContext(ioDispatcher) {
        try {
            val token = sessionManager?.getAccessToken()
            if (!token.isNullOrBlank()) {
                val authHeader = "Bearer $token"
                val requestDto = com.example.studentpsychologicalsupport.data.remote.dto.AddSosNoteRequestDto(
                    content = note,
                    isMisclick = false
                )
                val response = sosApiService.addSosNote(authHeader, requestDto)
                if (response.isSuccessful) {
                    fallbackRepository.sendSupplementaryNote(eventId, note, role)
                    return@withContext Result.success(Unit)
                } else {
                    val code = response.code()
                    if (code == 401) {
                        return@withContext Result.failure(UnauthorizedSosException())
                    }
                    val errorMsg = parseErrorMessage(response.errorBody()?.string(), code)
                    return@withContext Result.failure(Exception(errorMsg))
                }
            }
            Result.failure(UnauthorizedSosException())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun cancelSosMisclick(eventId: String, role: UserRole): Result<Unit> = withContext(ioDispatcher) {
        try {
            pendingStorage?.clearPendingSos()
            val token = sessionManager?.getAccessToken()
            if (!token.isNullOrBlank()) {
                val authHeader = "Bearer $token"
                val requestDto = com.example.studentpsychologicalsupport.data.remote.dto.AddSosNoteRequestDto(
                    content = "Sinh viên báo lỡ tay bấm nhầm / hiện đã an toàn",
                    isMisclick = true
                )
                val response = sosApiService.addSosNote(authHeader, requestDto)
                if (response.isSuccessful) {
                    fallbackRepository.cancelSosMisclick(eventId, role)
                    return@withContext Result.success(Unit)
                } else {
                    val code = response.code()
                    if (code == 401) {
                        return@withContext Result.failure(UnauthorizedSosException())
                    }
                    val errorMsg = parseErrorMessage(response.errorBody()?.string(), code)
                    return@withContext Result.failure(Exception(errorMsg))
                }
            } else {
                return@withContext Result.failure(UnauthorizedSosException())
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun enqueueWorkerSafe() {
        try {
            if (context != null) {
                SosAlertWorker.enqueue(context)
            } else {
                onEnqueueWorker?.invoke()
            }
        } catch (_: Exception) {}
    }

    private fun mapDtoToDomain(dto: SosResponseDto): SosEvent {
        val claimed = isClaimedByCounselor(dto)
        val steps = listOf(
            SosTimelineStep(
                title = "Đã gửi tín hiệu SOS",
                subtitle = "Tín hiệu đã được ghi nhận trên hệ thống",
                isCompleted = true,
                isCurrent = false
            ),
            SosTimelineStep(
                title = "Tiếp nhận & điều phối",
                subtitle = "Chuyên viên tâm lý đang tiếp nhận sự kiện",
                isCompleted = claimed,
                isCurrent = !claimed
            ),
            SosTimelineStep(
                title = "Liên hệ hỗ trợ",
                subtitle = if (dto.contactResponded == true) {
                    "Đã có người liên hệ phản hồi yêu cầu hỗ trợ"
                } else {
                    "Chuyên viên hoặc người liên hệ sẽ gọi trực tiếp"
                },
                isCompleted = dto.contactResponded == true,
                isCurrent = claimed && dto.contactResponded != true
            )
        )

        val isOffHours = dto.outOfHours == true
        if (context != null && !dto.serviceHoursDisplay.isNullOrBlank()) {
            EmergencyHotlineStore.update(
                phone = EmergencyHotlineStore.getCachedPhone(),
                unitName = EmergencyHotlineStore.getCachedUnitName(),
                serviceHoursDisplay = dto.serviceHoursDisplay
            )
        }
        return SosEvent(
            id = (dto.requestId ?: 0).toString(),
            eventCode = dto.requestCode ?: "SOS-UNKNOWN",
            timestamp = formatDateTime(dto.createdAt ?: dto.triggeredAt),
            status = if (isOffHours) SosStatus.OFF_HOURS else SosStatus.SENT,
            primaryContactName = dto.primaryContactName,
            primaryContactPhone = dto.primaryContactPhone,
            primaryContactStatus = contactDeliveryLabel(dto.primaryContactDelivery),
            nextShiftTime = if (isOffHours) {
                dto.nextServiceWindow?.takeIf { it.isNotBlank() }
                    ?: dto.serviceHoursDisplay?.takeIf { it.isNotBlank() }
                    ?: EmergencyHotlineStore.serviceHoursFlow.value
            } else {
                null
            },
            timelineSteps = steps,
            isCancelled = dto.misclickReported == true
        )
    }

    /**
     * NEED_RECONTACT / OVERDUE có thể là chưa ai nhận (báo người liên hệ lỗi, quá hạn) nên không suy từ
     * "khác PENDING". BE cũ chưa có trường acknowledged thì chỉ tin các trạng thái chắc chắn đã có người nhận.
     */
    /** Chỉ ghi "đã báo" khi cảnh báo thật sự giao thành công. */
    internal fun contactDeliveryLabel(status: String?): String? = when (status) {
        "DELIVERED" -> "Đã báo qua ứng dụng"
        "PENDING" -> "Đang gửi thông báo"
        "FAILED", "CANCELLED", "BLOCKED" -> "Chưa báo được, chuyên viên sẽ liên hệ"
        else -> null
    }

    internal fun isClaimedByCounselor(dto: SosResponseDto): Boolean =
        dto.acknowledged ?: (dto.status in setOf("ACKNOWLEDGED", "IN_PROGRESS", "CLOSED"))

    /** "2026-11-03T18:30:00" (hoặc chuỗi có offset) -> "18:30 03/11/2026" theo giờ Việt Nam */
    private fun formatDateTime(iso: String?): String =
        VietnamTime.formatDisplayDateTime(iso).orEmpty()

    private fun parseErrorMessage(errorBody: String?, statusCode: Int): String {
        if (errorBody.isNullOrBlank()) {
            return when (statusCode) {
                400 -> "Dữ liệu yêu cầu không hợp lệ."
                401 -> "Phiên đăng nhập đã hết hạn. Vui lòng bấm gọi khẩn cấp bên dưới."
                403 -> "Bạn không có quyền thực hiện thao tác này."
                404 -> "Không tìm thấy tài nguyên yêu cầu."
                409 -> "Xung đột dữ liệu. Vui lòng thử lại."
                else -> "Lỗi kết nối máy chủ (mã $statusCode)."
            }
        }
        return try {
            val type = object : TypeToken<ApiResponseDto<Any>>() {}.type
            val apiResponse: ApiResponseDto<Any> = gson.fromJson(errorBody, type)
            apiResponse.message ?: "Lỗi kết nối máy chủ (mã $statusCode)."
        } catch (_: Exception) {
            "Lỗi kết nối máy chủ (mã $statusCode)."
        }
    }
}
