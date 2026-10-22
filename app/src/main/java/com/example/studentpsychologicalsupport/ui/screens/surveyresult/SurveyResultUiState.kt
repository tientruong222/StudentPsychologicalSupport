package com.example.studentpsychologicalsupport.ui.screens.surveyresult

import com.example.studentpsychologicalsupport.domain.model.SurveyResult

/**
 * Trạng thái giao diện của màn hình Kết quả khảo sát (Screen 4.2).
 */
data class SurveyResultUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val result: SurveyResult? = null
)
