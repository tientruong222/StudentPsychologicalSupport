package com.example.studentpsychologicalsupport.ui.screens.verifyotp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentpsychologicalsupport.data.local.PasswordRecoveryDraft
import com.example.studentpsychologicalsupport.data.local.RegistrationDraft
import com.example.studentpsychologicalsupport.data.repository.RemoteAuthRepository
import com.example.studentpsychologicalsupport.domain.repository.AuthRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel quản lý logic và trạng thái màn hình Xác thực OTP (1.5).
 */
class VerifyOtpViewModel(
    private val email: String = "sv.2110482@hcmut.edu.vn",
    private val repository: AuthRepository = RemoteAuthRepository(),
    private val dispatcher: CoroutineDispatcher = Dispatchers.Main,
    private val purpose: OtpPurpose = OtpPurpose.PASSWORD_RECOVERY
) : ViewModel() {

    private val _uiState = MutableStateFlow(VerifyOtpUiState(email = email, remainingSeconds = purpose.validSeconds))
    val uiState: StateFlow<VerifyOtpUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null

    init {
        startCountdownTimer()
    }

    private fun startCountdownTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch(dispatcher) {
            while (_uiState.value.remainingSeconds > 0) {
                delay(1000)
                _uiState.update {
                    if (it.remainingSeconds > 0) {
                        it.copy(remainingSeconds = it.remainingSeconds - 1)
                    } else it
                }
            }
        }
    }

    fun onDigitChange(index: Int, value: String) {
        if (index !in 0..5) return
        val filtered = value.filter { it.isDigit() }
        val newChar = filtered.takeLast(1)

        _uiState.update { current ->
            val updated = current.otpDigits.toMutableList()
            updated[index] = newChar
            current.copy(otpDigits = updated, errorMessage = null)
        }
    }

    fun verifyOtp(onSuccess: (email: String) -> Unit = {}) {
        val current = _uiState.value
        val otpCode = current.otpString

        if (otpCode.length != 6) {
            _uiState.update { it.copy(errorMessage = "Vui lòng nhập đầy đủ 6 chữ số mã OTP.") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch(dispatcher) {
            val result = when (purpose) {
                OtpPurpose.PASSWORD_RECOVERY -> repository.verifyOtp(current.email, otpCode)
                // Đăng ký: gửi mã cùng mật khẩu và 4 phạm vi đã chọn; thành công là tài khoản được kích hoạt + đăng nhập
                OtpPurpose.REGISTRATION -> repository.verifyRegistration(
                    email = current.email,
                    otp = otpCode,
                    password = RegistrationDraft.password.orEmpty(),
                    consentScopes = RegistrationDraft.consentScopes
                ).map { RegistrationDraft.clear(); true }
            }
            if (result.isSuccess && result.getOrDefault(false)) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isVerified = true,
                        errorMessage = null
                    )
                }
                onSuccess(current.email)
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = result.exceptionOrNull()?.message
                            ?: "Mã xác thực không chính xác hoặc đã hết hạn."
                    )
                }
            }
        }
    }

    fun resendOtp() {
        when (purpose) {
            OtpPurpose.REGISTRATION -> resendRegistrationOtp()
            OtpPurpose.PASSWORD_RECOVERY -> resendPasswordRecoveryOtp()
        }
    }

    /** Gửi lại = gọi lại bước 1 đăng ký; Backend giới hạn 60 giây giữa hai lần và trả thông báo nếu gửi quá sớm */
    private fun resendRegistrationOtp() {
        _uiState.update { it.copy(errorMessage = null, infoMessage = null) }
        viewModelScope.launch(dispatcher) {
            val result = repository.register(
                studentCode = RegistrationDraft.studentCode.orEmpty(),
                email = _uiState.value.email
            )
            handleResendResult(
                result = result.map { purpose.validSeconds to "Đã gửi lại mã xác minh mới đến email trường." }
            )
        }
    }

    /** Gửi lại OTP khôi phục mật khẩu từ MSSV đã nhập ở bước trước; tôn trọng cooldown 60s của Backend */
    private fun resendPasswordRecoveryOtp() {
        _uiState.update { it.copy(errorMessage = null, infoMessage = null) }
        val currentEmail = _uiState.value.email
        val studentCode = PasswordRecoveryDraft.studentCode
            ?.takeIf { it.isNotBlank() }
            ?: currentEmail.substringBefore("@")
        viewModelScope.launch(dispatcher) {
            val result = repository.sendPasswordRecoveryOtp(
                studentId = studentCode,
                email = currentEmail
            )
            handleResendResult(
                result = result.map { dispatch ->
                    val ttl = dispatch.ttlSeconds ?: purpose.validSeconds
                    val msg = dispatch.message.ifBlank { "Đã gửi lại mã OTP mới đến email trường." }
                    ttl to msg
                }
            )
        }
    }

    private fun handleResendResult(result: Result<Pair<Int, String>>) {
        result.fold(
            onSuccess = { (ttlSeconds, infoMsg) ->
                _uiState.update {
                    it.copy(
                        remainingSeconds = ttlSeconds,
                        otpDigits = List(6) { "" },
                        infoMessage = infoMsg
                    )
                }
                startCountdownTimer()
            },
            onFailure = { error ->
                _uiState.update {
                    it.copy(errorMessage = error.message ?: "Không gửi lại được mã. Vui lòng thử lại.")
                }
            }
        )
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, infoMessage = null) }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}

/** Màn OTP dùng chung cho khôi phục mật khẩu và xác minh email khi đăng ký */
enum class OtpPurpose(val validSeconds: Int) {
    PASSWORD_RECOVERY(300),
    REGISTRATION(600) // khớp app.student-registration.code-ttl-minutes = 10 của Backend
}
