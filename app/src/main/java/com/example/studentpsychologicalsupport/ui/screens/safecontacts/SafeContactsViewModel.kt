package com.example.studentpsychologicalsupport.ui.screens.safecontacts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentpsychologicalsupport.data.repository.RemoteSafeContactRepository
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
 * ViewModel quản lý logic màn hình Người liên hệ an toàn (Screen 5.1).
 * Vai trò bắt buộc: [UserRole.STUDENT].
 */
class SafeContactsViewModel(
    private val repository: SafeContactRepository = RemoteSafeContactRepository(),
    private val userRole: UserRole = UserRole.STUDENT,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _uiState = MutableStateFlow(SafeContactsUiState(isLoading = true))
    val uiState: StateFlow<SafeContactsUiState> = _uiState.asStateFlow()

    init {
        loadContacts()
    }

    fun loadContacts() {
        if (userRole != UserRole.STUDENT) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    isAccessDenied = true,
                    errorMessage = "Bạn không có quyền truy cập chức năng này theo vai trò hiện tại."
                )
            }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch(dispatcher) {
            val result = repository.getSafeContacts(userRole)
            if (result.isSuccess) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        contacts = result.getOrDefault(emptyList()),
                        errorMessage = null
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = result.exceptionOrNull()?.message ?: "Không thể tải danh sách người liên hệ."
                    )
                }
            }
        }
    }

    fun toggleSosPermission(contactId: String, allow: Boolean) {
        viewModelScope.launch(dispatcher) {
            val result = repository.toggleSosPermission(contactId, allow, userRole)
            if (result.isSuccess) {
                loadContacts()
            } else {
                _uiState.update {
                    it.copy(errorMessage = result.exceptionOrNull()?.message ?: "Cập nhật quyền thất bại.")
                }
            }
        }
    }

    fun resendInvite(contactId: String) {
        viewModelScope.launch(dispatcher) {
            val result = repository.issueInvitationCode(contactId, userRole)
            if (result.isSuccess) {
                val code = result.getOrNull()
                _uiState.update {
                    if (code != null) it.copy(issuedCode = code)
                    else it.copy(userMessage = "Đã gửi lại lời mời thành công.")
                }
            } else {
                _uiState.update {
                    it.copy(errorMessage = result.exceptionOrNull()?.message ?: "Gửi lại lời mời thất bại.")
                }
            }
        }
    }

    fun dismissIssuedCode() {
        _uiState.update { it.copy(issuedCode = null) }
    }

    fun dismissUserMessage() {
        _uiState.update { it.copy(userMessage = null, errorMessage = null) }
    }
}
