package com.example.studentpsychologicalsupport.ui.screens.dataprivacy

import androidx.lifecycle.ViewModel
import com.example.studentpsychologicalsupport.data.local.RegistrationDraft
import com.example.studentpsychologicalsupport.domain.model.ConsentScopes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * ViewModel quản lý trạng thái đồng ý điều khoản dữ liệu (Data Privacy).
 * Tuân thủ AGENTS.md mục 3: Không chứa Compose, Context, hoặc View.
 */
class DataPrivacyViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(DataPrivacyUiState())
    val uiState: StateFlow<DataPrivacyUiState> = _uiState.asStateFlow()

    fun onConsentChange(scope: String, checked: Boolean) {
        _uiState.update {
            it.copy(
                grantedScopes = if (checked) it.grantedScopes + scope else it.grantedScopes - scope,
                errorMessage = null
            )
        }
    }

    fun confirmConsent(onSuccess: () -> Unit) {
        val granted = _uiState.value.grantedScopes
        if (!granted.containsAll(ConsentScopes.ALL)) {
            _uiState.update { it.copy(errorMessage = "Vui lòng đồng ý đủ 4 mục để kích hoạt tài khoản.") }
            return
        }
        // Đang đăng ký: lưu lựa chọn, gửi lên máy chủ cùng mã OTP ở bước sau (Backend chỉ kích hoạt khi đủ 4 phạm vi)
        // shortcut: mở từ hồ sơ cá nhân (đã đăng nhập) thì chưa gọi POST /api/v1/students/me/consents; nối API khi làm màn quản lý chấp thuận
        if (RegistrationDraft.isActive) {
            RegistrationDraft.consentScopes = granted
        }
        _uiState.update { it.copy(isSuccess = true) }
        onSuccess()
    }
}
