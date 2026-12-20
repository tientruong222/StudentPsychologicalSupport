package com.example.studentpsychologicalsupport.ui.screens.booking

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.studentpsychologicalsupport.domain.model.BookingDateOption
import com.example.studentpsychologicalsupport.domain.model.Counselor
import com.example.studentpsychologicalsupport.domain.model.TimeSlot
import com.example.studentpsychologicalsupport.ui.components.AppBadge
import com.example.studentpsychologicalsupport.ui.components.AppBadgeStyle
import com.example.studentpsychologicalsupport.ui.components.AppTextArea
import com.example.studentpsychologicalsupport.ui.components.NoticeCallout
import com.example.studentpsychologicalsupport.ui.components.PrimaryButton
import com.example.studentpsychologicalsupport.ui.components.SecondaryButton
import com.example.studentpsychologicalsupport.ui.components.TopBackBar
import com.example.studentpsychologicalsupport.ui.components.UserAvatarCircle
import com.example.studentpsychologicalsupport.ui.theme.StudentPsychologicalSupportTheme
import com.example.studentpsychologicalsupport.ui.theme.appColors

/**
 * Màn hình Đặt lịch tham vấn (Screen 3.2).
 * Bám sát thiết kế Stitch:
 * - Chọn chuyên viên tham vấn.
 * - Chọn ngày trong tuần (T2 - T6).
 * - Chọn suất giờ còn trống (suất gạch ngang đã có người đặt).
 * - Nhập lý do muốn gặp (AppTextArea).
 * - Nút "Gửi yêu cầu đặt lịch · [suất giờ]" kèm lưu ý xác nhận.
 */
@Composable
fun BookingScreen(
    onBackClick: () -> Unit,
    onBookingSuccess: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BookingViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isBookingSuccess) {
        if (uiState.isBookingSuccess) {
            onBookingSuccess()
        }
    }

    BookingContent(
        uiState = uiState,
        onBackClick = onBackClick,
        onCounselorSelect = { id -> viewModel.selectCounselor(id) },
        onDateSelect = { date -> viewModel.selectDate(date) },
        onSlotSelect = { slot -> viewModel.selectSlot(slot) },
        onReasonChange = { text -> viewModel.onReasonChanged(text) },
        onSubmit = { viewModel.submitBooking() },
        onRetry = { viewModel.retry() },
        modifier = modifier
    )
}

@Composable
fun BookingContent(
    uiState: BookingUiState,
    onBackClick: () -> Unit,
    onCounselorSelect: (String) -> Unit,
    onDateSelect: (String) -> Unit,
    onSlotSelect: (String) -> Unit,
    onReasonChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopBackBar(
                title = stringResource(R.string.booking_title),
                onBackClick = onBackClick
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

                uiState.errorMessage != null && uiState.counselors.isEmpty() -> {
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

                // Không chuyên viên nào mở suất trong 14 ngày tới: báo rõ thay vì vẽ các mục trống
                uiState.counselors.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        NoticeCallout(text = stringResource(R.string.booking_no_counselors))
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
                            .padding(top = 16.dp, bottom = 32.dp)
                    ) {
                        // Section 1: Chuyên viên
                        Text(
                            text = stringResource(R.string.booking_section_counselor),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.appColors.textPrimary
                            ),
                            modifier = Modifier.padding(bottom = 10.dp)
                        )

                        uiState.counselors.forEach { counselor ->
                            val isSelected = counselor.id == uiState.selectedCounselorId
                            CounselorChoiceCard(
                                counselor = counselor,
                                isSelected = isSelected,
                                onClick = { onCounselorSelect(counselor.id) }
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Section 2: Ngày
                        Text(
                            text = stringResource(R.string.booking_section_date),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.appColors.textPrimary
                            ),
                            modifier = Modifier.padding(bottom = 10.dp)
                        )

                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(uiState.days, key = { it.fullDateString }) { day ->
                                val isSelected = day.fullDateString == uiState.selectedDate
                                DayChoiceButton(
                                    day = day,
                                    isSelected = isSelected,
                                    onClick = { onDateSelect(day.fullDateString) },
                                    modifier = Modifier.width(64.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Section 3: Suất còn trống
                        Text(
                            text = stringResource(R.string.booking_section_slots),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.appColors.textPrimary
                            ),
                            modifier = Modifier.padding(bottom = 10.dp)
                        )

                        if (uiState.slots.isEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, MaterialTheme.appColors.cardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = stringResource(R.string.booking_slots_empty),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 13.sp,
                                        color = MaterialTheme.appColors.textMuted
                                    ),
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        } else {
                            // Lưới 3 cột suất giờ
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                uiState.slots.chunked(3).forEach { rowSlots ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        rowSlots.forEach { slot ->
                                            val isSelected = slot.time == uiState.selectedSlot && slot.isAvailable
                                            TimeSlotButton(
                                                slot = slot,
                                                isSelected = isSelected,
                                                onClick = { onSlotSelect(slot.time) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        // Bù thêm cột nếu hàng cuối chưa đủ 3 phần tử
                                        for (i in 0 until (3 - rowSlots.size)) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }

                        Text(
                            text = stringResource(R.string.booking_slots_strikethrough_notice),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.sp,
                                color = MaterialTheme.appColors.textMuted
                            ),
                            modifier = Modifier.padding(top = 8.dp, bottom = 20.dp)
                        )

                        // Section 4: Lý do muốn gặp
                        AppTextArea(
                            value = uiState.reason,
                            onValueChange = onReasonChange,
                            label = stringResource(R.string.booking_section_reason),
                            placeholder = stringResource(R.string.booking_reason_placeholder),
                            minLines = 3
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // Lưu ý bảo mật / tiếp nhận
                        Text(
                            text = stringResource(R.string.booking_footer_notice),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                color = MaterialTheme.appColors.textMuted
                            ),
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        // Lỗi khi gửi (ví dụ suất vừa bị người khác đặt)
                        uiState.errorMessage?.let {
                            NoticeCallout(text = it)
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        // Nút gửi yêu cầu
                        val buttonText = if (uiState.selectedSlot != null) {
                            stringResource(R.string.booking_submit_btn_format, uiState.selectedSlot)
                        } else {
                            stringResource(R.string.booking_submit_btn_default)
                        }

                        PrimaryButton(
                            text = buttonText,
                            onClick = onSubmit,
                            isLoading = uiState.isSubmitting,
                            enabled = uiState.selectedSlot != null && !uiState.isSubmitting
                        )
                    }
                }
            }
        }
    }
}

/**
 * Thẻ chọn chuyên viên tham vấn.
 */
@Composable
private fun CounselorChoiceCard(
    counselor: Counselor,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.appColors.cardBorder,
        animationSpec = tween(durationMillis = 160),
        label = "counselorBorder"
    )
    val borderWidth = if (isSelected) 2.dp else 1.dp

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = tween(durationMillis = 200))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(borderWidth, borderColor),
        shadowElevation = if (isSelected) 1.dp else 0.dp
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            UserAvatarCircle(
                avatarUrl = counselor.avatarUrl,
                fullName = counselor.name,
                size = 44.dp,
                containerColor = MaterialTheme.appColors.surfaceContainer,
                contentColor = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = counselor.name,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.appColors.textPrimary
                    )
                )
                if (counselor.assignedToCurrentStudent || (counselor.ratingCount > 0 && counselor.averageRating != null)) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        if (counselor.assignedToCurrentStudent) {
                            AppBadge(
                                text = "Chuyên viên phụ trách của bạn",
                                style = AppBadgeStyle.Success
                            )
                        }
                        if (counselor.ratingCount > 0 && counselor.averageRating != null) {
                            Text(
                                text = "★ ${"%.1f".format(counselor.averageRating)} (${counselor.ratingCount} đánh giá)",
                                maxLines = 1,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.appColors.warningAmber
                                )
                            )
                        }
                    }
                }
                Text(
                    text = counselor.specialty,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        color = MaterialTheme.appColors.textMuted
                    ),
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    }
}

/**
 * Nút chọn ngày trong tuần (T2 - T6).
 */
@Composable
private fun DayChoiceButton(
    day: BookingDateOption,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.White,
        animationSpec = tween(durationMillis = 160),
        label = "dayBg"
    )
    val textColor by animateColorAsState(
        targetValue = if (isSelected) Color.White else MaterialTheme.appColors.textPrimary,
        animationSpec = tween(durationMillis = 160),
        label = "dayText"
    )
    val subColor by animateColorAsState(
        targetValue = if (isSelected) Color.White.copy(alpha = 0.9f) else MaterialTheme.appColors.textMuted,
        animationSpec = tween(durationMillis = 160),
        label = "daySub"
    )
    val border = if (isSelected) null else BorderStroke(1.dp, MaterialTheme.appColors.cardBorder)

    Surface(
        modifier = modifier
            .height(56.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = border,
        shadowElevation = if (isSelected) 1.dp else 0.dp
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = day.dayOfWeek,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = subColor
                )
            )
            Text(
                text = day.dayOfMonth,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
            )
        }
    }
}

/**
 * Nút chọn suất giờ còn trống (hỗ trợ trạng thái gạch ngang nếu đã có người đặt).
 */
@Composable
private fun TimeSlotButton(
    slot: TimeSlot,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (!slot.isAvailable) {
        // Suất đã có người đặt (disabled, gạch ngang)
        Surface(
            modifier = modifier.height(48.dp),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.appColors.surfaceLow
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = slot.time,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textDecoration = TextDecoration.LineThrough
                    )
                )
            }
        }
    } else {
        // Suất còn trống
        val bgColor by animateColorAsState(
            targetValue = if (isSelected) MaterialTheme.appColors.surfaceContainer else Color.White,
            animationSpec = tween(durationMillis = 160),
            label = "slotBg"
        )
        val textColor by animateColorAsState(
            targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.appColors.textPrimary,
            animationSpec = tween(durationMillis = 160),
            label = "slotText"
        )
        val borderColor by animateColorAsState(
            targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.appColors.cardBorder,
            animationSpec = tween(durationMillis = 160),
            label = "slotBorder"
        )
        val borderWidth = if (isSelected) 2.dp else 1.dp

        Surface(
            modifier = modifier
                .height(48.dp)
                .clickable(onClick = onClick),
            shape = RoundedCornerShape(12.dp),
            color = bgColor,
            border = BorderStroke(borderWidth, borderColor)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = slot.time,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor
                    )
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Booking Screen Preview")
@Composable
fun BookingScreenPreview() {
    StudentPsychologicalSupportTheme {
        BookingContent(
            uiState = BookingUiState(
                isLoading = false,
                counselors = listOf(
                    Counselor("c1", "[Tên chuyên viên 1]", "C1", "Học tập · Thích nghi môi trường"),
                    Counselor("c2", "[Tên chuyên viên 2]", "C2", "Quan hệ · Cảm xúc")
                ),
                selectedCounselorId = "c1",
                days = listOf(
                    BookingDateOption("T2", "05", "2026-10-05"),
                    BookingDateOption("T3", "06", "2026-10-06"),
                    BookingDateOption("T4", "07", "2026-10-07"),
                    BookingDateOption("T5", "08", "2026-10-08"),
                    BookingDateOption("T6", "09", "2026-10-09")
                ),
                selectedDate = "2026-10-06",
                slots = listOf(
                    TimeSlot("08:00", true),
                    TimeSlot("09:00", false),
                    TimeSlot("10:00", true),
                    TimeSlot("13:30", true),
                    TimeSlot("14:30", false),
                    TimeSlot("15:30", true)
                ),
                selectedSlot = "10:00"
            ),
            onBackClick = {},
            onCounselorSelect = {},
            onDateSelect = {},
            onSlotSelect = {},
            onReasonChange = {},
            onSubmit = {},
            onRetry = {}
        )
    }
}
