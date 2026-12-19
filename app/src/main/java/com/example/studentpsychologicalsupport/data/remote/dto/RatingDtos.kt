package com.example.studentpsychologicalsupport.data.remote.dto

import com.google.gson.annotations.SerializedName

data class SubmitRatingRequestDto(
    @SerializedName("targetType")
    val targetType: String,

    @SerializedName("targetId")
    val targetId: Int,

    @SerializedName("stars")
    val stars: Int,

    @SerializedName("comment")
    val comment: String? = null
)

data class RatingItemResponseDto(
    @SerializedName("ratingId")
    val ratingId: Int? = null,

    @SerializedName("studentId")
    val studentId: Int? = null,

    @SerializedName("studentName")
    val studentName: String? = null,

    @SerializedName("studentCode")
    val studentCode: String? = null,

    @SerializedName("studentAvatarUrl")
    val studentAvatarUrl: String? = null,

    @SerializedName("counselorId")
    val counselorId: Int? = null,

    @SerializedName("counselorName")
    val counselorName: String? = null,

    @SerializedName("targetType")
    val targetType: String? = null,

    @SerializedName("targetId")
    val targetId: Int? = null,

    @SerializedName("stars")
    val stars: Int? = null,

    @SerializedName("comment")
    val comment: String? = null,

    @SerializedName("createdAt")
    val createdAt: String? = null
)

data class AvatarUploadResponseDto(
    @SerializedName("avatarUrl")
    val avatarUrl: String? = null
)
