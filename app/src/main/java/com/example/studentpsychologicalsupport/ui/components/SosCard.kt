package com.example.studentpsychologicalsupport.ui.components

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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.studentpsychologicalsupport.R
import com.example.studentpsychologicalsupport.core.EmergencyContacts
import com.example.studentpsychologicalsupport.ui.theme.StudentPsychologicalSupportTheme
import com.example.studentpsychologicalsupport.ui.theme.appColors
import kotlinx.coroutines.launch

/**
 * Khối thẻ SOS khẩn cấp theo thiết kế Stitch:
 * - Áp dụng cơ chế Nhấn giữ 3 giây (Press & Hold) chống bấm nhầm.
 * - Vòng tiến trình bo tròn (Circular Progress Ring) chạy quanh nút trong 3s.
 * - Rung haptic khi hoàn thành 3s và kích hoạt onSosTriggered.
 * - Hiển thị hotline khẩn cấp liên kết qua EmergencyContacts (luôn nhìn thấy và bấm được).
 * - Trạng thái "Đang gửi..." hiển thị rõ ràng khi đang phát tín hiệu lên máy chủ.
 * - Hiển thị trạng thái SOS đang kích hoạt kèm nút hủy "Tôi đã an toàn".
 */
@Composable
fun SosCard(
    onSosTriggered: () -> Unit,
    onEmergencyCallClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSending: Boolean = false,
    isSosActive: Boolean = false,
    activeSosCode: String? = null,
    onCancelSosClick: (() -> Unit)? = null
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val progress = remember { Animatable(0f) }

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
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Tín hiệu SOS đang hoạt động",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.error
                            )
                            if (!activeSosCode.isNullOrBlank()) {
                                Text(
                                    text = "Mã: $activeSosCode",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (onCancelSosClick != null) {
                            TextButton(onClick = onCancelSosClick) {
                                Text(
                                    text = "Tôi đã ổn (Hủy)",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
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
                                        val job = scope.launch {
                                            progress.animateTo(
                                                targetValue = 1f,
                                                animationSpec = tween(durationMillis = 3000, easing = LinearEasing)
                                            )
                                            if (progress.value >= 1f) {
                                                try {
                                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                } catch (_: Exception) {}
                                                onSosTriggered()
                                            }
                                        }
                                        val released = tryAwaitRelease()
                                        if (released) {
                                            job.cancel()
                                            scope.launch {
                                                progress.snapTo(0f)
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
                                text = "Đang gửi...",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onTertiary
                            )
                        }
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = stringResource(R.string.home_sos_title),
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.onTertiary
                            )
                            Text(
                                text = if (progress.value > 0f) {
                                    stringResource(R.string.home_sos_holding)
                                } else {
                                    stringResource(R.string.home_sos_subtitle)
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.95f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Mô tả hành vi nhấn giữ 3 giây
            Text(
                text = if (isSending) "Đang kết nối tới tổng đài hỗ trợ..." else stringResource(R.string.home_sos_description),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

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
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = EmergencyContacts.CAMPUS_EMERGENCY_HOTLINE_DISPLAY,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = MaterialTheme.colorScheme.primary),
                        onClick = onEmergencyCallClick
                    )
                )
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
