package com.example.studentpsychologicalsupport.ui.screens.personalinfo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentpsychologicalsupport.data.local.SessionManager
import com.example.studentpsychologicalsupport.data.repository.RemoteAuthRepository
import com.example.studentpsychologicalsupport.data.repository.RemoteSettingsRepository
import com.example.studentpsychologicalsupport.domain.model.UserRole
import com.example.studentpsychologicalsupport.domain.repository.AuthRepository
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
    private val dispatcher: CoroutineDispatcher = Dispatchers.Main,
    private val authRepository: AuthRepository = RemoteAuthRepository()
) : ViewModel() {

    companion object {
        // Đúng 10 chữ số, bắt đầu bằng 03, 05, 07, 08, 09 hoặc chuẩn quốc tế +84
        private val VIETNAM_PHONE_REGEX = Regex("^(0|\\+84)(3|5|7|8|9)[0-9]{8}$")
        // Chuẩn RFC email quốc tế
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,64}$")
    }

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
                if (data != null) {
                    SessionManager.getInstanceOrNull()?.updateAvatarUrl(data.avatarUrl)
                }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        details = data,
                        avatarUrl = data?.avatarUrl ?: SessionManager.getInstanceOrNull()?.getSession()?.avatarUrl,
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
        _uiState.update { it.copy(personalEmailInput = newEmail, personalEmailError = null) }
    }

    fun onAddressChanged(newAddress: String) {
        _uiState.update { it.copy(addressInput = newAddress, addressError = null) }
    }

    fun setEditing(isEditing: Boolean) {
        _uiState.update {
            if (isEditing) {
                it.copy(
                    isEditing = true,
                    isEditingPhone = true,
                    phoneError = null,
                    personalEmailError = null,
                    addressError = null
                )
            } else {
                it.copy(
                    isEditing = false,
                    isEditingPhone = false,
                    phoneInput = it.details?.phone.orEmpty(),
                    personalEmailInput = it.details?.personalEmail.orEmpty(),
                    addressInput = it.details?.address.orEmpty(),
                    phoneError = null,
                    personalEmailError = null,
                    addressError = null
                )
            }
        }
    }

    fun setEditingPhone(isEditing: Boolean) {
        setEditing(isEditing)
    }

    fun saveChanges() {
        val current = _uiState.value
        val rawPhone = current.phoneInput.trim().replace(" ", "").replace("-", "")
        val rawEmail = current.personalEmailInput.trim()
        val rawAddress = current.addressInput.trim()

        var hasError = false
        var phoneErr: String? = null
        var emailErr: String? = null
        var addressErr: String? = null

        // 1. Kiểm tra Số điện thoại (chỉ chấp nhận số di động Việt Nam đúng 10 chữ số)
        if (rawPhone.isEmpty()) {
            phoneErr = "Vui lòng nhập số điện thoại di động."
            hasError = true
        } else if (!VIETNAM_PHONE_REGEX.matches(rawPhone)) {
            phoneErr = "Số điện thoại không hợp lệ (phải gồm 10 chữ số, đầu 03, 05, 07, 08, 09)."
            hasError = true
        }

        // 2. Kiểm tra Email cá nhân (nếu có nhập thì phải đúng cú pháp email)
        if (rawEmail.isNotEmpty() && !EMAIL_REGEX.matches(rawEmail)) {
            emailErr = "Email không đúng định dạng (ví dụ: name@gmail.com)."
            hasError = true
        }

        // 3. Kiểm tra Địa chỉ nơi ở
        if (rawAddress.isNotEmpty() && rawAddress.length < 5) {
            addressErr = "Địa chỉ cư trú phải có tối thiểu 5 ký tự."
            hasError = true
        } else if (rawAddress.length > 500) {
            addressErr = "Địa chỉ cư trú tối đa 500 ký tự."
            hasError = true
        }

        if (hasError) {
            _uiState.update {
                it.copy(
                    phoneError = phoneErr,
                    personalEmailError = emailErr,
                    addressError = addressErr
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                isSaving = true,
                errorMessage = null,
                phoneError = null,
                personalEmailError = null,
                addressError = null
            )
        }
        viewModelScope.launch(dispatcher) {
            val result = repository.updatePersonalDetails(
                phone = rawPhone,
                personalEmail = rawEmail,
                address = rawAddress,
                role = userRole
            )
            if (result.isSuccess) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        isEditing = false,
                        isEditingPhone = false,
                        details = it.details?.copy(
                            phone = rawPhone,
                            personalEmail = rawEmail,
                            address = rawAddress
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

    fun uploadAvatar(bytes: ByteArray, mimeType: String) {
        if (bytes.isEmpty() || _uiState.value.isUploadingAvatar) return
        if (bytes.size > 5 * 1024 * 1024) {
            _uiState.update { it.copy(errorMessage = "Ảnh đại diện không được vượt quá 5MB.") }
            return
        }
        val ext = if (mimeType.contains("png", ignoreCase = true)) "png" else "jpg"
        _uiState.update { it.copy(isUploadingAvatar = true, errorMessage = null) }
        viewModelScope.launch(dispatcher) {
            authRepository.uploadAvatar(bytes, mimeType, "avatar.$ext")
                .onSuccess { newUrl ->
                    _uiState.update {
                        it.copy(
                            isUploadingAvatar = false,
                            avatarUrl = newUrl,
                            details = it.details?.copy(avatarUrl = newUrl),
                            successMessage = "Đã cập nhật ảnh đại diện."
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
        _uiState.update { it.copy(isUploadingAvatar = true, errorMessage = null) }
        viewModelScope.launch(dispatcher) {
            authRepository.deleteAvatar()
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isUploadingAvatar = false,
                            avatarUrl = null,
                            details = it.details?.copy(avatarUrl = null),
                            successMessage = "Đã xóa ảnh đại diện."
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

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
