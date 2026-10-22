package com.example.studentpsychologicalsupport.data.fake

import com.example.studentpsychologicalsupport.domain.model.CounselorGuidance
import com.example.studentpsychologicalsupport.domain.model.StudentProfile
import com.example.studentpsychologicalsupport.domain.repository.StudentProfileRepository

/**
 * Triển khai Fake Repository mô phỏng cả trường hợp Thành công và Lỗi.
 * Sẵn sàng hoán đổi khi tích hợp API backend thực tế.
 */
class FakeStudentProfileRepository(
    var shouldReturnError: Boolean = false
) : StudentProfileRepository {

    private var profile = StudentProfile(
        id = "std-001",
        fullName = "Nguyễn Văn An",
        studentCode = "20210001",
        faculty = "Công nghệ Thông tin",
        className = "K66-CLC",
        email = "an.nv210001@sis.hust.edu.vn",
        phoneNumber = "0987654321",
        counselorName = "ThS. Trần Thị Mai",
        assignedDate = "15/10/2026",
        status = "Đang hỗ trợ",
        verifiedContactsCount = 1,
        pendingContactsCount = 1,
        psychologicalHistoryNotes = "Ghi nhận căng thẳng học tập và rối loạn giấc ngủ nhẹ kỳ 1 năm 2025. Đang trong lộ trình tư vấn hỗ trợ thích nghi."
    )

    private val guidances = listOf(
        CounselorGuidance(
            id = "gd-02",
            sessionTitle = "BUỔI 18/10/2026",
            isShared = true,
            adviceText = "Thực hiện bài tập thở 4-7-8 trước khi ngủ. Ghi nhật ký cảm xúc 3 lần/tuần để nhận diện yếu tố kích hoạt lo âu.",
            nextAppointmentInfo = "25/10/2026 09:30"
        ),
        CounselorGuidance(
            id = "gd-01",
            sessionTitle = "BUỔI 10/10/2026",
            isShared = true,
            adviceText = "Xây dựng lại thời gian biểu học tập và nghỉ ngơi hợp lý. Tạm dừng sử dụng thiết bị điện tử 30 phút trước khi ngủ.",
            nextAppointmentInfo = null
        )
    )

    override suspend fun getStudentProfile(): Result<StudentProfile> {
        return if (shouldReturnError) {
            Result.failure(Exception("Lỗi mô phỏng: Không thể tải thông tin hồ sơ."))
        } else {
            Result.success(profile)
        }
    }

    override suspend fun getCounselorGuidances(): Result<List<CounselorGuidance>> {
        return if (shouldReturnError) {
            Result.failure(Exception("Lỗi mô phỏng: Không thể tải hướng dẫn từ chuyên viên."))
        } else {
            Result.success(guidances)
        }
    }

    override suspend fun logout(): Result<Unit> {
        return if (shouldReturnError) {
            Result.failure(Exception("Lỗi mô phỏng: Đăng xuất không thành công."))
        } else {
            Result.success(Unit)
        }
    }
}
