package com.example.studentpsychologicalsupport.ui.screens.supportrequest

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentpsychologicalsupport.data.repository.RemoteSupportRepository
import com.example.studentpsychologicalsupport.domain.repository.SupportRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel quản lý logic và trạng thái màn hình Gửi yêu cầu hỗ trợ (Screen 3.3).
 */
class SupportRequestViewModel(
    private val repository: SupportRepository = RemoteSupportRepository(),
    private val dispatcher: CoroutineDispatcher = Dispatchers.Main
) : ViewModel() {

    companion object {
        const val MIN_DESCRIPTION_LENGTH = 10
        const val MAX_DESCRIPTION_LENGTH = 1000
    }

    private val _uiState = MutableStateFlow(SupportRequestUiState(maxDescriptionLength = MAX_DESCRIPTION_LENGTH))
    val uiState: StateFlow<SupportRequestUiState> = _uiState.asStateFlow()

    fun selectCategory(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun onDescriptionChange(description: String) {
        if (description.length <= MAX_DESCRIPTION_LENGTH) {
            _uiState.update { it.copy(description = description, errorMessage = null) }
        }
    }

    fun submitRequest() {
        val state = _uiState.value
        val trimmed = state.description.trim()

        if (trimmed.length < MIN_DESCRIPTION_LENGTH) {
            _uiState.update {
                it.copy(errorMessage = "Vui lòng nhập mô tả chi tiết tối thiểu 10 ký tự sau khi loại bỏ khoảng trắng.")
            }
            return
        }

        _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
        viewModelScope.launch(dispatcher) {
            val result = repository.submitSupportRequest(
                category = state.selectedCategory,
                description = trimmed
            )
            if (result.isSuccess) {
                _uiState.update { it.copy(isSubmitting = false, isSubmitSuccess = true) }
            } else {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = result.exceptionOrNull()?.message ?: "Gửi yêu cầu hỗ trợ thất bại."
                    )
                }
            }
        }
    }
}
