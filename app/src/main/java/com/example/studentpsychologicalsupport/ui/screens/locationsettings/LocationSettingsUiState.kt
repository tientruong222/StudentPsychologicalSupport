package com.example.studentpsychologicalsupport.ui.screens.locationsettings

import com.example.studentpsychologicalsupport.domain.model.LocationPrivacyMode
import com.example.studentpsychologicalsupport.domain.model.LocationPrivacySettings

/**
 * Trạng thái UI cho màn hình Cài đặt quyền chia sẻ vị trí khẩn cấp (Màn 7.4 locationsettings).
 */
data class LocationSettingsUiState(
    val isLoading: Boolean = false,
    val isGpsMasterEnabled: Boolean = true,
    val selectedPrivacyMode: LocationPrivacyMode = LocationPrivacyMode.SOS_ONLY,
    val isSaving: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isAccessDenied: Boolean = false
)
