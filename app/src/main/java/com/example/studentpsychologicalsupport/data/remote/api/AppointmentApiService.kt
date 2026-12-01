package com.example.studentpsychologicalsupport.data.remote.api

import com.example.studentpsychologicalsupport.data.remote.dto.ApiResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.AppointmentResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.AvailableSlotDto
import com.example.studentpsychologicalsupport.data.remote.dto.BookAppointmentRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.CancelAppointmentRequestDto
import com.example.studentpsychologicalsupport.data.remote.dto.RescheduleAppointmentRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/** API đặt lịch tham vấn của sinh viên (backend: /api/v1/students/me/appointments). */
interface AppointmentApiService {

    /** from/to dạng ISO local date-time, ví dụ 2026-11-27T00:00:00. */
    @GET("api/v1/students/me/appointments/available-slots")
    suspend fun getAvailableSlots(
        @Header("Authorization") authorization: String,
        @Query("counselorId") counselorId: Int?,
        @Query("from") from: String?,
        @Query("to") to: String?
    ): Response<ApiResponseDto<List<AvailableSlotDto>>>

    @POST("api/v1/students/me/appointments")
    suspend fun bookAppointment(
        @Header("Authorization") authorization: String,
        @Body request: BookAppointmentRequestDto
    ): Response<ApiResponseDto<AppointmentResponseDto>>

    /** scope: UPCOMING | PAST */
    @GET("api/v1/students/me/appointments")
    suspend fun getMyAppointments(
        @Header("Authorization") authorization: String,
        @Query("scope") scope: String
    ): Response<ApiResponseDto<List<AppointmentResponseDto>>>

    @PUT("api/v1/students/me/appointments/{appointmentId}/cancel")
    suspend fun cancelAppointment(
        @Header("Authorization") authorization: String,
        @Path("appointmentId") appointmentId: Int,
        @Body request: CancelAppointmentRequestDto
    ): Response<ApiResponseDto<AppointmentResponseDto>>

    @PUT("api/v1/students/me/appointments/{appointmentId}/reschedule")
    suspend fun requestReschedule(
        @Header("Authorization") authorization: String,
        @Path("appointmentId") appointmentId: Int,
        @Body request: RescheduleAppointmentRequestDto
    ): Response<ApiResponseDto<AppointmentResponseDto>>
}
