package com.example.studentpsychologicalsupport.data.remote.api

import com.example.studentpsychologicalsupport.data.remote.dto.AcceptInvitationRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.ApiResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.ConsentHistoryResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.ContactInvitationResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.CreateContactInvitationRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.InvitationCodeResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.LinkedStudentResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.UpdateAlertPermissionRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/**
 * Interface Retrofit định nghĩa các API quản lý Người liên hệ & Quyền chia sẻ (Epic 3).
 */
interface ContactApiService {

    // ==========================================
    // CÁC API DÀNH CHO SINH VIÊN (ROLE = STUDENT)
    // ==========================================

    /**
     * Lấy danh sách người liên hệ và lời mời của sinh viên (Task SE1-20).
     */
    @GET("api/v1/students/me/contacts")
    suspend fun getContacts(
        @Header("Authorization") authorization: String
    ): Response<ApiResponseDto<List<ContactInvitationResponseDto>>>

    /**
     * Tạo lời mời người liên hệ mới (Task SE1-20).
     */
    @POST("api/v1/students/me/contacts/invitations")
    suspend fun createInvitation(
        @Header("Authorization") authorization: String,
        @Body request: CreateContactInvitationRequestDto
    ): Response<ApiResponseDto<InvitationCodeResponseDto>>

    /**
     * Tạo mã OTP mới cho lời mời đang chờ (Task SE1-21).
     */
    @POST("api/v1/students/me/contacts/invitations/{contactId}/code")
    suspend fun regenerateInvitationCode(
        @Header("Authorization") authorization: String,
        @Path("contactId") contactId: Int
    ): Response<ApiResponseDto<InvitationCodeResponseDto>>

    /**
     * Thu hồi lời mời chưa được chấp nhận (Task SE1-20).
     */
    /**
     * Xóa người liên hệ: người đã chấp nhận thì thu hồi quyền + xóa, lời mời đang chờ thì thu hồi (Task SE1-20).
     */
    @DELETE("api/v1/students/me/contacts/{contactId}")
    suspend fun removeContact(
        @Header("Authorization") authorization: String,
        @Path("contactId") contactId: Int
    ): Response<ApiResponseDto<Void?>>

    /**
     * Lịch sử cấp / thu hồi quyền nhận cảnh báo, mới nhất trước (Task SE1-22).
     */
    @GET("api/v1/students/me/contacts/{contactId}/consent-history")
    suspend fun getConsentHistory(
        @Header("Authorization") authorization: String,
        @Path("contactId") contactId: Int
    ): Response<ApiResponseDto<List<ConsentHistoryResponseDto>>>

    @DELETE("api/v1/students/me/contacts/invitations/{contactId}")
    suspend fun revokeInvitation(
        @Header("Authorization") authorization: String,
        @Path("contactId") contactId: Int
    ): Response<ApiResponseDto<Void?>>

    /**
     * Bật / tắt quyền nhận cảnh báo SOS của người liên hệ (Task SE1-22).
     */
    @PUT("api/v1/students/me/contacts/{contactId}/alert-permission")
    suspend fun updateAlertPermission(
        @Header("Authorization") authorization: String,
        @Path("contactId") contactId: Int,
        @Body request: UpdateAlertPermissionRequestDto
    ): Response<ApiResponseDto<ContactInvitationResponseDto>>

    // ==========================================
    // CÁC API DÀNH CHO NGƯỜI LIÊN HỆ (ROLE = CONTACT)
    // ==========================================

    /**
     * Danh sách sinh viên mà người liên hệ đang phụ trách (Task SE1-23).
     */
    @GET("api/v1/contacts/me/students")
    suspend fun getLinkedStudents(
        @Header("Authorization") authorization: String
    ): Response<ApiResponseDto<List<LinkedStudentResponseDto>>>

    /**
     * Chấp nhận thêm lời mời bằng mã OTP (Task SE1-23).
     */
    @POST("api/v1/contacts/me/invitations/accept")
    suspend fun acceptInvitation(
        @Header("Authorization") authorization: String,
        @Body request: AcceptInvitationRequestDto
    ): Response<ApiResponseDto<List<LinkedStudentResponseDto>>>
}
