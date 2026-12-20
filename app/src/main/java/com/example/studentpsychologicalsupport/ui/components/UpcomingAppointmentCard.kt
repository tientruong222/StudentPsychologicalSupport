package com.example.studentpsychologicalsupport.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.studentpsychologicalsupport.R
import com.example.studentpsychologicalsupport.domain.model.Appointment
import com.example.studentpsychologicalsupport.domain.model.AppointmentStatus
import com.example.studentpsychologicalsupport.ui.theme.StudentPsychologicalSupportTheme
import com.example.studentpsychologicalsupport.ui.theme.appColors
import com.example.studentpsychologicalsupport.ui.theme.pressScale

/**
 * Thẻ hiển thị lịch hẹn tham vấn sắp tới theo thiết kế Stitch:
 * - Ô ngày tháng (Date badge) nổi bật nền xanh nhạt.
 * - Thông tin hình thức, giờ hẹn và địa điểm/chuyên viên.
 * - Badge trạng thái (Đã xác nhận / Chờ xác nhận).
 * - Hiển thị trạng thái rỗng thân thiện khi chưa có lịch hẹn.
 */
@Composable
fun UpcomingAppointmentCard(
    appointment: Appointment?,
    onClick: () -> Unit,
    onBookClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    Card(
        modifier = modifier
            .fillMaxWidth()
            .pressScale(interactionSource, pressedScale = 0.98f)
            .animateContentSize(animationSpec = tween(durationMillis = 200))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                onClick = if (appointment != null) onClick else onBookClick
            ),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder()
    ) {
        if (appointment != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    // Date Badge (TH 5, 08)
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = appointment.dayOfWeek,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = appointment.dayOfMonth,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // Thông tin lịch hẹn
                    val headline = if (appointment.time.isBlank() || appointment.title.contains(appointment.time)) {
                        appointment.title
                    } else {
                        "${appointment.title} · ${appointment.time}"
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = headline,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = appointment.locationOrCounselor,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Status Badge
                val (badgeBg, badgeText, statusLabel) = when (appointment.status) {
                    AppointmentStatus.CONFIRMED -> Triple(
                        MaterialTheme.appColors.statusConfirmedBg,
                        MaterialTheme.appColors.statusConfirmedText,
                        stringResource(R.string.home_upcoming_status_confirmed)
                    )
                    AppointmentStatus.PENDING -> Triple(
                        MaterialTheme.appColors.statusPendingBg,
                        MaterialTheme.appColors.statusPendingText,
                        stringResource(R.string.appointments_status_pending)
                    )
                    AppointmentStatus.RESCHEDULE_REQUESTED -> Triple(
                        MaterialTheme.appColors.calloutBg,
                        MaterialTheme.appColors.calloutText,
                        stringResource(R.string.appointments_status_reschedule_requested)
                    )
                    AppointmentStatus.COMPLETED -> Triple(
                        MaterialTheme.appColors.statusCompletedBg,
                        MaterialTheme.appColors.statusCompletedText,
                        stringResource(R.string.appointments_status_completed)
                    )
                    AppointmentStatus.CANCELLED -> Triple(
                        MaterialTheme.colorScheme.surfaceVariant,
                        MaterialTheme.colorScheme.onSurfaceVariant,
                        stringResource(R.string.appointments_status_cancelled)
                    )
                    AppointmentStatus.NO_SHOW -> Triple(
                        MaterialTheme.colorScheme.errorContainer,
                        MaterialTheme.colorScheme.error,
                        stringResource(R.string.appointments_status_no_show)
                    )
                    AppointmentStatus.EXPIRED -> Triple(
                        MaterialTheme.colorScheme.surfaceVariant,
                        MaterialTheme.colorScheme.onSurfaceVariant,
                        stringResource(R.string.appointments_status_expired)
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(badgeBg)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeText,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        } else {
            // Empty state khi chưa có lịch hẹn
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = stringResource(R.string.home_upcoming_empty_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.home_upcoming_empty_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun UpcomingAppointmentCardPreview() {
    StudentPsychologicalSupportTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            UpcomingAppointmentCard(
                appointment = Appointment(
                    id = "apt-1",
                    dayOfWeek = "TH 5",
                    dayOfMonth = "08",
                    title = "Tham vấn trực tiếp",
                    time = "09:00",
                    locationOrCounselor = "[Phòng tham vấn] · [Tên chuyên viên]",
                    status = AppointmentStatus.CONFIRMED
                ),
                onClick = {},
                onBookClick = {}
            )
        }
    }
}
