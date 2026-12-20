package com.example.studentpsychologicalsupport.ui.components

import androidx.compose.runtime.collectAsState
import com.example.studentpsychologicalsupport.data.local.EmergencyHotlineStore

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studentpsychologicalsupport.R
import com.example.studentpsychologicalsupport.core.EmergencyContacts
import com.example.studentpsychologicalsupport.ui.theme.StudentPsychologicalSupportTheme
import com.example.studentpsychologicalsupport.ui.theme.appColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.ceil

/**
 * Khối thẻ SOS khẩn cấp theo thiết kế Stitch:
 * - Áp dụng cơ chế Nhấn giữ 3 giây (Press & Hold) chống bấm nhầm.
 * - Vòng tiến trình bo tròn (Circular Progress Ring) chạy quanh nút trong 3s.
 * - Rung haptic khi hoàn thành 3s và kích hoạt onSosTriggered.
 * - Hiển thị hotline khẩn cấp liên kết qua EmergencyContacts (luôn nhìn thấy và bấm được).
 * - Trạng thái "Đang gửi..." hiển thị rõ ràng khi đang phát tín hiệu lên máy chủ.
 * - Hiển thị trạng thái SOS đang kích hoạt và thông báo chuyên viên đang tiếp nhận.
 */
@Composable
fun SosCard(
    onSosTriggered: () -> Unit,
    onEmergencyCallClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSending: Boolean = false,
    isSosActive: Boolean = false,
    activeSosCode: String? = null,
    onCancelSosClick: (() -> Unit)? = null,
    onActiveSosClick: (() -> Unit)? = null
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val progress = remember { Animatable(0f) }
    var isHolding by remember { mutableStateOf(false) }
    var showEarlyReleaseHint by remember { mutableStateOf(false) }

    LaunchedEffect(isSending) {
        if (isSending) {
            isHolding = false
            showEarlyReleaseHint = false
            progress.snapTo(0f)
        }
    }

    LaunchedEffect(showEarlyReleaseHint) {
        if (showEarlyReleaseHint) {
            delay(3000L)
            showEarlyReleaseHint = false
        }
    }

    val terracottaColor = MaterialTheme.colorScheme.tertiary
    val terracottaLightColor = MaterialTheme.appColors.terracottaLight

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(animationSpec = tween(durationMillis = 200))
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Banner hiển thị khi có SOS đang kích hoạt
            if (isSosActive) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.appColors.statusPendingBg)
                        .then(
                            if (onActiveSosClick != null) {
                                Modifier.clickable(onClick = onActiveSosClick)
                            } else Modifier
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(R.string.home_sos_active_title),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.error
                        )
                        if (!activeSosCode.isNullOrBlank()) {
                            Text(
                                text = stringResource(R.string.home_sos_active_code_format, activeSosCode),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = stringResource(R.string.home_sos_active_desc),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (onActiveSosClick != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.home_sos_active_cta),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            // Nút bấm tròn SOS kèm vòng tiến trình chạy quanh
            Box(
                modifier = Modifier
                    .size(136.dp)
                    .clip(CircleShape)
                    .background(terracottaLightColor)
                    .then(
                        if (!isSending) {
                            Modifier.pointerInput(Unit) {
                                detectTapGestures(
                                    onPress = {
                                        isHolding = true
                                        showEarlyReleaseHint = false
                                        val job = scope.launch {
                                            progress.animateTo(
                                                targetValue = 1f,
                                                animationSpec = tween(durationMillis = 3000, easing = LinearEasing)
                                            )
                                            if (progress.value >= 1f) {
                                                isHolding = false
                                                try {
                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                } catch (_: Exception) {}
                                                onSosTriggered()
                                            }
                                        }
                                        var released = false
                                        try {
                                            released = tryAwaitRelease()
                                        } finally {
                                            val releasedEarly = released && progress.value < 1f
                                            isHolding = false
                                            job.cancel()
                                            scope.launch {
                                                progress.snapTo(0f)
                                            }
                                            if (releasedEarly) {
                                                showEarlyReleaseHint = true
                                                try {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                } catch (_: Exception) {}
                                            }
                                        }
                                    }
                                )
                            }
                        } else Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Vòng bo tròn chỉ báo tiến trình nhấn giữ
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 5.dp.toPx()
                    drawCircle(
                        color = terracottaColor.copy(alpha = 0.2f),
                        style = Stroke(width = strokeWidth)
                    )
                    if (progress.value > 0f) {
                        drawArc(
                            color = terracottaColor,
                            startAngle = -90f,
                            sweepAngle = 360f * progress.value,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }
                }

                // Nút tròn bên trong
                Box(
                    modifier = Modifier
                        .size(108.dp)
                        .clip(CircleShape)
                        .background(terracottaColor),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSending) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = MaterialTheme.colorScheme.onTertiary,
                                strokeWidth = 2.5.dp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.home_sos_sending),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onTertiary
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = stringResource(R.string.home_sos_title),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.sp
                                ),
                                color = MaterialTheme.colorScheme.onTertiary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (isHolding || progress.value > 0f) {
                                    val secondsLeft = ceil(3f * (1f - progress.value)).toInt().coerceIn(1, 3)
                                    stringResource(R.string.home_sos_countdown_format, secondsLeft)
                                } else {
                                    stringResource(R.string.home_sos_subtitle)
                                },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isHolding || progress.value > 0f) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.95f),
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Mô tả hành vi nhấn giữ 3 giây
            Text(
                text = if (isSending) {
                    stringResource(R.string.home_sos_connecting)
                } else {
                    stringResource(R.string.home_sos_description)
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (showEarlyReleaseHint && !isSending && !isHolding) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.home_sos_release_early_hint),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.tertiary,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Dòng liên hệ đường dây khẩn cấp (luôn nhìn thấy và hoạt động)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(R.string.home_sos_hotline_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(4.dp))
                Box(
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = MaterialTheme.colorScheme.primary),
                            onClick = onEmergencyCallClick
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = EmergencyHotlineStore.hotlineFlow.collectAsState().value,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SosCardPreview() {
    StudentPsychologicalSupportTheme {
        SosCard(
            onSosTriggered = {},
            onEmergencyCallClick = {}
        )
    }
}
