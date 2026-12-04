package com.example.studentpsychologicalsupport.data.remote.api

import com.example.studentpsychologicalsupport.data.remote.dto.ApiResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.StudentNotificationItemResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.StudentNotificationsResponseDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.Path

interface NotificationApiService {

    @GET("api/v1/students/me/notifications")
    suspend fun getMyNotifications(
        @Header("Authorization") bearerToken: String
    ): Response<ApiResponseDto<StudentNotificationsResponseDto>>

    @PATCH("api/v1/students/me/notifications/{notificationId}/read")
    suspend fun markAsRead(
        @Header("Authorization") bearerToken: String,
        @Path("notificationId") notificationId: Int
    ): Response<ApiResponseDto<StudentNotificationItemResponseDto>>

    @PATCH("api/v1/students/me/notifications/read-all")
    suspend fun markAllAsRead(
        @Header("Authorization") bearerToken: String
    ): Response<ApiResponseDto<Any?>>
}
