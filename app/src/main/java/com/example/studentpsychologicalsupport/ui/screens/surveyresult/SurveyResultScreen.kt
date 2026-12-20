package com.example.studentpsychologicalsupport.ui.screens.surveyresult

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studentpsychologicalsupport.R
import com.example.studentpsychologicalsupport.domain.model.SurveyResult
import com.example.studentpsychologicalsupport.ui.components.AppBadge
import com.example.studentpsychologicalsupport.ui.components.AppBadgeStyle
import com.example.studentpsychologicalsupport.ui.components.NoticeCallout
import com.example.studentpsychologicalsupport.ui.components.PrimaryButton
import com.example.studentpsychologicalsupport.ui.components.SecondaryButton
import com.example.studentpsychologicalsupport.ui.components.SecondaryButtonStyle
import com.example.studentpsychologicalsupport.ui.components.TopBackBar
import com.example.studentpsychologicalsupport.ui.theme.SecondaryOceanInk
import com.example.studentpsychologicalsupport.ui.theme.StudentPsychologicalSupportTheme
import com.example.studentpsychologicalsupport.ui.theme.appColors

/**
 * Màn hình Kết quả khảo sát (Screen 4.2).
 * Bám sát thiết kế Stitch:
 * - Thẻ điểm số tổng quan: PHIẾU [NGÀY], Badge Hoàn tất, Mức kết quả theo thang điểm mẫu, Điểm số cụ thể.
 * - Khung lưu ý miễn trừ chẩn đoán y khoa.
 * - Thẻ "Bước tiếp theo gợi ý".
 * - Các nút điều hướng: "Đặt lịch trao đổi", "Về trang chủ".
 */
@Composable
fun SurveyResultScreen(
    onBackClick: () -> Unit,
    onBookConsultationClick: () -> Unit,
    onReturnHomeClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SurveyResultViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    SurveyResultContent(
        uiState = uiState,
        onBackClick = onBackClick,
        onBookConsultationClick = onBookConsultationClick,
        onReturnHomeClick = onReturnHomeClick,
        onRetry = { viewModel.retry() },
        modifier = modifier
    )
}

@Composable
fun SurveyResultContent(
    uiState: SurveyResultUiState,
    onBackClick: () -> Unit,
    onBookConsultationClick: () -> Unit,
    onReturnHomeClick: () -> Unit,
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
                title = stringResource(R.string.survey_result_title),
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

                uiState.errorMessage != null && uiState.result == null -> {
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
                    val result = uiState.result
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp)
                            .padding(top = 16.dp, bottom = 32.dp)
                    ) {
                        if (result != null) {
                            // Thẻ tổng quan kết quả (ScoreResultCard)
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, MaterialTheme.appColors.cardBorder),
                                shadowElevation = 0.5.dp
                            ) {
                                Column(modifier = Modifier.padding(20.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = stringResource(
                                                R.string.survey_result_sheet_date_format,
                                                result.dateString.uppercase()
                                            ),
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                letterSpacing = 0.5.sp,
                                                color = MaterialTheme.appColors.textMuted
                                            )
                                        )

                                        AppBadge(
                                            text = stringResource(R.string.survey_result_status_completed),
                                            style = AppBadgeStyle.Success
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Text(
                                        text = result.levelDescription,
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontSize = 19.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.appColors.textPrimary,
                                            lineHeight = 26.sp
                                        )
                                    )

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Text(
                                        text = stringResource(
                                            R.string.survey_result_score_format,
                                            result.score,
                                            result.maxScore
                                        ),
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.appColors.textMuted
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Khung thông báo miễn trừ chẩn đoán (CalloutNotice)
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.appColors.secondaryOceanSoft,
                                border = BorderStroke(1.dp, MaterialTheme.appColors.calloutBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = infoIcon,
                                        contentDescription = null,
                                        tint = MaterialTheme.appColors.secondaryOceanInk,
                                        modifier = Modifier
                                            .size(18.dp)
                                            .padding(top = 1.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = stringResource(R.string.survey_result_disclaimer),
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontSize = 12.5.sp,
                                            lineHeight = 18.sp,
                                            color = MaterialTheme.appColors.secondaryOceanInk
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Thẻ gợi ý bước tiếp theo (NextStepsCard)
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, MaterialTheme.appColors.cardBorder),
                                shadowElevation = 0.5.dp
                            ) {
                                Column(modifier = Modifier.padding(20.dp)) {
                                    Text(
                                        text = stringResource(R.string.survey_result_next_step_title),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.appColors.textPrimary
                                        ),
                                        modifier = Modifier.padding(bottom = 8.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.survey_result_next_step_desc),
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontSize = 13.sp,
                                            lineHeight = 19.sp,
                                            color = MaterialTheme.appColors.textMuted
                                        )
                                    )
                                }
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, MaterialTheme.appColors.cardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = stringResource(R.string.survey_result_empty),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.appColors.textMuted,
                                    modifier = Modifier.padding(20.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(28.dp))

                        // Nút hành động
                        PrimaryButton(
                            text = stringResource(R.string.survey_result_btn_book),
                            onClick = onBookConsultationClick,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        SecondaryButton(
                            text = stringResource(R.string.survey_result_btn_home),
                            onClick = onReturnHomeClick,
                            style = SecondaryButtonStyle.OutlineNeutral,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Survey Result Screen Preview")
@Composable
fun SurveyResultScreenPreview() {
    StudentPsychologicalSupportTheme {
        SurveyResultContent(
            uiState = SurveyResultUiState(
                isLoading = false,
                result = SurveyResult(
                    id = "res-01",
                    surveyId = "srv-01",
                    dateString = "22/10/2026",
                    score = 5,
                    maxScore = 15,
                    levelDescription = "Mức độ ghi nhận: Căng thẳng nhẹ",
                    status = "Hoàn tất"
                )
            ),
            onBackClick = {},
            onBookConsultationClick = {},
            onReturnHomeClick = {},
            onRetry = {}
        )
    }
}
