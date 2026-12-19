package com.example.studentpsychologicalsupport.ui.screens.personalinfo

import com.example.studentpsychologicalsupport.domain.model.StudentPersonalDetails

/**
 * Trạng thái UI cho màn hình Thông tin cá nhân (Màn 7.1 personalinfo).
 */
data class PersonalInfoUiState(
    val isLoading: Boolean = false,
    val details: StudentPersonalDetails? = null,
    val isEditing: Boolean = false,
    val isEditingPhone: Boolean = false,
    val phoneInput: String = "",
    val personalEmailInput: String = "",
    val addressInput: String = "",
    val phoneError: String? = null,
    val personalEmailError: String? = null,
    val addressError: String? = null,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isAccessDenied: Boolean = false,
    val avatarUrl: String? = null,
    val isUploadingAvatar: Boolean = false
)
