package com.example.studentpsychologicalsupport.domain.repository

import com.example.studentpsychologicalsupport.domain.model.SosEvent
import com.example.studentpsychologicalsupport.domain.model.UserRole

/**
 * Interface Repository quản lý các nghiệp vụ SOS khẩn cấp theo ARCHITECTURE.md mục 10 & 11.
 */
interface SosRepository {
    /**
     * Lấy thông tin sự kiện SOS hiện tại hoặc theo ID (chỉ dành cho vai trò STUDENT).
     */
    suspend fun getSosEvent(
        eventId: String = "CURRENT_SOS",
        role: UserRole = UserRole.STUDENT
    ): Result<SosEvent>

    /**
     * Gửi ghi chú bổ sung hoặc lời nhắn cho sự kiện SOS (màn 6.1 sossent và 6.3 sosoffhours).
     */
    suspend fun sendSupplementaryNote(
        eventId: String,
        note: String,
        role: UserRole = UserRole.STUDENT
    ): Result<Unit>

    /**
     * Hủy yêu cầu SOS do bấm nhầm hoặc sinh viên đã ổn (màn 6.1 sossent).
     */
    suspend fun cancelSosMisclick(
        eventId: String,
        role: UserRole = UserRole.STUDENT
    ): Result<Unit>

    /**
     * Thử gửi lại yêu cầu SOS khi đang ở trạng thái lỗi gián đoạn mạng (màn 6.2 sosfailed).
     */
    suspend fun retrySos(
        role: UserRole = UserRole.STUDENT
    ): Result<SosEvent>

    /**
     * Kích hoạt phát tín hiệu SOS mới.
     */
    suspend fun triggerSos(
        role: UserRole = UserRole.STUDENT
    ): Result<SosEvent>
}
