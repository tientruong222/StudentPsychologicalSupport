package com.example.studentpsychologicalsupport.data.fake

import com.example.studentpsychologicalsupport.domain.model.SosEvent
import com.example.studentpsychologicalsupport.domain.model.SosStatus
import com.example.studentpsychologicalsupport.domain.model.SosTimelineStep
import com.example.studentpsychologicalsupport.domain.model.UserRole
import com.example.studentpsychologicalsupport.domain.repository.SosRepository
import kotlinx.coroutines.delay

/**
 * Triển khai giả lập SosRepository phục vụ phát triển UI và Unit Test theo ARCHITECTURE.md mục 11.
 * Mô phỏng đầy đủ 3 trạng thái:
 * - [SosStatus.SENT]: 6.1 sossent (Đã gửi thành công)
 * - [SosStatus.FAILED]: 6.2 sosfailed (Lỗi mạng / chưa gửi được)
 * - [SosStatus.OFF_HOURS]: 6.3 sosoffhours (Ngoài giờ làm việc)
 *
 * Đồng thời hỗ trợ cờ `shouldReturnError` để kiểm thử trường hợp API lỗi.
 */
class FakeSosRepository(
    private var targetStatus: SosStatus = SosStatus.SENT,
    private var shouldReturnError: Boolean = false
) : SosRepository {

    private var currentEvent: SosEvent = createMockSosEvent(targetStatus)

    fun setTargetStatus(status: SosStatus) {
        this.targetStatus = status
        this.currentEvent = createMockSosEvent(status)
    }

    fun setShouldReturnError(shouldError: Boolean) {
        this.shouldReturnError = shouldError
    }

    override suspend fun getSosEvent(eventId: String, role: UserRole): Result<SosEvent> {
        if (role != UserRole.STUDENT) {
            return Result.failure(SecurityException("Chỉ sinh viên mới có quyền sử dụng tính năng SOS khẩn cấp."))
        }
        if (shouldReturnError) {
            return Result.failure(RuntimeException("Lỗi hệ thống khi tải thông tin SOS."))
        }
        return Result.success(currentEvent)
    }

    override suspend fun sendSupplementaryNote(
        eventId: String,
        note: String,
        role: UserRole
    ): Result<Unit> {
        if (role != UserRole.STUDENT) {
            return Result.failure(SecurityException("Chỉ sinh viên mới có quyền sử dụng tính năng SOS khẩn cấp."))
        }
        if (shouldReturnError) {
            return Result.failure(RuntimeException("Không thể lưu ghi chú vào lúc này."))
        }
        currentEvent = currentEvent.copy(supplementaryNote = note)
        return Result.success(Unit)
    }

    override suspend fun cancelSosMisclick(eventId: String, role: UserRole): Result<Unit> {
        if (role != UserRole.STUDENT) {
            return Result.failure(SecurityException("Chỉ sinh viên mới có quyền sử dụng tính năng SOS khẩn cấp."))
        }
        if (shouldReturnError) {
            return Result.failure(RuntimeException("Không thể hủy yêu cầu khẩn cấp."))
        }
        currentEvent = currentEvent.copy(isCancelled = true, status = SosStatus.CANCELLED)
        return Result.success(Unit)
    }

    override suspend fun retrySos(role: UserRole): Result<SosEvent> {
        if (role != UserRole.STUDENT) {
            return Result.failure(SecurityException("Chỉ sinh viên mới có quyền sử dụng tính năng SOS khẩn cấp."))
        }
        if (shouldReturnError) {
            return Result.failure(RuntimeException("Kết nối mạng chưa ổn định. Vui lòng gọi trực tiếp hotline."))
        }
        currentEvent = createMockSosEvent(SosStatus.SENT)
        targetStatus = SosStatus.SENT
        return Result.success(currentEvent)
    }

    override suspend fun triggerSos(role: UserRole): Result<SosEvent> {
        if (role != UserRole.STUDENT) {
            return Result.failure(SecurityException("Chỉ sinh viên mới có quyền sử dụng tính năng SOS khẩn cấp."))
        }
        if (shouldReturnError) {
            currentEvent = createMockSosEvent(SosStatus.FAILED)
            return Result.success(currentEvent)
        }
        currentEvent = createMockSosEvent(targetStatus)
        return Result.success(currentEvent)
    }

    companion object {
        fun createMockSosEvent(status: SosStatus): SosEvent {
            return when (status) {
                SosStatus.SENT -> SosEvent(
                    id = "sos-001",
                    eventCode = "SOS-2026-8841",
                    timestamp = "14:32 · 24/10/2026",
                    status = SosStatus.SENT,
                    primaryContactName = "Nguyễn Văn B (Bố)",
                    primaryContactPhone = "0912345678",
                    timelineSteps = listOf(
                        SosTimelineStep(
                            title = "Đã phát tín hiệu khẩn cấp",
                            subtitle = "14:32:05 — Hệ thống máy chủ đã ghi nhận",
                            isCompleted = true,
                            isCurrent = false
                        ),
                        SosTimelineStep(
                            title = "Đã thông báo cho người liên hệ an toàn",
                            subtitle = "14:32:10 — Đã gửi tin nhắn & cảnh báo tới Nguyễn Văn B",
                            isCompleted = true,
                            isCurrent = false
                        ),
                        SosTimelineStep(
                            title = "Chuyên viên trực tiếp nhận",
                            subtitle = "Đang kết nối chuyên viên trực ca tham vấn...",
                            isCompleted = false,
                            isCurrent = true
                        ),
                        SosTimelineStep(
                            title = "Hỗ trợ tại chỗ / kết nối cuộc gọi",
                            subtitle = "Chờ tiếp nhận trực tiếp từ chuyên viên",
                            isCompleted = false,
                            isCurrent = false
                        )
                    ),
                    supplementaryNote = null,
                    isCancelled = false
                )

                SosStatus.FAILED -> SosEvent(
                    id = "sos-002",
                    eventCode = "SOS-PENDING-LOCAL",
                    timestamp = "14:35 · 24/10/2026",
                    status = SosStatus.FAILED,
                    primaryContactName = null,
                    primaryContactPhone = null,
                    timelineSteps = emptyList(),
                    supplementaryNote = null,
                    isCancelled = false
                )

                SosStatus.OFF_HOURS -> SosEvent(
                    id = "sos-003",
                    eventCode = "SOS-2026-8850",
                    timestamp = "22:15 · 24/10/2026",
                    status = SosStatus.OFF_HOURS,
                    nextShiftTime = "08:00 sáng mai",
                    primaryContactName = "Nguyễn Văn B (Bố)",
                    primaryContactPhone = "0912345678",
                    timelineSteps = listOf(
                        SosTimelineStep(
                            title = "Đã lưu vào hàng đợi ưu tiên",
                            subtitle = "Chuyên viên sẽ liên hệ ngay khi bắt đầu ca trực",
                            isCompleted = true,
                            isCurrent = true
                        )
                    ),
                    supplementaryNote = null,
                    isCancelled = false
                )

                SosStatus.CANCELLED -> SosEvent(
                    id = "sos-004",
                    eventCode = "SOS-CANCELLED",
                    timestamp = "14:36 · 24/10/2026",
                    status = SosStatus.CANCELLED,
                    timelineSteps = emptyList(),
                    isCancelled = true
                )
            }
        }
    }
}
