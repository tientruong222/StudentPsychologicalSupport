package com.example.studentpsychologicalsupport.data.fake

import com.example.studentpsychologicalsupport.domain.model.Survey
import com.example.studentpsychologicalsupport.domain.model.SurveyOption
import com.example.studentpsychologicalsupport.domain.model.SurveyQuestion
import com.example.studentpsychologicalsupport.domain.model.SurveyResult
import com.example.studentpsychologicalsupport.domain.repository.SurveyRepository

/**
 * Triển khai Fake Repository cho Module 4 (Khảo sát tâm lý sinh viên).
 * Dữ liệu bộ câu hỏi và cách tính điểm:
 * - Bộ 5 câu hỏi sàng lọc mức độ căng thẳng học đường mẫu.
 * - Mỗi câu gồm 4 mức: 0 điểm (Không bao giờ), 1 điểm (Hiếm khi), 2 điểm (Hơn nửa số ngày), 3 điểm (Gần như mỗi ngày).
 * - Điểm tổng tối đa: 15 điểm.
 * - Kết quả KHÔNG CHẨN ĐOÁN, KHÔNG TỰ VIẾT LỜI KHUYÊN, ghi rõ là dữ liệu mẫu tham khảo.
 */
class FakeSurveyRepository(
    var shouldReturnError: Boolean = false
) : SurveyRepository {

    private val sampleQuestions = listOf(
        SurveyQuestion(
            id = "q1",
            order = 1,
            content = "Trong 2 tuần qua, bạn có thường cảm thấy khó tập trung khi học tập không?",
            isRequired = true,
            options = listOf(
                SurveyOption("q1_0", "Không bao giờ", 0),
                SurveyOption("q1_1", "Hiếm khi (vài ngày)", 1),
                SurveyOption("q1_2", "Hơn một nửa số ngày", 2),
                SurveyOption("q1_3", "Gần như mỗi ngày", 3)
            )
        ),
        SurveyQuestion(
            id = "q2",
            order = 2,
            content = "Trong 2 tuần qua, bạn có cảm thấy lo lắng, căng thẳng hoặc bồn chồn không?",
            isRequired = true,
            options = listOf(
                SurveyOption("q2_0", "Không bao giờ", 0),
                SurveyOption("q2_1", "Hiếm khi (vài ngày)", 1),
                SurveyOption("q2_2", "Hơn một nửa số ngày", 2),
                SurveyOption("q2_3", "Gần như mỗi ngày", 3)
            )
        ),
        SurveyQuestion(
            id = "q3",
            order = 3,
            content = "Trong 2 tuần qua, bạn có cảm thấy mệt mỏi hoặc thiếu năng lượng sinh hoạt không?",
            isRequired = true,
            options = listOf(
                SurveyOption("q3_0", "Không bao giờ", 0),
                SurveyOption("q3_1", "Hiếm khi (vài ngày)", 1),
                SurveyOption("q3_2", "Hơn một nửa số ngày", 2),
                SurveyOption("q3_3", "Gần như mỗi ngày", 3)
            )
        ),
        SurveyQuestion(
            id = "q4",
            order = 4,
            content = "Trong 2 tuần qua, bạn có gặp khó khăn trong việc ngủ ngon giấc hoặc thức giấc giữa đêm?",
            isRequired = true,
            options = listOf(
                SurveyOption("q4_0", "Không bao giờ", 0),
                SurveyOption("q4_1", "Hiếm khi (vài ngày)", 1),
                SurveyOption("q4_2", "Hơn một nửa số ngày", 2),
                SurveyOption("q4_3", "Gần như mỗi ngày", 3)
            )
        ),
        SurveyQuestion(
            id = "q5",
            order = 5,
            content = "Trong 2 tuần qua, bạn có cảm thấy áp lực lớn từ các kỳ thi hoặc bài tập nhóm?",
            isRequired = true,
            options = listOf(
                SurveyOption("q5_0", "Không bao giờ", 0),
                SurveyOption("q5_1", "Hiếm khi (vài ngày)", 1),
                SurveyOption("q5_2", "Hơn một nửa số ngày", 2),
                SurveyOption("q5_3", "Gần như mỗi ngày", 3)
            )
        )
    )

    private val sampleSurvey = Survey(
        id = "srv-01",
        title = "Khảo sát cơ bản",
        version = "v1.0 · đã duyệt",
        questions = sampleQuestions
    )

    private var latestResult: SurveyResult? = SurveyResult(
        id = "res-01",
        surveyId = "srv-01",
        dateString = "22/10/2026",
        score = 5,
        maxScore = 15,
        levelDescription = "Mức độ ghi nhận: Căng thẳng nhẹ (Dữ liệu mẫu tham khảo)",
        status = "Hoàn tất"
    )

    override suspend fun getSurvey(): Result<Survey> {
        return if (shouldReturnError) {
            Result.failure(Exception("Lỗi mô phỏng: Không thể tải phiếu khảo sát."))
        } else {
            Result.success(sampleSurvey)
        }
    }

    override suspend fun submitSurvey(answers: Map<String, Int>): Result<SurveyResult> {
        return if (shouldReturnError) {
            Result.failure(Exception("Lỗi mô phỏng: Nộp phiếu khảo sát thất bại."))
        } else {
            val totalScore = answers.values.sum()
            val level = when {
                totalScore <= 4 -> "Mức độ ghi nhận: Bình thường (Dữ liệu mẫu tham khảo)"
                totalScore <= 9 -> "Mức độ ghi nhận: Căng thẳng nhẹ (Dữ liệu mẫu tham khảo)"
                else -> "Mức độ ghi nhận: Cần chú ý theo dõi (Dữ liệu mẫu tham khảo)"
            }
            val result = SurveyResult(
                id = "res-${System.currentTimeMillis()}",
                surveyId = sampleSurvey.id,
                dateString = "Hôm nay",
                score = totalScore,
                maxScore = 15,
                levelDescription = level,
                status = "Hoàn tất"
            )
            latestResult = result
            Result.success(result)
        }
    }

    override suspend fun getLatestSurveyResult(): Result<SurveyResult?> {
        return if (shouldReturnError) {
            Result.failure(Exception("Lỗi mô phỏng: Không thể tải kết quả khảo sát."))
        } else {
            Result.success(latestResult)
        }
    }
}
