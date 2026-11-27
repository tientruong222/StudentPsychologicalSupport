package com.example.studentpsychologicalsupport.ui.screens.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentpsychologicalsupport.data.repository.RemoteAuthRepository
import com.example.studentpsychologicalsupport.domain.repository.AuthRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel quản lý trạng thái và logic màn hình Đăng nhập (Screen 2.1).
 * Tuân thủ AGENTS.md mục 3: Không chứa Compose, Context, hoặc View.
 */
class LoginViewModel(
    private val authRepository: AuthRepository = RemoteAuthRepository(),
    private val dispatcher: CoroutineDispatcher = Dispatchers.Main
) : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onStudentIdChange(newId: String) {
        _uiState.update { it.copy(studentId = newId, errorMessage = null) }
    }

    fun onPasswordChange(newPassword: String) {
        _uiState.update { it.copy(password = newPassword, errorMessage = null) }
    }

    fun onLoginClick(onSuccess: (String) -> Unit = {}) {
        val currentState = _uiState.value
        if (!currentState.isLoginEnabled) return

        val identifier = currentState.studentId.trim()
        val password = currentState.password

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch(dispatcher) {
            val result = authRepository.studentLogin(
                identifier = identifier,
                password = password
            )

            result.fold(
                onSuccess = { session ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                    onSuccess(session.role)
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.localizedMessage ?: "Đăng nhập không thành công. Vui lòng thử lại."
                        )
                    }
                }
            )
        }
    }
}
