package com.example.studentpsychologicalsupport.ui.screens.locationsettings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentpsychologicalsupport.data.repository.RemoteSettingsRepository
import com.example.studentpsychologicalsupport.domain.model.LocationPrivacyMode
import com.example.studentpsychologicalsupport.domain.model.LocationPrivacySettings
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
 * ViewModel xử lý màn hình Cài đặt quyền chia sẻ vị trí khẩn cấp (Màn 7.4 locationsettings).
 * Vai trò bắt buộc: [UserRole.STUDENT].
 */
class LocationSettingsViewModel(
    private val repository: SettingsRepository = RemoteSettingsRepository(),
    private val userRole: UserRole = UserRole.STUDENT,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Main
) : ViewModel() {

    private val _uiState = MutableStateFlow(LocationSettingsUiState(isLoading = true))
    val uiState: StateFlow<LocationSettingsUiState> = _uiState.asStateFlow()

    init {
        loadSettings()
    }

    fun loadSettings() {
        if (userRole != UserRole.STUDENT) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    isAccessDenied = true,
                    errorMessage = "Chỉ sinh viên mới có quyền cài đặt chia sẻ vị trí."
                )
            }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch(dispatcher) {
            val result = repository.getLocationPrivacySettings(userRole)
            if (result.isSuccess) {
                val data = result.getOrNull()
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isGpsMasterEnabled = data?.isGpsMasterEnabled ?: true,
                        selectedPrivacyMode = data?.privacyMode ?: LocationPrivacyMode.SOS_ONLY,
                        errorMessage = null
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = result.exceptionOrNull()?.message ?: "Lỗi khi tải cài đặt vị trí."
                    )
                }
            }
        }
    }

    fun onGpsMasterToggle(enabled: Boolean) {
        _uiState.update { it.copy(isGpsMasterEnabled = enabled) }
    }

    fun onPrivacyModeSelected(mode: LocationPrivacyMode) {
        if (_uiState.value.isGpsMasterEnabled) {
            _uiState.update { it.copy(selectedPrivacyMode = mode) }
        }
    }

    fun saveSettings() {
        if (userRole != UserRole.STUDENT) {
            _uiState.update {
                it.copy(isAccessDenied = true, errorMessage = "Chỉ sinh viên mới có quyền lưu cài đặt vị trí.")
            }
            return
        }

        val current = _uiState.value
        _uiState.update { it.copy(isSaving = true, errorMessage = null) }

        viewModelScope.launch(dispatcher) {
            val settings = LocationPrivacySettings(
                isGpsMasterEnabled = current.isGpsMasterEnabled,
                privacyMode = current.selectedPrivacyMode
            )
            val result = repository.saveLocationPrivacySettings(settings, userRole)
            if (result.isSuccess) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        isSuccess = true,
                        successMessage = "Đã cập nhật bảo mật GPS thành công."
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = result.exceptionOrNull()?.message ?: "Không thể lưu cài đặt vị trí."
                    )
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
