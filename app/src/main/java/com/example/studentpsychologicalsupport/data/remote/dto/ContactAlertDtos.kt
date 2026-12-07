package com.example.studentpsychologicalsupport.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ContactAlertsListResponseDto(
    @SerializedName("linkedStudents")
    val linkedStudents: List<LinkedStudentSummaryDto> = emptyList(),

    @SerializedName("activeAlerts")
    val activeAlerts: List<ContactAlertSummaryDto> = emptyList(),

    @SerializedName("pastAlerts")
    val pastAlerts: List<ContactAlertSummaryDto> = emptyList(),

    @SerializedName("page")
    val page: Int = 0,

    @SerializedName("size")
    val size: Int = 20,

    @SerializedName("totalElements")
    val totalElements: Long = 0
)

data class LinkedStudentSummaryDto(
    @SerializedName("contactId")
    val contactId: Int,

    @SerializedName("studentId")
    val studentId: Int,

    @SerializedName("studentFullName")
    val studentFullName: String,

    @SerializedName("relationship")
    val relationship: String? = null,

    @SerializedName("priority")
    val priority: Int = 1,

    @SerializedName("isVerified")
    val isVerified: Boolean? = null,

    @SerializedName("alertPermission")
    val alertPermission: Boolean? = null
)

data class ContactAlertSummaryDto(
    @SerializedName("alertId")
    val alertId: Int,

    @SerializedName("requestCode")
    val requestCode: String,

    @SerializedName("studentName")
    val studentName: String,

    @SerializedName("triggeredAt")
    val triggeredAt: String? = null,

    @SerializedName("sentAt")
    val sentAt: String? = null,

    @SerializedName("deliveryStatus")
    val deliveryStatus: String? = null,

    @SerializedName("closed")
    val isClosed: Boolean = false,

    @SerializedName("noResponse")
    val isNoResponse: Boolean = false,

    @SerializedName("recipientAck")
    val recipientAck: String? = null,

    @SerializedName("canHelp")
    val canHelp: Boolean? = null,

    @SerializedName("statusText")
    val statusText: String? = null
)

data class ContactAlertDetailDto(
    @SerializedName("alertId")
    val alertId: Int,

    @SerializedName("requestCode")
    val requestCode: String,

    @SerializedName("studentName")
    val studentName: String,

    @SerializedName("counselorInCharge")
    val counselorInCharge: String? = null,

    @SerializedName("counselorPhone")
    val counselorPhone: String? = null,

    @SerializedName("phoneSource")
    val phoneSource: String? = null,

    @SerializedName("counselorAssigned")
    val counselorAssigned: Boolean = false,

    @SerializedName("falseSos")
    val falseSos: Boolean = false,

    @SerializedName("triggeredAt")
    val triggeredAt: String? = null,

    @SerializedName("sentAt")
    val sentAt: String? = null,

    @SerializedName("deliveryStatus")
    val deliveryStatus: String? = null,

    @SerializedName("closed")
    val isClosed: Boolean = false,

    @SerializedName("noResponse")
    val isNoResponse: Boolean = false,

    @SerializedName("recipientAck")
    val recipientAck: String? = null,

    @SerializedName("canHelp")
    val canHelp: Boolean? = null,

    @SerializedName("statusText")
    val statusText: String? = null,

    @SerializedName("latitude")
    val latitude: Double? = null,

    @SerializedName("longitude")
    val longitude: Double? = null
)

data class RespondAlertRequestDto(
    @SerializedName("action")
    val action: String
)
