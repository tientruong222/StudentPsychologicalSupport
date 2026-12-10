package com.example.studentpsychologicalsupport.ui.screens.login

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.studentpsychologicalsupport.R
import com.example.studentpsychologicalsupport.core.EmergencyContacts
import com.example.studentpsychologicalsupport.ui.components.ActionCard
import com.example.studentpsychologicalsupport.ui.components.AppTextField
import com.example.studentpsychologicalsupport.ui.components.BrandHeader
import com.example.studentpsychologicalsupport.ui.components.NoticeCallout
import com.example.studentpsychologicalsupport.ui.components.PrimaryButton
import com.example.studentpsychologicalsupport.ui.theme.StudentPsychologicalSupportTheme
import com.example.studentpsychologicalsupport.ui.theme.appColors
import com.example.studentpsychologicalsupport.ui.theme.spacing

/**
 * Màn hình Đăng nhập (Stateful Entry Point).
 * Tuân thủ AGENTS.md và ARCHITECTURE.md:
 * - Trạng thái được thu thập từ ViewModel qua StateFlow (UDF).
 * - Các sự kiện người dùng được ủy quyền xuống ViewModel hoặc callback.
 */
@Composable
fun LoginScreen(
    modifier: Modifier = Modifier,
    context: android.content.Context = androidx.compose.ui.platform.LocalContext.current,
    viewModel: LoginViewModel = remember(context) {
        LoginViewModel(
            com.example.studentpsychologicalsupport.data.repository.RemoteAuthRepository(
                sessionManager = com.example.studentpsychologicalsupport.data.local.SessionManager.getInstance(context)
            )
        )
    },
    onLoginSuccess: (String) -> Unit = {},
    onForgotPasswordClick: () -> Unit = {},
    onRegisterClick: () -> Unit = {},
    onVerifyContactClick: () -> Unit = {},
    onEmergencyCallClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val focusManager = LocalFocusManager.current

    LoginContent(
        uiState = uiState,
        onStudentIdChange = viewModel::onStudentIdChange,
        onPasswordChange = viewModel::onPasswordChange,
        onLoginClick = {
            // Ẩn bàn phím để thông báo lỗi đăng nhập không bị che
            focusManager.clearFocus()
            viewModel.onLoginClick(onSuccess = onLoginSuccess)
        },
        onForgotPasswordClick = onForgotPasswordClick,
        onRegisterClick = onRegisterClick,
        onVerifyContactClick = onVerifyContactClick,
        onEmergencyCallClick = onEmergencyCallClick,
        modifier = modifier
    )
}

/**
 * Giao diện màn hình Đăng nhập (Stateless Content Composable).
 * Bám sát 100% thiết kế Stitch (ảnh đính kèm):
 * - BrandHeader với biểu tượng logo trái tim và tiêu đề.
 * - Form đăng nhập với mã sinh viên/email trường và mật khẩu.
 * - Nút Đăng nhập bo góc chuẩn 12dp.
 * - Liên kết Quên mật khẩu và Đăng ký.
 * - ActionCard xác minh người liên hệ.
 * - Chân trang số khẩn cấp từ EmergencyContacts.
 */
@Composable
fun LoginContent(
    uiState: LoginUiState,
    onStudentIdChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onLoginClick: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    onRegisterClick: () -> Unit,
    onVerifyContactClick: () -> Unit,
    onEmergencyCallClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = MaterialTheme.spacing.screenPaddingHorizontal)
                .padding(top = 28.dp, bottom = 20.dp)
        ) {
            // Header thương hiệu
            BrandHeader(
                title = stringResource(R.string.login_title),
                subtitle = stringResource(R.string.login_subtitle)
            )

            // Banner thông báo lỗi xác thực từ backend
            if (!uiState.errorMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(14.dp))
                NoticeCallout(
                    text = uiState.errorMessage,
                    backgroundColor = MaterialTheme.colorScheme.errorContainer,
                    textColor = MaterialTheme.colorScheme.onErrorContainer,
                    iconColor = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Form đăng nhập
            AppTextField(
                value = uiState.studentId,
                onValueChange = onStudentIdChange,
                label = stringResource(R.string.login_student_id_label),
                placeholder = stringResource(R.string.login_student_id_placeholder),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                )
            )

            Spacer(modifier = Modifier.height(14.dp))

            AppTextField(
                value = uiState.password,
                onValueChange = onPasswordChange,
                label = stringResource(R.string.login_password_label),
                isPassword = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                )
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Quên mật khẩu? (canh phải)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = stringResource(R.string.login_forgot_password),
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.appColors.link,
                    modifier = Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = MaterialTheme.appColors.link),
                        onClick = onForgotPasswordClick
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Nút Đăng nhập
            PrimaryButton(
                text = stringResource(R.string.login_button),
                onClick = onLoginClick,
                enabled = uiState.isLoginEnabled,
                isLoading = uiState.isLoading
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Chưa có tài khoản? Đăng ký
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.login_no_account) + " ",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = stringResource(R.string.login_register_action),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.appColors.link,
                    modifier = Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = MaterialTheme.appColors.link),
                        onClick = onRegisterClick
                    )
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Thẻ xác minh người liên hệ
            ActionCard(
                title = stringResource(R.string.login_contact_card_title),
                description = stringResource(R.string.login_contact_card_desc),
                actionText = stringResource(R.string.login_contact_card_action),
                onActionClick = onVerifyContactClick
            )

            Spacer(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 24.dp)
            )

            // Chân trang khẩn cấp
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.login_emergency_footer_prompt),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = com.example.studentpsychologicalsupport.data.local.EmergencyHotlineStore.hotlineFlow.collectAsState().value,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.appColors.link,
                    modifier = Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = MaterialTheme.appColors.link),
                        onClick = onEmergencyCallClick
                    )
                )
            }
        }
    }
}

@Preview(
    name = "Login Screen Phone",
    showBackground = true,
    widthDp = 390,
    heightDp = 844
)
@Composable
private fun LoginScreenPreview() {
    StudentPsychologicalSupportTheme {
        LoginContent(
            uiState = LoginUiState(
                studentId = "",
                password = ""
            ),
            onStudentIdChange = {},
            onPasswordChange = {},
            onLoginClick = {},
            onForgotPasswordClick = {},
            onRegisterClick = {},
            onVerifyContactClick = {},
            onEmergencyCallClick = {}
        )
    }
}
