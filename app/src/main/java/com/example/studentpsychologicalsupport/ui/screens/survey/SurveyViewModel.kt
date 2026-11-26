package com.example.studentpsychologicalsupport.ui.screens.survey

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
 * ViewModel quản lý dữ liệu và tiến trình trả lời khảo sát tâm lý (Screen 4.1).
 */
class SurveyViewModel(
    private val repository: SurveyRepository = RemoteSurveyRepository(),
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _uiState = MutableStateFlow(SurveyUiState(isLoading = true))
    val uiState: StateFlow<SurveyUiState> = _uiState.asStateFlow()

    init {
        loadSurvey()
    }

    fun loadSurvey() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch(dispatcher) {
            val result = repository.getSurvey()
            if (result.isSuccess) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = null,
                        survey = result.getOrNull(),
                        currentQuestionIndex = 0,
                        answers = emptyMap()
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = result.exceptionOrNull()?.message ?: "Không thể tải phiếu khảo sát."
                    )
                }
            }
        }
    }

    fun selectOption(questionId: String, score: Int) {
        _uiState.update {
            val updated = it.answers.toMutableMap()
            updated[questionId] = score
            it.copy(answers = updated, errorMessage = null)
        }
    }

    fun nextQuestion() {
        if (_uiState.value.canGoNext) {
            _uiState.update { it.copy(currentQuestionIndex = it.currentQuestionIndex + 1) }
        }
    }

    fun previousQuestion() {
        if (_uiState.value.canGoBack) {
            _uiState.update { it.copy(currentQuestionIndex = it.currentQuestionIndex - 1) }
        }
    }

    fun submitSurvey() {
        val state = _uiState.value
        if (!state.isAllRequiredAnswered) {
            _uiState.update { it.copy(errorMessage = "Vui lòng trả lời câu hỏi bắt buộc trước khi nộp phiếu.") }
            return
        }

        _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
        viewModelScope.launch(dispatcher) {
            val res = repository.submitSurvey(state.answers)
            if (res.isSuccess) {
                _uiState.update { it.copy(isSubmitting = false, isSubmitSuccess = true) }
            } else {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = res.exceptionOrNull()?.message ?: "Nộp phiếu khảo sát thất bại."
                    )
                }
            }
        }
    }

    fun retry() {
        loadSurvey()
    }
}
