package com.example.studentpsychologicalsupport.ui.screens.alerts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentpsychologicalsupport.data.local.SessionManager
import com.example.studentpsychologicalsupport.data.repository.RemoteAuthRepository
import com.example.studentpsychologicalsupport.data.repository.RemoteSafeContactRepository
import com.example.studentpsychologicalsupport.domain.model.UserRole
import com.example.studentpsychologicalsupport.domain.repository.AuthRepository
import com.example.studentpsychologicalsupport.domain.repository.SafeContactRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel quản lý danh sách cảnh báo dành cho người liên hệ an toàn (Screen 5.4).
 * Vai trò bắt buộc: [UserRole.CONTACT].
 */
class AlertsViewModel(
    private val repository: SafeContactRepository = RemoteSafeContactRepository(),
    private val userRole: UserRole = UserRole.CONTACT,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val authRepository: AuthRepository = RemoteAuthRepository()
) : ViewModel() {

    private val initialSession = SessionManager.getInstanceOrNull()?.getSession()
    private val _uiState = MutableStateFlow(
        AlertsUiState(
            isLoading = true,
            contactFullName = initialSession?.fullName?.takeIf { it.isNotBlank() } ?: "Người liên hệ",
            avatarUrl = initialSession?.avatarUrl
        )
    )
    val uiState: StateFlow<AlertsUiState> = _uiState.asStateFlow()

    init {
        loadAlerts()
    }

    fun loadAlerts(silent: Boolean = false) {
        val session = SessionManager.getInstanceOrNull()?.getSession()
        if (session != null) {
            _uiState.update {
                it.copy(
                    contactFullName = session.fullName?.takeIf { n -> n.isNotBlank() } ?: it.contactFullName,
                    avatarUrl = session.avatarUrl
                )
            }
        }
        if (userRole != UserRole.CONTACT) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    isAccessDenied = true,
                    errorMessage = "Bạn không có quyền truy cập chức năng này theo vai trò hiện tại."
                )
            }
            return
        }

        if (!silent) {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        }
        viewModelScope.launch(dispatcher) {
            val result = repository.getAlerts(userRole)
            if (result.isSuccess) {
                val data = result.getOrNull()
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        studentName = data?.studentName ?: "",
                        roleTitle = data?.roleTitle ?: "",
                        permissionStatus = data?.permissionStatus ?: "",
                        activeAlerts = data?.activeAlerts ?: emptyList(),
                        pastAlerts = data?.pastAlerts ?: emptyList(),
                        errorMessage = null
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = result.exceptionOrNull()?.message ?: "Không thể tải danh sách cảnh báo."
                    )
                }
            }
        }
    }

    fun uploadAvatar(bytes: ByteArray, mimeType: String) {
        if (bytes.isEmpty() || _uiState.value.isUploadingAvatar) return
        if (bytes.size > 5 * 1024 * 1024) {
            _uiState.update { it.copy(errorMessage = "Ảnh đại diện không được vượt quá 5MB.") }
            return
        }
        val ext = if (mimeType.contains("png", ignoreCase = true)) "png" else "jpg"
        _uiState.update { it.copy(isUploadingAvatar = true, errorMessage = null, avatarMessage = null) }
        viewModelScope.launch(dispatcher) {
            authRepository.uploadAvatar(bytes, mimeType, "avatar.$ext")
                .onSuccess { newUrl ->
                    _uiState.update {
                        it.copy(
                            isUploadingAvatar = false,
                            avatarUrl = newUrl,
                            avatarMessage = "Đã cập nhật ảnh đại diện."
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isUploadingAvatar = false,
                            errorMessage = err.message ?: "Không thể tải lên ảnh đại diện."
                        )
                    }
                }
        }
    }

    fun deleteAvatar() {
        if (_uiState.value.isUploadingAvatar) return
        _uiState.update { it.copy(isUploadingAvatar = true, errorMessage = null, avatarMessage = null) }
        viewModelScope.launch(dispatcher) {
            authRepository.deleteAvatar()
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isUploadingAvatar = false,
                            avatarUrl = null,
                            avatarMessage = "Đã xóa ảnh đại diện."
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isUploadingAvatar = false,
                            errorMessage = err.message ?: "Không thể xóa ảnh đại diện."
                        )
                    }
                }
        }
    }

    fun retry() {
        loadAlerts()
    }
}
