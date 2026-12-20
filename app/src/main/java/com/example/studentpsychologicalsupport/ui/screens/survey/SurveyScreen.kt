package com.example.studentpsychologicalsupport.ui.screens.survey

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studentpsychologicalsupport.R
import com.example.studentpsychologicalsupport.domain.model.Survey
import com.example.studentpsychologicalsupport.domain.model.SurveyOption
import com.example.studentpsychologicalsupport.domain.model.SurveyQuestion
import com.example.studentpsychologicalsupport.ui.components.AppBadge
import com.example.studentpsychologicalsupport.ui.components.AppBadgeStyle
import com.example.studentpsychologicalsupport.ui.components.NoticeCallout
import com.example.studentpsychologicalsupport.ui.components.SecondaryButton
import com.example.studentpsychologicalsupport.ui.components.SecondaryButtonStyle
import com.example.studentpsychologicalsupport.ui.components.TopBackBar
import com.example.studentpsychologicalsupport.ui.theme.SecondaryOceanInk
import com.example.studentpsychologicalsupport.ui.theme.StudentPsychologicalSupportTheme
import com.example.studentpsychologicalsupport.ui.theme.appColors

/**
 * Màn hình Khảo sát cơ bản (Screen 4.1).
 * Bám sát thiết kế Stitch:
 * - Badge phiên bản (ví dụ: "Phiên bản v1.0 · đã duyệt") và bộ đếm câu (Câu 1 / 5).
 * - Thanh tiến trình (Linear progress bar).
 * - Thẻ câu hỏi với dấu * bắt buộc, danh sách các tùy chọn radio.
 * - Lưu ý câu hỏi bắt buộc và banner miễn trừ chẩn đoán y khoa.
 * - Hàng nút "Câu trước" / "Câu tiếp" và liên kết "Nộp phiếu".
 */
@Composable
fun SurveyScreen(
    onBackClick: () -> Unit,
    onSubmitSuccess: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SurveyViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isSubmitSuccess) {
        if (uiState.isSubmitSuccess) {
            onSubmitSuccess()
        }
    }

    SurveyContent(
        uiState = uiState,
        onBackClick = onBackClick,
        onOptionSelect = { qId, score -> viewModel.selectOption(qId, score) },
        onNextClick = { viewModel.nextQuestion() },
        onPreviousClick = { viewModel.previousQuestion() },
        onSubmitClick = { viewModel.submitSurvey() },
        onRetry = { viewModel.retry() },
        modifier = modifier
    )
}

@Composable
fun SurveyContent(
    uiState: SurveyUiState,
    onBackClick: () -> Unit,
    onOptionSelect: (String, Int) -> Unit,
    onNextClick: () -> Unit,
    onPreviousClick: () -> Unit,
    onSubmitClick: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infoIcon = remember {
        ImageVector.Builder(
            name = "InfoCircleNotice",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).addPath(
            pathData = PathParser().parsePathString("M12 2 A10 10 0 1 0 12 22 A10 10 0 1 0 12 2 Z M12 8 V12 M12 16 H12.01").toNodes(),
            stroke = SolidColor(SecondaryOceanInk),
            strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ).build()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopBackBar(
                title = stringResource(R.string.survey_title),
                onBackClick = onBackClick
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                uiState.errorMessage != null && uiState.survey == null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        NoticeCallout(text = uiState.errorMessage)
                        Spacer(modifier = Modifier.height(16.dp))
                        SecondaryButton(
                            text = stringResource(R.string.profile_retry_button),
                            onClick = onRetry
                        )
                    }
                }

                else -> {
                    val question = uiState.currentQuestion
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp)
                            .padding(top = 8.dp, bottom = 32.dp)
                    ) {
                        // Hàng Metadata: Phiên bản & Bộ đếm câu
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AppBadge(
                                text = stringResource(
                                    R.string.survey_version_format,
                                    uiState.survey?.version ?: "v1.0"
                                ),
                                style = AppBadgeStyle.Info
                            )

                            Text(
                                text = stringResource(
                                    R.string.survey_counter_format,
                                    uiState.currentQuestionIndex + 1,
                                    uiState.totalQuestions
                                ),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.appColors.textMuted
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Thanh tiến trình
                        LinearProgressIndicator(
                            progress = { uiState.progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.appColors.cardBorder
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Thẻ câu hỏi (Question Card)
                        if (question != null) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, MaterialTheme.appColors.cardBorder),
                                shadowElevation = 0.5.dp
                            ) {
                                Column(modifier = Modifier.padding(20.dp)) {
                                    // Nội dung câu hỏi + dấu * bắt buộc
                                    val questionTitleText = buildAnnotatedString {
                                        append(question.content)
                                        if (question.isRequired) {
                                            withStyle(SpanStyle(color = MaterialTheme.appColors.sosRed)) {
                                                append(stringResource(R.string.survey_required_mark))
                                            }
                                        }
                                    }

                                    Text(
                                        text = questionTitleText,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.appColors.textPrimary,
                                            lineHeight = 22.sp
                                        ),
                                        modifier = Modifier.padding(bottom = 16.dp)
                                    )

                                    // Danh sách phương án trả lời
                                    val currentSelectedScore = uiState.answers[question.id]
                                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                        question.options.forEach { option ->
                                            val isSelected = currentSelectedScore == option.score
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .clickable { onOptionSelect(question.id, option.score) }
                                                    .padding(vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                // Radio circle
                                                Box(
                                                    modifier = Modifier
                                                        .size(20.dp)
                                                        .clip(CircleShape)
                                                        .background(Color.Transparent)
                                                        .then(
                                                            if (isSelected) {
                                                                Modifier.background(
                                                                    MaterialTheme.colorScheme.primary,
                                                                    CircleShape
                                                                )
                                                            } else {
                                                                Modifier.clip(CircleShape)
                                                            }
                                                        ),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    if (isSelected) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(8.dp)
                                                                .clip(CircleShape)
                                                                .background(Color.White)
                                                        )
                                                    } else {
                                                        Surface(
                                                            shape = CircleShape,
                                                            border = BorderStroke(1.5.dp, MaterialTheme.appColors.cardBorderMuted),
                                                            color = Color.Transparent,
                                                            modifier = Modifier.fillMaxSize()
                                                        ) {}
                                                    }
                                                }

                                                Spacer(modifier = Modifier.width(12.dp))

                                                Text(
                                                    text = option.text,
                                                    style = MaterialTheme.typography.bodyMedium.copy(
                                                        fontSize = 14.sp,
                                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                                        color = MaterialTheme.appColors.textPrimary
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Ghi chú câu bắt buộc
                        Text(
                            text = stringResource(R.string.survey_required_notice),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                color = MaterialTheme.appColors.textMuted
                            ),
                            modifier = Modifier.padding(top = 10.dp, start = 4.dp, end = 4.dp)
                        )

                        // Banner lưu ý không phải chẩn đoán
                        Spacer(modifier = Modifier.height(14.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.appColors.secondaryOceanSoft,
                            border = BorderStroke(1.dp, MaterialTheme.appColors.calloutBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = infoIcon,
                                    contentDescription = null,
                                    tint = MaterialTheme.appColors.secondaryOceanInk,
                                    modifier = Modifier
                                        .size(16.dp)
                                        .padding(top = 1.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = stringResource(R.string.survey_disclaimer_notice),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.appColors.secondaryOceanInk,
                                        lineHeight = 17.sp
                                    )
                                )
                            }
                        }

                        if (uiState.errorMessage != null) {
                            Spacer(modifier = Modifier.height(12.dp))
                            NoticeCallout(text = uiState.errorMessage)
                        }

                        Spacer(modifier = Modifier.height(28.dp))

                        // Hàng nút: Câu trước / Câu tiếp
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SecondaryButton(
                                text = stringResource(R.string.survey_btn_previous),
                                onClick = onPreviousClick,
                                enabled = uiState.canGoBack,
                                style = SecondaryButtonStyle.OutlineNeutral,
                                modifier = Modifier.weight(1f)
                            )
                            SecondaryButton(
                                text = stringResource(R.string.survey_btn_next),
                                onClick = onNextClick,
                                enabled = uiState.canGoNext,
                                style = SecondaryButtonStyle.OutlinePrimary,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Nút Nộp phiếu
                        Text(
                            text = stringResource(R.string.survey_btn_submit),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                textDecoration = TextDecoration.Underline,
                                textAlign = TextAlign.Center
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !uiState.isSubmitting, onClick = onSubmitClick)
                                .padding(vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Survey Screen Preview")
@Composable
fun SurveyScreenPreview() {
    StudentPsychologicalSupportTheme {
        SurveyContent(
            uiState = SurveyUiState(
                isLoading = false,
                survey = Survey(
                    id = "srv-01",
                    title = "Khảo sát cơ bản",
                    version = "v1.0 · đã duyệt",
                    questions = listOf(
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
                        )
                    )
                ),
                currentQuestionIndex = 0,
                answers = mapOf("q1" to 1)
            ),
            onBackClick = {},
            onOptionSelect = { _, _ -> },
            onNextClick = {},
            onPreviousClick = {},
            onSubmitClick = {},
            onRetry = {}
        )
    }
}
