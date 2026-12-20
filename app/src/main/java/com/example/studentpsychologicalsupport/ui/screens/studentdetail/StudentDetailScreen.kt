package com.example.studentpsychologicalsupport.ui.screens.studentdetail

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studentpsychologicalsupport.R
import com.example.studentpsychologicalsupport.domain.model.StudentProfile
import com.example.studentpsychologicalsupport.ui.components.AppBadge
import com.example.studentpsychologicalsupport.ui.components.AppBadgeStyle
import com.example.studentpsychologicalsupport.ui.components.AppConfirmDialog
import com.example.studentpsychologicalsupport.ui.components.BottomNavBar
import com.example.studentpsychologicalsupport.ui.components.NavTab
import com.example.studentpsychologicalsupport.ui.components.NoticeCallout
import com.example.studentpsychologicalsupport.ui.components.SecondaryButton
import com.example.studentpsychologicalsupport.ui.components.UserAvatarCircle
import com.example.studentpsychologicalsupport.ui.theme.CardBorderMuted
import com.example.studentpsychologicalsupport.ui.theme.StudentPsychologicalSupportTheme
import com.example.studentpsychologicalsupport.ui.theme.appColors

/**
 * Màn hình Cá nhân - Hồ sơ sinh viên (Screen 2.3) — Tab "Cá nhân" trong Bottom Navigation.
 * Bám sát thiết kế Stitch:
 * - Avatar tròn viết tắt & thông tin sinh viên (Họ tên, MSSV, Khoa, Lớp).
 * - Nhóm cài đặt 1: Thông tin cá nhân, Người liên hệ an toàn, Thêm người liên hệ, Quyền dữ liệu.
 * - Nhóm cài đặt 2: Yêu cầu đã gửi, Đổi mật khẩu.
 * - Khối ghi chú bảo mật tiền sử tâm lý (nếu có, bảo vệ nghiêm ngặt, không ghi log).
 * - Nút Đăng xuất kèm hộp thoại xác nhận.
 * - Thanh điều hướng đáy 4 tab (tab Cá nhân active).
 */
@Composable
fun StudentDetailScreen(
    onPersonalInfoClick: () -> Unit,
    onSafeContactsClick: () -> Unit,
    onAddContactClick: () -> Unit,
    onDataPrivacyClick: () -> Unit,
    onSubmittedRequestsClick: () -> Unit,
    onChangePasswordClick: () -> Unit,
    onLogoutSuccess: () -> Unit,
    onTabSelected: (NavTab) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: StudentDetailViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    onLocationSettingsClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadStudentProfile()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(uiState.isLoggedOut) {
        if (uiState.isLoggedOut) {
            onLogoutSuccess()
        }
    }

    StudentDetailContent(
        uiState = uiState,
        onPersonalInfoClick = onPersonalInfoClick,
        onSafeContactsClick = onSafeContactsClick,
        onAddContactClick = onAddContactClick,
        onDataPrivacyClick = onDataPrivacyClick,
        onLocationSettingsClick = onLocationSettingsClick,
        onSubmittedRequestsClick = onSubmittedRequestsClick,
        onChangePasswordClick = onChangePasswordClick,
        onLogoutClick = { viewModel.onLogoutClicked() },
        onConfirmLogout = { viewModel.onConfirmLogout() },
        onDismissLogoutDialog = { viewModel.onDismissLogoutDialog() },
        onTabSelected = onTabSelected,
        onRetry = { viewModel.retry() },
        modifier = modifier
    )
}

@Composable
fun StudentDetailContent(
    uiState: StudentDetailUiState,
    onPersonalInfoClick: () -> Unit,
    onSafeContactsClick: () -> Unit,
    onAddContactClick: () -> Unit,
    onDataPrivacyClick: () -> Unit,
    onSubmittedRequestsClick: () -> Unit,
    onChangePasswordClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onConfirmLogout: () -> Unit,
    onDismissLogoutDialog: () -> Unit,
    onTabSelected: (NavTab) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    onLocationSettingsClick: () -> Unit = {}
) {
    val chevronIcon = remember {
        ImageVector.Builder(
            name = "ChevronRight",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).addPath(
            pathData = PathParser().parsePathString("M9 5l7 7-7 7").toNodes(),
            stroke = SolidColor(CardBorderMuted),
            strokeLineWidth = 2.2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ).build()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            BottomNavBar(
                selectedTab = NavTab.ACCOUNT,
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

                uiState.errorMessage != null && uiState.profile == null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp, vertical = 24.dp),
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
                    val profile = uiState.profile
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp)
                            .padding(top = 24.dp, bottom = 32.dp)
                    ) {
                        // Tiêu đề màn hình
                        Text(
                            text = stringResource(R.string.student_detail_title),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.appColors.textPrimary
                            ),
                            modifier = Modifier.padding(bottom = 20.dp)
                        )

                        // Header hồ sơ người dùng (Avatar + Tên + Thông tin lớp/khoa)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 24.dp)
                        ) {
                            // Avatar tròn ảnh đại diện hoặc chữ viết tắt động theo họ tên
                            UserAvatarCircle(
                                avatarUrl = profile?.avatarUrl,
                                fullName = profile?.fullName,
                                size = 52.dp,
                                containerColor = MaterialTheme.appColors.surfaceContainer,
                                contentColor = MaterialTheme.colorScheme.primary
                            )

                            Column(
                                modifier = Modifier
                                    .padding(start = 14.dp)
                                    .weight(1f)
                            ) {
                                Text(
                                    text = profile?.fullName ?: "Sinh viên",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.appColors.textPrimary
                                    )
                                )
                                Text(
                                    text = "${profile?.studentCode ?: ""} · ${profile?.faculty ?: ""} · ${profile?.className ?: ""}",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 12.sp,
                                        color = MaterialTheme.appColors.textMuted
                                    ),
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }

                        // Nhóm cài đặt 1
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, MaterialTheme.appColors.cardBorder),
                            shadowElevation = 0.5.dp
                        ) {
                            Column {
                                // Mục: Thông tin cá nhân
                                SettingMenuItem(
                                    title = stringResource(R.string.student_detail_menu_personal_info),
                                    subtitle = stringResource(R.string.student_detail_menu_personal_info_sub),
                                    chevronIcon = chevronIcon,
                                    onClick = onPersonalInfoClick
                                )

                                HorizontalDivider(color = MaterialTheme.appColors.surfaceLow, thickness = 1.dp)

                                // Mục: Người liên hệ an toàn
                                val contactsSub = stringResource(
                                    R.string.student_detail_menu_safe_contacts_sub_format,
                                    profile?.verifiedContactsCount ?: 0,
                                    profile?.pendingContactsCount ?: 0
                                )
                                SettingMenuItem(
                                    title = stringResource(R.string.student_detail_menu_safe_contacts),
                                    subtitle = contactsSub,
                                    chevronIcon = chevronIcon,
                                    onClick = onSafeContactsClick
                                )

                                HorizontalDivider(color = MaterialTheme.appColors.surfaceLow, thickness = 1.dp)

                                // Mục: Thêm người liên hệ
                                SettingMenuItem(
                                    title = stringResource(R.string.student_detail_menu_add_contact),
                                    subtitle = null,
                                    chevronIcon = chevronIcon,
                                    onClick = onAddContactClick
                                )

                                HorizontalDivider(color = MaterialTheme.appColors.surfaceLow, thickness = 1.dp)

                                // Mục: Quyền sử dụng dữ liệu
                                SettingMenuItem(
                                    title = stringResource(R.string.student_detail_menu_data_privacy),
                                    subtitle = stringResource(R.string.student_detail_menu_data_privacy_sub),
                                    chevronIcon = chevronIcon,
                                    onClick = onDataPrivacyClick
                                )

                                HorizontalDivider(color = MaterialTheme.appColors.surfaceLow, thickness = 1.dp)

                                // Mục: Cài đặt chia sẻ vị trí
                                SettingMenuItem(
                                    title = "Cài đặt chia sẻ vị trí",
                                    subtitle = "Tùy chọn gửi tọa độ GPS khi bấm SOS",
                                    chevronIcon = chevronIcon,
                                    onClick = onLocationSettingsClick
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Nhóm cài đặt 2
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, MaterialTheme.appColors.cardBorder),
                            shadowElevation = 0.5.dp
                        ) {
                            Column {
                                // Mục: Yêu cầu đã gửi
                                SettingMenuItem(
                                    title = stringResource(R.string.student_detail_menu_submitted_requests),
                                    subtitle = null,
                                    chevronIcon = chevronIcon,
                                    onClick = onSubmittedRequestsClick
                                )

                                HorizontalDivider(color = MaterialTheme.appColors.surfaceLow, thickness = 1.dp)

                                // Mục: Đổi mật khẩu
                                SettingMenuItem(
                                    title = stringResource(R.string.student_detail_menu_change_password),
                                    subtitle = null,
                                    chevronIcon = chevronIcon,
                                    onClick = onChangePasswordClick
                                )
                            }
                        }

                        // Khối ghi chú tiền sử tâm lý (nếu có dữ liệu)
                        if (!profile?.psychologicalHistoryNotes.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, MaterialTheme.appColors.cardBorder),
                                shadowElevation = 0.5.dp
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = stringResource(R.string.student_detail_history_title),
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.appColors.textPrimary
                                            )
                                        )
                                        AppBadge(
                                            text = stringResource(R.string.student_detail_history_badge),
                                            style = AppBadgeStyle.Neutral
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text(
                                        text = profile?.psychologicalHistoryNotes ?: "",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontSize = 13.sp,
                                            lineHeight = 19.sp,
                                            color = MaterialTheme.appColors.textPrimary
                                        )
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text(
                                        text = stringResource(R.string.student_detail_history_confidential_notice),
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontSize = 12.sp,
                                            lineHeight = 16.sp,
                                            color = MaterialTheme.appColors.textMuted
                                        )
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Nút Đăng xuất
                        SecondaryButton(
                            text = stringResource(R.string.student_detail_btn_logout),
                            onClick = onLogoutClick,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }

    // Hộp thoại xác nhận đăng xuất
    if (uiState.showLogoutDialog) {
        AppConfirmDialog(
            title = stringResource(R.string.student_detail_logout_dialog_title),
            message = stringResource(R.string.student_detail_logout_dialog_message),
            confirmText = stringResource(R.string.student_detail_logout_confirm),
            dismissText = stringResource(R.string.student_detail_logout_dismiss),
            isDestructive = true,
            onConfirm = onConfirmLogout,
            onDismiss = onDismissLogoutDialog
        )
    }
}

/**
 * Một mục tùy chọn trong danh sách cài đặt với tiêu đề, phụ đề tùy chọn và icon mũi tên.
 */
@Composable
private fun SettingMenuItem(
    title: String,
    subtitle: String?,
    chevronIcon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.appColors.textPrimary
                )
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        color = MaterialTheme.appColors.textMuted
                    ),
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
        Icon(
            imageVector = chevronIcon,
            contentDescription = null,
            tint = MaterialTheme.appColors.cardBorderMuted,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Preview(showBackground = true, name = "Student Detail Screen Preview")
@Composable
fun StudentDetailScreenPreview() {
    StudentPsychologicalSupportTheme {
        StudentDetailContent(
            uiState = StudentDetailUiState(
                isLoading = false,
                profile = StudentProfile(
                    id = "std-001",
                    fullName = "Nguyễn Văn An",
                    studentCode = "20210001",
                    faculty = "Công nghệ Thông tin",
                    className = "K66-CLC",
                    email = "an.nv210001@sis.hust.edu.vn",
                    phoneNumber = "0987654321",
                    counselorName = "ThS. Trần Thị Mai",
                    assignedDate = "15/10/2026",
                    status = "Đang hỗ trợ",
                    verifiedContactsCount = 1,
                    pendingContactsCount = 1,
                    psychologicalHistoryNotes = "Ghi nhận căng thẳng học tập và rối loạn giấc ngủ nhẹ kỳ 1 năm 2025. Đang trong lộ trình tư vấn hỗ trợ thích nghi."
                )
            ),
            onPersonalInfoClick = {},
            onSafeContactsClick = {},
            onAddContactClick = {},
            onDataPrivacyClick = {},
            onSubmittedRequestsClick = {},
            onChangePasswordClick = {},
            onLogoutClick = {},
            onConfirmLogout = {},
            onDismissLogoutDialog = {},
            onTabSelected = {},
            onRetry = {}
        )
    }
}
