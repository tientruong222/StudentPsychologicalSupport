package com.example.studentpsychologicalsupport.ui.screens.register

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.studentpsychologicalsupport.R
import com.example.studentpsychologicalsupport.ui.components.AppTextField
import com.example.studentpsychologicalsupport.ui.components.NoticeCallout
import com.example.studentpsychologicalsupport.ui.components.PrimaryButton
import com.example.studentpsychologicalsupport.ui.components.TopBackBar
import com.example.studentpsychologicalsupport.ui.theme.StudentPsychologicalSupportTheme
import com.example.studentpsychologicalsupport.ui.theme.spacing

/**
 * Màn hình Đăng ký tài khoản (Stateful Entry Point).
 * Tuân thủ AGENTS.md và ARCHITECTURE.md:
 * - Trạng thái được thu thập từ ViewModel qua StateFlow (UDF).
 * - Các sự kiện người dùng được ủy quyền xuống ViewModel hoặc callback.
 */
@Composable
fun RegisterScreen(
    modifier: Modifier = Modifier,
    viewModel: RegisterViewModel = remember { RegisterViewModel() },
    onBackClick: () -> Unit = {},
    onRegisterSuccess: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    RegisterContent(
        uiState = uiState,
        onStudentIdChange = viewModel::onStudentIdChange,
        onSchoolEmailChange = viewModel::onSchoolEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onConfirmPasswordChange = viewModel::onConfirmPasswordChange,
        onRegisterClick = {
            viewModel.onRegisterClick(onSuccess = onRegisterSuccess)
        },
        onBackClick = onBackClick,
        modifier = modifier
    )
}

/**
 * Giao diện màn hình Đăng ký tài khoản (Stateless Content Composable).
 * Bám sát 100% thiết kế Stitch (ảnh đính kèm):
 * - TopBackBar có nút quay lại (touch target 48dp) và tiêu đề "Đăng ký tài khoản".
 * - Đoạn mô tả đối chiếu thông tin sinh viên.
 * - 4 trường nhập liệu (Mã sinh viên, Email trường, Mật khẩu, Nhập lại mật khẩu).
 * - Khung lưu ý cảnh báo màu vàng nhạt (NoticeCallout).
 * - Nút "Tạo tài khoản" (PrimaryButton).
 */
@Composable
fun RegisterContent(
    uiState: RegisterUiState,
    onStudentIdChange: (String) -> Unit,
    onSchoolEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onRegisterClick: () -> Unit,
    onBackClick: () -> Unit,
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
                .padding(top = 12.dp, bottom = 20.dp)
        ) {
            // Thanh điều hướng đỉnh
            TopBackBar(
                title = stringResource(R.string.register_title),
                onBackClick = onBackClick,
                modifier = Modifier.padding(start = 0.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Đoạn văn bản hướng dẫn
            Text(
                text = stringResource(R.string.register_description),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (uiState.errorMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                NoticeCallout(
                    text = uiState.errorMessage
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Form đăng ký tài khoản
            AppTextField(
                value = uiState.studentId,
                onValueChange = onStudentIdChange,
                label = stringResource(R.string.register_student_id_label),
                placeholder = stringResource(R.string.register_student_id_placeholder),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            AppTextField(
                value = uiState.schoolEmail,
                onValueChange = onSchoolEmailChange,
                label = stringResource(R.string.register_school_email_label),
                placeholder = stringResource(R.string.register_school_email_placeholder),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            AppTextField(
                value = uiState.password,
                onValueChange = onPasswordChange,
                label = stringResource(R.string.register_password_label),
                placeholder = stringResource(R.string.register_password_placeholder),
                isPassword = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Next
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            AppTextField(
                value = uiState.confirmPassword,
                onValueChange = onConfirmPasswordChange,
                label = stringResource(R.string.register_confirm_password_label),
                isPassword = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                )
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Khung lưu ý cảnh báo
            NoticeCallout(
                text = stringResource(R.string.register_callout_warning)
            )

            Spacer(
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 24.dp)
            )

            // Nút Tạo tài khoản
            PrimaryButton(
                text = stringResource(R.string.register_button),
                onClick = onRegisterClick,
                enabled = uiState.isRegisterEnabled,
                isLoading = uiState.isLoading
            )
        }
    }
}

@Preview(
    name = "Register Screen Phone",
    showBackground = true,
    widthDp = 390,
    heightDp = 844
)
@Composable
private fun RegisterScreenPreview() {
    StudentPsychologicalSupportTheme {
        RegisterContent(
            uiState = RegisterUiState(
                studentId = "",
                schoolEmail = "",
                password = "",
                confirmPassword = ""
            ),
            onStudentIdChange = {},
            onSchoolEmailChange = {},
            onPasswordChange = {},
            onConfirmPasswordChange = {},
            onRegisterClick = {},
            onBackClick = {}
        )
    }
}
