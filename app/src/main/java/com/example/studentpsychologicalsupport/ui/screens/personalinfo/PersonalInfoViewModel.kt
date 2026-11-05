package com.example.studentpsychologicalsupport.ui.screens.personalinfo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
 * ViewModel quản lý màn hình Thông tin cá nhân (Màn 7.1 personalinfo).
 * Phân quyền: Chỉ cho phép vai trò [UserRole.STUDENT].
 */
class PersonalInfoViewModel(
    private val repository: SettingsRepository = RemoteSettingsRepository(),
    private val userRole: UserRole = UserRole.STUDENT,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Main
) : ViewModel() {

    private val _uiState = MutableStateFlow(PersonalInfoUiState(isLoading = true))
    val uiState: StateFlow<PersonalInfoUiState> = _uiState.asStateFlow()

    init {
        loadPersonalDetails()
    }

    fun loadPersonalDetails() {
        if (userRole != UserRole.STUDENT) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    isAccessDenied = true,
                    errorMessage = "Chỉ sinh viên mới có quyền xem thông tin cá nhân."
                )
            }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch(dispatcher) {
            val result = repository.getPersonalDetails(userRole)
            if (result.isSuccess) {
                val data = result.getOrNull()
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        details = data,
                        phoneInput = data?.phone.orEmpty(),
                        personalEmailInput = data?.personalEmail.orEmpty(),
                        addressInput = data?.address.orEmpty(),
                        errorMessage = null
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = result.exceptionOrNull()?.message ?: "Lỗi khi tải thông tin cá nhân."
                    )
                }
            }
        }
    }

    fun onPhoneChanged(newPhone: String) {
        _uiState.update { it.copy(phoneInput = newPhone, phoneError = null) }
    }

    fun onPersonalEmailChanged(newEmail: String) {
        _uiState.update { it.copy(personalEmailInput = newEmail) }
    }

    fun onAddressChanged(newAddress: String) {
        _uiState.update { it.copy(addressInput = newAddress) }
    }

    fun setEditing(isEditing: Boolean) {
        _uiState.update {
            if (isEditing) {
                it.copy(
                    isEditing = true,
                    isEditingPhone = true,
                    phoneError = null
                )
            } else {
                it.copy(
                    isEditing = false,
                    isEditingPhone = false,
                    phoneInput = it.details?.phone.orEmpty(),
                    personalEmailInput = it.details?.personalEmail.orEmpty(),
                    addressInput = it.details?.address.orEmpty(),
                    phoneError = null
                )
            }
        }
    }

    fun setEditingPhone(isEditing: Boolean) {
        setEditing(isEditing)
    }

    fun saveChanges() {
        val current = _uiState.value
        val phoneToSave = current.phoneInput.trim()

        if (phoneToSave.length < 9) {
            _uiState.update { it.copy(phoneError = "Vui lòng nhập số điện thoại hợp lệ (tối thiểu 9 số).") }
            return
        }

        _uiState.update { it.copy(isSaving = true, errorMessage = null, phoneError = null) }
        viewModelScope.launch(dispatcher) {
            val result = repository.updatePersonalDetails(
                phone = phoneToSave,
                personalEmail = current.personalEmailInput.trim(),
                address = current.addressInput.trim(),
                role = userRole
            )
            if (result.isSuccess) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        isEditing = false,
                        isEditingPhone = false,
                        details = it.details?.copy(
                            phone = phoneToSave,
                            personalEmail = current.personalEmailInput.trim(),
                            address = current.addressInput.trim()
                        ),
                        successMessage = "Đã cập nhật thông tin cá nhân thành công."
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = result.exceptionOrNull()?.message ?: "Không thể cập nhật thông tin cá nhân."
                    )
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
