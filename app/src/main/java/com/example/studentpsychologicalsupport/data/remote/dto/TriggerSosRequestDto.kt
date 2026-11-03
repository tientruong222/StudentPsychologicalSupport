package com.example.studentpsychologicalsupport.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * DTO gửi tín hiệu SOS lên Backend (khớp với SE1-69 TriggerSosRequest).
 */
data class TriggerSosRequestDto(
    @SerializedName("idempotencyKey")
    val idempotencyKey: String,

    @SerializedName("latitude")
    val latitude: Double? = null,

    @SerializedName("longitude")
    val longitude: Double? = null,

    @SerializedName("triggeredAt")
    val triggeredAt: String? = null
)
