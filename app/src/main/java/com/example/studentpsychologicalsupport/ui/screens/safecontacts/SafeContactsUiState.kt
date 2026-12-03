package com.example.studentpsychologicalsupport.ui.screens.safecontacts

import com.example.studentpsychologicalsupport.domain.model.InvitationCode
import com.example.studentpsychologicalsupport.domain.model.SafeContact

/**
 * Trạng thái giao diện màn hình Người liên hệ an toàn (Screen 5.1).
 * Vai trò: [UserRole.STUDENT].
 */
data class SafeContactsUiState(
    val isLoading: Boolean = false,
    val isAccessDenied: Boolean = false,
    val contacts: List<SafeContact> = emptyList(),
    val errorMessage: String? = null,
    val userMessage: String? = null,
    /** Mã lời mời mới vừa tạo cho một lời mời đang chờ */
    val issuedCode: InvitationCode? = null
) {
    val canAddMore: Boolean get() = contacts.size < 2
    val primaryContact: SafeContact? get() = contacts.find { it.isPrimary }
    val backupContact: SafeContact? get() = contacts.find { !it.isPrimary }
}
