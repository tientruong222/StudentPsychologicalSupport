package com.example.studentpsychologicalsupport.ui.screens.emergencyalert

import android.content.Intent
import android.net.Uri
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.studentpsychologicalsupport.R
import com.example.studentpsychologicalsupport.core.EmergencyContacts
import com.example.studentpsychologicalsupport.domain.model.AlertResponseChoice
import com.example.studentpsychologicalsupport.domain.model.StudentAlert
import com.example.studentpsychologicalsupport.ui.components.NoticeCallout
import com.example.studentpsychologicalsupport.ui.theme.StudentPsychologicalSupportTheme
import com.example.studentpsychologicalsupport.ui.theme.TealPrimary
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

/**
 * Màn hình Cảnh báo - Yêu cầu liên hệ khẩn (Screen 5.5).
 * Vai trò: [UserRole.CONTACT].
 */
@Composable
fun EmergencyAlertScreen(
    alertId: String,
    modifier: Modifier = Modifier,
    viewModel: EmergencyAlertViewModel = viewModel(),
    onBackClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    EmergencyAlertContent(
        modifier = modifier,
        uiState = uiState,
        onBackClick = onBackClick,
        onCallCounselorClick = {
            val phone = EmergencyContacts.CAMPUS_EMERGENCY_PHONE_NUMBER
            val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:$phone")
            }
            if (dialIntent.resolveActivity(context.packageManager) != null) {
                context.startActivity(dialIntent)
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
    onCallCounselorClick: () -> Unit = {},
    onChoiceSelect: (AlertResponseChoice) -> Unit = {},
    onConfirmReceived: () -> Unit = {}
) {
    val alert = uiState.alert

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
                        .verticalScroll(rememberScrollState())
                ) {
                    // Header Section (Nền đỏ đất / terracotta SOS)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFA73310))
                            .padding(horizontal = 20.dp, vertical = 24.dp)
                    ) {
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = onBackClick,
                                    modifier = Modifier.size(36.dp)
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
                                    .background(Color(0xFFE6F4F1))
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

                        // Event Details Card
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White)
                                .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(14.dp))
                                .padding(horizontal = 16.dp, vertical = 4.dp)
                        ) {
                            Column {
                                DetailRow(
                                    label = stringResource(R.string.emergency_alert_event_code_label),
                                    value = alert?.eventCode ?: "SK-8921"
                                )
                                HorizontalDivider(color = Color(0xFFF1F5F9))
                                DetailRow(
                                    label = stringResource(R.string.emergency_alert_time_label),
                                    value = alert?.timestamp ?: "14:30, 23/10/2026"
                                )
                                HorizontalDivider(color = Color(0xFFF1F5F9))
                                DetailRow(
                                    label = stringResource(R.string.emergency_alert_counselor_label),
                                    value = alert?.counselorInCharge ?: "Chuyên viên trực"
                                )
                                if (alert?.location != null) {
                                    HorizontalDivider(color = Color(0xFFF1F5F9))
                                    DetailRow(
                                        label = stringResource(R.string.emergency_alert_location_label),
                                        value = alert.location
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))

                        // Call Counselor Button
                        Button(
                            onClick = onCallCounselorClick,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF205750),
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
                                text = stringResource(R.string.emergency_alert_btn_call),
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
                            color = Color(0xFF111827)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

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
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isCanSupportSelected) Color(0xFFE6F4F1) else Color.White)
                                    .border(
                                        width = if (isCanSupportSelected) 1.5.dp else 1.dp,
                                        color = if (isCanSupportSelected) Color(0xFF205750) else Color(0xFFCBD5E1),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { onChoiceSelect(AlertResponseChoice.CAN_SUPPORT) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.emergency_alert_btn_can_support),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp
                                    ),
                                    color = if (isCanSupportSelected) Color(0xFF205750) else Color(0xFF1E293B)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isCannotSupportSelected) Color(0xFFFDEEE8) else Color.White)
                                    .border(
                                        width = if (isCannotSupportSelected) 1.5.dp else 1.dp,
                                        color = if (isCannotSupportSelected) Color(0xFFB83A14) else Color(0xFFCBD5E1),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { onChoiceSelect(AlertResponseChoice.CANNOT_SUPPORT) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.emergency_alert_btn_cannot_support),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp
                                    ),
                                    color = if (isCannotSupportSelected) Color(0xFFB83A14) else Color(0xFF1E293B)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))

                        // Confirmation Action Button
                        Button(
                            onClick = onConfirmReceived,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (uiState.isConfirmedReceived) Color(0xFF475569) else Color(0xFF18232B),
                                contentColor = Color.White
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
                            color = Color(0xFF64748B),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(MaterialTheme.spacing.large))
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
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = Color(0xFF4B5563)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = Color(0xFF111827)
        )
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
