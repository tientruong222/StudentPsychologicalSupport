package com.example.studentpsychologicalsupport.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.ui.unit.sp
import com.example.studentpsychologicalsupport.domain.model.StudentNotification
import com.example.studentpsychologicalsupport.ui.components.AppBadge
import com.example.studentpsychologicalsupport.ui.components.AppBadgeStyle
import com.example.studentpsychologicalsupport.ui.components.NoticeCallout
import com.example.studentpsychologicalsupport.ui.components.SecondaryButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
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
import com.example.studentpsychologicalsupport.R
import com.example.studentpsychologicalsupport.domain.model.Appointment
import com.example.studentpsychologicalsupport.domain.model.AppointmentStatus
import com.example.studentpsychologicalsupport.ui.components.BottomNavBar
import com.example.studentpsychologicalsupport.ui.components.CalendarBookingIcon
import com.example.studentpsychologicalsupport.ui.components.ChatSupportIcon
import com.example.studentpsychologicalsupport.ui.components.NavTab
import com.example.studentpsychologicalsupport.ui.components.QuickActionButton
import com.example.studentpsychologicalsupport.ui.components.SosCard
import com.example.studentpsychologicalsupport.ui.components.SurveyClipboardIcon
import com.example.studentpsychologicalsupport.ui.components.UpcomingAppointmentCard
import com.example.studentpsychologicalsupport.ui.components.UserAvatarCircle
import com.example.studentpsychologicalsupport.ui.components.UserGroupContactsIcon
import com.example.studentpsychologicalsupport.ui.theme.StudentPsychologicalSupportTheme
import com.example.studentpsychologicalsupport.ui.theme.appColors
import com.example.studentpsychologicalsupport.ui.theme.spacing

/**
 * Màn hình Trang chủ (Stateful Entry Point).
 * Tuân thủ AGENTS.md và ARCHITECTURE.md:
 * - Trạng thái do HomeViewModel giữ bằng StateFlow (UDF).
 */
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    context: android.content.Context = androidx.compose.ui.platform.LocalContext.current,
    viewModel: HomeViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        factory = remember(context) {
            val appContext = context.applicationContext
            object : androidx.lifecycle.ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                    return HomeViewModel(
                        sosRepository = com.example.studentpsychologicalsupport.data.repository.RemoteSosRepository(
                            context = appContext,
                            locationHelper = com.example.studentpsychologicalsupport.data.local.LocationHelper(appContext)
                        ),
                        supportRepository = com.example.studentpsychologicalsupport.data.repository.RemoteSupportRepository(),
                        notificationRepository = com.example.studentpsychologicalsupport.data.repository.RemoteNotificationRepository()
                    ) as T
                }
            }
        }
    ),
    onNotificationClick: () -> Unit = {},
    onSosSuccess: () -> Unit = {},
    onSosOffHours: () -> Unit = onSosSuccess,
    onSosFailed: (isUnauthorized: Boolean) -> Unit = {},
    onEmergencyCallClick: () -> Unit = {},
    onAppointmentClick: () -> Unit = {},
    onBookingClick: () -> Unit = {},
    onSupportRequestClick: () -> Unit = {},
    onRequestSentClick: () -> Unit = onSupportRequestClick,
    onSurveyClick: () -> Unit = {},
    onContactsClick: () -> Unit = {},
    onTabSelected: (NavTab) -> Unit = {}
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

    HomeContent(
        uiState = uiState,
        onNotificationClick = {
            viewModel.onNotificationBellClicked()
            onNotificationClick()
        },
        onDismissNotificationsSheet = { viewModel.onDismissNotificationsSheet() },
        onRetryNotifications = { viewModel.refreshNotifications(showLoading = true) },
        onMarkAllNotificationsRead = { viewModel.onMarkAllNotificationsRead() },
        onNotificationItemClick = { item ->
            val goToRequests = item.type.equals("SUPPORT_REQUEST", ignoreCase = true) || item.requestId != null
            viewModel.onNotificationItemClicked(item) {
                if (goToRequests) onRequestSentClick() else onAppointmentClick()
            }
        },
        onSosTriggered = {
            viewModel.onSosTriggered(
                onSuccess = { event ->
                    if (event.status == com.example.studentpsychologicalsupport.domain.model.SosStatus.OFF_HOURS) {
                        onSosOffHours()
                    } else {
                        onSosSuccess()
                    }
                },
                onFailure = { error ->
                    val isUnauthorized = error is com.example.studentpsychologicalsupport.domain.model.UnauthorizedSosException
                    onSosFailed(isUnauthorized)
                }
            )
        },
        onCancelActiveSos = { viewModel.onCancelActiveSos() },
        onActiveSosClick = {
            if (uiState.activeSosEvent?.status == com.example.studentpsychologicalsupport.domain.model.SosStatus.OFF_HOURS) {
                onSosOffHours()
            } else {
                onSosSuccess()
            }
        },
        onEmergencyCallClick = onEmergencyCallClick,
        onAppointmentClick = onAppointmentClick,
        onBookingClick = onBookingClick,
        onSupportRequestClick = onSupportRequestClick,
        onSurveyClick = onSurveyClick,
        onContactsClick = onContactsClick,
        onTabSelected = onTabSelected,
        modifier = modifier
    )
}

/**
 * Giao diện màn hình Trang chủ (Stateless Content Composable).
 * Bám sát 100% thiết kế Stitch:
 * - Header chào bạn + nút thông báo chuông.
 * - Khối SOS khẩn cấp trung tâm với cơ chế nhấn giữ 3 giây.
 * - Mục Lịch hẹn sắp tới kèm badge trạng thái.
 * - Lưới 4 tác vụ nhanh (Gửi yêu cầu, Đặt lịch, Làm khảo sát, Người liên hệ).
 * - Thanh điều hướng đáy 4 tab (Trang chủ, Lịch hẹn, Hồ sơ, Cá nhân).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeContent(
    uiState: HomeUiState,
    onNotificationClick: () -> Unit,
    onDismissNotificationsSheet: () -> Unit = {},
    onRetryNotifications: () -> Unit = {},
    onMarkAllNotificationsRead: () -> Unit = {},
    onNotificationItemClick: (StudentNotification) -> Unit = {},
    onSosTriggered: () -> Unit,
    onCancelActiveSos: () -> Unit = {},
    onActiveSosClick: () -> Unit = {},
    onEmergencyCallClick: () -> Unit,
    onAppointmentClick: () -> Unit,
    onBookingClick: () -> Unit,
    onSupportRequestClick: () -> Unit,
    onSurveyClick: () -> Unit,
    onContactsClick: () -> Unit,
    onTabSelected: (NavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            BottomNavBar(
                selectedTab = uiState.selectedTab,
                onTabSelected = onTabSelected
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = MaterialTheme.spacing.screenPaddingHorizontal)
                .padding(top = 16.dp, bottom = 20.dp)
        ) {
            // 1. Header Section: Avatar + Chào bạn + Nút thông báo
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f).padding(end = 12.dp)
                ) {
                    UserAvatarCircle(
                        avatarUrl = uiState.avatarUrl,
                        fullName = uiState.studentName,
                        size = 40.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.home_greeting_label),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = stringResource(R.string.home_greeting_title, uiState.studentName),
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }

                // Nút thông báo tròn kèm chấm báo chưa đọc
                Box {
                    IconButton(
                        onClick = onNotificationClick,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                    ) {
                        Icon(
                            imageVector = NotificationBellIcon,
                            contentDescription = stringResource(R.string.home_notification_desc),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    if (uiState.hasUnreadNotifications) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 6.dp, end = 6.dp)
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.appColors.sosRed)
                                .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 2. Emergency SOS Card
            SosCard(
                onSosTriggered = onSosTriggered,
                onEmergencyCallClick = onEmergencyCallClick,
                isSending = uiState.isSosSending,
                isSosActive = uiState.isSosActive,
                activeSosCode = uiState.activeSosEvent?.eventCode,
                onCancelSosClick = onCancelActiveSos,
                onActiveSosClick = onActiveSosClick
            )

            Spacer(modifier = Modifier.height(20.dp))

            // 3. Upcoming Appointment Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.home_upcoming_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Text(
                    text = stringResource(R.string.home_upcoming_action_book),
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = MaterialTheme.colorScheme.primary),
                        onClick = onBookingClick
                    )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            UpcomingAppointmentCard(
                appointment = uiState.upcomingAppointment,
                onClick = onAppointmentClick,
                onBookClick = onBookingClick
            )

            Spacer(modifier = Modifier.height(20.dp))

            // 4. Quick Actions Grid (2 x 2)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionButton(
                    title = stringResource(R.string.home_quick_action_support),
                    icon = ChatSupportIcon,
                    onClick = onSupportRequestClick,
                    modifier = Modifier.weight(1f)
                )
                QuickActionButton(
                    title = stringResource(R.string.home_quick_action_booking),
                    icon = CalendarBookingIcon,
                    onClick = onBookingClick,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionButton(
                    title = stringResource(R.string.home_quick_action_survey),
                    icon = SurveyClipboardIcon,
                    onClick = onSurveyClick,
                    modifier = Modifier.weight(1f)
                )
                QuickActionButton(
                    title = stringResource(R.string.home_quick_action_contacts),
                    icon = UserGroupContactsIcon,
                    onClick = onContactsClick,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    if (uiState.showNotificationsSheet) {
        HomeNotificationsBottomSheet(
            notifications = uiState.notifications,
            unreadCount = uiState.unreadNotificationCount,
            isLoading = uiState.isLoadingNotifications,
            errorMessage = uiState.notificationsError,
            onDismiss = onDismissNotificationsSheet,
            onRetry = onRetryNotifications,
            onMarkAllRead = onMarkAllNotificationsRead,
            onItemClick = onNotificationItemClick
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeNotificationsBottomSheet(
    notifications: List<StudentNotification>,
    unreadCount: Int,
    isLoading: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onRetry: () -> Unit,
    onMarkAllRead: () -> Unit,
    onItemClick: (StudentNotification) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.home_notifications_sheet_title),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.appColors.textPrimary
                    )
                )
                if (unreadCount > 0) {
                    Text(
                        text = stringResource(R.string.home_notifications_mark_all_read),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .clickable(onClick = onMarkAllRead)
                            .padding(vertical = 4.dp, horizontal = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.appColors.surfaceLow)
            Spacer(modifier = Modifier.height(12.dp))

            when {
                isLoading && notifications.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }

                errorMessage != null && notifications.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        NoticeCallout(text = errorMessage)
                        Spacer(modifier = Modifier.height(12.dp))
                        SecondaryButton(
                            text = stringResource(R.string.home_notifications_retry),
                            onClick = onRetry
                        )
                    }
                }

                notifications.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.home_notifications_empty),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.appColors.textMuted
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 420.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(notifications, key = { it.id }) { item ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onItemClick(item) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (item.isRead) Color.White else MaterialTheme.appColors.surfaceLow,
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (item.isRead) MaterialTheme.appColors.cardBorder else MaterialTheme.appColors.surfaceHigh
                                )
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.appColors.textPrimary
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(end = 8.dp)
                                        )
                                        if (!item.isRead) {
                                            AppBadge(
                                                text = stringResource(R.string.home_notifications_unread_badge),
                                                style = AppBadgeStyle.Info
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = item.body,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontSize = 13.sp,
                                            lineHeight = 18.sp,
                                            color = MaterialTheme.appColors.textMuted
                                        )
                                    )
                                    if (item.createdAtText.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = item.createdAtText,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 12.sp,
                                                color = MaterialTheme.appColors.textMuted
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// Icon chuông thông báo vector trích xuất từ SVG Stitch
private val NotificationBellIcon: ImageVector by lazy {
    val path = "M14.857 17.082a23.848 23.848 0 0 0 5.454-1.31A8.967 8.967 0 0 1 18 9.75V9A6 6 0 0 0 6 9v.75a8.967 8.967 0 0 1-2.312 6.022c1.733.64 3.56 1.085 5.455 1.31m5.714 0a24.255 24.255 0 0 1-5.714 0m5.714 0a3 3 0 1 1-5.714 0"
    ImageVector.Builder("NotificationBell", 24.dp, 24.dp, 24f, 24f)
        .addPath(PathParser().parsePathString(path).toNodes(), stroke = SolidColor(Color.Black), strokeLineWidth = 1.75f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round)
        .build()
}

@Preview(
    name = "Home Screen Phone",
    showBackground = true,
    widthDp = 390,
    heightDp = 844
)
@Composable
private fun HomeScreenPreview() {
    StudentPsychologicalSupportTheme {
        HomeContent(
            uiState = HomeUiState(
                studentName = "bạn",
                upcomingAppointment = Appointment(
                    id = "preview-1",
                    dayOfWeek = "TH 5",
                    dayOfMonth = "08",
                    title = "Tham vấn trực tiếp",
                    time = "09:00",
                    locationOrCounselor = "[Phòng tham vấn] · [Tên chuyên viên]",
                    status = AppointmentStatus.CONFIRMED
                ),
                selectedTab = NavTab.HOME
            ),
            onNotificationClick = {},
            onSosTriggered = {},
            onEmergencyCallClick = {},
            onAppointmentClick = {},
            onBookingClick = {},
            onSupportRequestClick = {},
            onSurveyClick = {},
            onContactsClick = {},
            onTabSelected = {}
        )
    }
}
