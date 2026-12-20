package com.example.studentpsychologicalsupport.ui.screens.alerts

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.platform.LocalContext
import com.example.studentpsychologicalsupport.ui.components.UserAvatarCircle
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.studentpsychologicalsupport.R
import com.example.studentpsychologicalsupport.domain.model.StudentAlert
import com.example.studentpsychologicalsupport.push.AppFirebaseMessagingService
import com.example.studentpsychologicalsupport.push.FcmRefreshBus
import com.example.studentpsychologicalsupport.ui.components.AppBadge
import com.example.studentpsychologicalsupport.ui.components.AppBadgeStyle
import com.example.studentpsychologicalsupport.ui.components.AppConfirmDialog
import com.example.studentpsychologicalsupport.ui.components.NoticeCallout
import com.example.studentpsychologicalsupport.ui.components.SecondaryButton
import com.example.studentpsychologicalsupport.ui.theme.CardBorder
import com.example.studentpsychologicalsupport.ui.theme.StudentPsychologicalSupportTheme
import com.example.studentpsychologicalsupport.ui.theme.TealPrimary
import com.example.studentpsychologicalsupport.ui.theme.TextMuted
import com.example.studentpsychologicalsupport.ui.theme.appColors
import com.example.studentpsychologicalsupport.ui.theme.spacing

private val LogoutAlertsIcon: ImageVector by lazy {
    val pathStr = "M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4m7 14l5-5-5-5m5 5H9"
    ImageVector.Builder(
        name = "LogoutAlerts",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).addPath(
        pathData = PathParser().parsePathString(pathStr).toNodes(),
        stroke = SolidColor(TextMuted),
        strokeLineWidth = 2.2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
    ).build()
}

private val ArrowBackGreenIcon: ImageVector by lazy {
    val pathStr = "M19 12H5m7 7l-7-7 7-7"
    ImageVector.Builder(
        name = "ArrowBackGreen",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).addPath(
        pathData = PathParser().parsePathString(pathStr).toNodes(),
        stroke = SolidColor(TealPrimary),
        strokeLineWidth = 2.2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
    ).build()
}

/**
 * Màn hình Danh sách cảnh báo dành cho Người liên hệ an toàn (Screen 5.4).
 * Vai trò: [UserRole.CONTACT].
 */
@Composable
fun AlertsScreen(
    modifier: Modifier = Modifier,
    viewModel: AlertsViewModel = viewModel(),
    onAlertClick: (String) -> Unit = {},
    onAcceptInvitationClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {},
    onBackToLoginClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current
    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val mimeType = context.contentResolver.getType(uri) ?: "image/jpeg"
            val bytes = runCatching {
                context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            }.getOrNull()
            if (bytes != null) {
                viewModel.uploadAvatar(bytes, mimeType)
            }
        }
    }

    // Quay lại từ màn nhập mã lời mời hoặc chuyển tab về app: làm mới âm thầm danh sách cảnh báo
    var returned by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (returned) viewModel.loadAlerts(silent = true) else returned = true
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadAlerts(silent = true)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        FcmRefreshBus.events.collect { event ->
            if (event.type == AppFirebaseMessagingService.TYPE_SOS_ALERT ||
                event.type == AppFirebaseMessagingService.TYPE_CONTACT_ALERT_UPDATE
            ) {
                viewModel.loadAlerts(silent = true)
            }
        }
    }

    AlertsContent(
        modifier = modifier,
        uiState = uiState,
        onAlertClick = onAlertClick,
        onRefreshClick = { viewModel.loadAlerts(silent = true) },
        onAcceptInvitationClick = onAcceptInvitationClick,
        onLogoutClick = onLogoutClick,
        onBackToLoginClick = onBackToLoginClick,
        onPickAvatar = {
            avatarPicker.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        },
        onDeleteAvatar = { viewModel.deleteAvatar() }
    )
}

@Composable
fun AlertsContent(
    uiState: AlertsUiState,
    modifier: Modifier = Modifier,
    onAlertClick: (String) -> Unit = {},
    onRefreshClick: () -> Unit = {},
    onAcceptInvitationClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {},
    onBackToLoginClick: () -> Unit = {},
    onPickAvatar: () -> Unit = {},
    onDeleteAvatar: () -> Unit = {}
) {
    var showLogoutDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (uiState.isLoading && uiState.studentName.isEmpty()) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.primary
                )
            } else if (uiState.isAccessDenied) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(MaterialTheme.spacing.medium),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    NoticeCallout(text = stringResource(R.string.module5_access_denied))
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = MaterialTheme.spacing.medium, vertical = MaterialTheme.spacing.large)
                ) {
                    // Header with Logout icon button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.alerts_title),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 26.sp
                            ),
                            color = MaterialTheme.appColors.textPrimary
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            TextButton(onClick = onRefreshClick) {
                                Text(
                                    text = stringResource(R.string.emergency_alert_refresh),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(
                                onClick = { showLogoutDialog = true },
                                modifier = Modifier
                                    .size(48.dp)
                                    .border(1.dp, CardBorder, CircleShape)
                                    .clip(CircleShape)
                                    .background(Color.White)
                            ) {
                                Icon(
                                    imageVector = LogoutAlertsIcon,
                                    contentDescription = stringResource(R.string.alerts_logout_cd),
                                    tint = MaterialTheme.appColors.textMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))

                    if (uiState.errorMessage != null) {
                        NoticeCallout(text = uiState.errorMessage)
                        Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
                    }

                    if (uiState.avatarMessage != null) {
                        NoticeCallout(text = uiState.avatarMessage)
                        Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
                    }

                    // Thẻ hồ sơ & ảnh đại diện của người liên hệ
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White)
                            .border(1.dp, CardBorder, RoundedCornerShape(18.dp))
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        UserAvatarCircle(
                            avatarUrl = uiState.avatarUrl,
                            fullName = uiState.contactFullName,
                            size = 48.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = uiState.contactFullName,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.appColors.textPrimary
                            )
                            Text(
                                text = "Tài khoản người liên hệ",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.appColors.textMuted
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            TextButton(onClick = onPickAvatar, enabled = !uiState.isUploadingAvatar) {
                                Text(
                                    text = if (uiState.isUploadingAvatar) "Đang tải..." else "Đổi ảnh",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            if (!uiState.avatarUrl.isNullOrBlank()) {
                                TextButton(onClick = onDeleteAvatar, enabled = !uiState.isUploadingAvatar) {
                                    Text(
                                        text = "Xóa ảnh",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))

                    // Đã có tài khoản mà được thêm một sinh viên khác mời: nhập mã sinh viên đó đọc cho
                    SecondaryButton(
                        text = stringResource(R.string.alerts_accept_invitation),
                        onClick = onAcceptInvitationClick,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))

                    // Student & Role Info Card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White)
                            .border(1.dp, CardBorder, RoundedCornerShape(18.dp))
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Column {
                            InfoRow(
                                label = stringResource(R.string.alerts_label_student),
                                value = uiState.studentName
                            )
                            HorizontalDivider(color = MaterialTheme.appColors.surfaceLow)
                            InfoRow(
                                label = stringResource(R.string.alerts_label_role),
                                value = uiState.roleTitle
                            )
                            HorizontalDivider(color = MaterialTheme.appColors.surfaceLow)
                            InfoRow(
                                label = stringResource(R.string.alerts_label_permission),
                                value = uiState.permissionStatus
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(MaterialTheme.spacing.large))

                    // Section: Cảnh báo đang mở
                    Text(
                        text = stringResource(R.string.alerts_section_active),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.appColors.textPrimary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    if (uiState.activeAlerts.isEmpty()) {
                        Text(
                            text = stringResource(R.string.alerts_empty_active),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        uiState.activeAlerts.forEach { alert ->
                            ActiveAlertCard(
                                alert = alert,
                                onRespondClick = { onAlertClick(alert.id) }
                            )
                            Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
                        }
                    }

                    Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))

                    // Section: Trước đây
                    Text(
                        text = stringResource(R.string.alerts_section_past),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.appColors.textPrimary
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    if (uiState.pastAlerts.isEmpty()) {
                        Text(
                            text = stringResource(R.string.alerts_empty_past),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        uiState.pastAlerts.forEach { alert ->
                            PastAlertCard(alert = alert)
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(MaterialTheme.spacing.extraLarge))

                    // Footer: Back to standard login button + Note
                    OutlinedButton(
                        onClick = onBackToLoginClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.appColors.cardBorderMuted),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White,
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(
                            imageVector = ArrowBackGreenIcon,
                            contentDescription = null,
                            modifier = Modifier.size(19.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.alerts_back_to_login),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = stringResource(R.string.alerts_footer_note),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        ),
                        color = MaterialTheme.appColors.textMuted
                    )

                    Spacer(modifier = Modifier.height(MaterialTheme.spacing.large))
                }
            }
        }
    }

    if (showLogoutDialog) {
        AppConfirmDialog(
            title = stringResource(R.string.alerts_logout_dialog_title),
            message = stringResource(R.string.alerts_logout_dialog_message),
            confirmText = stringResource(R.string.alerts_logout_dialog_confirm),
            dismissText = stringResource(R.string.alerts_logout_dialog_cancel),
            isDestructive = true,
            onConfirm = {
                showLogoutDialog = false
                onLogoutClick()
            },
            onDismiss = { showLogoutDialog = false }
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.appColors.textMuted
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.appColors.textPrimary
        )
    }
}

@Composable
private fun ActiveAlertCard(
    alert: StudentAlert,
    onRespondClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .border(1.5.dp, MaterialTheme.appColors.sosRed, RoundedCornerShape(18.dp))
            .padding(MaterialTheme.spacing.medium)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = stringResource(R.string.alerts_item_title),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    ),
                    color = MaterialTheme.appColors.sosRedInk
                )

                AppBadge(
                    text = alert.statusText,
                    style = AppBadgeStyle.Danger
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "${alert.eventCode} · ${alert.timestamp}",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                color = MaterialTheme.appColors.textMuted
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = stringResource(R.string.alerts_action_respond),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp
                ),
                color = MaterialTheme.appColors.secondaryOcean,
                modifier = Modifier.clickable { onRespondClick() }
            )
        }
    }
}

@Composable
private fun PastAlertCard(alert: StudentAlert) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .border(1.dp, CardBorder, RoundedCornerShape(18.dp))
            .padding(MaterialTheme.spacing.medium)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = alert.eventCode,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.appColors.textPrimary
                )

                AppBadge(
                    text = alert.statusText,
                    style = if (alert.statusText.contains("bấm nhầm", ignoreCase = true)) {
                        AppBadgeStyle.Info
                    } else {
                        AppBadgeStyle.Neutral
                    }
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = alert.timestamp,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                color = MaterialTheme.appColors.textMuted
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AlertsScreenPreview() {
    StudentPsychologicalSupportTheme {
        AlertsContent(
            uiState = AlertsUiState(
                studentName = "Nguyễn Văn A",
                roleTitle = "Liên hệ chính",
                permissionStatus = "Đang hiệu lực",
                activeAlerts = listOf(
                    StudentAlert(
                        id = "1",
                        eventCode = "SK-8921",
                        studentName = "Nguyễn Văn A",
                        timestamp = "14:30, 23/10/2026",
                        isClosed = false,
                        statusText = "Chưa phản hồi"
                    )
                ),
                pastAlerts = listOf(
                    StudentAlert(
                        id = "2",
                        eventCode = "SK-7712",
                        studentName = "Nguyễn Văn A",
                        timestamp = "20/10/2026",
                        isClosed = true,
                        statusText = "Đã kết thúc"
                    )
                )
            )
        )
    }
}
