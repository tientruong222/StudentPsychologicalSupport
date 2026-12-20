package com.example.studentpsychologicalsupport.ui.screens.supportrequest

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studentpsychologicalsupport.R
import com.example.studentpsychologicalsupport.ui.components.AppRadioOption
import com.example.studentpsychologicalsupport.ui.components.AppTextArea
import com.example.studentpsychologicalsupport.ui.components.NoticeCallout
import com.example.studentpsychologicalsupport.ui.components.PrimaryButton
import com.example.studentpsychologicalsupport.ui.components.TopBackBar
import com.example.studentpsychologicalsupport.ui.theme.SosRed
import com.example.studentpsychologicalsupport.ui.theme.StudentPsychologicalSupportTheme
import com.example.studentpsychologicalsupport.ui.theme.appColors

/**
 * Màn hình Gửi yêu cầu hỗ trợ (Screen 3.3).
 * Bám sát thiết kế Stitch:
 * - TopBackBar kèm liên kết "Đã gửi" dẫn sang danh sách yêu cầu.
 * - Mô tả phụ: "Chuyên viên tiếp nhận sẽ phản hồi theo lịch làm việc."
 * - Nhóm radio chọn vấn đề: Học tập, Quan hệ, Tài chính, Khó khăn khác.
 * - Ô nhập mô tả ngắn (AppTextArea).
 * - Khung cảnh báo nguy hiểm: "Đang gặp nguy hiểm? Đừng chờ phản hồi — dùng SOS."
 * - Nút "Gửi yêu cầu".
 */
@Composable
fun SupportRequestScreen(
    onBackClick: () -> Unit,
    onViewSentRequestsClick: () -> Unit,
    onSosClick: () -> Unit,
    onSubmitSuccess: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SupportRequestViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isSubmitSuccess) {
        if (uiState.isSubmitSuccess) {
            onSubmitSuccess()
        }
    }

    SupportRequestContent(
        uiState = uiState,
        onBackClick = onBackClick,
        onViewSentRequestsClick = onViewSentRequestsClick,
        onSosClick = onSosClick,
        onCategorySelect = { cat -> viewModel.selectCategory(cat) },
        onDescriptionChange = { text -> viewModel.onDescriptionChange(text) },
        onSubmit = { viewModel.submitRequest() },
        modifier = modifier
    )
}

@Composable
fun SupportRequestContent(
    uiState: SupportRequestUiState,
    onBackClick: () -> Unit,
    onViewSentRequestsClick: () -> Unit,
    onSosClick: () -> Unit,
    onCategorySelect: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val warningIcon = remember {
        ImageVector.Builder(
            name = "WarningCircle",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).path(
            stroke = SolidColor(SosRed),
            strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(12f, 2f)
            arcTo(10f, 10f, 0f, false, true, 12f, 22f)
            arcTo(10f, 10f, 0f, false, true, 12f, 2f)
            close()
            moveTo(12f, 8f)
            lineTo(12f, 12.5f)
            moveTo(12f, 16f)
            lineTo(12f, 16.1f)
        }.build()
    }

    val categories = listOf(
        stringResource(R.string.support_request_cat_study),
        stringResource(R.string.support_request_cat_relationship),
        stringResource(R.string.support_request_cat_finance),
        stringResource(R.string.support_request_cat_other)
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopBackBar(
                title = stringResource(R.string.support_request_title),
                onBackClick = onBackClick,
                actions = {
                    Text(
                        text = stringResource(R.string.support_request_action_sent),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                            textDecoration = TextDecoration.Underline
                        ),
                        modifier = Modifier
                            .clickable(onClick = onViewSentRequestsClick)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 12.dp, bottom = 32.dp)
        ) {
            // Dòng mô tả dưới tiêu đề
            Text(
                text = stringResource(R.string.support_request_subtitle),
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 13.sp,
                    color = MaterialTheme.appColors.textMuted,
                    lineHeight = 18.sp
                ),
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Thẻ nhóm vấn đề (Problem Category Card)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, MaterialTheme.appColors.cardBorder),
                shadowElevation = 0.5.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.support_request_section_category),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.appColors.textPrimary
                        ),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    categories.forEach { category ->
                        AppRadioOption(
                            selected = category == uiState.selectedCategory,
                            onClick = { onCategorySelect(category) },
                            title = category
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Ô nhập mô tả ngắn
            AppTextArea(
                value = uiState.description,
                onValueChange = onDescriptionChange,
                label = stringResource(R.string.support_request_section_description),
                placeholder = stringResource(R.string.support_request_desc_placeholder),
                minLines = 3
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = "${uiState.description.length}/${uiState.maxDescriptionLength}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (uiState.errorMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                NoticeCallout(text = uiState.errorMessage)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Khung cảnh báo Danger / SOS Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.appColors.sosRedSoft.copy(alpha = 0.85f),
                border = BorderStroke(1.dp, MaterialTheme.appColors.sosRed.copy(alpha = 0.28f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = warningIcon,
                        contentDescription = null,
                        tint = MaterialTheme.appColors.sosRed,
                        modifier = Modifier
                            .size(18.dp)
                            .padding(top = 1.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Row(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.support_request_danger_banner_text),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.5.sp,
                                lineHeight = 17.sp,
                                color = MaterialTheme.appColors.sosRedInk,
                                fontWeight = FontWeight.Medium
                            )
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.support_request_danger_banner_sos),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.5.sp,
                                lineHeight = 17.sp,
                                color = MaterialTheme.appColors.sosRedInk,
                                fontWeight = FontWeight.Bold,
                                textDecoration = TextDecoration.Underline
                            ),
                            modifier = Modifier.clickable(onClick = onSosClick)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Nút Gửi yêu cầu
            PrimaryButton(
                text = stringResource(R.string.support_request_btn_submit),
                onClick = onSubmit,
                isLoading = uiState.isSubmitting
            )
        }
    }
}

@Preview(showBackground = true, name = "Support Request Screen Preview")
@Composable
fun SupportRequestScreenPreview() {
    StudentPsychologicalSupportTheme {
        SupportRequestContent(
            uiState = SupportRequestUiState(
                selectedCategory = "Học tập",
                description = "Em cảm thấy quá tải với các môn đồ án cuối kỳ."
            ),
            onBackClick = {},
            onViewSentRequestsClick = {},
            onSosClick = {},
            onCategorySelect = {},
            onDescriptionChange = {},
            onSubmit = {}
        )
    }
}
