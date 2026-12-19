package com.example.studentpsychologicalsupport.data.repository

import com.example.studentpsychologicalsupport.data.local.SessionManager
import com.example.studentpsychologicalsupport.data.remote.NetworkModule
import com.example.studentpsychologicalsupport.data.remote.api.AppointmentApiService
import com.example.studentpsychologicalsupport.data.remote.api.SupportApiService
import com.example.studentpsychologicalsupport.data.remote.dto.AppointmentResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.AvailableSlotDto
import com.example.studentpsychologicalsupport.data.remote.dto.BookAppointmentRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.CancelAppointmentRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.ApiResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.CreateSupportRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.RescheduleAppointmentRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.SupportRequestResponseDto
import com.example.studentpsychologicalsupport.domain.model.*
import com.example.studentpsychologicalsupport.domain.repository.SupportRepository
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Triển khai Remote của [SupportRepository] kết nối với Backend Spring Boot.
 * Tuân thủ quy tắc:
 * - Không log description, thông tin nhạy cảm.
 * - Ánh xạ an toàn từ enum backend sang UI model (có fallback dự phòng, null-safety).
 * - Tự động nhận diện bản ghi từ luồng SOS để hiển thị đúng nhãn "Khẩn cấp (SOS)".
 */
class RemoteSupportRepository(
    private val supportApiService: SupportApiService = NetworkModule.supportApiService,
    sessionManager: SessionManager? = null,
    private val appointmentApiService: AppointmentApiService = NetworkModule.appointmentApiService,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val gson: Gson = Gson()
) : SupportRepository {

    private val explicitSessionManager: SessionManager? = sessionManager
    private val currentSessionManager: SessionManager?
        get() = explicitSessionManager ?: SessionManager.getInstanceOrNull()

    override suspend fun submitSupportRequest(
        category: String,
        description: String
    ): Result<SupportRequest> = withContext(ioDispatcher) {
        try {
            val token = currentSessionManager?.getAccessToken()
            val authHeader = if (token.isNullOrBlank()) "" else "Bearer $token"

            val issueGroup = mapCategoryToIssueGroup(category)
            val trimmedDescription = description.trim()

            val requestDto = CreateSupportRequestDto(
                issueGroup = issueGroup,
                description = trimmedDescription
            )

            val response = supportApiService.createSupportRequest(authHeader, requestDto)
            if (response.isSuccessful && response.body()?.data != null) {
                val dto = response.body()!!.data!!
                Result.success(mapDtoToDomain(dto, category))
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string(), response.code())
                Result.failure(Exception(errorMsg))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val friendly = when (e) {
                is java.net.SocketTimeoutException -> "Quá thời gian kết nối máy chủ. Vui lòng thử lại."
                is java.io.IOException -> "Không thể kết nối đến máy chủ. Vui lòng kiểm tra mạng."
                else -> e.localizedMessage ?: "Gửi yêu cầu hỗ trợ thất bại."
            }
            Result.failure(Exception(friendly, e))
        }
    }

    override suspend fun getSupportRequests(): Result<List<SupportRequest>> = withContext(ioDispatcher) {
        try {
            val token = currentSessionManager?.getAccessToken()
            val authHeader = if (token.isNullOrBlank()) "" else "Bearer $token"

            val response = supportApiService.getMySupportRequests(authHeader)
            if (response.isSuccessful && response.body()?.data != null) {
                val dtoList = response.body()!!.data ?: emptyList()
                val list = dtoList.map { mapDtoToDomain(it) }
                Result.success(list)
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string(), response.code())
                Result.failure(Exception(errorMsg))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val friendly = when (e) {
                is java.net.SocketTimeoutException -> "Quá thời gian kết nối máy chủ. Vui lòng thử lại."
                is java.io.IOException -> "Không thể kết nối đến máy chủ. Vui lòng kiểm tra mạng."
                else -> e.localizedMessage ?: "Tải danh sách yêu cầu thất bại."
            }
            Result.failure(Exception(friendly, e))
        }
    }

    // =========================================================================
    // LỊCH HẸN & ĐẶT LỊCH THAM VẤN
    // =========================================================================

    override suspend fun getUpcomingAppointments(): Result<List<Appointment>> =
        apiCall("Tải lịch hẹn thất bại.") { appointmentApiService.getMyAppointments(it, "UPCOMING") }
            .map { list -> list.map(::mapAppointment) }

    override suspend fun getPastAppointments(): Result<List<Appointment>> =
        apiCall("Tải lịch hẹn thất bại.") { appointmentApiService.getMyAppointments(it, "PAST") }
            .map { list -> list.map(::mapAppointment) }

    override suspend fun cancelAppointment(appointmentId: String, reason: String): Result<Unit> {
        val (id, trimmed) = validateAppointmentInput(
            appointmentId = appointmentId,
            text = reason,
            emptyError = "Lý do hủy lịch không được để trống.",
            maxLengthError = "Lý do hủy lịch tối đa $MAX_REASON_LENGTH ký tự."
        ).getOrElse { return Result.failure(it) }
        return apiCall("Hủy lịch hẹn thất bại.") {
            appointmentApiService.cancelAppointment(it, id, CancelAppointmentRequestDto(trimmed))
        }.map { Unit }
    }

    override suspend fun requestRescheduleAppointment(
        appointmentId: String,
        rescheduleNote: String
    ): Result<Unit> {
        val (id, trimmed) = validateAppointmentInput(
            appointmentId = appointmentId,
            text = rescheduleNote,
            emptyError = "Ghi chú đề nghị đổi lịch không được để trống.",
            maxLengthError = "Ghi chú đề nghị đổi lịch tối đa $MAX_REASON_LENGTH ký tự."
        ).getOrElse { return Result.failure(it) }
        return apiCall("Gửi đề nghị đổi lịch thất bại.") {
            appointmentApiService.requestReschedule(it, id, RescheduleAppointmentRequestDto(trimmed))
        }.map { Unit }
    }

    private fun validateAppointmentInput(
        appointmentId: String,
        text: String,
        emptyError: String,
        maxLengthError: String
    ): Result<Pair<Int, String>> {
        val id = appointmentId.toIntOrNull()
            ?: return Result.failure(Exception("Mã lịch hẹn không hợp lệ."))
        val trimmed = text.trim()
        if (trimmed.isBlank()) {
            return Result.failure(Exception(emptyError))
        }
        if (trimmed.length > MAX_REASON_LENGTH) {
            return Result.failure(Exception(maxLengthError))
        }
        return Result.success(id to trimmed)
    }

    /** Backend không có API danh sách chuyên viên: lấy các chuyên viên đang có suất trống. */
    override suspend fun getAvailableCounselors(): Result<List<Counselor>> =
        fetchSlots(null, null, null).map { slots ->
            slots.filter { it.counselorId != null }
                .distinctBy { it.counselorId }
                .map { dto ->
                    val name = dto.counselorName.orEmpty().ifBlank { "Chuyên viên" }
                    Counselor(
                        id = dto.counselorId.toString(),
                        name = name,
                        avatarInitials = initialsOf(name),
                        specialty = dto.specialization.orEmpty(),
                        avatarUrl = dto.counselorAvatarUrl,
                        assignedToCurrentStudent = dto.assignedToCurrentStudent == true,
                        averageRating = dto.averageRating,
                        ratingCount = dto.ratingCount ?: 0L
                    )
                }
                .sortedByDescending { it.assignedToCurrentStudent }
        }

    /** Các ngày (trong 14 ngày tới, mặc định của backend) còn ít nhất một suất trống (lọc theo chuyên viên nếu truyền [counselorId]). */
    override suspend fun getAvailableDays(counselorId: String?): Result<List<BookingDateOption>> =
        fetchSlots(counselorId?.toIntOrNull(), null, null).map { slots ->
            slots.mapNotNull { parseDateTime(it.startTime)?.toLocalDate() }
                .distinct()
                .sorted()
                .map { date ->
                    BookingDateOption(
                        dayOfWeek = shortDayOfWeek(date.dayOfWeek, prefix = "T"),
                        dayOfMonth = "%02d".format(date.dayOfMonth),
                        fullDateString = date.toString()
                    )
                }
        }

    override suspend fun getTimeSlots(counselorId: String, date: String): Result<List<TimeSlot>> {
        val id = counselorId.toIntOrNull() ?: return Result.success(emptyList())
        val day = runCatching { LocalDate.parse(date) }.getOrNull() ?: return Result.success(emptyList())
        return fetchSlots(id, day.atStartOfDay(), day.plusDays(1).atStartOfDay()).map { slots ->
            // Backend chỉ trả suất còn trống nên mọi suất đều isAvailable.
            slots.mapNotNull { dto ->
                val start = parseDateTime(dto.startTime) ?: return@mapNotNull null
                val slotId = dto.availabilityId ?: return@mapNotNull null
                TimeSlot(time = start.format(HH_MM), isAvailable = true, availabilityId = slotId.toString())
            }
        }
    }

    override suspend fun bookAppointment(availabilityId: String, reason: String): Result<Appointment> {
        val id = availabilityId.toIntOrNull()
            ?: return Result.failure(Exception("Suất giờ không hợp lệ."))
        val request = BookAppointmentRequestDto(id, reason.trim().ifBlank { null })
        return apiCall("Đặt lịch không thành công.") { appointmentApiService.bookAppointment(it, request) }
            .map(::mapAppointment)
    }

    private suspend fun fetchSlots(
        counselorId: Int?,
        from: LocalDateTime?,
        to: LocalDateTime?
    ): Result<List<AvailableSlotDto>> = apiCall("Tải suất giờ trống thất bại.") {
        appointmentApiService.getAvailableSlots(
            it, counselorId, from?.format(ISO_LOCAL), to?.format(ISO_LOCAL)
        )
    }

    /** Gọi API có kèm token, chuẩn hóa lỗi; mã 4001 (suất đã có người đặt) thành [SlotTakenException]. */
    private suspend fun <T> apiCall(
        defaultError: String,
        block: suspend (authHeader: String) -> Response<ApiResponseDto<T>>
    ): Result<T> = withContext(ioDispatcher) {
        try {
            val token = currentSessionManager?.getAccessToken()
            val response = block(if (token.isNullOrBlank()) "" else "Bearer $token")
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                Result.success(data)
            } else {
                val raw = response.errorBody()?.string()
                val message = parseErrorMessage(raw, response.code())
                if (parseErrorCode(raw) == SLOT_ALREADY_BOOKED) {
                    Result.failure(SlotTakenException(message))
                } else {
                    Result.failure(Exception(message))
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val friendly = when (e) {
                is java.net.SocketTimeoutException -> "Quá thời gian kết nối máy chủ. Vui lòng thử lại."
                is java.io.IOException -> "Không thể kết nối đến máy chủ. Vui lòng kiểm tra mạng."
                else -> e.localizedMessage ?: defaultError
            }
            Result.failure(Exception(friendly, e))
        }
    }

    private fun mapAppointment(dto: AppointmentResponseDto): Appointment {
        val start = parseDateTime(dto.startTime)
        val end = parseDateTime(dto.endTime)
        val status = when (dto.status?.trim()?.uppercase()) {
            "CONFIRMED" -> AppointmentStatus.CONFIRMED
            "PENDING" -> AppointmentStatus.PENDING
            "RESCHEDULE_REQUESTED" -> AppointmentStatus.RESCHEDULE_REQUESTED
            "COMPLETED" -> AppointmentStatus.COMPLETED
            "CANCELLED" -> AppointmentStatus.CANCELLED
            "NO_SHOW" -> AppointmentStatus.NO_SHOW
            "EXPIRED" -> AppointmentStatus.EXPIRED
            else -> AppointmentStatus.PENDING
        }
        val timeText = start?.format(HH_MM).orEmpty()
        val range = listOfNotNull(start?.format(HH_MM), end?.format(HH_MM)).joinToString(" - ")
        return Appointment(
            id = (dto.appointmentId ?: 0).toString(),
            dayOfWeek = start?.let { shortDayOfWeek(it.dayOfWeek, prefix = "TH ") }.orEmpty(),
            dayOfMonth = start?.let { "%02d".format(it.dayOfMonth) }.orEmpty(),
            title = range.ifBlank { "Chưa rõ giờ" },
            time = timeText,
            locationOrCounselor = listOfNotNull(
                dto.location?.takeIf { it.isNotBlank() },
                dto.counselorName?.takeIf { it.isNotBlank() }
            ).joinToString(" · "),
            status = status,
            hasGuidanceNote = status == AppointmentStatus.COMPLETED,
            rescheduleNote = dto.rescheduleNote?.trim()?.takeIf { it.isNotBlank() },
            cancelledReason = dto.cancelledReason?.trim()?.takeIf { it.isNotBlank() },
            counselorName = dto.counselorName?.trim()?.takeIf { it.isNotBlank() },
            counselorAvatarUrl = dto.counselorAvatarUrl,
            canRate = dto.canRate == true,
            myRatingStars = dto.myRatingStars,
            myRatingComment = dto.myRatingComment?.trim()?.takeIf { it.isNotBlank() }
        )
    }

    private fun parseDateTime(value: String?): LocalDateTime? =
        value?.let { runCatching { LocalDateTime.parse(it) }.getOrNull() }

    private fun shortDayOfWeek(day: DayOfWeek, prefix: String): String =
        if (day == DayOfWeek.SUNDAY) "CN" else "$prefix${day.value + 1}"

    private fun initialsOf(name: String): String =
        name.trim().split(Regex("\\s+")).lastOrNull()?.take(1)?.uppercase().orEmpty().ifBlank { "CV" }

    private fun parseErrorCode(errorBody: String?): Int? {
        if (errorBody.isNullOrBlank()) return null
        return try {
            gson.fromJson<ApiResponseDto<Any?>>(errorBody, object : TypeToken<ApiResponseDto<Any?>>() {}.type)?.code
        } catch (_: Exception) {
            null
        }
    }

    private companion object {
        const val SLOT_ALREADY_BOOKED = 4001
        const val MAX_REASON_LENGTH = 1000
        val HH_MM: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
        val ISO_LOCAL: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME
    }

    // =========================================================================
    // MAPPER & HELPER METHODS
    // =========================================================================

    private fun mapCategoryToIssueGroup(category: String): String {
        return when {
            category.contains("Học tập", ignoreCase = true) -> "ACADEMIC"
            category.contains("Quan hệ", ignoreCase = true) || category.contains("Mối quan hệ", ignoreCase = true) -> "RELATIONSHIP"
            category.contains("Tài chính", ignoreCase = true) -> "FINANCIAL"
            else -> "OTHER"
        }
    }

    private fun mapIssueGroupToCategory(issueGroup: String?): String {
        if (issueGroup.isNullOrBlank()) return "Khó khăn khác"
        return when (issueGroup.trim().uppercase()) {
            "ACADEMIC" -> "Học tập"
            "RELATIONSHIP" -> "Quan hệ bạn bè/gia đình"
            "FINANCIAL" -> "Tài chính"
            else -> "Khó khăn khác"
        }
    }

    private fun mapDtoToDomain(dto: SupportRequestResponseDto, originalCategory: String? = null): SupportRequest {
        val domainStatus = when (dto.status?.trim()?.uppercase()) {
            "PENDING" -> SupportRequestStatus.PENDING
            "ACKNOWLEDGED", "IN_PROGRESS" -> SupportRequestStatus.ACCEPTED
            "CLOSED" -> SupportRequestStatus.CONVERTED_TO_APPOINTMENT
            // Giá trị lạ / chưa định nghĩa: Trạng thái dự phòng an toàn, không crash
            else -> SupportRequestStatus.PENDING
        }

        val isManualAlert = dto.source.equals("COUNSELOR_INITIATED", ignoreCase = true) ||
                dto.requestCode?.startsWith("CB-", ignoreCase = true) == true
        val isSos = !isManualAlert && (dto.source.equals("STUDENT_SOS", ignoreCase = true) ||
                dto.issueGroup.isNullOrBlank() ||
                dto.requestCode?.startsWith("SOS", ignoreCase = true) == true ||
                dto.description?.contains("SOS", ignoreCase = true) == true)

        val categoryText = when {
            !originalCategory.isNullOrBlank() -> originalCategory
            isManualAlert -> "Cảnh báo từ chuyên viên"
            isSos -> "Khẩn cấp (SOS)"
            else -> mapIssueGroupToCategory(dto.issueGroup)
        }

        val createdAt = dto.createdAt.orEmpty()
        // "2026-12-10T20:38:12" -> "Gửi 20:38 10/12/2026", cùng kiểu hiển thị với màn SOS
        val isoMatch = Regex("""^(\d{4})-(\d{2})-(\d{2})T(\d{2}):(\d{2})""").find(createdAt)
        val formattedTime = if (isoMatch != null) {
            val (y, mo, d, h, mi) = isoMatch.destructured
            "Gửi $h:$mi $d/$mo/$y"
        } else if (createdAt.isNotBlank()) {
            "Gửi $createdAt"
        } else {
            "Vừa gửi"
        }

        val resolvedSource = when {
            !dto.source.isNullOrBlank() -> dto.source.trim().uppercase()
            isManualAlert -> "COUNSELOR_INITIATED"
            isSos -> "STUDENT_SOS"
            else -> "NORMAL"
        }

        return SupportRequest(
            id = (dto.requestId ?: 0).toString(),
            code = dto.requestCode ?: "YC-CHUA-RO",
            category = categoryText,
            description = dto.description ?: "",
            status = domainStatus,
            submittedAt = formattedTime,
            statusNote = dto.statusNote ?: if (isSos) "Đang trong quy trình trợ giúp khẩn cấp" else "Chưa có chuyên viên tiếp nhận",
            source = resolvedSource,
            assignedCounselorName = dto.assignedCounselorName?.trim()?.takeIf { it.isNotBlank() },
            resolutionNote = dto.resolutionNote?.trim()?.takeIf { it.isNotBlank() },
            closedAt = dto.closedAt,
            isFalseSos = dto.isFalseSos == true,
            canRate = !isManualAlert && dto.canRate == true,
            myRatingStars = dto.myRatingStars,
            myRatingComment = dto.myRatingComment?.trim()?.takeIf { it.isNotBlank() }
        )
    }

    private fun parseErrorMessage(errorBody: String?, httpCode: Int): String {
        if (!errorBody.isNullOrBlank()) {
            try {
                val type = object : TypeToken<ApiResponseDto<Any?>>() {}.type
                val parsed: ApiResponseDto<Any?> = gson.fromJson(errorBody, type)
                if (!parsed.message.isNullOrBlank()) {
                    return parsed.message
                }
            } catch (_: Exception) {
            }
        }
        return when (httpCode) {
            400 -> "Dữ liệu yêu cầu không hợp lệ. Vui lòng kiểm tra lại."
            401 -> "Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại."
            403 -> "Bạn không có quyền thực hiện thao tác này."
            404 -> "Không tìm thấy tài nguyên trên máy chủ."
            500 -> "Lỗi hệ thống từ máy chủ. Vui lòng thử lại sau."
            else -> "Giao dịch không thành công (Mã lỗi: $httpCode)"
        }
    }
}
