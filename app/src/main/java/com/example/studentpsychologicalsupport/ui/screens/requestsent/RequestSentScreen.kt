package com.example.studentpsychologicalsupport.ui.screens.requestsent

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.studentpsychologicalsupport.R
import com.example.studentpsychologicalsupport.domain.model.SupportRequest
import com.example.studentpsychologicalsupport.domain.model.SupportRequestStatus
import com.example.studentpsychologicalsupport.push.AppFirebaseMessagingService
import com.example.studentpsychologicalsupport.push.FcmRefreshBus
import com.example.studentpsychologicalsupport.ui.components.AppBadge
import com.example.studentpsychologicalsupport.ui.components.AppBadgeStyle
import com.example.studentpsychologicalsupport.ui.components.BottomNavBar
import com.example.studentpsychologicalsupport.ui.components.NavTab
import com.example.studentpsychologicalsupport.ui.components.NoticeCallout
import com.example.studentpsychologicalsupport.ui.components.RatingDialog
import com.example.studentpsychologicalsupport.ui.components.SecondaryButton
import com.example.studentpsychologicalsupport.ui.components.SecondaryButtonStyle
import com.example.studentpsychologicalsupport.ui.components.TopBackBar
import com.example.studentpsychologicalsupport.ui.theme.StudentPsychologicalSupportTheme
import com.example.studentpsychologicalsupport.ui.theme.appColors

/**
 * Màn hình Yêu cầu đã gửi (Screen 3.4).
 * Bám sát thiết kế Stitch:
 * - TopBackBar có tiêu đề "Yêu cầu đã gửi".
 * - Danh sách thẻ yêu cầu hiển thị mã yêu cầu, badge trạng thái (Chờ tiếp nhận, Đã tiếp nhận, Đã chuyển lịch hẹn), nhóm vấn đề và ghi chú phản hồi.
 * - Nút "Gửi yêu cầu mới".
 * - Thanh điều hướng đáy 4 tab.
 */
@Composable
fun RequestSentScreen(
    onBackClick: () -> Unit,
    onNewRequestClick: () -> Unit,
    onTabSelected: (NavTab) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RequestSentViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.onScreenResumed()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        FcmRefreshBus.events.collect { event ->
            if (event.type == AppFirebaseMessagingService.TYPE_SUPPORT_REQUEST_UPDATE) {
                viewModel.loadRequests(showLoading = false)
            }
        }
    }

    RequestSentContent(
        uiState = uiState,
        onBackClick = onBackClick,
        onNewRequestClick = onNewRequestClick,
        onTabSelected = onTabSelected,
        onRetry = { viewModel.retry() },
        onRateClick = { viewModel.onRateClicked(it) },
        onDismissRating = { viewModel.dismissRatingDialog() },
        onSubmitRating = { stars, comment -> viewModel.submitRating(stars, comment) },
        onDismissSuccess = { viewModel.clearRatingMessage() },
        modifier = modifier
    )
}

@Composable
fun RequestSentContent(
    uiState: RequestSentUiState,
    onBackClick: () -> Unit,
    onNewRequestClick: () -> Unit,
    onTabSelected: (NavTab) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    onRateClick: (SupportRequest) -> Unit = {},
    onDismissRating: () -> Unit = {},
    onSubmitRating: (stars: Int, comment: String?) -> Unit = { _, _ -> },
    onDismissSuccess: () -> Unit = {}
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopBackBar(
                title = stringResource(R.string.request_sent_title),
                onBackClick = onBackClick
            )
        },
        bottomBar = {
            BottomNavBar(
                selectedTab = NavTab.HOME,
                onTabSelected = onTabSelected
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

                uiState.errorMessage != null && uiState.requests.isEmpty() -> {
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
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp)
                            .padding(top = 16.dp, bottom = 32.dp)
                    ) {
                        uiState.ratingSuccessMessage?.let { msg ->
                            NoticeCallout(
                                text = msg,
                                backgroundColor = MaterialTheme.appColors.surfaceContainer,
                                textColor = MaterialTheme.colorScheme.primary,
                                iconColor = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.clickable(onClick = onDismissSuccess)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        if (uiState.requests.isEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, MaterialTheme.appColors.cardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = stringResource(R.string.request_sent_empty),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.appColors.textMuted,
                                    modifier = Modifier.padding(20.dp)
                                )
                            }
                        } else {
                            uiState.requests.forEach { request ->
                                RequestSentItemCard(
                                    request = request,
                                    onRateClick = { onRateClick(request) }
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Nút Gửi yêu cầu mới
                        SecondaryButton(
                            text = stringResource(R.string.request_sent_btn_new),
                            onClick = onNewRequestClick,
                            style = SecondaryButtonStyle.OutlinePrimary,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }

    uiState.requestToRate?.let { req ->
        RatingDialog(
            title = "Đánh giá chuyên viên hỗ trợ",
            subtitle = listOfNotNull(req.code, req.assignedCounselorName).joinToString(" · "),
            isSubmitting = uiState.isSubmittingRating,
            errorMessage = uiState.ratingError,
            onDismiss = onDismissRating,
            onSubmit = onSubmitRating
        )
    }
}

/**
 * Thẻ hiển thị một yêu cầu hỗ trợ đã gửi.
 */
@Composable
private fun RequestSentItemCard(
    request: SupportRequest,
    modifier: Modifier = Modifier,
    onRateClick: () -> Unit = {}
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = tween(durationMillis = 200)),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, MaterialTheme.appColors.cardBorder),
        shadowElevation = 0.5.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Hàng 1: Mã yêu cầu & Badge trạng thái
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = request.code,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.appColors.textPrimary
                    )
                )

                val (badgeText, badgeStyle) = when (request.status) {
                    SupportRequestStatus.PENDING -> Pair(
                        stringResource(R.string.request_sent_status_pending),
                        AppBadgeStyle.Warning
                    )
                    SupportRequestStatus.ACCEPTED -> Pair(
                        stringResource(R.string.request_sent_status_accepted),
                        AppBadgeStyle.Success
                    )
                    SupportRequestStatus.CONVERTED_TO_APPOINTMENT -> Pair(
                        "Đã hoàn tất",
                        AppBadgeStyle.Info
                    )
                }
                AppBadge(text = badgeText, style = badgeStyle)
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Hàng 2: Nhóm vấn đề
            Text(
                text = request.category,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.appColors.textPrimary
                )
            )

            if (!request.assignedCounselorName.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Chuyên viên phụ trách: ${request.assignedCounselorName}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary
                    )
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Hàng 3: Thời gian gửi và ghi chú tiến trình
            Text(
                text = "${request.submittedAt} · ${request.statusNote}",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 11.5.sp,
                    color = MaterialTheme.appColors.textMuted,
                    lineHeight = 16.sp
                )
            )

            if (!request.resolutionNote.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.appColors.surfaceLow)
                        .border(1.dp, MaterialTheme.appColors.surfaceHigh, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "Phản hồi từ chuyên viên",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = request.resolutionNote,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.5.sp,
                            color = MaterialTheme.appColors.textPrimary,
                            lineHeight = 18.sp
                        )
                    )
                }
            }

            if (request.myRatingStars != null || request.canRate) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (request.myRatingStars != null) {
                        AppBadge(
                            text = "★ ${request.myRatingStars}/5 · Đã đánh giá",
                            style = AppBadgeStyle.Warning
                        )
                    } else {
                        TextButton(onClick = onRateClick) {
                            Text(
                                text = "Đánh giá chuyên viên",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = MaterialTheme.appColors.warningAmber,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Request Sent Screen Preview")
@Composable
fun RequestSentScreenPreview() {
    StudentPsychologicalSupportTheme {
        RequestSentContent(
            uiState = RequestSentUiState(
                isLoading = false,
                requests = listOf(
                    SupportRequest(
                        id = "req-03",
                        code = "[YC-mã 3]",
                        category = "Học tập",
                        description = "Áp lực thi cử",
                        status = SupportRequestStatus.PENDING,
                        submittedAt = "Gửi hôm nay 09:30",
                        statusNote = "Chưa có chuyên viên phân loại"
                    ),
                    SupportRequest(
                        id = "req-02",
                        code = "[YC-mã 2]",
                        category = "Quan hệ",
                        description = "Bất đồng quan điểm",
                        status = SupportRequestStatus.ACCEPTED,
                        submittedAt = "Gửi hôm qua 14:00",
                        statusNote = "Chuyên viên sẽ liên hệ sớm"
                    ),
                    SupportRequest(
                        id = "req-01",
                        code = "[YC-mã 1]",
                        category = "Tài chính",
                        description = "Chi phí sinh hoạt",
                        status = SupportRequestStatus.CONVERTED_TO_APPOINTMENT,
                        submittedAt = "Gửi 10/10/2026",
                        statusNote = "Xem tại mục Lịch hẹn"
                    )
                )
            ),
            onBackClick = {},
            onNewRequestClick = {},
            onTabSelected = {},
            onRetry = {}
        )
    }
}
