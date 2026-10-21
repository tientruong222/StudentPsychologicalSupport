package com.example.studentpsychologicalsupport.ui.screens.dataprivacy

/**
 * UI State for Data Privacy screen (Quyền sử dụng dữ liệu).
 *
 * Defaults:
 * - [saveRecordsConsent]: true (default agreed in Stitch)
 * - [counselorViewSurveysConsent]: true (default agreed in Stitch)
 * - [emergencyAlertsConsent]: false (can be toggled later after adding contacts)
 */
data class DataPrivacyUiState(
    val saveRecordsConsent: Boolean = true,
    val counselorViewSurveysConsent: Boolean = true,
    val emergencyAlertsConsent: Boolean = false,
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null
)
