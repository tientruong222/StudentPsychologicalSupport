package com.example.studentpsychologicalsupport.ui.screens.appointments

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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.studentpsychologicalsupport.R
import com.example.studentpsychologicalsupport.domain.model.Appointment
import com.example.studentpsychologicalsupport.domain.model.AppointmentStatus
import com.example.studentpsychologicalsupport.ui.components.AppBadge
import com.example.studentpsychologicalsupport.ui.components.AppBadgeStyle
import com.example.studentpsychologicalsupport.ui.components.AppConfirmDialog
import com.example.studentpsychologicalsupport.ui.components.BottomNavBar
import com.example.studentpsychologicalsupport.ui.components.NavTab
import com.example.studentpsychologicalsupport.ui.components.NoticeCallout
import com.example.studentpsychologicalsupport.ui.components.SecondaryButton
import com.example.studentpsychologicalsupport.ui.components.SecondaryButtonStyle
import com.example.studentpsychologicalsupport.ui.components.SegmentedTabControl
import com.example.studentpsychologicalsupport.ui.theme.StudentPsychologicalSupportTheme

/**
 * Màn hình Lịch hẹn (Screen 3.1) — Tab "Lịch hẹn" trong Bottom Navigation.
 * Bám sát thiết kế Stitch:
 * - Chuyển đổi phân đoạn (Segmented control) 2 tab: "Sắp tới" / "Đã qua".
 * - Thẻ lịch hẹn với Badge ngày tháng, thông tin chuyên viên/địa điểm, trạng thái (Đã xác nhận, Chờ xác nhận, Hoàn thành).
 * - Các nút tác vụ: "Đề nghị đổi", "Hủy lịch", "Xem hướng dẫn", "Đặt lịch mới".
 * - Thanh điều hướng đáy 4 tab (tab Lịch hẹn active).
 */
@Composable
fun AppointmentsScreen(
    onBookNewClick: () -> Unit,
    onViewGuidanceClick: () -> Unit,
    onTabSelected: (NavTab) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AppointmentsViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    AppointmentsContent(
        uiState = uiState,
        onTabSelected = onTabSelected,
        onSelectSubTab = { tab -> viewModel.selectTab(tab) },
        onBookNewClick = onBookNewClick,
        onViewGuidanceClick = onViewGuidanceClick,
        onCancelClick = { apt -> viewModel.onCancelClicked(apt) },
        onConfirmCancel = { viewModel.confirmCancelAppointment() },
        onDismissCancel = { viewModel.dismissCancelDialog() },
        onRescheduleClick = { apt -> viewModel.onRescheduleClicked(apt) },
        onConfirmReschedule = { viewModel.confirmRescheduleAppointment() },
        onDismissReschedule = { viewModel.dismissRescheduleDialog() },
        onRetry = { viewModel.retry() },
        modifier = modifier
    )
}

@Composable
fun AppointmentsContent(
    uiState: AppointmentsUiState,
    onTabSelected: (NavTab) -> Unit,
    onSelectSubTab: (AppointmentsTab) -> Unit,
    onBookNewClick: () -> Unit,
    onViewGuidanceClick: () -> Unit,
    onCancelClick: (Appointment) -> Unit,
    onConfirmCancel: () -> Unit,
    onDismissCancel: () -> Unit,
    onRescheduleClick: (Appointment) -> Unit,
    onConfirmReschedule: () -> Unit,
    onDismissReschedule: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            BottomNavBar(
                selectedTab = NavTab.APPOINTMENTS,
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

                uiState.errorMessage != null && uiState.upcomingAppointments.isEmpty() && uiState.pastAppointments.isEmpty() -> {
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
                            .padding(top = 24.dp, bottom = 32.dp)
                    ) {
                        // Tiêu đề màn hình
                        Text(
                            text = stringResource(R.string.appointments_title),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF16231E)
                            ),
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        // Segmented Tab Switcher (Sắp tới / Đã qua)
                        val tabTitles = listOf(
                            stringResource(R.string.appointments_tab_upcoming),
                            stringResource(R.string.appointments_tab_past)
                        )
                        val selectedIndex = if (uiState.selectedTab == AppointmentsTab.UPCOMING) 0 else 1
                        SegmentedTabControl(
                            tabs = tabTitles,
                            selectedIndex = selectedIndex,
                            onTabSelected = { idx ->
                                onSelectSubTab(if (idx == 0) AppointmentsTab.UPCOMING else AppointmentsTab.PAST)
                            }
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Nội dung theo Tab
                        if (uiState.selectedTab == AppointmentsTab.UPCOMING) {
                            if (uiState.upcomingAppointments.isEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color.White,
                                    border = BorderStroke(1.dp, Color(0xFFE5EBE8)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = stringResource(R.string.appointments_empty_upcoming),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFF526360),
                                        modifier = Modifier.padding(20.dp)
                                    )
                                }
                            } else {
                                uiState.upcomingAppointments.forEach { appointment ->
                                    UpcomingAppointmentItemCard(
                                        appointment = appointment,
                                        onRescheduleClick = { onRescheduleClick(appointment) },
                                        onCancelClick = { onCancelClick(appointment) }
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))
                                }
                            }
                        } else {
                            // Tab: Đã qua
                            Text(
                                text = stringResource(R.string.appointments_section_recent),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp,
                                    color = Color(0xFF64748B)
                                ),
                                modifier = Modifier.padding(start = 4.dp, bottom = 12.dp)
                            )

                            if (uiState.pastAppointments.isEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color.White,
                                    border = BorderStroke(1.dp, Color(0xFFE5EBE8)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = stringResource(R.string.appointments_empty_past),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFF526360),
                                        modifier = Modifier.padding(20.dp)
                                    )
                                }
                            } else {
                                uiState.pastAppointments.forEach { appointment ->
                                    PastAppointmentItemCard(
                                        appointment = appointment,
                                        onViewGuidanceClick = onViewGuidanceClick
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Nút Đặt lịch mới
                        SecondaryButton(
                            text = stringResource(R.string.appointments_action_book_new),
                            onClick = onBookNewClick,
                            style = SecondaryButtonStyle.OutlinePrimary,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }

    // Dialog xác nhận hủy lịch
    if (uiState.appointmentToCancel != null) {
        AppConfirmDialog(
            title = stringResource(R.string.appointments_cancel_dialog_title),
            message = stringResource(R.string.appointments_cancel_dialog_message),
            confirmText = stringResource(R.string.appointments_cancel_dialog_confirm),
            dismissText = stringResource(R.string.appointments_cancel_dialog_dismiss),
            isDestructive = true,
            onConfirm = onConfirmCancel,
            onDismiss = onDismissCancel
        )
    }

    // Dialog xác nhận đề nghị đổi lịch
    if (uiState.appointmentToReschedule != null) {
        AppConfirmDialog(
            title = stringResource(R.string.appointments_reschedule_dialog_title),
            message = stringResource(R.string.appointments_reschedule_dialog_message),
            confirmText = stringResource(R.string.appointments_reschedule_dialog_confirm),
            dismissText = stringResource(R.string.appointments_cancel_dialog_dismiss),
            isDestructive = false,
            onConfirm = onConfirmReschedule,
            onDismiss = onDismissReschedule
        )
    }
}

/**
 * Thẻ hiển thị một lịch hẹn sắp tới.
 */
@Composable
private fun UpcomingAppointmentItemCard(
    appointment: Appointment,
    onRescheduleClick: () -> Unit,
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFE5EBE8)),
        shadowElevation = 0.5.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Ô ngày tháng (Date Badge)
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFDBECE7)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = appointment.dayOfWeek.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1A4941)
                            )
                        )
                        Text(
                            text = appointment.dayOfMonth,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1A4941)
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                // Thông tin lịch hẹn
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = appointment.title,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F2C28)
                            )
                        )
                        val (statusText, badgeStyle) = when (appointment.status) {
                            AppointmentStatus.CONFIRMED -> Pair(
                                stringResource(R.string.appointments_status_confirmed),
                                AppBadgeStyle.Success
                            )
                            AppointmentStatus.PENDING -> Pair(
                                stringResource(R.string.appointments_status_pending),
                                AppBadgeStyle.Warning
                            )
                            AppointmentStatus.CANCELLED -> Pair(
                                stringResource(R.string.appointments_status_cancelled),
                                AppBadgeStyle.Neutral
                            )
                            AppointmentStatus.EXPIRED -> Pair(
                                stringResource(R.string.appointments_status_expired),
                                AppBadgeStyle.Neutral
                            )
                            AppointmentStatus.COMPLETED -> Pair(
                                stringResource(R.string.appointments_status_completed),
                                AppBadgeStyle.Neutral
                            )
                        }
                        AppBadge(text = statusText, style = badgeStyle)
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = appointment.locationOrCounselor,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.sp,
                            color = Color(0xFF526360)
                        )
                    )
                }
            }

            // Action Buttons (chỉ hiện với lịch còn hiệu lực)
            if (appointment.status == AppointmentStatus.CONFIRMED) {
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SecondaryButton(
                        text = stringResource(R.string.appointments_action_reschedule),
                        onClick = onRescheduleClick,
                        style = SecondaryButtonStyle.OutlinePrimary,
                        modifier = Modifier.weight(1f)
                    )
                    SecondaryButton(
                        text = stringResource(R.string.appointments_action_cancel),
                        onClick = onCancelClick,
                        style = SecondaryButtonStyle.OutlineNeutral,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else if (appointment.status == AppointmentStatus.PENDING) {
                Spacer(modifier = Modifier.height(14.dp))
                SecondaryButton(
                    text = stringResource(R.string.appointments_action_cancel),
                    onClick = onCancelClick,
                    style = SecondaryButtonStyle.OutlineNeutral,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

/**
 * Thẻ hiển thị một lịch hẹn đã qua (có liên kết Xem hướng dẫn).
 */
@Composable
private fun PastAppointmentItemCard(
    appointment: Appointment,
    onViewGuidanceClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFE5EBE8)),
        shadowElevation = 0.5.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Ô ngày tháng
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFDBECE7)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = appointment.dayOfWeek.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1A4941)
                            )
                        )
                        Text(
                            text = appointment.dayOfMonth,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1A4941)
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = appointment.title,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F2C28)
                            )
                        )
                        val pastStatusText = when (appointment.status) {
                            AppointmentStatus.COMPLETED -> stringResource(R.string.appointments_status_completed)
                            AppointmentStatus.CANCELLED -> stringResource(R.string.appointments_status_cancelled)
                            AppointmentStatus.EXPIRED -> stringResource(R.string.appointments_status_expired)
                            AppointmentStatus.CONFIRMED -> stringResource(R.string.appointments_status_confirmed)
                            AppointmentStatus.PENDING -> stringResource(R.string.appointments_status_pending)
                        }
                        AppBadge(
                            text = pastStatusText,
                            style = AppBadgeStyle.Neutral
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = appointment.guidanceNoteText ?: appointment.locationOrCounselor,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.sp,
                            color = Color(0xFF526360)
                        )
                    )
                }
            }

            if (appointment.hasGuidanceNote) {
                HorizontalDivider(
                    color = Color(0xFFEEF2F0),
                    thickness = 1.dp,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
                Text(
                    text = stringResource(R.string.appointments_action_view_guidance),
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        textDecoration = TextDecoration.Underline
                    ),
                    modifier = Modifier.clickable(onClick = onViewGuidanceClick)
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Appointments Screen Preview")
@Composable
fun AppointmentsScreenPreview() {
    StudentPsychologicalSupportTheme {
        AppointmentsContent(
            uiState = AppointmentsUiState(
                isLoading = false,
                upcomingAppointments = listOf(
                    Appointment(
                        id = "apt-01",
                        dayOfWeek = "TH 5",
                        dayOfMonth = "08",
                        title = "09:00 · Trực tiếp",
                        time = "09:00",
                        locationOrCounselor = "[Phòng tham vấn] · [Tên chuyên viên]",
                        status = AppointmentStatus.CONFIRMED
                    ),
                    Appointment(
                        id = "apt-02",
                        dayOfWeek = "TH 3",
                        dayOfMonth = "13",
                        title = "14:30 · Trực tiếp",
                        time = "14:30",
                        locationOrCounselor = "[Phòng tham vấn] · [Tên chuyên viên]",
                        status = AppointmentStatus.PENDING
                    )
                ),
                pastAppointments = listOf(
                    Appointment(
                        id = "apt-03",
                        dayOfWeek = "TH 2",
                        dayOfMonth = "28",
                        title = "09:00 · Hoàn thành",
                        time = "09:00",
                        locationOrCounselor = "[Phòng tham vấn] · [Tên chuyên viên]",
                        status = AppointmentStatus.COMPLETED,
                        hasGuidanceNote = true,
                        guidanceNoteText = "Có hướng dẫn mới từ chuyên viên"
                    )
                )
            ),
            onTabSelected = {},
            onSelectSubTab = {},
            onBookNewClick = {},
            onViewGuidanceClick = {},
            onCancelClick = {},
            onConfirmCancel = {},
            onDismissCancel = {},
            onRescheduleClick = {},
            onConfirmReschedule = {},
            onDismissReschedule = {},
            onRetry = {}
        )
    }
}
