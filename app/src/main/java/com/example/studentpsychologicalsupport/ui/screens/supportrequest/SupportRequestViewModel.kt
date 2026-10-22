package com.example.studentpsychologicalsupport.ui.screens.supportrequest

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentpsychologicalsupport.data.fake.FakeSupportRepository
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
    private val repository: SupportRepository = FakeSupportRepository(),
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _uiState = MutableStateFlow(SupportRequestUiState())
    val uiState: StateFlow<SupportRequestUiState> = _uiState.asStateFlow()

    fun selectCategory(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun onDescriptionChange(description: String) {
        _uiState.update { it.copy(description = description, errorMessage = null) }
    }

    fun submitRequest() {
        val state = _uiState.value
        if (state.description.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Vui lòng nhập mô tả ngắn về khó khăn bạn đang gặp phải.") }
            return
        }

        _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
        viewModelScope.launch(dispatcher) {
            val result = repository.submitSupportRequest(
                category = state.selectedCategory,
                description = state.description
            )
            if (result.isSuccess) {
                _uiState.update { it.copy(isSubmitting = false, isSubmitSuccess = true) }
            } else {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = result.exceptionOrNull()?.message ?: "Gửi yêu cầu thất bại."
                    )
                }
            }
        }
    }
}
