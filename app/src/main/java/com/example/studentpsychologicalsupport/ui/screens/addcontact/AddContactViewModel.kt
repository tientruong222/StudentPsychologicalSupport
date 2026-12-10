package com.example.studentpsychologicalsupport.ui.screens.addcontact

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentpsychologicalsupport.data.repository.RemoteSafeContactRepository
import com.example.studentpsychologicalsupport.domain.model.ContactInviteRequest
import com.example.studentpsychologicalsupport.domain.model.UserRole
import com.example.studentpsychologicalsupport.domain.repository.SafeContactRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel quản lý logic thêm người liên hệ (Screen 5.2).
 * Vai trò bắt buộc: [UserRole.STUDENT].
 */
class AddContactViewModel(
    private val repository: SafeContactRepository = RemoteSafeContactRepository(),
    private val userRole: UserRole = UserRole.STUDENT,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddContactUiState())
    val uiState: StateFlow<AddContactUiState> = _uiState.asStateFlow()

    private var priorityTouched = false

    init {
        if (userRole != UserRole.STUDENT) {
            _uiState.update {
                it.copy(
                    isAccessDenied = true,
                    errorMessage = "Bạn không có quyền truy cập chức năng này theo vai trò hiện tại."
                )
            }
        } else {
            // Chưa có liên hệ chính thì mặc định chọn "Liên hệ chính" cho người được thêm
            viewModelScope.launch(dispatcher) {
                repository.getSafeContacts(userRole).onSuccess { contacts ->
                    if (!priorityTouched && contacts.none { it.isPrimary }) {
                        _uiState.update { it.copy(isPrimary = true) }
                    }
                }
            }
        }
    }

    fun onNameChange(name: String) {
        _uiState.update { it.copy(name = name, errorMessage = null) }
    }

    fun onRelationshipChange(relationship: String) {
        _uiState.update { it.copy(relationship = relationship) }
    }

    fun onPhoneChange(phone: String) {
        _uiState.update { it.copy(phoneNumber = phone, errorMessage = null) }
    }

    fun onPriorityChange(isPrimary: Boolean) {
        priorityTouched = true
        _uiState.update { it.copy(isPrimary = isPrimary) }
    }

    fun onAllowSosChange(allow: Boolean) {
        _uiState.update { it.copy(allowSosAlert = allow) }
    }

    fun submitInvite() {
        val state = _uiState.value
        if (state.isAccessDenied) return

        if (state.name.trim().isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Vui lòng nhập họ tên người liên hệ.") }
            return
        }
        if (state.phoneNumber.trim().length < 9) {
            _uiState.update { it.copy(errorMessage = "Vui lòng nhập số điện thoại hợp lệ.") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch(dispatcher) {
            val req = ContactInviteRequest(
                name = state.name.trim(),
                relationship = state.relationship,
                phoneNumber = state.phoneNumber.trim(),
                isPrimary = state.isPrimary,
                allowSosAlert = state.allowSosAlert
            )
            val result = repository.addContact(req, userRole)
            if (result.isSuccess) {
                val code = result.getOrNull()?.invitationCode
                _uiState.update {
                    // Có mã thì giữ màn hình để sinh viên ghi lại mã, đóng hộp thoại mới quay về
                    if (code != null) it.copy(isLoading = false, issuedCode = code)
                    else it.copy(isLoading = false, isSuccess = true)
                }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = result.exceptionOrNull()?.message ?: "Thêm người liên hệ thất bại."
                    )
                }
            }
        }
    }

    fun dismissIssuedCode() {
        _uiState.update { it.copy(issuedCode = null, isSuccess = true) }
    }
}
