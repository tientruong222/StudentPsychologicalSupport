package com.example.studentpsychologicalsupport.ui.screens.studentdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentpsychologicalsupport.data.repository.RemoteAuthRepository
import com.example.studentpsychologicalsupport.data.repository.RemoteStudentProfileRepository
import com.example.studentpsychologicalsupport.domain.repository.AuthRepository
import com.example.studentpsychologicalsupport.domain.repository.StudentProfileRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel quản lý dữ liệu và trạng thái màn hình Cá nhân / Hồ sơ sinh viên (Screen 2.3).
 * Tuân thủ bảo mật tuyệt đối: KHÔNG ghi log, không in ra màn hình console bất kỳ dữ liệu nhạy cảm nào.
 */
class StudentDetailViewModel(
    private val repository: StudentProfileRepository = RemoteStudentProfileRepository(),
    private val authRepository: AuthRepository = com.example.studentpsychologicalsupport.data.fake.FakeAuthRepository(),
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _uiState = MutableStateFlow(StudentDetailUiState(isLoading = true))
    val uiState: StateFlow<StudentDetailUiState> = _uiState.asStateFlow()

    init {
        loadStudentProfile()
    }

    fun loadStudentProfile() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch(dispatcher) {
            val result = repository.getStudentProfile()
            if (result.isSuccess) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = null,
                        profile = result.getOrNull()
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = result.exceptionOrNull()?.message ?: "Không thể tải thông tin sinh viên."
                    )
                }
            }
        }
    }

    fun onLogoutClicked() {
        _uiState.update { it.copy(showLogoutDialog = true) }
    }

    fun onDismissLogoutDialog() {
        _uiState.update { it.copy(showLogoutDialog = false) }
    }

    fun onConfirmLogout() {
        _uiState.update { it.copy(showLogoutDialog = false, isLoading = true) }
        viewModelScope.launch(dispatcher) {
            val authLogoutResult = authRepository.logout()
            val logoutResult = repository.logout()
            if (authLogoutResult.isSuccess && logoutResult.isSuccess) {
                _uiState.update { it.copy(isLoading = false, isLoggedOut = true) }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = authLogoutResult.exceptionOrNull()?.message
                            ?: logoutResult.exceptionOrNull()?.message
                            ?: "Đăng xuất thất bại."
                    )
                }
            }
        }
    }

    fun retry() {
        loadStudentProfile()
    }
}
