package com.example.studentpsychologicalsupport.ui.screens.dataprivacy

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentpsychologicalsupport.data.local.RegistrationDraft
import com.example.studentpsychologicalsupport.data.local.SessionManager
import com.example.studentpsychologicalsupport.data.remote.NetworkModule
import com.example.studentpsychologicalsupport.data.remote.api.GrantConsentRequestDto
import com.example.studentpsychologicalsupport.data.remote.api.StudentConsentApiService
import com.example.studentpsychologicalsupport.domain.model.ConsentScopes
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * ViewModel quản lý trạng thái đồng ý điều khoản dữ liệu (Data Privacy).
 * Tuân thủ AGENTS.md mục 3: Không chứa Compose, Context, hoặc View.
 */
class DataPrivacyViewModel(
    private val consentApiService: StudentConsentApiService = NetworkModule.studentConsentApiService,
    private val explicitSessionManager: SessionManager? = null,
    private val mainDispatcher: CoroutineDispatcher = Dispatchers.Main.immediate,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {
    private val _uiState = MutableStateFlow(DataPrivacyUiState())
    val uiState: StateFlow<DataPrivacyUiState> = _uiState.asStateFlow()

    private val currentSessionManager: SessionManager?
        get() = explicitSessionManager ?: SessionManager.getInstanceOrNull()

    init {
        if (!RegistrationDraft.isActive && currentSessionManager?.isLoggedIn() == true) {
            loadExistingConsents()
        } else if (RegistrationDraft.isActive && RegistrationDraft.consentScopes.isNotEmpty()) {
            _uiState.update { it.copy(grantedScopes = RegistrationDraft.consentScopes) }
        }
    }

    fun loadExistingConsents() {
        val token = currentSessionManager?.getAccessToken()
        if (token.isNullOrBlank()) return
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch(mainDispatcher) {
            try {
                val resp = withContext(ioDispatcher) {
                    consentApiService.getConsents("Bearer $token")
                }
                if (resp.isSuccessful && resp.body()?.data != null) {
                    val granted = resp.body()!!.data!!
                        .filter { it.granted }
                        .map { it.scope }
                        .toSet()
                    _uiState.update { it.copy(isLoading = false, grantedScopes = granted) }
                } else {
                    _uiState.update { it.copy(isLoading = false) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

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
        if (RegistrationDraft.isActive) {
            RegistrationDraft.consentScopes = granted
            _uiState.update { it.copy(isSuccess = true) }
            onSuccess()
            return
        }
        // Đã đăng nhập (mở từ tab Cá nhân): đồng bộ chấp thuận qua POST /api/v1/students/me/consents
        val token = currentSessionManager?.getAccessToken()
        if (token.isNullOrBlank()) {
            _uiState.update { it.copy(isSuccess = true) }
            onSuccess()
            return
        }
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch(mainDispatcher) {
            try {
                val resp = withContext(ioDispatcher) {
                    consentApiService.grantConsents(
                        authorization = "Bearer $token",
                        request = GrantConsentRequestDto(scopes = granted.sorted(), policyVersion = "v1.0")
                    )
                }
                if (resp.isSuccessful) {
                    _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                    onSuccess()
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Không thể lưu chấp thuận dữ liệu (${resp.code()})."
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Không thể kết nối máy chủ để lưu chấp thuận dữ liệu."
                    )
                }
            }
        }
    }
}
