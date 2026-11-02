package com.example.studentpsychologicalsupport.data.remote.dto

import com.google.gson.annotations.SerializedName

data class CreateSupportRequestDto(
    @SerializedName("issueGroup")
    val issueGroup: String,
    @SerializedName("description")
    val description: String,
    @SerializedName("contactPhone")
    val contactPhone: String? = null
)

data class SupportRequestResponseDto(
    @SerializedName("requestId")
    val requestId: Int,
    @SerializedName("requestCode")
    val requestCode: String,
    @SerializedName("issueGroup")
    val issueGroup: String,
    @SerializedName("description")
    val description: String,
    @SerializedName("contactPhone")
    val contactPhone: String? = null,
    @SerializedName("status")
    val status: String,
    @SerializedName("statusNote")
    val statusNote: String? = null,
    @SerializedName("createdAt")
    val createdAt: String
)

