package com.example.studentpsychologicalsupport.domain.repository

import com.example.studentpsychologicalsupport.domain.model.Survey
import com.example.studentpsychologicalsupport.domain.model.SurveyResult

/**
 * Interface Repository quản lý bộ khảo sát và kết quả khảo sát (Clean Architecture, Fake-first).
 */
interface SurveyRepository {
    suspend fun getSurvey(): Result<Survey>
    suspend fun submitSurvey(answers: Map<String, Int>): Result<SurveyResult>
    suspend fun getLatestSurveyResult(): Result<SurveyResult?>
}
