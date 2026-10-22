package com.example.studentpsychologicalsupport.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import com.example.studentpsychologicalsupport.ui.components.BottomNavBar
import com.example.studentpsychologicalsupport.ui.components.NavTab
import com.example.studentpsychologicalsupport.ui.screens.appointments.AppointmentsScreen
import com.example.studentpsychologicalsupport.ui.screens.booking.BookingScreen
import com.example.studentpsychologicalsupport.ui.screens.dataprivacy.DataPrivacyScreen
import com.example.studentpsychologicalsupport.ui.screens.home.HomeScreen
import com.example.studentpsychologicalsupport.ui.screens.login.LoginScreen
import com.example.studentpsychologicalsupport.ui.screens.profile.ProfileScreen
import com.example.studentpsychologicalsupport.ui.screens.register.RegisterScreen
import com.example.studentpsychologicalsupport.ui.screens.requestsent.RequestSentScreen
import com.example.studentpsychologicalsupport.ui.screens.studentdetail.StudentDetailScreen
import com.example.studentpsychologicalsupport.ui.screens.supportrequest.SupportRequestScreen
import com.example.studentpsychologicalsupport.ui.screens.survey.SurveyScreen
import com.example.studentpsychologicalsupport.ui.screens.surveyresult.SurveyResultScreen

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
    startDestination: String = Routes.Auth.ROOT
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        authGraph(navController)
        studentGraph(navController)
        contactGraph(navController)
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
                onRegisterClick = {
                    navController.navigate(Routes.Auth.REGISTER)
                },
                onVerifyContactClick = {
                    navController.navigate(Routes.Auth.VERIFY_CONTACT)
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
                    // Sau khi đồng ý quyền dữ liệu, vào thẳng không gian sinh viên và xóa nhánh Auth
                    navController.navigate(Routes.Student.ROOT) {
                        popUpTo(Routes.Auth.ROOT) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.Auth.VERIFY_CONTACT) {
            ScreenPlaceholder(title = "Người liên hệ – Xác minh (Chờ triển khai)")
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
            HomeScreen(
                onBookingClick = { navController.navigate(Routes.Student.BOOKING) },
                onSurveyClick = { navController.navigate(Routes.Student.SURVEY) },
                onContactsClick = { navController.navigate(Routes.Student.SAFE_CONTACTS) },
                onSupportRequestClick = { navController.navigate(Routes.Student.SUPPORT_REQUEST) },
                onAppointmentClick = { navController.navigate(Routes.Student.APPOINTMENTS) },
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
                onPersonalInfoClick = { /* Chi tiết thông tin cá nhân */ },
                onSafeContactsClick = { navController.navigate(Routes.Student.SAFE_CONTACTS) },
                onAddContactClick = { navController.navigate(Routes.Student.ADD_CONTACT) },
                onDataPrivacyClick = { navController.navigate(Routes.Auth.DATA_PRIVACY) },
                onSubmittedRequestsClick = { navController.navigate(Routes.Student.REQUEST_SENT) },
                onChangePasswordClick = { /* Đổi mật khẩu */ },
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
                        popUpTo(Routes.Student.BOOKING) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.Student.SUPPORT_REQUEST) {
            SupportRequestScreen(
                onBackClick = { navController.popBackStack() },
                onViewSentRequestsClick = { navController.navigate(Routes.Student.REQUEST_SENT) },
                onSosClick = {
                    navController.navigate(Routes.Student.HOME) {
                        popUpTo(Routes.Student.HOME) { inclusive = true }
                    }
                },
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
            ScreenPlaceholder(title = "Người liên hệ an toàn (Chờ triển khai)")
        }

        composable(Routes.Student.ADD_CONTACT) {
            ScreenPlaceholder(title = "Thêm người liên hệ (Chờ triển khai)")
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
            ScreenPlaceholder(title = "Danh sách cảnh báo - Người liên hệ (Chờ triển khai)")
        }

        composable(Routes.Contact.EMERGENCY_ALERT) {
            ScreenPlaceholder(title = "Cảnh báo khẩn cấp (Chờ triển khai)")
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
