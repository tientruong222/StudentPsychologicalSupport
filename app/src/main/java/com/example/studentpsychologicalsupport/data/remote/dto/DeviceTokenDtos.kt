package com.example.studentpsychologicalsupport.data.remote.dto

data class RegisterDeviceTokenRequestDto(
    val fcmToken: String,
    val platform: String = "ANDROID"
)

data class UnregisterDeviceTokenRequestDto(
    val fcmToken: String
)
