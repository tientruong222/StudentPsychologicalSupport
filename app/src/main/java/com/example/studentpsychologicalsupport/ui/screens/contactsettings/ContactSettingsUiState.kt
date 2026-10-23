package com.example.studentpsychologicalsupport.ui.screens.contactsettings

import com.example.studentpsychologicalsupport.domain.model.ContactPermissionSettings

/**
 * Trạng thái UI cho màn hình Cài đặt người liên hệ an toàn (Màn 7.3 contactsettings).
 */
data class ContactSettingsUiState(
    val isLoading: Boolean = false,
    val contactSettings: ContactPermissionSettings? = null,
    val allowSosAlert: Boolean = true,
    val allowCounselorCall: Boolean = true,
    val allowEmergencyLocation: Boolean = true,
    val isSaving: Boolean = false,
    val showUnlinkConfirmDialog: Boolean = false,
    val isUnlinking: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isUnlinked: Boolean = false,
    val isAccessDenied: Boolean = false
)
