package com.example.studentpsychologicalsupport.data.repository

import com.example.studentpsychologicalsupport.data.fake.FakeSupportRepository
import com.example.studentpsychologicalsupport.data.local.SessionManager
import com.example.studentpsychologicalsupport.data.remote.NetworkModule
import com.example.studentpsychologicalsupport.data.remote.api.SupportApiService
import com.example.studentpsychologicalsupport.data.remote.dto.ApiResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.CreateSupportRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.SupportRequestResponseDto
import com.example.studentpsychologicalsupport.domain.model.*
import com.example.studentpsychologicalsupport.domain.repository.SupportRepository
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Triển khai Remote của [SupportRepository] kết nối với Backend Spring Boot.
 * Tuân thủ quy tắc:
 * - Không log description, thông tin nhạy cảm.
 * - Ánh xạ an toàn từ enum backend sang UI model (có fallback dự phòng, null-safety).
 * - Tự động nhận diện bản ghi từ luồng SOS để hiển thị đúng nhãn "Khẩn cấp (SOS)".
 * - Các hàm Lịch hẹn/Booking chưa có API backend được ủy quyền an toàn cho FakeRepository.
 */
class RemoteSupportRepository(
    private val supportApiService: SupportApiService = NetworkModule.supportApiService,
    sessionManager: SessionManager? = null,
    private val fallbackRepository: SupportRepository = FakeSupportRepository(),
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
    // ỦY QUYỀN LỊCH HẸN & THAM VẤN (TODO: Chờ Backend triển khai Epic 6)
    // =========================================================================

    override suspend fun getUpcomingAppointments(): Result<List<Appointment>> =
        fallbackRepository.getUpcomingAppointments()

    override suspend fun getPastAppointments(): Result<List<Appointment>> =
        fallbackRepository.getPastAppointments()

    override suspend fun cancelAppointment(appointmentId: String): Result<Unit> =
        fallbackRepository.cancelAppointment(appointmentId)

    override suspend fun requestRescheduleAppointment(appointmentId: String): Result<Unit> =
        fallbackRepository.requestRescheduleAppointment(appointmentId)

    override suspend fun getAvailableCounselors(): Result<List<Counselor>> =
        fallbackRepository.getAvailableCounselors()

    override suspend fun getAvailableDays(): Result<List<BookingDateOption>> =
        fallbackRepository.getAvailableDays()

    override suspend fun getTimeSlots(counselorId: String, date: String): Result<List<TimeSlot>> =
        fallbackRepository.getTimeSlots(counselorId, date)

    override suspend fun bookAppointment(
        counselorId: String,
        date: String,
        timeSlot: String,
        reason: String
    ): Result<Appointment> =
        fallbackRepository.bookAppointment(counselorId, date, timeSlot, reason)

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

        val isSos = dto.issueGroup.isNullOrBlank() ||
                dto.requestCode?.startsWith("SOS", ignoreCase = true) == true ||
                dto.description?.contains("SOS", ignoreCase = true) == true

        val categoryText = when {
            !originalCategory.isNullOrBlank() -> originalCategory
            isSos -> "Khẩn cấp (SOS)"
            else -> mapIssueGroupToCategory(dto.issueGroup)
        }

        val createdAt = dto.createdAt.orEmpty()
        val formattedTime = if (createdAt.contains("T")) {
            val parts = createdAt.split("T")
            val time = if (parts.size > 1) parts[1].take(5) else ""
            "Gửi ${parts[0]} $time".trim()
        } else if (createdAt.isNotBlank()) {
            "Gửi $createdAt"
        } else {
            "Vừa gửi"
        }

        return SupportRequest(
            id = (dto.requestId ?: 0).toString(),
            code = dto.requestCode ?: "YC-CHUA-RO",
            category = categoryText,
            description = dto.description ?: "",
            status = domainStatus,
            submittedAt = formattedTime,
            statusNote = dto.statusNote ?: if (isSos) "Đang trong quy trình trợ giúp khẩn cấp" else "Chưa có chuyên viên tiếp nhận"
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
            403 -> "Bạn không có quyền gửi yêu cầu hỗ trợ."
            404 -> "Không tìm thấy tài nguyên trên máy chủ."
            500 -> "Lỗi hệ thống từ máy chủ. Vui lòng thử lại sau."
            else -> "Giao dịch không thành công (Mã lỗi: $httpCode)"
        }
    }
}
