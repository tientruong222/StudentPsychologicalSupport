package com.example.studentpsychologicalsupport.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * DTO đại diện thông tin người liên hệ / lời mời trả về từ Backend (Task SE1-20, SE1-22).
 */
data class ContactInvitationResponseDto(
    @SerializedName("contactId")
    val contactId: Int,

    @SerializedName("fullName")
    val fullName: String,

    @SerializedName("phoneNumber")
    val phoneNumber: String,

    @SerializedName("relationship")
    val relationship: String? = null,

    @SerializedName("priority")
    val priority: Int,

    @SerializedName("status")
    val status: String,

    @SerializedName("invitedAt")
    val invitedAt: String? = null,

    @SerializedName("expiresAt")
    val expiresAt: String? = null,

    @SerializedName("isVerified")
    val isVerified: Boolean? = false,

    @SerializedName("alertPermission")
    val alertPermission: Boolean? = false
)

/**
 * DTO gửi yêu cầu tạo lời mời người liên hệ mới (Task SE1-20).
 */
data class CreateContactInvitationRequestDto(
    @SerializedName("fullName")
    val fullName: String,

    @SerializedName("phoneNumber")
    val phoneNumber: String,

    @SerializedName("relationship")
    val relationship: String? = null,

    @SerializedName("priority")
    val priority: Int,

    /** Bật nhận SOS ngay khi người liên hệ xác minh mã mời (backend cấp quyền lúc xác minh) */
    @SerializedName("allowSosAlert")
    val allowSosAlert: Boolean = false
)

/**
 * DTO nhận mã OTP lời mời được sinh ra từ Backend (Task SE1-20, SE1-21).
 */
data class InvitationCodeResponseDto(
    @SerializedName("invitation")
    val invitation: ContactInvitationResponseDto,

    @SerializedName("code")
    val code: String,

    @SerializedName("codeExpiresAt")
    val codeExpiresAt: String? = null
)

/**
 * DTO gửi yêu cầu cập nhật quyền nhận cảnh báo SOS (Task SE1-22).
 */
data class UpdateAlertPermissionRequestDto(
    @SerializedName("enabled")
    val enabled: Boolean
)

/**
 * DTO gửi yêu cầu chấp nhận lời mời bằng mã OTP (Task SE1-23).
 */
data class AcceptInvitationRequestDto(
    @SerializedName("invitationCode")
    val invitationCode: String
)

/**
 * DTO thông tin sinh viên liên kết hiển thị cho Người liên hệ (Task SE1-23).
 */
data class LinkedStudentResponseDto(
    @SerializedName("contactId")
    val contactId: Int,

    @SerializedName("studentFullName")
    val studentFullName: String,

    @SerializedName("relationship")
    val relationship: String? = null,

    @SerializedName("priority")
    val priority: Int,

    @SerializedName("isVerified")
    val isVerified: Boolean? = null,

    @SerializedName("alertPermission")
    val alertPermission: Boolean? = null
)

/**
 * Một dòng lịch sử cấp / thu hồi quyền nhận cảnh báo (GRANTED | REVOKED).
 */
data class ConsentHistoryResponseDto(
    @SerializedName("consentId")
    val consentId: Int,

    @SerializedName("action")
    val action: String,

    @SerializedName("createdAt")
    val createdAt: String? = null
)
