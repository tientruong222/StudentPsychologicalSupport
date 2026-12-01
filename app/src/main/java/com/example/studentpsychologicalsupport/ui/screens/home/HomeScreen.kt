package com.example.studentpsychologicalsupport.ui.screens.home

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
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
import com.example.studentpsychologicalsupport.ui.components.UserGroupContactsIcon
import com.example.studentpsychologicalsupport.ui.theme.StudentPsychologicalSupportTheme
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
                        supportRepository = com.example.studentpsychologicalsupport.data.repository.RemoteSupportRepository()
                    ) as T
                }
            }
        }
    ),
    onNotificationClick: () -> Unit = {},
    onSosSuccess: () -> Unit = {},
    onSosFailed: (isUnauthorized: Boolean) -> Unit = {},
    onEmergencyCallClick: () -> Unit = {},
    onAppointmentClick: () -> Unit = {},
    onBookingClick: () -> Unit = {},
    onSupportRequestClick: () -> Unit = {},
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
        onNotificationClick = onNotificationClick,
        onSosTriggered = {
            viewModel.onSosTriggered(
                onSuccess = { onSosSuccess() },
                onFailure = { error ->
                    val isUnauthorized = error is com.example.studentpsychologicalsupport.domain.model.UnauthorizedSosException
                    onSosFailed(isUnauthorized)
                }
            )
        },
        onCancelActiveSos = { viewModel.onCancelActiveSos() },
        onEmergencyCallClick = onEmergencyCallClick,
        onAppointmentClick = onAppointmentClick,
        onBookingClick = onBookingClick,
        onSupportRequestClick = onSupportRequestClick,
        onSurveyClick = onSurveyClick,
        onContactsClick = onContactsClick,
        onTabSelected = { tab ->
            viewModel.onTabSelected(tab)
            onTabSelected(tab)
        },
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
@Composable
fun HomeContent(
    uiState: HomeUiState,
    onNotificationClick: () -> Unit,
    onSosTriggered: () -> Unit,
    onCancelActiveSos: () -> Unit = {},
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
            // 1. Header Section: Chào bạn + Nút thông báo
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.home_greeting_label),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = stringResource(R.string.home_greeting_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                // Nút thông báo tròn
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
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 2. Emergency SOS Card
            SosCard(
                onSosTriggered = onSosTriggered,
                onEmergencyCallClick = onEmergencyCallClick,
                isSending = uiState.isSosSending,
                isSosActive = uiState.isSosActive,
                activeSosCode = uiState.activeSosEvent?.eventCode,
                onCancelSosClick = onCancelActiveSos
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
