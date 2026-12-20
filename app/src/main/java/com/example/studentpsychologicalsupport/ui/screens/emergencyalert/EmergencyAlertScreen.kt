package com.example.studentpsychologicalsupport.ui.screens.emergencyalert

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.studentpsychologicalsupport.R
import com.example.studentpsychologicalsupport.core.EmergencyContacts
import com.example.studentpsychologicalsupport.core.PhoneDialerHelper
import com.example.studentpsychologicalsupport.push.AppFirebaseMessagingService
import com.example.studentpsychologicalsupport.push.FcmRefreshBus
import kotlinx.coroutines.delay
import com.example.studentpsychologicalsupport.domain.model.AlertResponseChoice
import com.example.studentpsychologicalsupport.domain.model.StudentAlert
import com.example.studentpsychologicalsupport.ui.components.NoticeCallout
import com.example.studentpsychologicalsupport.ui.theme.CardBorderMuted
import com.example.studentpsychologicalsupport.ui.theme.SecondaryOcean
import com.example.studentpsychologicalsupport.ui.theme.SosRed
import com.example.studentpsychologicalsupport.ui.theme.StudentPsychologicalSupportTheme
import com.example.studentpsychologicalsupport.ui.theme.TealPrimary
import com.example.studentpsychologicalsupport.ui.theme.appColors
import com.example.studentpsychologicalsupport.ui.theme.spacing

private val ArrowBackWhiteIcon: ImageVector by lazy {
    val pathStr = "M15 19l-7-7 7-7"
    ImageVector.Builder(
        name = "ArrowBackWhite",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).addPath(
        pathData = PathParser().parsePathString(pathStr).toNodes(),
        stroke = SolidColor(Color.White),
        strokeLineWidth = 2.5f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
    ).build()
}

private val PhoneCallIcon: ImageVector by lazy {
    val pathStr = "M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72 12.84 12.84 0 0 0 .7 2.81 2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45 12.84 12.84 0 0 0 2.81.7A2 2 0 0 1 22 16.92z"
    ImageVector.Builder(
        name = "PhoneCall",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).addPath(
        pathData = PathParser().parsePathString(pathStr).toNodes(),
        stroke = SolidColor(Color.White),
        strokeLineWidth = 2.2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
    ).build()
}

private val LocationPinAlertIcon: ImageVector by lazy {
    val pathStr = "M5.05 4.05a7 7 0 1 1 9.9 9.9L10 18.9l-4.95-4.95a7 7 0 0 1 0-9.9zM10 11a2 2 0 1 0 0-4 2 2 0 0 0 0 4z"
    ImageVector.Builder(
        name = "LocationPinAlert",
        defaultWidth = 20.dp,
        defaultHeight = 20.dp,
        viewportWidth = 20f,
        viewportHeight = 20f
    ).addPath(
        pathData = PathParser().parsePathString(pathStr).toNodes(),
        fill = SolidColor(SosRed)
    ).build()
}

private val ArrowRightBlueIcon: ImageVector by lazy {
    val pathStr = "M13.5 4.5L21 12m0 0l-7.5 7.5M21 12H3"
    ImageVector.Builder(
        name = "ArrowRightBlue",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).addPath(
        pathData = PathParser().parsePathString(pathStr).toNodes(),
        stroke = SolidColor(SecondaryOcean),
        strokeLineWidth = 2.5f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
    ).build()
}

private val InfoCirclePrivacyIcon: ImageVector by lazy {
    val pathStr = "M18 10a8 8 0 1 1-16 0 8 8 0 0 1 16 0zm-7-4a1 1 0 1 1-2 0 1 1 0 0 1 2 0zM9 9a1 1 0 0 0 0 2v3a1 1 0 0 0 1 1h1a1 1 0 1 0 0-2v-3a1 1 0 0 0-1-1H9z"
    ImageVector.Builder(
        name = "InfoCirclePrivacy",
        defaultWidth = 20.dp,
        defaultHeight = 20.dp,
        viewportWidth = 20f,
        viewportHeight = 20f
    ).addPath(
        pathData = PathParser().parsePathString(pathStr).toNodes(),
        fill = SolidColor(CardBorderMuted)
    ).build()
}

/**
 * Màn hình Cảnh báo - Yêu cầu liên hệ khẩn (Screen 5.5).
 * Vai trò: [UserRole.CONTACT].
 */
@Composable
fun EmergencyAlertScreen(
    alertId: String,
    modifier: Modifier = Modifier,
    viewModel: EmergencyAlertViewModel = viewModel(
        key = "emergency_alert_$alertId",
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return EmergencyAlertViewModel(alertId = alertId) as T
            }
        }
    ),
    onBackClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner, alertId) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshAlert(silent = true)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(alertId) {
        FcmRefreshBus.events.collect { event ->
            if (event.type == AppFirebaseMessagingService.TYPE_SOS_ALERT ||
                event.type == AppFirebaseMessagingService.TYPE_CONTACT_ALERT_UPDATE
            ) {
                viewModel.refreshAlert(silent = true)
            }
        }
    }

    LaunchedEffect(uiState.alert?.isClosed, uiState.alert?.isCounselorAssigned) {
        if (uiState.alert?.isClosed == true) return@LaunchedEffect
        while (true) {
            delay(12_000L)
            viewModel.refreshAlert(silent = true)
        }
    }

    val callablePhone = PhoneDialerHelper.resolveCallablePhone(
        primary = uiState.alert?.counselorPhone,
        fallback = EmergencyContacts.getEffectiveEmergencyNumber()
    )

    EmergencyAlertContent(
        modifier = modifier,
        uiState = uiState,
        onBackClick = onBackClick,
        onRefreshClick = { viewModel.refreshAlert(silent = false) },
        onCallCounselorClick = {
            if (!PhoneDialerHelper.openDialer(context, callablePhone)) {
                viewModel.onDialerUnavailable(callablePhone)
            }
        },
        onViewMapClick = { address ->
            val uri = Uri.parse("geo:0,0?q=${Uri.encode(address)}")
            val mapIntent = Intent(Intent.ACTION_VIEW, uri)
            try {
                context.startActivity(mapIntent)
            } catch (e: Exception) {
                val webIntent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://maps.google.com/?q=${Uri.encode(address)}")
                )
                try {
                    context.startActivity(webIntent)
                } catch (_: Exception) {
                    // Không có trình duyệt / bản đồ trên thiết bị
                }
            }
        },
        onChoiceSelect = viewModel::selectChoice,
        onConfirmReceived = viewModel::confirmReceived
    )
}

@Composable
fun EmergencyAlertContent(
    uiState: EmergencyAlertUiState,
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    onRefreshClick: () -> Unit = {},
    onCallCounselorClick: () -> Unit = {},
    onViewMapClick: (String) -> Unit = {},
    onChoiceSelect: (AlertResponseChoice) -> Unit = {},
    onConfirmReceived: () -> Unit = {}
) {
    val alert = uiState.alert
    val callablePhone = PhoneDialerHelper.resolveCallablePhone(
        primary = alert?.counselorPhone,
        fallback = EmergencyContacts.getEffectiveEmergencyNumber()
    )
    val callButtonLabel = when (alert?.phoneSource) {
        "ASSIGNED_COUNSELOR" -> "Gọi chuyên viên phụ trách ($callablePhone)"
        "ON_DUTY_PRIMARY" -> "Gọi chuyên viên trực ca ($callablePhone)"
        "SCHOOL_HOTLINE" -> "Gọi đường dây nóng trường ($callablePhone)"
        "EMERGENCY_FALLBACK" -> "Gọi cấp cứu khẩn cấp ($callablePhone)"
        else -> "Gọi người phụ trách ($callablePhone)"
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (uiState.isLoading && alert == null) {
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
                        .navigationBarsPadding()
                        .verticalScroll(rememberScrollState())
                ) {
                    // Header Section (Nền đỏ SOS)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.appColors.sosRed)
                            .padding(horizontal = 20.dp, vertical = 16.dp)
                    ) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = onBackClick,
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = ArrowBackWhiteIcon,
                                        contentDescription = stringResource(R.string.action_back_desc),
                                        tint = Color.White
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.emergency_alert_header_tag),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                                Spacer(modifier = Modifier.weight(1f))
                                TextButton(onClick = onRefreshClick) {
                                    Text(
                                        text = stringResource(R.string.emergency_alert_refresh),
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.5.sp
                                        ),
                                        color = Color.White
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = stringResource(R.string.emergency_alert_header_title),
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 23.sp
                                ),
                                color = Color.White
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = stringResource(
                                    R.string.emergency_alert_header_desc_format,
                                    alert?.studentName ?: "Sinh viên"
                                ),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 13.5.sp,
                                    lineHeight = 19.sp
                                ),
                                color = Color.White.copy(alpha = 0.95f)
                            )
                        }
                    }

                    // Main Content
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(MaterialTheme.spacing.medium)
                    ) {
                        if (uiState.errorMessage != null) {
                            NoticeCallout(text = uiState.errorMessage)
                            Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
                        }

                        if (uiState.userMessage != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.appColors.surfaceContainer)
                                    .padding(MaterialTheme.spacing.small)
                            ) {
                                Text(
                                    text = uiState.userMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TealPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
                        }

                        if (alert?.isFalseSos == true) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.appColors.successGreenBg)
                                    .border(1.dp, MaterialTheme.appColors.successGreenBorder, RoundedCornerShape(10.dp))
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = "Sự kiện đã được đính chính là bấm nhầm — sinh viên hiện an toàn.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.appColors.successGreen,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
                        } else if (alert?.isClosed == true) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.appColors.surfaceLow)
                                    .border(1.dp, MaterialTheme.appColors.cardBorderMuted, RoundedCornerShape(10.dp))
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = "Sự kiện SOS đã được xử lý và đóng.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.appColors.textMuted,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
                        }

                        // Event Details Card
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White)
                                .border(1.dp, MaterialTheme.appColors.cardBorder, RoundedCornerShape(14.dp))
                                .padding(horizontal = 16.dp, vertical = 4.dp)
                        ) {
                            Column {
                                DetailRow(
                                    label = stringResource(R.string.emergency_alert_event_code_label),
                                    value = alert?.eventCode ?: "—"
                                )
                                HorizontalDivider(color = MaterialTheme.appColors.surfaceLow)
                                DetailRow(
                                    label = "Trạng thái",
                                    value = alert?.statusText ?: "Đang xử lý"
                                )
                                HorizontalDivider(color = MaterialTheme.appColors.surfaceLow)
                                DetailRow(
                                    label = stringResource(R.string.emergency_alert_time_label),
                                    value = alert?.timestamp ?: "—"
                                )
                                HorizontalDivider(color = MaterialTheme.appColors.surfaceLow)
                                DetailRow(
                                    label = stringResource(R.string.emergency_alert_counselor_label),
                                    value = alert?.counselorInCharge ?: "Chuyên viên trực"
                                )
                                HorizontalDivider(color = MaterialTheme.appColors.surfaceLow)
                                DetailRow(
                                    label = "Số liên hệ",
                                    value = callablePhone
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Chỉ vẽ thẻ bản đồ khi thật sự có vị trí, tránh ghim giả trên bản đồ mẫu
                        alert?.location?.takeIf { it.isNotBlank() }?.let { locationAddress ->
                            StudentLocationCard(
                                location = locationAddress,
                                timestamp = alert?.timestamp ?: "—",
                                onViewMapClick = onViewMapClick
                            )
                            Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
                        }

                        // Call Counselor Button
                        Button(
                            onClick = onCallCounselorClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(
                                imageVector = PhoneCallIcon,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = callButtonLabel,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(MaterialTheme.spacing.large))

                        // Response Selection
                        Text(
                            text = stringResource(R.string.emergency_alert_question),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp
                            ),
                            color = MaterialTheme.appColors.textPrimary
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        val canRespond = alert?.isClosed != true
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            val isCanSupportSelected = uiState.selectedChoice == AlertResponseChoice.CAN_SUPPORT
                            val isCannotSupportSelected = uiState.selectedChoice == AlertResponseChoice.CANNOT_SUPPORT

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .alpha(if (canRespond) 1f else 0.5f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isCanSupportSelected) MaterialTheme.appColors.surfaceContainer else Color.White)
                                    .border(
                                        width = if (isCanSupportSelected) 1.5.dp else 1.dp,
                                        color = if (isCanSupportSelected) MaterialTheme.colorScheme.primary else MaterialTheme.appColors.cardBorderMuted,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable(enabled = canRespond) { onChoiceSelect(AlertResponseChoice.CAN_SUPPORT) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.emergency_alert_btn_can_support),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp
                                    ),
                                    color = if (isCanSupportSelected) MaterialTheme.colorScheme.primary else MaterialTheme.appColors.textPrimary
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .alpha(if (canRespond) 1f else 0.5f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isCannotSupportSelected) MaterialTheme.appColors.sosRedSoft else Color.White)
                                    .border(
                                        width = if (isCannotSupportSelected) 1.5.dp else 1.dp,
                                        color = if (isCannotSupportSelected) MaterialTheme.appColors.sosRed else MaterialTheme.appColors.cardBorderMuted,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable(enabled = canRespond) { onChoiceSelect(AlertResponseChoice.CANNOT_SUPPORT) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.emergency_alert_btn_cannot_support),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp
                                    ),
                                    color = if (isCannotSupportSelected) MaterialTheme.appColors.sosRed else MaterialTheme.appColors.textPrimary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))

                        // Confirmation Action Button
                        Button(
                            onClick = onConfirmReceived,
                            enabled = canRespond && !uiState.isConfirmedReceived,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (uiState.isConfirmedReceived) MaterialTheme.appColors.textMuted else MaterialTheme.appColors.textPrimary,
                                contentColor = Color.White,
                                disabledContainerColor = if (uiState.isConfirmedReceived) MaterialTheme.appColors.textMuted else MaterialTheme.appColors.cardBorderMuted,
                                disabledContentColor = if (uiState.isConfirmedReceived) Color.White else MaterialTheme.appColors.textMuted
                            )
                        ) {
                            Text(
                                text = if (uiState.isConfirmedReceived) {
                                    "Đã xác nhận"
                                } else {
                                    stringResource(R.string.emergency_alert_btn_confirm_received)
                                },
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.5.sp
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(MaterialTheme.spacing.large))

                        // Footer Notice
                        Text(
                            text = stringResource(R.string.emergency_alert_footer_disclaimer),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp
                            ),
                            color = MaterialTheme.appColors.textMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(32.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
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
private fun StudentLocationCard(
    location: String,
    timestamp: String,
    onViewMapClick: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .border(1.dp, MaterialTheme.appColors.cardBorder, RoundedCornerShape(14.dp))
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Header Row: Title with pin icon + Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = LocationPinAlertIcon,
                        contentDescription = null,
                        tint = MaterialTheme.appColors.sosRed,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(R.string.emergency_alert_location_card_title),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp
                        ),
                        color = MaterialTheme.appColors.textPrimary
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(MaterialTheme.appColors.surfaceContainer)
                        .border(1.dp, MaterialTheme.appColors.surfaceHigh, RoundedCornerShape(99.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = stringResource(R.string.emergency_alert_location_gps_badge),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Clean Vector Map Preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.appColors.surfaceLow)
                    .border(1.dp, MaterialTheme.appColors.cardBorder, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                val gridLineColor = MaterialTheme.appColors.surfaceHigh
                val sosPinColor = MaterialTheme.appColors.sosRed
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Grid lines
                    val step = 28.dp.toPx()
                    var x = 0f
                    while (x <= w) {
                        drawLine(
                            color = gridLineColor,
                            start = Offset(x, 0f),
                            end = Offset(x, h),
                            strokeWidth = 1f
                        )
                        x += step
                    }
                    var y = 0f
                    while (y <= h) {
                        drawLine(
                            color = gridLineColor,
                            start = Offset(0f, y),
                            end = Offset(w, y),
                            strokeWidth = 1f
                        )
                        y += step
                    }

                    // Stylized road curves
                    val road1 = Path().apply {
                        moveTo(-10f, h * 0.6f)
                        quadraticTo(w * 0.25f, h * 0.2f, w * 0.5f, h * 0.7f)
                        quadraticTo(w * 0.75f, h * 1.0f, w + 20f, h * 0.4f)
                    }
                    drawPath(road1, Color.White, style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round))
                    drawLine(Color.White, Offset(w * 0.35f, -10f), Offset(w * 0.42f, h + 10f), strokeWidth = 4.dp.toPx())
                    drawLine(Color.White, Offset(w * 0.65f, 20f), Offset(w * 0.72f, h + 10f), strokeWidth = 3.dp.toPx())

                    // Radar pulse circles
                    drawCircle(
                        color = sosPinColor.copy(alpha = 0.15f),
                        radius = 24.dp.toPx(),
                        center = center
                    )
                    drawCircle(
                        color = sosPinColor.copy(alpha = 0.25f),
                        radius = 14.dp.toPx(),
                        center = center
                    )

                    // Pin marker
                    drawCircle(
                        color = sosPinColor,
                        radius = 8.dp.toPx(),
                        center = center
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 3.dp.toPx(),
                        center = center
                    )
                    drawLine(
                        color = sosPinColor,
                        start = Offset(center.x, center.y + 7.dp.toPx()),
                        end = Offset(center.x, center.y + 13.dp.toPx()),
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // Campus Badge at bottom right
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.White.copy(alpha = 0.92f))
                        .border(1.dp, MaterialTheme.appColors.cardBorder, RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = stringResource(R.string.emergency_alert_location_default_campus),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        ),
                        color = MaterialTheme.appColors.textMuted
                    )
                }
            }

            // Address
            Text(
                text = location,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                ),
                color = MaterialTheme.appColors.textPrimary
            )

            // Timestamp and View map link
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.emergency_alert_location_time_prefix, timestamp),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Normal
                    ),
                    color = MaterialTheme.appColors.textMuted
                )

                Row(
                    modifier = Modifier.clickable { onViewMapClick(location) },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.emergency_alert_location_view_map),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        ),
                        color = MaterialTheme.appColors.secondaryOcean
                    )
                    Icon(
                        imageVector = ArrowRightBlueIcon,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = MaterialTheme.appColors.secondaryOcean
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.appColors.surfaceLow)

            // Privacy Note
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = InfoCirclePrivacyIcon,
                    contentDescription = null,
                    tint = MaterialTheme.appColors.cardBorderMuted,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = stringResource(R.string.emergency_alert_location_privacy_note),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    ),
                    color = MaterialTheme.appColors.textMuted
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun EmergencyAlertScreenPreview() {
    StudentPsychologicalSupportTheme {
        EmergencyAlertContent(
            uiState = EmergencyAlertUiState(
                alert = StudentAlert(
                    id = "1",
                    eventCode = "SK-8921",
                    studentName = "Nguyễn Văn A",
                    timestamp = "14:30, 23/10/2026",
                    isClosed = false,
                    statusText = "Chưa phản hồi"
                ),
                selectedChoice = AlertResponseChoice.CAN_SUPPORT
            )
        )
    }
}
