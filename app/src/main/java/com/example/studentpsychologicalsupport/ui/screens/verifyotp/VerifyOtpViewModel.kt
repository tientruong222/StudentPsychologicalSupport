package com.example.studentpsychologicalsupport.ui.screens.verifyotp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentpsychologicalsupport.data.fake.FakeAuthRepository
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
    private val repository: AuthRepository = FakeAuthRepository(),
    private val dispatcher: CoroutineDispatcher = Dispatchers.Main
) : ViewModel() {

    private val _uiState = MutableStateFlow(VerifyOtpUiState(email = email))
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
            val result = repository.verifyOtp(current.email, otpCode)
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
        _uiState.update {
            it.copy(
                remainingSeconds = 300,
                otpDigits = List(6) { "" },
                errorMessage = null,
                infoMessage = "Đã gửi lại mã OTP mới đến email trường."
            )
        }
        startCountdownTimer()
        viewModelScope.launch(dispatcher) {
            repository.sendPasswordRecoveryOtp(
                studentId = "mock_student_id",
                email = _uiState.value.email
            )
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, infoMessage = null) }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
