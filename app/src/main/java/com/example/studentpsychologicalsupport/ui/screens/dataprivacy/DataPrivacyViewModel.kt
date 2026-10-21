package com.example.studentpsychologicalsupport.ui.screens.dataprivacy

import androidx.lifecycle.ViewModel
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

    fun onSaveRecordsConsentChange(checked: Boolean) {
        _uiState.update { it.copy(saveRecordsConsent = checked) }
    }

    fun onCounselorViewSurveysConsentChange(checked: Boolean) {
        _uiState.update { it.copy(counselorViewSurveysConsent = checked) }
    }

    fun onEmergencyAlertsConsentChange(checked: Boolean) {
        _uiState.update { it.copy(emergencyAlertsConsent = checked) }
    }

    fun confirmConsent(onSuccess: () -> Unit) {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        // Giai đoạn Fake-first: lưu tùy chọn thành công và điều hướng
        _uiState.update { it.copy(isLoading = false, isSuccess = true) }
        onSuccess()
    }
}
