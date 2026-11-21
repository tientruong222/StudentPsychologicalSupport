package com.example.studentpsychologicalsupport.ui.screens.surveyresult

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studentpsychologicalsupport.data.repository.RemoteSurveyRepository
import com.example.studentpsychologicalsupport.domain.repository.SurveyRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel quản lý dữ liệu và trạng thái màn hình Kết quả khảo sát (Screen 4.2).
 */
class SurveyResultViewModel(
    private val repository: SurveyRepository = RemoteSurveyRepository(),
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _uiState = MutableStateFlow(SurveyResultUiState(isLoading = true))
    val uiState: StateFlow<SurveyResultUiState> = _uiState.asStateFlow()

    init {
        loadLatestResult()
    }

    fun loadLatestResult() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch(dispatcher) {
            val res = repository.getLatestSurveyResult()
            if (res.isSuccess) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = null,
                        result = res.getOrNull()
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = res.exceptionOrNull()?.message ?: "Không thể tải kết quả khảo sát."
                    )
                }
            }
        }
    }

    fun retry() {
        loadLatestResult()
    }
}
