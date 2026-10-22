package com.example.studentpsychologicalsupport.domain.model

/**
 * Lựa chọn phương án trả lời trong một câu hỏi khảo sát.
 */
data class SurveyOption(
    val id: String,
    val text: String,
    val score: Int
)

/**
 * Một câu hỏi trong bộ khảo sát tâm lý sinh viên.
 */
data class SurveyQuestion(
    val id: String,
    val order: Int,
    val content: String,
    val isRequired: Boolean = true,
    val options: List<SurveyOption>
)

/**
 * Bộ khảo sát tâm lý (Screen 4.1).
 */
data class Survey(
    val id: String,
    val title: String,
    val version: String, // "v1.0 · đã duyệt"
    val questions: List<SurveyQuestion>
)

/**
 * Kết quả khảo sát tâm lý (Screen 4.2).
 * Lưu ý quan trọng:
 * - Dữ liệu chỉ mang tính chất mẫu tham khảo trao đổi với chuyên viên.
 * - KHÔNG PHẢI CHẨN ĐOÁN y khoa/tâm thần học và không tự động đưa ra lời khuyên điều trị.
 */
data class SurveyResult(
    val id: String,
    val surveyId: String,
    val dateString: String, // Ví dụ: "22/10/2026"
    val score: Int,
    val maxScore: Int,
    val levelDescription: String, // "Mức độ ghi nhận: Căng thẳng nhẹ (Dữ liệu mẫu tham khảo)"
    val status: String = "Hoàn tất"
)
