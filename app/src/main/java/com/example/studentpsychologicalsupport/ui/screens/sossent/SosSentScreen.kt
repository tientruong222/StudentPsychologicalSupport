package com.example.studentpsychologicalsupport.ui.screens.sossent

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import com.example.studentpsychologicalsupport.data.local.EmergencyHotlineStore
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.studentpsychologicalsupport.R
import com.example.studentpsychologicalsupport.core.EmergencyContacts
import com.example.studentpsychologicalsupport.core.PhoneDialerHelper
import com.example.studentpsychologicalsupport.push.AppFirebaseMessagingService
import com.example.studentpsychologicalsupport.push.FcmRefreshBus
import com.example.studentpsychologicalsupport.data.fake.FakeSosRepository
import com.example.studentpsychologicalsupport.domain.model.SosStatus
import com.example.studentpsychologicalsupport.domain.model.SosTimelineStep
import com.example.studentpsychologicalsupport.ui.components.AppTextArea
import com.example.studentpsychologicalsupport.ui.components.RatingDialog
import com.example.studentpsychologicalsupport.ui.components.SecondaryButton
import com.example.studentpsychologicalsupport.ui.components.SecondaryButtonStyle
import com.example.studentpsychologicalsupport.ui.components.TopBackBar
import com.example.studentpsychologicalsupport.ui.theme.CardBorder
import com.example.studentpsychologicalsupport.ui.theme.StudentPsychologicalSupportTheme
import com.example.studentpsychologicalsupport.ui.theme.TealPrimary
import com.example.studentpsychologicalsupport.ui.theme.Terracotta
import com.example.studentpsychologicalsupport.ui.theme.appColors
import com.example.studentpsychologicalsupport.ui.theme.modalEnterTransition
import com.example.studentpsychologicalsupport.ui.theme.spacing

@Composable
fun SosSentScreen(
    context: android.content.Context = androidx.compose.ui.platform.LocalContext.current,
    viewModel: SosSentViewModel = remember(context) {
        SosSentViewModel(
            repository = com.example.studentpsychologicalsupport.data.repository.RemoteSosRepository(
                context = context
            )
        )
    },
    onNavigateBack: () -> Unit = {},
    onSosCancelled: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        FcmRefreshBus.events.collect { event ->
            if (event.type == AppFirebaseMessagingService.TYPE_SOS_STATUS_UPDATE) {
                viewModel.refreshSilently()
            }
        }
    }

    LaunchedEffect(uiState.userMessage) {
        uiState.userMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearUserMessage()
        }
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearErrorMessage()
        }
    }

    if (uiState.showCancelDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.onDismissCancelDialog() },
            title = {
                Text(
                    text = stringResource(R.string.sos_sent_cancel_dialog_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.sos_sent_cancel_dialog_desc),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.confirmCancelMisclick(onCancelledSuccess = onSosCancelled)
                    }
                ) {
                    Text(
                        text = stringResource(R.string.sos_sent_cancel_confirm),
                        color = Terracotta,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.onDismissCancelDialog() }) {
                    Text(text = stringResource(R.string.sos_sent_cancel_dismiss))
                }
            },
            shape = MaterialTheme.shapes.large,
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier.modalEnterTransition()
        )
    }

    SosSentContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onNavigateBack = onNavigateBack,
        onNoteChanged = viewModel::onNoteChanged,
        onSubmitNote = viewModel::submitSupplementaryNote,
        onCallEmergencyHotline = {
            val phone = EmergencyContacts.getEffectiveEmergencyNumber()
            PhoneDialerHelper.openDialer(context, phone)
        },
        onRequestCancel = viewModel::onShowCancelDialog,
        onRateClick = viewModel::onShowRatingDialog,
        onDismissRating = viewModel::onDismissRatingDialog,
        onSubmitRating = { stars, comment -> viewModel.submitSosRating(stars, comment) }
    )
}

@Composable
fun SosSentContent(
    uiState: SosSentUiState,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onNavigateBack: () -> Unit = {},
    onNoteChanged: (String) -> Unit = {},
    onSubmitNote: () -> Unit = {},
    onCallEmergencyHotline: () -> Unit = {},
    onRequestCancel: () -> Unit = {},
    onRateClick: () -> Unit = {},
    onDismissRating: () -> Unit = {},
    onSubmitRating: (stars: Int, comment: String?) -> Unit = { _, _ -> }
) {
    val spacing = MaterialTheme.spacing
    val checkCircleIcon = remember {
        ImageVector.Builder(
            name = "CheckCircle",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            addPath(
                pathData = PathParser().parsePathString(
                    "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"
                ).toNodes(),
                fill = SolidColor(TealPrimary)
            )
        }.build()
    }

    Scaffold(
        topBar = {
            TopBackBar(
                title = stringResource(R.string.sos_sent_title),
                onBackClick = onNavigateBack
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        if (uiState.isLoading && uiState.event == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = TealPrimary)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(spacing.medium),
                verticalArrangement = Arrangement.spacedBy(spacing.medium)
            ) {
                // Badge trạng thái ĐÃ GỬI / ĐÃ KẾT THÚC
                val badgeColor = if (uiState.isClosedByCounselor) TealPrimary else Terracotta
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .clip(RoundedCornerShape(16.dp))
                        .background(badgeColor.copy(alpha = 0.12f))
                        .border(1.dp, badgeColor.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                        .padding(horizontal = spacing.medium, vertical = 6.dp)
                ) {
                    Text(
                        text = if (uiState.isClosedByCounselor) "ĐÃ KẾT THÚC" else stringResource(R.string.sos_sent_badge),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = badgeColor
                    )
                }

                // Thẻ thông tin sự kiện
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(spacing.medium),
                        verticalArrangement = Arrangement.spacedBy(spacing.small)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(spacing.small)
                        ) {
                            Icon(
                                imageVector = checkCircleIcon,
                                contentDescription = null,
                                tint = TealPrimary,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = stringResource(R.string.sos_sent_recorded_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        uiState.event?.let { event ->
                            DetailRow(
                                label = stringResource(R.string.sos_sent_code_label),
                                value = event.eventCode,
                                isBold = true
                            )
                            DetailRow(
                                label = stringResource(R.string.sos_sent_time_label),
                                value = event.timestamp
                            )
                            event.primaryContactName?.takeIf { it.isNotBlank() }?.let { contact ->
                                DetailRow(
                                    label = stringResource(R.string.sos_sent_contact_label),
                                    value = event.primaryContactStatus?.let { "$contact · $it" } ?: contact
                                )
                            }
                        }
                    }
                }

                // Tiến trình xử lý (Vertical Timeline)
                Text(
                    text = stringResource(R.string.sos_sent_timeline_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(spacing.medium),
                        verticalArrangement = Arrangement.spacedBy(spacing.small)
                    ) {
                        val steps = uiState.event?.timelineSteps.orEmpty()
                        steps.forEachIndexed { index, step ->
                            TimelineItem(
                                step = step,
                                isLast = index == steps.size - 1
                            )
                        }
                    }
                }

                // Ghi chú bổ sung
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(spacing.medium),
                        verticalArrangement = Arrangement.spacedBy(spacing.small)
                    ) {
                        AppTextArea(
                            value = uiState.supplementaryNoteInput,
                            onValueChange = onNoteChanged,
                            label = stringResource(R.string.sos_sent_note_label),
                            placeholder = stringResource(R.string.sos_sent_note_placeholder),
                            minLines = 3,
                            maxLines = 5
                        )
                        SecondaryButton(
                            text = if (uiState.isNoteSaved) "Đã gửi ghi chú" else stringResource(R.string.sos_sent_btn_save_note),
                            onClick = onSubmitNote,
                            style = SecondaryButtonStyle.OutlinePrimary,
                            enabled = !uiState.isClosedByCounselor && uiState.supplementaryNoteInput.isNotBlank() && !uiState.isNoteSubmitting,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Nút gọi đường dây khẩn cấp nhà trường (Terracotta đỏ khẩn cấp)
                Button(
                    onClick = onCallEmergencyHotline,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = spacing.buttonHeight),
                    shape = MaterialTheme.shapes.medium,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Terracotta,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "${stringResource(R.string.sos_sent_btn_hotline)} (${EmergencyHotlineStore.hotlineFlow.collectAsState().value})",
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }

                // Đánh giá chuyên viên hỗ trợ sau khi sự kiện SOS kết thúc (không phải bấm nhầm)
                if (uiState.isClosedByCounselor && !uiState.isFalseSos) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, CardBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(spacing.medium),
                            verticalArrangement = Arrangement.spacedBy(spacing.small),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (uiState.myRatingStars != null) {
                                Text(
                                    text = "★ ${uiState.myRatingStars}/5 · Cảm ơn bạn đã đánh giá",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.appColors.warningAmber
                                )
                            } else if (uiState.canRate) {
                                Text(
                                    text = "Bạn cảm thấy quá trình hỗ trợ thế nào?",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                SecondaryButton(
                                    text = "Đánh giá chuyên viên hỗ trợ",
                                    onClick = onRateClick,
                                    style = SecondaryButtonStyle.OutlinePrimary,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }

                // Nút bấm nhầm / Hủy yêu cầu
                if (!uiState.isClosedByCounselor) {
                    if (uiState.isCancelled) {
                        Text(
                            text = "Đã gửi thông báo bấm nhầm / an toàn tới chuyên viên.",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = TealPrimary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = spacing.small)
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.sos_sent_cancel_link),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textDecoration = TextDecoration.Underline
                            ),
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onRequestCancel() }
                                .padding(vertical = spacing.small)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(spacing.medium))
            }
        }
    }

    if (uiState.showRatingDialog) {
        RatingDialog(
            title = "Đánh giá chuyên viên hỗ trợ SOS",
            subtitle = uiState.event?.eventCode,
            isSubmitting = uiState.isSubmittingRating,
            errorMessage = uiState.ratingError,
            onDismiss = onDismissRating,
            onSubmit = onSubmitRating
        )
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String,
    isBold: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun TimelineItem(
    step: SosTimelineStep,
    isLast: Boolean
) {
    val spacing = MaterialTheme.spacing
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(spacing.small)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            step.isCompleted -> TealPrimary
                            step.isCurrent -> Terracotta
                            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                        }
                    )
            )
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(36.dp)
                        .background(
                            if (step.isCompleted) TealPrimary.copy(alpha = 0.5f)
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                        )
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (isLast) 0.dp else spacing.small)
        ) {
            Text(
                text = step.title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (step.isCurrent || step.isCompleted) FontWeight.SemiBold else FontWeight.Normal,
                color = if (step.isCurrent) Terracotta else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = step.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SosSentScreenPreview() {
    StudentPsychologicalSupportTheme {
        SosSentContent(
            uiState = SosSentUiState(
                event = FakeSosRepository.createMockSosEvent(SosStatus.SENT)
            )
        )
    }
}
