package com.example.studentpsychologicalsupport.ui.screens.addcontact

import com.example.studentpsychologicalsupport.domain.model.InvitationCode

/**
 * Trạng thái giao diện màn hình Thêm người liên hệ (Screen 5.2).
 * Vai trò: [UserRole.STUDENT].
 */
data class AddContactUiState(
    val name: String = "",
    val relationship: String = "Cha",
    val phoneNumber: String = "",
    val isPrimary: Boolean = false,
    val allowSosAlert: Boolean = true,
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val isAccessDenied: Boolean = false,
    val errorMessage: String? = null,
    /** Mã lời mời vừa tạo: hiện hộp thoại trước khi quay về danh sách */
    val issuedCode: InvitationCode? = null
) {
    val isFormValid: Boolean get() = name.trim().isNotEmpty() && phoneNumber.trim().length >= 9
}
