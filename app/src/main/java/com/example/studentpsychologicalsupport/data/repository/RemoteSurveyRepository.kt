package com.example.studentpsychologicalsupport.data.repository

import com.example.studentpsychologicalsupport.data.local.SessionManager
import com.example.studentpsychologicalsupport.data.remote.NetworkModule
import com.example.studentpsychologicalsupport.data.remote.api.SurveyApiService
import com.example.studentpsychologicalsupport.data.remote.dto.*
import com.example.studentpsychologicalsupport.domain.model.*
import com.example.studentpsychologicalsupport.domain.repository.SurveyRepository
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Triển khai Remote của [SurveyRepository] kết nối với Backend Spring Boot (Module 4: SE1-24, SE1-25, SE1-26).
 */
class RemoteSurveyRepository(
    private val surveyApiService: SurveyApiService = NetworkModule.surveyApiService,
    sessionManager: SessionManager? = null,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val gson: Gson = Gson()
) : SurveyRepository {

    private val explicitSessionManager: SessionManager? = sessionManager
    private val currentSessionManager: SessionManager?
        get() = explicitSessionManager ?: SessionManager.getInstanceOrNull()

    @Volatile
    private var cachedSurveyId: Int? = null

    override suspend fun getSurvey(): Result<Survey> = withContext(ioDispatcher) {
        try {
            val token = currentSessionManager?.getAccessToken()
            val authHeader = if (token.isNullOrBlank()) "" else "Bearer $token"

            val response = surveyApiService.getActivePrimarySurvey(authHeader)
            if (response.isSuccessful && response.body()?.data != null) {
                val dto = response.body()!!.data!!
                cachedSurveyId = dto.surveyId
                Result.success(mapDtoToSurvey(dto))
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string(), response.code())
                Result.failure(RuntimeException(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun submitSurvey(answers: Map<String, Int>): Result<SurveyResult> = withContext(ioDispatcher) {
        try {
            val token = currentSessionManager?.getAccessToken()
            val authHeader = if (token.isNullOrBlank()) "" else "Bearer $token"

            val surveyIdToUse = cachedSurveyId ?: run {
                val srvResp = surveyApiService.getActivePrimarySurvey(authHeader)
                srvResp.body()?.data?.surveyId ?: 1
            }

            val answerList = answers.map { (qId, score) ->
                SurveyAnswerItemRequestDto(
                    questionId = qId,
                    optionId = "${qId}_$score",
                    score = score
                )
            }

            val request = SubmitSurveyRequestDto(
                surveyId = surveyIdToUse,
                answers = answerList
            )

            val response = surveyApiService.submitSurvey(authHeader, request)
            if (response.isSuccessful && response.body()?.data != null) {
                val dto = response.body()!!.data!!
                Result.success(mapDtoToSurveyResult(dto))
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string(), response.code())
                Result.failure(RuntimeException(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getLatestSurveyResult(): Result<SurveyResult?> = withContext(ioDispatcher) {
        try {
            val token = currentSessionManager?.getAccessToken()
            val authHeader = if (token.isNullOrBlank()) "" else "Bearer $token"

            val response = surveyApiService.getMyLatestResult(authHeader)
            if (response.isSuccessful && response.body()?.data != null) {
                val dto = response.body()!!.data!!
                Result.success(mapDtoToSurveyResult(dto))
            } else if (response.code() == 404) {
                Result.success(null)
            } else {
                val errorMsg = parseErrorMessage(response.errorBody()?.string(), response.code())
                Result.failure(RuntimeException(errorMsg))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun mapDtoToSurvey(dto: SurveyResponseDto): Survey {
        val questions = dto.questions.map { q ->
            SurveyQuestion(
                id = q.id,
                order = q.order,
                content = q.content,
                isRequired = q.isRequired,
                options = q.options.map { opt ->
                    SurveyOption(
                        id = opt.id,
                        text = opt.text,
                        score = opt.score
                    )
                }
            )
        }
        return Survey(
            id = dto.surveyId.toString(),
            title = dto.title,
            version = "${dto.version} · đã duyệt",
            questions = questions
        )
    }

    private fun mapDtoToSurveyResult(dto: SurveyResultResponseDto): SurveyResult {
        val formattedDate = formatDateString(dto.createdAt)
        val score = dto.score?.toInt() ?: 0
        val maxScore = dto.maxScore ?: 15
        val levelDesc = dto.levelDescription ?: "Mức độ ghi nhận: ${dto.level ?: "Bình thường"} (Dữ liệu mẫu tham khảo)"

        return SurveyResult(
            id = dto.resultId.toString(),
            surveyId = dto.surveyId.toString(),
            dateString = formattedDate,
            score = score,
            maxScore = maxScore,
            levelDescription = levelDesc,
            status = if (dto.status == "COMPLETE") "Hoàn tất" else "Chưa hoàn tất"
        )
    }

    private fun formatDateString(rawDate: String?): String {
        if (rawDate.isNullOrBlank()) return "Hôm nay"
        return try {
            val ldt = LocalDateTime.parse(rawDate)
            ldt.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
        } catch (e: Exception) {
            try {
                if (rawDate.contains("T")) rawDate.substringBefore("T") else rawDate
            } catch (e2: Exception) {
                "Hôm nay"
            }
        }
    }

    private fun parseErrorMessage(errorBody: String?, statusCode: Int): String {
        if (errorBody.isNullOrBlank()) {
            return when (statusCode) {
                401 -> "Phiên đăng nhập đã hết hạn, vui lòng đăng nhập lại."
                403 -> "Bạn không có quyền thực hiện thao tác này."
                404 -> "Không tìm thấy dữ liệu khảo sát."
                else -> "Lỗi kết nối máy chủ ($statusCode)."
            }
        }
        return try {
            val apiError = gson.fromJson(errorBody, ApiResponseDto::class.java)
            apiError.message ?: "Lỗi kết nối máy chủ ($statusCode)."
        } catch (e: Exception) {
            "Lỗi kết nối máy chủ ($statusCode)."
        }
    }
}
