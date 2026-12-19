package com.example.studentpsychologicalsupport.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * DTO dữ liệu trả về từ API lấy hồ sơ sinh viên (GET /api/v1/students/me).
 */
data class StudentProfileResponseDto(
    @SerializedName("studentId") val studentId: Int,
    @SerializedName("studentCode") val studentCode: String,
    @SerializedName("fullName") val fullName: String,
    @SerializedName("email") val email: String,
    @SerializedName("personalEmail") val personalEmail: String? = null,
    @SerializedName("phoneNumber") val phoneNumber: String?,
    @SerializedName("isPhoneVerified") val isPhoneVerified: Boolean?,
    @SerializedName("isEmailVerified") val isEmailVerified: Boolean?,
    @SerializedName("dateOfBirth") val dateOfBirth: String?,
    @SerializedName("gender") val gender: String?,
    @SerializedName("university") val university: String?,
    @SerializedName("faculty") val faculty: String?,
    @SerializedName("major") val major: String?,
    @SerializedName("admissionYear") val admissionYear: Int?,
    @SerializedName("currentAddress") val currentAddress: String?,
    @SerializedName("avatarUrl") val avatarUrl: String? = null
)

/**
 * DTO gửi yêu cầu cập nhật hồ sơ sinh viên (PUT /api/v1/students/me).
 */
data class UpdateStudentProfileRequestDto(
    @SerializedName("phoneNumber") val phoneNumber: String?,
    @SerializedName("personalEmail") val personalEmail: String? = null,
    @SerializedName("currentAddress") val currentAddress: String?,
    @SerializedName("dateOfBirth") val dateOfBirth: String? = null,
    @SerializedName("gender") val gender: String? = null
)

/**
 * DTO dữ liệu hồ sơ hỗ trợ đang hoạt động của sinh viên (GET /api/v1/students/support-profile - SE1-29).
 */
data class StudentActiveSupportProfileResponseDto(
    @SerializedName("hasActiveProfile") val hasActiveProfile: Boolean,
    @SerializedName("profileId") val profileId: Int?,
    @SerializedName("counselorName") val counselorName: String?,
    @SerializedName("counselorAvatarUrl") val counselorAvatarUrl: String? = null,
    @SerializedName("assignedDate") val assignedDate: String?,
    @SerializedName("status") val status: String?,
    @SerializedName("summary") val summary: String?,
    @SerializedName("guidances") val guidances: List<CounselorGuidanceDto>?
)

data class CounselorGuidanceDto(
    @SerializedName("id") val id: String,
    @SerializedName("sessionTitle") val sessionTitle: String,
    @SerializedName("isShared") val isShared: Boolean,
    @SerializedName("adviceText") val adviceText: String,
    @SerializedName("nextAppointmentInfo") val nextAppointmentInfo: String?
)

