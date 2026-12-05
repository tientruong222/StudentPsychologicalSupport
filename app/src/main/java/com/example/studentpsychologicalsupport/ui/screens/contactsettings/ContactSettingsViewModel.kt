package com.example.studentpsychologicalsupport.ui.screens.contactsettings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentpsychologicalsupport.data.fake.FakeSettingsRepository
import com.example.studentpsychologicalsupport.data.repository.RemoteSettingsRepository
import com.example.studentpsychologicalsupport.domain.model.UserRole
import com.example.studentpsychologicalsupport.domain.repository.SettingsRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel xử lý màn hình Cài đặt người liên hệ an toàn (Màn 7.3 contactsettings).
 * Vai trò bắt buộc: [UserRole.STUDENT].
 */
class ContactSettingsViewModel(
    private val repository: SettingsRepository = RemoteSettingsRepository(),
    private val userRole: UserRole = UserRole.STUDENT,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Main,
    /** ID người liên hệ được chọn ở màn danh sách; giá trị mặc định chỉ dùng cho dữ liệu mẫu / test */
    private val contactId: String = FakeSettingsRepository.SAMPLE_CONTACT_ID
) : ViewModel() {

    private val _uiState = MutableStateFlow(ContactSettingsUiState(isLoading = true))
    val uiState: StateFlow<ContactSettingsUiState> = _uiState.asStateFlow()

    init {
        loadSettings()
    }

    fun loadSettings(contactId: String = this.contactId) {
        if (userRole != UserRole.STUDENT) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    isAccessDenied = true,
                    errorMessage = "Chỉ sinh viên mới có quyền cài đặt người liên hệ."
                )
            }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch(dispatcher) {
            val result = repository.getContactSettings(contactId, userRole)
            if (result.isSuccess) {
                val data = result.getOrNull()
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        contactSettings = data,
                        allowSosAlert = data?.allowSosAlert ?: true,
                        allowCounselorCall = data?.allowCounselorCall ?: true,
                        allowEmergencyLocation = data?.allowEmergencyLocation ?: true,
                        errorMessage = null
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = result.exceptionOrNull()?.message ?: "Lỗi khi tải cài đặt người liên hệ."
                    )
                }
            }
        }
    }

    fun onAllowSosAlertChanged(value: Boolean) {
        _uiState.update { it.copy(allowSosAlert = value) }
    }

    fun onAllowCounselorCallChanged(value: Boolean) {
        _uiState.update { it.copy(allowCounselorCall = value) }
    }

    fun onAllowEmergencyLocationChanged(value: Boolean) {
        _uiState.update { it.copy(allowEmergencyLocation = value) }
    }

    fun showUnlinkDialog(show: Boolean) {
        _uiState.update { it.copy(showUnlinkConfirmDialog = show) }
    }

    fun saveSettings() {
        if (userRole != UserRole.STUDENT) {
            _uiState.update {
                it.copy(isAccessDenied = true, errorMessage = "Chỉ sinh viên mới có quyền lưu cài đặt.")
            }
            return
        }

        val current = _uiState.value
        val settings = current.contactSettings ?: return

        _uiState.update { it.copy(isSaving = true, errorMessage = null) }
        viewModelScope.launch(dispatcher) {
            val updated = settings.copy(
                allowSosAlert = current.allowSosAlert,
                allowCounselorCall = current.allowCounselorCall,
                allowEmergencyLocation = current.allowEmergencyLocation
            )
            val result = repository.saveContactSettings(updated, userRole)
            if (result.isSuccess) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        contactSettings = updated,
                        successMessage = "Đã lưu thay đổi cài đặt người liên hệ."
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = result.exceptionOrNull()?.message ?: "Không thể lưu cài đặt."
                    )
                }
            }
        }
    }

    fun confirmUnlink() {
        if (userRole != UserRole.STUDENT) {
            _uiState.update {
                it.copy(isAccessDenied = true, errorMessage = "Chỉ sinh viên mới có quyền hủy liên kết.")
            }
            return
        }

        val contactId = _uiState.value.contactSettings?.id ?: this.contactId
        _uiState.update { it.copy(isUnlinking = true, showUnlinkConfirmDialog = false, errorMessage = null) }

        viewModelScope.launch(dispatcher) {
            val result = repository.unlinkContact(contactId, userRole)
            if (result.isSuccess) {
                _uiState.update {
                    it.copy(
                        isUnlinking = false,
                        isUnlinked = true,
                        successMessage = "Đã hủy liên kết vai trò Người liên hệ."
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isUnlinking = false,
                        errorMessage = result.exceptionOrNull()?.message ?: "Không thể hủy liên kết lúc này."
                    )
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
