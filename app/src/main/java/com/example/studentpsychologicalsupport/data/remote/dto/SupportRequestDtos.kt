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
    val requestId: Int? = null,
    @SerializedName("requestCode")
    val requestCode: String? = null,
    @SerializedName("issueGroup")
    val issueGroup: String? = null,
    @SerializedName("description")
    val description: String? = null,
    @SerializedName("contactPhone")
    val contactPhone: String? = null,
    @SerializedName("status")
    val status: String? = null,
    @SerializedName("statusNote")
    val statusNote: String? = null,
    @SerializedName("createdAt")
    val createdAt: String? = null
)
