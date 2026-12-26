package com.example.studentpsychologicalsupport.navigation

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import com.example.studentpsychologicalsupport.core.EmergencyContacts
import com.example.studentpsychologicalsupport.core.PhoneDialerHelper

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.example.studentpsychologicalsupport.data.local.SessionManager
import com.example.studentpsychologicalsupport.data.repository.RemoteAuthRepository
import com.example.studentpsychologicalsupport.push.AppFirebaseMessagingService
import com.example.studentpsychologicalsupport.push.FcmTokenSyncManager
import com.example.studentpsychologicalsupport.push.RequestStudentPermissions
import com.example.studentpsychologicalsupport.push.rememberNotificationPermissionState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.studentpsychologicalsupport.ui.components.BottomNavBar
import com.example.studentpsychologicalsupport.ui.components.NavTab
import com.example.studentpsychologicalsupport.ui.screens.addcontact.AddContactScreen
import com.example.studentpsychologicalsupport.ui.screens.alerts.AlertsScreen
import com.example.studentpsychologicalsupport.ui.screens.appointments.AppointmentsScreen
import com.example.studentpsychologicalsupport.ui.screens.booking.BookingScreen
import com.example.studentpsychologicalsupport.data.local.PasswordRecoveryDraft
import com.example.studentpsychologicalsupport.data.local.RegistrationDraft
import com.example.studentpsychologicalsupport.ui.screens.dataprivacy.DataPrivacyScreen
import com.example.studentpsychologicalsupport.ui.screens.emergencyalert.EmergencyAlertScreen
import com.example.studentpsychologicalsupport.ui.screens.home.HomeScreen
import com.example.studentpsychologicalsupport.ui.screens.login.LoginScreen
import com.example.studentpsychologicalsupport.ui.screens.forgotpassword.ForgotPasswordScreen
import com.example.studentpsychologicalsupport.ui.screens.verifyotp.OtpPurpose
import com.example.studentpsychologicalsupport.ui.screens.verifyotp.VerifyOtpScreen
import com.example.studentpsychologicalsupport.ui.screens.resetpassword.ResetPasswordScreen
import com.example.studentpsychologicalsupport.ui.screens.profile.ProfileScreen
import com.example.studentpsychologicalsupport.ui.screens.register.RegisterScreen
import com.example.studentpsychologicalsupport.ui.screens.requestsent.RequestSentScreen
import com.example.studentpsychologicalsupport.ui.screens.safecontacts.SafeContactsScreen
import com.example.studentpsychologicalsupport.ui.screens.sosfailed.SosFailedScreen
import com.example.studentpsychologicalsupport.ui.screens.sosoffhours.SosOffHoursScreen
import com.example.studentpsychologicalsupport.ui.screens.sossent.SosSentScreen
import com.example.studentpsychologicalsupport.ui.screens.studentdetail.StudentDetailScreen
import com.example.studentpsychologicalsupport.ui.screens.supportrequest.SupportRequestScreen
import com.example.studentpsychologicalsupport.ui.screens.survey.SurveyScreen
import com.example.studentpsychologicalsupport.ui.screens.surveyresult.SurveyResultScreen
import com.example.studentpsychologicalsupport.ui.screens.changepassword.ChangePasswordScreen
import com.example.studentpsychologicalsupport.ui.screens.contactsettings.ContactSettingsScreen
import com.example.studentpsychologicalsupport.ui.screens.locationsettings.LocationSettingsScreen
import com.example.studentpsychologicalsupport.ui.screens.networkerror.NetworkErrorScreen
import com.example.studentpsychologicalsupport.ui.screens.personalinfo.PersonalInfoScreen
import com.example.studentpsychologicalsupport.ui.screens.verifycontact.VerifyContactScreen
import com.example.studentpsychologicalsupport.ui.screens.contactregister.ContactRegisterScreen

/**
 * NavHost gốc của ứng dụng (ARCHITECTURE.md mục 6).
 * Quản lý 3 nhánh điều hướng tách biệt:
 * 1. [authGraph]: Đăng nhập, Đăng ký, Quyền dữ liệu, Xác minh người liên hệ.
 * 2. [studentGraph]: Không gian chính của sinh viên (có Bottom Navigation 4 tab).
 * 3. [contactGraph]: Không gian của người liên hệ an toàn (danh sách cảnh báo, chi tiết cảnh báo khẩn).
 */
@Composable
fun AppNavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = Routes.Auth.ROOT,
    pendingAlertId: String? = null,
    pendingNotificationType: String? = null,
    onConsumePendingAlertId: () -> Unit = {}
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()

    LaunchedEffect(pendingAlertId, pendingNotificationType, navBackStackEntry) {
        val type = pendingNotificationType
        val alertId = pendingAlertId?.takeIf { it.isNotBlank() }
        if (type.isNullOrBlank() && alertId == null) return@LaunchedEffect

        val session = SessionManager.getInstanceOrNull()?.getSession() ?: return@LaunchedEffect
        val currentRoute = navBackStackEntry?.destination?.route ?: return@LaunchedEffect
        // Chờ tới khi đã rời AuthGraph (hoặc đã ở Student/Contact graph) rồi mới deep-link
        if (currentRoute == Routes.Auth.LOGIN || currentRoute == Routes.Auth.REGISTER) return@LaunchedEffect

        if (type == AppFirebaseMessagingService.TYPE_APPOINTMENT_UPDATE &&
            session.role.equals("STUDENT", ignoreCase = true)
        ) {
            navController.navigate(Routes.Student.APPOINTMENTS) {
                popUpTo(Routes.Student.HOME) { inclusive = false }
                launchSingleTop = true
            }
            onConsumePendingAlertId()
        } else if (type == AppFirebaseMessagingService.TYPE_SUPPORT_REQUEST_UPDATE &&
            session.role.equals("STUDENT", ignoreCase = true)
        ) {
            navController.navigate(Routes.Student.REQUEST_SENT) {
                popUpTo(Routes.Student.HOME) { inclusive = false }
                launchSingleTop = true
            }
            onConsumePendingAlertId()
        } else if (type == "SOS_STATUS_UPDATE" && session.role.equals("STUDENT", ignoreCase = true)) {
            navController.navigate(Routes.Student.SOS_SENT) {
                launchSingleTop = true
            }
            onConsumePendingAlertId()
        } else if (session.role.equals("CONTACT", ignoreCase = true) &&
            (alertId != null ||
                type == AppFirebaseMessagingService.TYPE_SOS_ALERT ||
                type == AppFirebaseMessagingService.TYPE_CONTACT_ALERT_UPDATE)
        ) {
            if (alertId != null) {
                navController.navigate(Routes.Contact.emergencyAlert(alertId)) {
                    launchSingleTop = true
                }
            } else {
                navController.navigate(Routes.Contact.ALERTS) {
                    launchSingleTop = true
                }
            }
            onConsumePendingAlertId()
        }
    }

    val context = LocalContext.current
    val sessionExpired = remember { SessionManager.getInstanceOrNull()?.sessionExpired }?.collectAsState()?.value == true
    LaunchedEffect(sessionExpired, navBackStackEntry) {
        val destination = navBackStackEntry?.destination
        // Màn hình SOS thất bại có nút gọi khẩn cấp: để người dùng tự rời đi rồi mới về đăng nhập
        if (!sessionExpired || destination == null || destination.route == Routes.Student.SOS_FAILED ||
            destination.hierarchy.any { it.route == Routes.Auth.ROOT }
        ) return@LaunchedEffect
        navController.navigate(Routes.Auth.LOGIN) {
            popUpTo(navController.graph.id) { inclusive = true }
        }
        Toast.makeText(context, "Phiên đăng nhập đã hết hạn, vui lòng đăng nhập lại.", Toast.LENGTH_LONG).show()
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        authGraph(navController)
        studentGraph(navController)
        contactGraph(navController)

        composable(Routes.Common.NETWORK_ERROR) {
            NetworkErrorScreen(
                onBackClick = { navController.popBackStack() },
                onReturnHomeClick = {
                    navController.navigate(Routes.Student.HOME) {
                        popUpTo(Routes.Student.HOME) { inclusive = true }
                    }
                }
            )
        }
    }
}

/**
 * Nhánh 1: Xác thực & Khởi tạo (Authentication Graph)
 */
fun NavGraphBuilder.authGraph(navController: NavHostController) {
    navigation(
        startDestination = Routes.Auth.LOGIN,
        route = Routes.Auth.ROOT
    ) {
        composable(Routes.Auth.LOGIN) {
            LoginScreen(
                onLoginSuccess = { role ->
                    // Rẽ nhánh theo vai trò trả về từ server (STUDENT | CONTACT)
                    navController.navigate(Routes.startFor(role)) {
                        popUpTo(Routes.Auth.ROOT) { inclusive = true }
                    }
                },
                onRegisterClick = {
                    navController.navigate(Routes.Auth.REGISTER)
                },
                onVerifyContactClick = {
                    // Người được mời chưa có tài khoản: đăng ký bằng số điện thoại + mã lời mời (SE1-23)
                    navController.navigate(Routes.Auth.CONTACT_REGISTER)
                },
                onForgotPasswordClick = {
                    navController.navigate(Routes.Auth.FORGOT_PASSWORD)
                },
                onEmergencyCallClick = {
                    val phone = EmergencyContacts.getEffectiveEmergencyNumber()
                    PhoneDialerHelper.openDialer(navController.context, phone)
                }
            )
        }

        composable(Routes.Auth.FORGOT_PASSWORD) {
            ForgotPasswordScreen(
                onBackToLoginClick = {
                    PasswordRecoveryDraft.clear()
                    navController.popBackStack()
                },
                onNavigateToVerifyOtp = { email ->
                    navController.navigate(Routes.Auth.verifyOtp(email))
                }
            )
        }

        composable(
            route = Routes.Auth.VERIFY_OTP,
            arguments = listOf(navArgument("email") { type = NavType.StringType })
        ) { backStackEntry ->
            val emailArg = backStackEntry.arguments?.getString("email").orEmpty()
            VerifyOtpScreen(
                email = emailArg,
                onBackToLoginClick = {
                    PasswordRecoveryDraft.clear()
                    navController.navigate(Routes.Auth.LOGIN) {
                        popUpTo(Routes.Auth.LOGIN) { inclusive = true }
                    }
                },
                onOtpVerifiedSuccess = { email ->
                    navController.navigate(Routes.Auth.resetPassword(email))
                }
            )
        }

        composable(
            route = Routes.Auth.RESET_PASSWORD,
            arguments = listOf(navArgument("email") { type = NavType.StringType })
        ) { backStackEntry ->
            val emailArg = backStackEntry.arguments?.getString("email").orEmpty()
            ResetPasswordScreen(
                email = emailArg,
                onBackToLoginClick = {
                    PasswordRecoveryDraft.clear()
                    navController.navigate(Routes.Auth.LOGIN) {
                        popUpTo(Routes.Auth.LOGIN) { inclusive = true }
                    }
                },
                onResetPasswordSuccess = {
                    PasswordRecoveryDraft.clear()
                    navController.navigate(Routes.Auth.LOGIN) {
                        popUpTo(Routes.Auth.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.Auth.REGISTER) {
            RegisterScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onRegisterSuccess = {
                    navController.navigate(Routes.Auth.DATA_PRIVACY)
                }
            )
        }

        composable(Routes.Auth.DATA_PRIVACY) {
            DataPrivacyScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onConfirmSuccess = {
                    val pendingEmail = RegistrationDraft.email
                    if (RegistrationDraft.isActive && pendingEmail != null) {
                        // Đang đăng ký: chấp thuận xong thì nhập mã OTP để kích hoạt tài khoản
                        navController.navigate(Routes.Auth.verifyRegistration(pendingEmail))
                    } else if (SessionManager.getInstanceOrNull()?.isLoggedIn() == true) {
                        navController.popBackStack()
                    } else {
                        navController.navigate(Routes.Student.ROOT) {
                            popUpTo(Routes.Auth.ROOT) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(
            route = Routes.Auth.VERIFY_REGISTRATION,
            arguments = listOf(navArgument("email") { type = NavType.StringType })
        ) { backStackEntry ->
            VerifyOtpScreen(
                email = backStackEntry.arguments?.getString("email").orEmpty(),
                purpose = OtpPurpose.REGISTRATION,
                onBackToLoginClick = {
                    RegistrationDraft.clear()
                    navController.navigate(Routes.Auth.LOGIN) {
                        popUpTo(Routes.Auth.LOGIN) { inclusive = true }
                    }
                },
                onOtpVerifiedSuccess = {
                    // Tài khoản đã kích hoạt và phiên đăng nhập đã lưu: vào không gian sinh viên, xoá nhánh Auth
                    navController.navigate(Routes.Student.ROOT) {
                        popUpTo(Routes.Auth.ROOT) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.Auth.CONTACT_REGISTER) {
            ContactRegisterScreen(
                onBackClick = { navController.popBackStack() },
                onRegisterSuccess = {
                    // Phiên CONTACT đã lưu: vào không gian người liên hệ, màn Alerts sẽ đồng bộ FCM token
                    navController.navigate(Routes.Contact.ROOT) {
                        popUpTo(Routes.Auth.ROOT) { inclusive = true }
                    }
                },
                onLoginClick = { navController.popBackStack() }
            )
        }

    }
}

/**
 * Nhánh 2: Không gian Sinh viên (Student Graph)
 */
fun NavGraphBuilder.studentGraph(navController: NavHostController) {
    navigation(
        startDestination = Routes.Student.HOME,
        route = Routes.Student.ROOT
    ) {
        composable(Routes.Student.HOME) {
            RequestStudentPermissions()
            val tokenSyncManager = remember { FcmTokenSyncManager() }
            LaunchedEffect(Unit) {
                tokenSyncManager.syncCurrentToken(SessionManager.getInstanceOrNull())
            }
            HomeScreen(
                onBookingClick = { navController.navigate(Routes.Student.BOOKING) },
                onSurveyClick = { navController.navigate(Routes.Student.SURVEY) },
                onContactsClick = { navController.navigate(Routes.Student.SAFE_CONTACTS) },
                onSupportRequestClick = { navController.navigate(Routes.Student.SUPPORT_REQUEST) },
                onRequestSentClick = { navController.navigate(Routes.Student.REQUEST_SENT) },
                onAppointmentClick = { navController.navigate(Routes.Student.APPOINTMENTS) },
                onSosSuccess = { navController.navigate(Routes.Student.SOS_SENT) },
                onSosOffHours = { navController.navigate(Routes.Student.SOS_OFF_HOURS) },
                onSosFailed = { isUnauthorized ->
                    navController.navigate(Routes.Student.SOS_FAILED)
                },
                onEmergencyCallClick = {
                    val phone = EmergencyContacts.getEffectiveEmergencyNumber()
                    PhoneDialerHelper.openDialer(navController.context, phone)
                },
                onTabSelected = { tab ->
                    when (tab) {
                        NavTab.HOME -> Unit
                        NavTab.APPOINTMENTS -> navController.navigate(Routes.Student.APPOINTMENTS)
                        NavTab.PROFILE -> navController.navigate(Routes.Student.PROFILE)
                        NavTab.ACCOUNT -> navController.navigate(Routes.Student.STUDENT_DETAIL)
                    }
                }
            )
        }

        composable(Routes.Student.APPOINTMENTS) {
            AppointmentsScreen(
                onBookNewClick = { navController.navigate(Routes.Student.BOOKING) },
                onViewGuidanceClick = { navController.navigate(Routes.Student.PROFILE) },
                onTabSelected = { tab ->
                    when (tab) {
                        NavTab.HOME -> navController.navigate(Routes.Student.HOME) {
                            popUpTo(Routes.Student.HOME) { inclusive = true }
                        }
                        NavTab.APPOINTMENTS -> Unit
                        NavTab.PROFILE -> navController.navigate(Routes.Student.PROFILE)
                        NavTab.ACCOUNT -> navController.navigate(Routes.Student.STUDENT_DETAIL)
                    }
                }
            )
        }

        composable(Routes.Student.PROFILE) {
            ProfileScreen(
                onTabSelected = { tab ->
                    when (tab) {
                        NavTab.HOME -> navController.navigate(Routes.Student.HOME) {
                            popUpTo(Routes.Student.HOME) { inclusive = true }
                        }
                        NavTab.APPOINTMENTS -> navController.navigate(Routes.Student.APPOINTMENTS)
                        NavTab.PROFILE -> Unit
                        NavTab.ACCOUNT -> navController.navigate(Routes.Student.STUDENT_DETAIL)
                    }
                }
            )
        }

        composable(Routes.Student.STUDENT_DETAIL) {
            StudentDetailScreen(
                onPersonalInfoClick = { navController.navigate(Routes.Student.PERSONAL_INFO) },
                onSafeContactsClick = { navController.navigate(Routes.Student.SAFE_CONTACTS) },
                onAddContactClick = { navController.navigate(Routes.Student.ADD_CONTACT) },
                onDataPrivacyClick = { navController.navigate(Routes.Auth.DATA_PRIVACY) },
                onLocationSettingsClick = { navController.navigate(Routes.Student.LOCATION_SETTINGS) },
                onSubmittedRequestsClick = { navController.navigate(Routes.Student.REQUEST_SENT) },
                onChangePasswordClick = { navController.navigate(Routes.Student.CHANGE_PASSWORD) },
                onLogoutSuccess = {
                    navController.navigate(Routes.Auth.LOGIN) {
                        popUpTo(Routes.Student.ROOT) { inclusive = true }
                    }
                },
                onTabSelected = { tab ->
                    when (tab) {
                        NavTab.HOME -> navController.navigate(Routes.Student.HOME) {
                            popUpTo(Routes.Student.HOME) { inclusive = true }
                        }
                        NavTab.APPOINTMENTS -> navController.navigate(Routes.Student.APPOINTMENTS)
                        NavTab.PROFILE -> navController.navigate(Routes.Student.PROFILE)
                        NavTab.ACCOUNT -> Unit
                    }
                }
            )
        }

        composable(Routes.Student.BOOKING) {
            BookingScreen(
                onBackClick = { navController.popBackStack() },
                onBookingSuccess = {
                    navController.navigate(Routes.Student.APPOINTMENTS) {
                        popUpTo(Routes.Student.HOME) { inclusive = false }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Routes.Student.SUPPORT_REQUEST) {
            SupportRequestScreen(
                onBackClick = { navController.popBackStack() },
                onViewSentRequestsClick = { navController.navigate(Routes.Student.REQUEST_SENT) },
                onSosClick = { navController.navigate(Routes.Student.HOME) },
                onSubmitSuccess = {
                    navController.navigate(Routes.Student.REQUEST_SENT) {
                        popUpTo(Routes.Student.SUPPORT_REQUEST) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.Student.REQUEST_SENT) {
            RequestSentScreen(
                onBackClick = { navController.popBackStack() },
                onNewRequestClick = { navController.navigate(Routes.Student.SUPPORT_REQUEST) },
                onTabSelected = { tab ->
                    when (tab) {
                        NavTab.HOME -> navController.navigate(Routes.Student.HOME) {
                            popUpTo(Routes.Student.HOME) { inclusive = true }
                        }
                        NavTab.APPOINTMENTS -> navController.navigate(Routes.Student.APPOINTMENTS)
                        NavTab.PROFILE -> navController.navigate(Routes.Student.PROFILE)
                        NavTab.ACCOUNT -> navController.navigate(Routes.Student.STUDENT_DETAIL)
                    }
                }
            )
        }

        composable(Routes.Student.SURVEY) {
            SurveyScreen(
                onBackClick = { navController.popBackStack() },
                onSubmitSuccess = {
                    navController.navigate(Routes.Student.SURVEY_RESULT) {
                        popUpTo(Routes.Student.SURVEY) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.Student.SURVEY_RESULT) {
            SurveyResultScreen(
                onBackClick = { navController.popBackStack() },
                onBookConsultationClick = {
                    navController.navigate(Routes.Student.BOOKING)
                },
                onReturnHomeClick = {
                    navController.navigate(Routes.Student.HOME) {
                        popUpTo(Routes.Student.HOME) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.Student.SAFE_CONTACTS) {
            SafeContactsScreen(
                onBackClick = { navController.popBackStack() },
                onAddContactClick = { navController.navigate(Routes.Student.ADD_CONTACT) },
                onContactSettingsClick = { contactId ->
                    // Truyền đúng người liên hệ được chọn, không mở dữ liệu mẫu (SE1-20)
                    navController.navigate(Routes.Student.contactSettings(contactId))
                }
            )
        }

        composable(Routes.Student.ADD_CONTACT) {
            AddContactScreen(
                onBackClick = { navController.popBackStack() },
                onInviteSentSuccess = {
                    navController.popBackStack()
                }
            )
        }

        // Module 6: Tình huống khẩn cấp (từ nút SOS)
        composable(Routes.Student.SOS_SENT) {
            SosSentScreen(
                onNavigateBack = { navController.popBackStack() },
                onSosCancelled = {
                    navController.navigate(Routes.Student.HOME) {
                        popUpTo(Routes.Student.HOME) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.Student.SOS_FAILED) {
            SosFailedScreen(
                onNavigateBack = { navController.popBackStack() },
                onRetrySuccess = { isOffHours ->
                    navController.navigate(if (isOffHours) Routes.Student.SOS_OFF_HOURS else Routes.Student.SOS_SENT) {
                        popUpTo(Routes.Student.SOS_FAILED) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.Student.SOS_OFF_HOURS) {
            SosOffHoursScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Module 7: Màn hình bổ sung & Cài đặt hệ thống
        composable(Routes.Student.PERSONAL_INFO) {
            PersonalInfoScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Routes.Student.CHANGE_PASSWORD) {
            ChangePasswordScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.Student.CONTACT_SETTINGS,
            arguments = listOf(navArgument("contactId") { type = NavType.StringType })
        ) { backStackEntry ->
            val contactId = backStackEntry.arguments?.getString("contactId").orEmpty()
            ContactSettingsScreen(
                contactId = contactId,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Routes.Student.LOCATION_SETTINGS) {
            LocationSettingsScreen(
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}

/**
 * Nhánh 3: Không gian Người liên hệ (Contact Graph)
 */
fun NavGraphBuilder.contactGraph(navController: NavHostController) {
    navigation(
        startDestination = Routes.Contact.ALERTS,
        route = Routes.Contact.ROOT
    ) {
        composable(Routes.Contact.ALERTS) {
            rememberNotificationPermissionState()
            val tokenSyncManager = remember { FcmTokenSyncManager() }
            val authRepository = remember { RemoteAuthRepository() }
            val scope = rememberCoroutineScope()
            LaunchedEffect(Unit) {
                tokenSyncManager.syncCurrentToken(SessionManager.getInstanceOrNull())
            }
            val performContactLogout: () -> Unit = {
                scope.launch {
                    tokenSyncManager.unregisterCurrentToken(SessionManager.getInstanceOrNull())
                    authRepository.logout()
                    navController.navigate(Routes.Auth.LOGIN) {
                        popUpTo(Routes.Contact.ROOT) { inclusive = true }
                    }
                }
            }
            AlertsScreen(
                onAlertClick = { alertId ->
                    navController.navigate(Routes.Contact.emergencyAlert(alertId))
                },
                onAcceptInvitationClick = {
                    navController.navigate(Routes.Contact.ACCEPT_INVITATION)
                },
                onLogoutClick = performContactLogout,
                onBackToLoginClick = performContactLogout
            )
        }

        composable(Routes.Contact.ACCEPT_INVITATION) {
            VerifyContactScreen(
                onBackClick = { navController.popBackStack() },
                // Quay về Cảnh báo, màn đó tự tải lại để hiện sinh viên vừa liên kết
                onVerifySuccess = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.Contact.EMERGENCY_ALERT,
            arguments = listOf(
                navArgument("alertId") {
                    type = NavType.StringType
                    defaultValue = "al-01"
                }
            )
        ) { backStackEntry ->
            val alertId = backStackEntry.arguments?.getString("alertId") ?: "al-01"
            EmergencyAlertScreen(
                alertId = alertId,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}

/**
 * Composable tạm thời cho các màn hình chưa xây dựng giao diện (Fake-first).
 */
@Composable
private fun ScreenPlaceholder(title: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
