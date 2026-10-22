package com.example.studentpsychologicalsupport.ui.screens.survey

import com.example.studentpsychologicalsupport.domain.model.Survey
import com.example.studentpsychologicalsupport.domain.model.SurveyQuestion

/**
 * Trạng thái giao diện của màn hình Khảo sát cơ bản (Screen 4.1).
 */
data class SurveyUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val survey: Survey? = null,
    val currentQuestionIndex: Int = 0,
    val answers: Map<String, Int> = emptyMap(), // questionId -> optionScore
    val isSubmitSuccess: Boolean = false
) {
    val totalQuestions: Int get() = survey?.questions?.size ?: 0
    val currentQuestion: SurveyQuestion?
        get() = survey?.questions?.getOrNull(currentQuestionIndex)
    val progress: Float
        get() = if (totalQuestions > 0) (currentQuestionIndex + 1).toFloat() / totalQuestions else 0f
    val isCurrentQuestionAnswered: Boolean
        get() = currentQuestion?.let { answers.containsKey(it.id) } ?: false
    val canGoBack: Boolean
        get() = currentQuestionIndex > 0
    val canGoNext: Boolean
        get() = currentQuestionIndex < totalQuestions - 1
    val isAllRequiredAnswered: Boolean
        get() = survey?.questions?.filter { it.isRequired }?.all { answers.containsKey(it.id) } ?: false
}
