package com.example.studentpsychologicalsupport.data.remote.dto

import com.google.gson.annotations.SerializedName

data class SurveyOptionResponseDto(
    @SerializedName("id") val id: String,
    @SerializedName("text") val text: String,
    @SerializedName("score") val score: Int
)

data class SurveyQuestionResponseDto(
    @SerializedName("id") val id: String,
    @SerializedName("order") val order: Int,
    @SerializedName("content") val content: String,
    @SerializedName("isRequired") val isRequired: Boolean = true,
    @SerializedName("options") val options: List<SurveyOptionResponseDto> = emptyList()
)

data class ScoreThresholdDto(
    @SerializedName("minScore") val minScore: Int,
    @SerializedName("maxScore") val maxScore: Int,
    @SerializedName("level") val level: String,
    @SerializedName("description") val description: String,
    @SerializedName("recommendation") val recommendation: String? = null
)

data class ScoringRulesDto(
    @SerializedName("maxScore") val maxScore: Int,
    @SerializedName("thresholds") val thresholds: List<ScoreThresholdDto> = emptyList()
)

data class SurveyResponseDto(
    @SerializedName("surveyId") val surveyId: Int,
    @SerializedName("title") val title: String,
    @SerializedName("source") val source: String? = null,
    @SerializedName("version") val version: String,
    @SerializedName("questions") val questions: List<SurveyQuestionResponseDto> = emptyList(),
    @SerializedName("scoringRules") val scoringRules: ScoringRulesDto? = null,
    @SerializedName("isApproved") val isApproved: Boolean = false,
    @SerializedName("isActiveVersion") val isActiveVersion: Boolean = false
)

data class SurveyAnswerItemRequestDto(
    @SerializedName("questionId") val questionId: String,
    @SerializedName("optionId") val optionId: String,
    @SerializedName("score") val score: Int
)

data class SubmitSurveyRequestDto(
    @SerializedName("surveyId") val surveyId: Int,
    @SerializedName("answers") val answers: List<SurveyAnswerItemRequestDto>
)

data class SurveyResultResponseDto(
    @SerializedName("resultId") val resultId: Int,
    @SerializedName("surveyId") val surveyId: Int,
    @SerializedName("surveyTitle") val surveyTitle: String? = null,
    @SerializedName("surveyVersion") val surveyVersion: String? = null,
    @SerializedName("studentId") val studentId: Int,
    @SerializedName("studentName") val studentName: String? = null,
    @SerializedName("score") val score: Double? = null,
    @SerializedName("maxScore") val maxScore: Int? = null,
    @SerializedName("level") val level: String? = null,
    @SerializedName("levelDescription") val levelDescription: String? = null,
    @SerializedName("recommendation") val recommendation: String? = null,
    @SerializedName("status") val status: String,
    @SerializedName("disclaimer") val disclaimer: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null
)
