package com.example.studentpsychologicalsupport.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * DTO nhận thông tin phản hồi sau khi kích hoạt SOS (khớp với SE1-69 SosResponse).
 */
data class SosResponseDto(
    @SerializedName("requestId")
    val requestId: Int? = null,

    @SerializedName("requestCode")
    val requestCode: String? = null,

    @SerializedName("status")
    val status: String? = null,

    @SerializedName("source")
    val source: String? = null,

    @SerializedName("latitude")
    val latitude: Double? = null,

    @SerializedName("longitude")
    val longitude: Double? = null,

    @SerializedName("triggeredAt")
    val triggeredAt: String? = null,

    @SerializedName("createdAt")
    val createdAt: String? = null,

    @SerializedName("primaryContactName")
    val primaryContactName: String? = null,

    @SerializedName("primaryContactPhone")
    val primaryContactPhone: String? = null,

    @SerializedName("contactResponded")
    val contactResponded: Boolean? = null,

    @SerializedName("outOfHours")
    val outOfHours: Boolean? = null,

    /** Đã có chuyên viên phụ trách. Null khi BE cũ chưa trả trường này. */
    @SerializedName("acknowledged")
    val acknowledged: Boolean? = null,

    /** Trạng thái giao cảnh báo tới liên hệ chính: PENDING/DELIVERED/FAILED/CANCELLED; null nếu chưa gửi hoặc BE cũ. */
    @SerializedName("primaryContactDelivery")
    val primaryContactDelivery: String? = null,

    @SerializedName("nextServiceWindow")
    val nextServiceWindow: String? = null,

    @SerializedName("serviceHoursDisplay")
    val serviceHoursDisplay: String? = null,

    @SerializedName("misclickReported")
    val misclickReported: Boolean? = null
)
