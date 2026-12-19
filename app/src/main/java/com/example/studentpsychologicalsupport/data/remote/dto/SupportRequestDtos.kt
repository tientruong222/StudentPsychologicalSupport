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
    @SerializedName("source")
    val source: String? = null,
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
    @SerializedName("assignedCounselorId")
    val assignedCounselorId: Int? = null,
    @SerializedName("assignedCounselorName")
    val assignedCounselorName: String? = null,
    @SerializedName("resolutionNote")
    val resolutionNote: String? = null,
    @SerializedName("closedAt")
    val closedAt: String? = null,
    @SerializedName("isFalseSos")
    val isFalseSos: Boolean? = null,
    @SerializedName("canRate")
    val canRate: Boolean? = null,
    @SerializedName("myRatingStars")
    val myRatingStars: Int? = null,
    @SerializedName("myRatingComment")
    val myRatingComment: String? = null,
    @SerializedName("createdAt")
    val createdAt: String? = null
)
