package com.example.studentpsychologicalsupport.data.repository

import com.example.studentpsychologicalsupport.data.local.SessionManager
import com.example.studentpsychologicalsupport.data.remote.api.SurveyApiService
import com.example.studentpsychologicalsupport.data.remote.dto.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.Response

class RemoteSurveyRepositoryTest {

    private lateinit var testSessionManager: SessionManager

    @Before
    fun setUp() {
        testSessionManager = SessionManager(mutableMapOf())
        SessionManager.setInstanceForTesting(testSessionManager)
    }

    @After
    fun tearDown() {
        SessionManager.setInstanceForTesting(null)
    }

    private class FakeSurveyApiService(
        var shouldFail: Boolean = false,
        var errorMessage: String = "Lỗi máy chủ",
        var lastSubmittedRequest: SubmitSurveyRequestDto? = null
    ) : SurveyApiService {

        override suspend fun getActivePrimarySurvey(
            bearerToken: String
        ): Response<ApiResponseDto<SurveyResponseDto>> {
            if (shouldFail) {
                return Response.error(
                    500,
                    "{\"code\":9999,\"message\":\"$errorMessage\"}"
                        .toResponseBody("application/json".toMediaTypeOrNull())
                )
            }
            val dto = SurveyResponseDto(
                surveyId = 1,
                title = "Khảo sát sàng lọc căng thẳng học đường",
                source = "DASS-21",
                version = "v1.0",
                questions = listOf(
                    SurveyQuestionResponseDto(
                        id = "q1",
                        order = 1,
                        content = "Bạn có cảm thấy lo lắng không?",
                        isRequired = true,
                        options = listOf(
                            SurveyOptionResponseDto("opt0", "Không", 0),
                            SurveyOptionResponseDto("opt1", "Có", 3)
                        )
                    )
                ),
                scoringRules = ScoringRulesDto(
                    maxScore = 3,
                    thresholds = listOf(
                        ScoreThresholdDto(0, 1, "Bình thường", "Ổn định", "Duy trì"),
                        ScoreThresholdDto(2, 3, "Căng thẳng", "Cần hỗ trợ", "Nên gặp chuyên viên")
                    )
                ),
                isApproved = true,
                isActiveVersion = true
            )
            return Response.success(ApiResponseDto(code = 200, message = "Thành công", data = dto))
        }

        override suspend fun submitSurvey(
            bearerToken: String,
            request: SubmitSurveyRequestDto
        ): Response<ApiResponseDto<SurveyResultResponseDto>> {
            if (shouldFail) {
                return Response.error(
                    400,
                    "{\"code\":6007,\"message\":\"$errorMessage\"}"
                        .toResponseBody("application/json".toMediaTypeOrNull())
                )
            }
            lastSubmittedRequest = request
            val dto = SurveyResultResponseDto(
                resultId = 10,
                surveyId = request.surveyId,
                surveyTitle = "Khảo sát sàng lọc căng thẳng học đường",
                surveyVersion = "v1.0",
                studentId = 101,
                studentName = "Nguyễn Văn A",
                score = 3.0,
                maxScore = 3,
                level = "Căng thẳng",
                levelDescription = "Mức độ ghi nhận: Cần hỗ trợ (Dữ liệu mẫu tham khảo)",
                recommendation = "Nên gặp chuyên viên",
                status = "COMPLETE",
                disclaimer = "Kết quả tham khảo",
                createdAt = "2026-11-21T10:00:00"
            )
            return Response.success(ApiResponseDto(code = 201, message = "Thành công", data = dto))
        }

        override suspend fun getMyLatestResult(
            bearerToken: String
        ): Response<ApiResponseDto<SurveyResultResponseDto>> {
            if (shouldFail) {
                return Response.error(
                    404,
                    "{\"code\":6010,\"message\":\"$errorMessage\"}"
                        .toResponseBody("application/json".toMediaTypeOrNull())
                )
            }
            val dto = SurveyResultResponseDto(
                resultId = 10,
                surveyId = 1,
                surveyTitle = "Khảo sát sàng lọc căng thẳng học đường",
                surveyVersion = "v1.0",
                studentId = 101,
                studentName = "Nguyễn Văn A",
                score = 1.0,
                maxScore = 3,
                level = "Bình thường",
                levelDescription = "Mức độ ghi nhận: Bình thường (Dữ liệu mẫu tham khảo)",
                recommendation = "Duy trì",
                status = "COMPLETE",
                disclaimer = "Kết quả tham khảo",
                createdAt = "2026-11-21T10:00:00"
            )
            return Response.success(ApiResponseDto(code = 200, message = "Thành công", data = dto))
        }

        override suspend fun getMyResultsHistory(
            bearerToken: String
        ): Response<ApiResponseDto<List<SurveyResultResponseDto>>> {
            return Response.success(ApiResponseDto(code = 200, message = "Thành công", data = emptyList()))
        }
    }

    @Test
    fun getSurvey_success_mapsDataCorrectly() = runBlocking {
        val fakeApi = FakeSurveyApiService()
        val repo = RemoteSurveyRepository(
            surveyApiService = fakeApi,
            sessionManager = testSessionManager,
            ioDispatcher = Dispatchers.Unconfined
        )

        val result = repo.getSurvey()
        assertTrue(result.isSuccess)
        val survey = result.getOrNull()
        assertNotNull(survey)
        assertEquals("1", survey?.id)
        assertEquals("Khảo sát sàng lọc căng thẳng học đường", survey?.title)
        assertEquals("v1.0 · đã duyệt", survey?.version)
        assertEquals(1, survey?.questions?.size)
        assertEquals("Bạn có cảm thấy lo lắng không?", survey?.questions?.get(0)?.content)
    }

    @Test
    fun getSurvey_apiError_returnsFailure() = runBlocking {
        val fakeApi = FakeSurveyApiService(shouldFail = true, errorMessage = "Không tìm thấy bộ đề")
        val repo = RemoteSurveyRepository(
            surveyApiService = fakeApi,
            sessionManager = testSessionManager,
            ioDispatcher = Dispatchers.Unconfined
        )

        val result = repo.getSurvey()
        assertTrue(result.isFailure)
        assertEquals("Không tìm thấy bộ đề", result.exceptionOrNull()?.message)
    }

    @Test
    fun submitSurvey_success_mapsResultCorrectly() = runBlocking {
        val fakeApi = FakeSurveyApiService()
        val repo = RemoteSurveyRepository(
            surveyApiService = fakeApi,
            sessionManager = testSessionManager,
            ioDispatcher = Dispatchers.Unconfined
        )

        val answers = mapOf("q1" to 3)
        val result = repo.submitSurvey(answers)

        assertTrue(result.isSuccess)
        val surveyResult = result.getOrNull()
        assertNotNull(surveyResult)
        assertEquals("10", surveyResult?.id)
        assertEquals("1", surveyResult?.surveyId)
        assertEquals(3, surveyResult?.score)
        assertEquals("Hoàn tất", surveyResult?.status)
        assertNotNull(fakeApi.lastSubmittedRequest)
        assertEquals(1, fakeApi.lastSubmittedRequest?.answers?.size)
        assertEquals("q1", fakeApi.lastSubmittedRequest?.answers?.get(0)?.questionId)
        assertEquals(3, fakeApi.lastSubmittedRequest?.answers?.get(0)?.score)
    }

    @Test
    fun submitSurvey_apiError_returnsFailure() = runBlocking {
        val fakeApi = FakeSurveyApiService(shouldFail = true, errorMessage = "Thiếu câu trả lời bắt buộc")
        val repo = RemoteSurveyRepository(
            surveyApiService = fakeApi,
            sessionManager = testSessionManager,
            ioDispatcher = Dispatchers.Unconfined
        )

        val result = repo.submitSurvey(emptyMap())
        assertTrue(result.isFailure)
        assertEquals("Thiếu câu trả lời bắt buộc", result.exceptionOrNull()?.message)
    }

    @Test
    fun getLatestSurveyResult_success_returnsResult() = runBlocking {
        val fakeApi = FakeSurveyApiService()
        val repo = RemoteSurveyRepository(
            surveyApiService = fakeApi,
            sessionManager = testSessionManager,
            ioDispatcher = Dispatchers.Unconfined
        )

        val result = repo.getLatestSurveyResult()
        assertTrue(result.isSuccess)
        val res = result.getOrNull()
        assertNotNull(res)
        assertEquals("10", res?.id)
        assertEquals(1, res?.score)
    }

    @Test
    fun getLatestSurveyResult_404_returnsNull() = runBlocking {
        val fakeApi = FakeSurveyApiService(shouldFail = true)
        val repo = RemoteSurveyRepository(
            surveyApiService = fakeApi,
            sessionManager = testSessionManager,
            ioDispatcher = Dispatchers.Unconfined
        )

        val result = repo.getLatestSurveyResult()
        assertTrue(result.isSuccess)
        assertNull(result.getOrNull())
    }
}
