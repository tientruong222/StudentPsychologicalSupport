package com.example.studentpsychologicalsupport.ui.screens.profile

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studentpsychologicalsupport.R
import com.example.studentpsychologicalsupport.domain.model.CounselorGuidance
import com.example.studentpsychologicalsupport.ui.components.AppBadge
import com.example.studentpsychologicalsupport.ui.components.AppBadgeStyle
import com.example.studentpsychologicalsupport.ui.components.BottomNavBar
import com.example.studentpsychologicalsupport.ui.components.NavTab
import com.example.studentpsychologicalsupport.ui.components.NoticeCallout
import com.example.studentpsychologicalsupport.ui.components.SecondaryButton
import com.example.studentpsychologicalsupport.ui.components.UserAvatarCircle
import com.example.studentpsychologicalsupport.ui.theme.StudentPsychologicalSupportTheme
import com.example.studentpsychologicalsupport.ui.theme.appColors
import com.example.studentpsychologicalsupport.ui.theme.spacing

/**
 * Màn hình Hồ sơ (Screen 2.2) — Tab "Hồ sơ" trong Bottom Navigation.
 * Bám sát thiết kế Stitch:
 * - Thẻ trạng thái hỗ trợ & thông tin chuyên viên phụ trách.
 * - Danh sách hướng dẫn & lời khuyên từ các buổi tham vấn.
 * - Ghi chú quyền riêng tư: "Bạn chỉ thấy phần chuyên viên chọn chia sẻ...".
 * - Thanh điều hướng đáy 4 tab (tab Hồ sơ active).
 */
@Composable
fun ProfileScreen(
    onTabSelected: (NavTab) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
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

    ProfileContent(
        uiState = uiState,
        onTabSelected = onTabSelected,
        onRefresh = { viewModel.refresh() },
        onRetry = { viewModel.retry() },
        modifier = modifier
    )
}

@Composable
fun ProfileContent(
    uiState: ProfileUiState,
    onTabSelected: (NavTab) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    onRefresh: () -> Unit = {}
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            BottomNavBar(
                selectedTab = NavTab.PROFILE,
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

                uiState.errorMessage != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp, vertical = 24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        NoticeCallout(
                            text = uiState.errorMessage
                        )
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
                            .padding(top = 24.dp, bottom = 32.dp)
                    ) {
                        // Header màn hình + Làm mới
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.profile_title),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.appColors.textPrimary
                                )
                            )
                            Text(
                                text = stringResource(R.string.profile_refresh_button),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier
                                    .clickable(onClick = onRefresh)
                                    .padding(vertical = 4.dp, horizontal = 6.dp)
                            )
                        }

                        // Thẻ tóm tắt hồ sơ (ProfileStatusCard)
                        ProfileStatusCard(
                            status = uiState.status,
                            counselorName = uiState.counselorName ?: "—",
                            counselorAvatarUrl = uiState.counselorAvatarUrl,
                            assignedDate = uiState.assignedDate ?: "—"
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // Tiêu đề phần hướng dẫn từ chuyên viên
                        Text(
                            text = stringResource(R.string.profile_guidance_section_title),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.appColors.textPrimary
                            ),
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        // Danh sách hướng dẫn
                        if (uiState.guidances.isEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White,
                                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.appColors.cardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = stringResource(R.string.profile_guidance_empty),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.appColors.textMuted,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        } else {
                            uiState.guidances.forEach { guidance ->
                                GuidanceCard(guidance = guidance)
                                Spacer(modifier = Modifier.height(12.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Ghi chú bảo mật chân trang
                        Text(
                            text = stringResource(R.string.profile_disclaimer),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                color = MaterialTheme.appColors.textMuted
                            ),
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Thẻ hiển thị tóm tắt tình trạng hồ sơ và thông tin tiếp nhận.
 */
@Composable
private fun ProfileStatusCard(
    status: String,
    counselorName: String,
    assignedDate: String,
    modifier: Modifier = Modifier,
    counselorAvatarUrl: String? = null
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.appColors.cardBorder),
        shadowElevation = 0.5.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Tiêu đề thẻ và badge trạng thái
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.profile_card_title),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.appColors.textPrimary
                    )
                )
                AppBadge(
                    text = status,
                    style = if (status == stringResource(R.string.profile_status_supporting)) {
                        AppBadgeStyle.Success
                    } else {
                        AppBadgeStyle.Neutral
                    }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Dòng thông tin: Chuyên viên phụ trách
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.profile_counselor_label),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.appColors.textMuted
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (counselorName != "—") {
                        UserAvatarCircle(
                            avatarUrl = counselorAvatarUrl,
                            fullName = counselorName,
                            size = 32.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = counselorName,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.appColors.textPrimary
                        )
                    )
                }
            }

            HorizontalDivider(
                color = MaterialTheme.appColors.surfaceLow,
                thickness = 1.dp,
                modifier = Modifier.padding(vertical = 12.dp)
            )

            // Dòng thông tin: Tiếp nhận từ
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.profile_assigned_date_label),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.appColors.textMuted
                )
                Text(
                    text = assignedDate,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.appColors.textPrimary
                    )
                )
            }
        }
    }
}

/**
 * Thẻ ghi nhận lời khuyên / hướng dẫn sau mỗi buổi tham vấn.
 */
@Composable
private fun GuidanceCard(
    guidance: CounselorGuidance,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.appColors.cardBorder),
        shadowElevation = 0.5.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Tiêu đề buổi và badge "Được chia sẻ"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = guidance.sessionTitle.uppercase(),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                        color = MaterialTheme.appColors.textMuted
                    )
                )
                if (guidance.isShared) {
                    AppBadge(
                        text = stringResource(R.string.profile_guidance_badge_shared),
                        style = AppBadgeStyle.Info
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Nội dung hướng dẫn / lời khuyên
            Text(
                text = guidance.adviceText,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.appColors.textPrimary,
                    lineHeight = 20.sp
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Lịch hẹn tiếp theo
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.profile_next_appointment_label) + " ",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.appColors.textMuted
                    )
                )
                Text(
                    text = guidance.nextAppointmentInfo ?: "—",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.appColors.textPrimary
                    )
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Profile Screen Preview")
@Composable
fun ProfileScreenPreview() {
    StudentPsychologicalSupportTheme {
        ProfileContent(
            uiState = ProfileUiState(
                isLoading = false,
                counselorName = "ThS. Trần Thị Mai",
                assignedDate = "15/10/2026",
                status = "Đang hỗ trợ",
                guidances = listOf(
                    CounselorGuidance(
                        id = "gd-02",
                        sessionTitle = "BUỔI 18/10/2026",
                        isShared = true,
                        adviceText = "Thực hiện bài tập thở 4-7-8 trước khi ngủ. Ghi nhật ký cảm xúc 3 lần/tuần để nhận diện yếu tố kích hoạt lo âu.",
                        nextAppointmentInfo = "25/10/2026 09:30"
                    ),
                    CounselorGuidance(
                        id = "gd-01",
                        sessionTitle = "BUỔI 10/10/2026",
                        isShared = true,
                        adviceText = "Xây dựng lại thời gian biểu học tập và nghỉ ngơi hợp lý. Tạm dừng sử dụng thiết bị điện tử 30 phút trước khi ngủ.",
                        nextAppointmentInfo = null
                    )
                )
            ),
            onTabSelected = {},
            onRetry = {}
        )
    }
}
