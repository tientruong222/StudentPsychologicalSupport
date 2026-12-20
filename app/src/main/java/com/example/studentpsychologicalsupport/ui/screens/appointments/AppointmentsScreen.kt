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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.studentpsychologicalsupport.R
import com.example.studentpsychologicalsupport.domain.model.Appointment
import com.example.studentpsychologicalsupport.domain.model.AppointmentStatus
import com.example.studentpsychologicalsupport.ui.components.AppBadge
import com.example.studentpsychologicalsupport.ui.components.AppBadgeStyle
import com.example.studentpsychologicalsupport.ui.components.BottomNavBar
import com.example.studentpsychologicalsupport.ui.components.NavTab
import com.example.studentpsychologicalsupport.ui.components.NoticeCallout
import com.example.studentpsychologicalsupport.ui.components.RatingDialog
import com.example.studentpsychologicalsupport.ui.components.SecondaryButton
import com.example.studentpsychologicalsupport.ui.components.SecondaryButtonStyle
import com.example.studentpsychologicalsupport.ui.components.SegmentedTabControl
import com.example.studentpsychologicalsupport.ui.components.UserAvatarCircle
import com.example.studentpsychologicalsupport.ui.theme.StudentPsychologicalSupportTheme
import com.example.studentpsychologicalsupport.ui.theme.appColors
import com.example.studentpsychologicalsupport.ui.theme.modalEnterTransition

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

    AppointmentsContent(
        uiState = uiState,
        onTabSelected = onTabSelected,
        onSelectSubTab = { tab -> viewModel.selectTab(tab) },
        onBookNewClick = onBookNewClick,
        onViewGuidanceClick = onViewGuidanceClick,
        onCancelClick = { apt -> viewModel.onCancelClicked(apt) },
        onCancelReasonChange = { viewModel.onCancelReasonChanged(it) },
        onConfirmCancel = { viewModel.confirmCancelAppointment() },
        onDismissCancel = { viewModel.dismissCancelDialog() },
        onRescheduleClick = { apt -> viewModel.onRescheduleClicked(apt) },
        onRescheduleNoteChange = { viewModel.onRescheduleNoteChanged(it) },
        onConfirmReschedule = { viewModel.confirmRescheduleAppointment() },
        onDismissReschedule = { viewModel.dismissRescheduleDialog() },
        onDismissActionMessage = { viewModel.clearActionMessage() },
        onDismissErrorMessage = { viewModel.clearErrorMessage() },
        onRateClick = { apt -> viewModel.onRateClicked(apt) },
        onDismissRating = { viewModel.dismissRatingDialog() },
        onSubmitRating = { stars, comment -> viewModel.submitRating(stars, comment) },
        onRefresh = { viewModel.loadAppointments() },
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
    onCancelReasonChange: (String) -> Unit,
    onConfirmCancel: () -> Unit,
    onDismissCancel: () -> Unit,
    onRescheduleClick: (Appointment) -> Unit,
    onRescheduleNoteChange: (String) -> Unit,
    onConfirmReschedule: () -> Unit,
    onDismissReschedule: () -> Unit,
    onDismissActionMessage: () -> Unit,
    onDismissErrorMessage: () -> Unit,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    onRateClick: (Appointment) -> Unit = {},
    onDismissRating: () -> Unit = {},
    onSubmitRating: (stars: Int, comment: String?) -> Unit = { _, _ -> }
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
                        // Tiêu đề màn hình + Làm mới
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.appointments_title),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.appColors.textPrimary
                                )
                            )
                            Text(
                                text = stringResource(R.string.appointments_action_refresh),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable(onClick = onRefresh)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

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

                        uiState.actionSuccessMessage?.let { message ->
                            NoticeCallout(
                                text = message,
                                backgroundColor = MaterialTheme.appColors.statusConfirmedBg,
                                textColor = MaterialTheme.appColors.statusConfirmedText,
                                iconColor = MaterialTheme.appColors.statusConfirmedText,
                                modifier = Modifier.clickable(onClick = onDismissActionMessage)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        uiState.errorMessage?.let { err ->
                            NoticeCallout(
                                text = err,
                                backgroundColor = MaterialTheme.colorScheme.errorContainer,
                                textColor = MaterialTheme.colorScheme.error,
                                iconColor = MaterialTheme.colorScheme.error,
                                modifier = Modifier.clickable(onClick = onDismissErrorMessage)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        // Nội dung theo Tab
                        if (uiState.selectedTab == AppointmentsTab.UPCOMING) {
                            if (uiState.upcomingAppointments.isEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color.White,
                                    border = BorderStroke(1.dp, MaterialTheme.appColors.cardBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = stringResource(R.string.appointments_empty_upcoming),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.appColors.textMuted,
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
                                    color = MaterialTheme.appColors.textMuted
                                ),
                                modifier = Modifier.padding(start = 4.dp, bottom = 12.dp)
                            )

                            if (uiState.pastAppointments.isEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color.White,
                                    border = BorderStroke(1.dp, MaterialTheme.appColors.cardBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = stringResource(R.string.appointments_empty_past),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.appColors.textMuted,
                                        modifier = Modifier.padding(20.dp)
                                    )
                                }
                            } else {
                                uiState.pastAppointments.forEach { appointment ->
                                    PastAppointmentItemCard(
                                        appointment = appointment,
                                        onViewGuidanceClick = onViewGuidanceClick,
                                        onRateClick = { onRateClick(appointment) }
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

    // Dialog nhập lý do hủy lịch
    if (uiState.appointmentToCancel != null) {
        AppointmentReasonDialog(
            title = stringResource(R.string.appointments_cancel_dialog_title),
            description = stringResource(R.string.appointments_cancel_dialog_message),
            inputLabel = stringResource(R.string.appointments_cancel_reason_label),
            inputPlaceholder = stringResource(R.string.appointments_cancel_reason_placeholder),
            inputValue = uiState.cancelReasonInput,
            onInputChange = onCancelReasonChange,
            errorText = uiState.dialogInputError,
            confirmText = stringResource(R.string.appointments_cancel_dialog_confirm),
            dismissText = stringResource(R.string.appointments_cancel_dialog_dismiss),
            isDestructive = true,
            isSubmitting = uiState.isSubmittingAction,
            onConfirm = onConfirmCancel,
            onDismiss = onDismissCancel
        )
    }

    // Dialog nhập ghi chú đề nghị đổi lịch
    if (uiState.appointmentToReschedule != null) {
        AppointmentReasonDialog(
            title = stringResource(R.string.appointments_reschedule_dialog_title),
            description = stringResource(R.string.appointments_reschedule_dialog_message),
            inputLabel = stringResource(R.string.appointments_reschedule_note_label),
            inputPlaceholder = stringResource(R.string.appointments_reschedule_note_placeholder),
            inputValue = uiState.rescheduleNoteInput,
            onInputChange = onRescheduleNoteChange,
            errorText = uiState.dialogInputError,
            confirmText = stringResource(R.string.appointments_reschedule_dialog_confirm),
            dismissText = stringResource(R.string.appointments_cancel_dialog_dismiss),
            isDestructive = false,
            isSubmitting = uiState.isSubmittingAction,
            onConfirm = onConfirmReschedule,
            onDismiss = onDismissReschedule
        )
    }

    // Dialog đánh giá chuyên viên sau buổi tham vấn
    uiState.appointmentToRate?.let { apt ->
        RatingDialog(
            title = "Đánh giá buổi tham vấn",
            subtitle = listOfNotNull(apt.counselorName, apt.title.takeIf { it.isNotBlank() }).joinToString(" · ").ifBlank { null },
            isSubmitting = uiState.isSubmittingRating,
            errorMessage = uiState.ratingError,
            onDismiss = onDismissRating,
            onSubmit = onSubmitRating
        )
    }
}

@Composable
private fun AppointmentReasonDialog(
    title: String,
    description: String,
    inputLabel: String,
    inputPlaceholder: String,
    inputValue: String,
    onInputChange: (String) -> Unit,
    errorText: String?,
    confirmText: String,
    dismissText: String,
    isDestructive: Boolean,
    isSubmitting: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = inputLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = inputValue,
                    onValueChange = onInputChange,
                    enabled = !isSubmitting,
                    isError = errorText != null,
                    minLines = 3,
                    maxLines = 5,
                    placeholder = {
                        Text(
                            text = inputPlaceholder,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                    },
                    shape = MaterialTheme.shapes.medium,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        errorBorderColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    if (errorText != null) {
                        Text(
                            text = errorText,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                    Text(
                        text = "${inputValue.length}/1000",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.End
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = !isSubmitting,
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDestructive) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(
                    text = if (isSubmitting) stringResource(R.string.appointments_submitting) else confirmText,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSubmitting,
                shape = MaterialTheme.shapes.medium
            ) {
                Text(
                    text = dismissText,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        shape = MaterialTheme.shapes.large,
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.modalEnterTransition()
    )
}

@Composable
private fun AppointmentDateBadge(
    dayOfWeek: String,
    dayOfMonth: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(56.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.appColors.surfaceContainer),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = dayOfWeek.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            )
            Text(
                text = dayOfMonth,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            )
        }
    }
}

@Composable
private fun appointmentStatusUi(status: AppointmentStatus): Pair<String, AppBadgeStyle> = when (status) {
    AppointmentStatus.CONFIRMED -> Pair(
        stringResource(R.string.appointments_status_confirmed),
        AppBadgeStyle.Success
    )
    AppointmentStatus.PENDING -> Pair(
        stringResource(R.string.appointments_status_pending),
        AppBadgeStyle.Warning
    )
    AppointmentStatus.RESCHEDULE_REQUESTED -> Pair(
        stringResource(R.string.appointments_status_reschedule_requested),
        AppBadgeStyle.Info
    )
    AppointmentStatus.COMPLETED -> Pair(
        stringResource(R.string.appointments_status_completed),
        AppBadgeStyle.Neutral
    )
    AppointmentStatus.CANCELLED -> Pair(
        stringResource(R.string.appointments_status_cancelled),
        AppBadgeStyle.Neutral
    )
    AppointmentStatus.NO_SHOW -> Pair(
        stringResource(R.string.appointments_status_no_show),
        AppBadgeStyle.Danger
    )
    AppointmentStatus.EXPIRED -> Pair(
        stringResource(R.string.appointments_status_expired),
        AppBadgeStyle.Neutral
    )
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
        border = BorderStroke(1.dp, MaterialTheme.appColors.cardBorder),
        shadowElevation = 0.5.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth()
            ) {
                AppointmentDateBadge(
                    dayOfWeek = appointment.dayOfWeek,
                    dayOfMonth = appointment.dayOfMonth
                )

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
                                color = MaterialTheme.appColors.textPrimary
                            ),
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        val (statusText, badgeStyle) = appointmentStatusUi(appointment.status)
                        AppBadge(text = statusText, style = badgeStyle)
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        UserAvatarCircle(
                            avatarUrl = appointment.counselorAvatarUrl,
                            fullName = appointment.counselorName ?: appointment.locationOrCounselor,
                            size = 24.dp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = appointment.locationOrCounselor,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.sp,
                                color = MaterialTheme.appColors.textMuted
                            )
                        )
                    }

                    if (!appointment.rescheduleNote.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.appColors.calloutBg,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.appointments_reschedule_note_prefix,
                                    appointment.rescheduleNote
                                ),
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                color = MaterialTheme.appColors.calloutText,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Action Buttons (chỉ hiện với lịch còn hiệu lực)
            when (appointment.status) {
                AppointmentStatus.CONFIRMED, AppointmentStatus.PENDING -> {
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
                }
                AppointmentStatus.RESCHEDULE_REQUESTED -> {
                    Spacer(modifier = Modifier.height(14.dp))
                    SecondaryButton(
                        text = stringResource(R.string.appointments_action_cancel),
                        onClick = onCancelClick,
                        style = SecondaryButtonStyle.OutlineNeutral,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                else -> Unit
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
    modifier: Modifier = Modifier,
    onRateClick: () -> Unit = {}
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, MaterialTheme.appColors.cardBorder),
        shadowElevation = 0.5.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth()
            ) {
                AppointmentDateBadge(
                    dayOfWeek = appointment.dayOfWeek,
                    dayOfMonth = appointment.dayOfMonth
                )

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
                                color = MaterialTheme.appColors.textPrimary
                            ),
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        val (pastStatusText, pastBadgeStyle) = appointmentStatusUi(appointment.status)
                        AppBadge(
                            text = pastStatusText,
                            style = pastBadgeStyle
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        UserAvatarCircle(
                            avatarUrl = appointment.counselorAvatarUrl,
                            fullName = appointment.counselorName ?: appointment.locationOrCounselor,
                            size = 24.dp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = appointment.guidanceNoteText ?: appointment.locationOrCounselor,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.sp,
                                color = MaterialTheme.appColors.textMuted
                            )
                        )
                    }

                    if (!appointment.cancelledReason.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(
                                R.string.appointments_cancelled_reason_prefix,
                                appointment.cancelledReason
                            ),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.sp,
                                color = MaterialTheme.appColors.textMuted
                            )
                        )
                    }
                }
            }

            if (appointment.hasGuidanceNote || (appointment.status == AppointmentStatus.COMPLETED && (appointment.canRate || appointment.myRatingStars != null))) {
                HorizontalDivider(
                    color = MaterialTheme.appColors.surfaceLow,
                    thickness = 1.dp,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (appointment.hasGuidanceNote) {
                        Text(
                            text = stringResource(R.string.appointments_action_view_guidance),
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                textDecoration = TextDecoration.Underline
                            ),
                            modifier = Modifier.clickable(onClick = onViewGuidanceClick)
                        )
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    if (appointment.myRatingStars != null) {
                        AppBadge(
                            text = "★ ${appointment.myRatingStars}/5 · Đã đánh giá",
                            style = AppBadgeStyle.Warning
                        )
                    } else if (appointment.status == AppointmentStatus.COMPLETED && appointment.canRate) {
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
            onCancelReasonChange = {},
            onConfirmCancel = {},
            onDismissCancel = {},
            onRescheduleClick = {},
            onRescheduleNoteChange = {},
            onConfirmReschedule = {},
            onDismissReschedule = {},
            onDismissActionMessage = {},
            onDismissErrorMessage = {},
            onRefresh = {},
            onRetry = {}
        )
    }
}
