package com.example.studentpsychologicalsupport.ui.screens.verifycontact

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.studentpsychologicalsupport.R
import com.example.studentpsychologicalsupport.ui.components.NoticeCallout
import com.example.studentpsychologicalsupport.ui.components.OtpInputField
import com.example.studentpsychologicalsupport.ui.components.PrimaryButton
import com.example.studentpsychologicalsupport.ui.components.TopBackBar
import com.example.studentpsychologicalsupport.ui.theme.CardBorder
import com.example.studentpsychologicalsupport.ui.theme.StudentPsychologicalSupportTheme
import com.example.studentpsychologicalsupport.ui.theme.appColors
import com.example.studentpsychologicalsupport.ui.theme.spacing

/**
 * Người liên hệ đã có tài khoản nhập mã lời mời của một sinh viên khác (Screen 5.3).
 * Vai trò: [UserRole.CONTACT]. Mã do sinh viên đọc cho, không gửi SMS.
 */
@Composable
fun VerifyContactScreen(
    modifier: Modifier = Modifier,
    viewModel: VerifyContactViewModel = viewModel(),
    onBackClick: () -> Unit = {},
    onVerifySuccess: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isVerifiedSuccess) {
        if (uiState.isVerifiedSuccess) {
            onVerifySuccess()
        }
    }

    VerifyContactContent(
        modifier = modifier,
        uiState = uiState,
        onBackClick = onBackClick,
        onOtpChange = viewModel::onOtpChange,
        onConfirmVerify = viewModel::confirmVerify
    )
}

@Composable
fun VerifyContactContent(
    uiState: VerifyContactUiState,
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    onOtpChange: (String) -> Unit = {},
    onConfirmVerify: () -> Unit = {}
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopBackBar(
                title = stringResource(R.string.verify_contact_title),
                onBackClick = onBackClick
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (uiState.isAccessDenied) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(MaterialTheme.spacing.medium),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    NoticeCallout(text = stringResource(R.string.module5_access_denied))
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = MaterialTheme.spacing.medium, vertical = MaterialTheme.spacing.small)
                ) {
                    // Headline
                    Text(
                        text = stringResource(R.string.verify_contact_headline),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            lineHeight = 26.sp
                        ),
                        color = MaterialTheme.appColors.textPrimary
                    )

                    Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))

                    // InfoCard: Benefit and Restriction
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White)
                            .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
                            .padding(MaterialTheme.spacing.medium)
                    ) {
                        Column {
                            Text(
                                text = stringResource(R.string.verify_contact_benefit_title),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.appColors.textPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.verify_contact_benefit_desc),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 12.5.sp,
                                    lineHeight = 17.sp
                                ),
                                color = MaterialTheme.appColors.textMuted
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = stringResource(R.string.verify_contact_restriction_title),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.appColors.textPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.verify_contact_restriction_desc),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 12.5.sp,
                                    lineHeight = 17.sp
                                ),
                                color = MaterialTheme.appColors.textMuted
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))

                    if (uiState.errorMessage != null) {
                        NoticeCallout(text = uiState.errorMessage)
                        Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
                    }


                    // OTP Section
                    Text(
                        text = stringResource(R.string.verify_contact_otp_label),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OtpInputField(
                        otpValue = uiState.otp,
                        onOtpChange = onOtpChange,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(MaterialTheme.spacing.large))

                    // Action Buttons Group
                    PrimaryButton(
                        text = stringResource(R.string.verify_contact_btn_confirm),
                        onClick = onConfirmVerify,
                        isLoading = uiState.isLoading,
                        enabled = uiState.isOtpComplete && !uiState.isLoading,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(MaterialTheme.spacing.large))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun VerifyContactScreenPreview() {
    StudentPsychologicalSupportTheme {
        VerifyContactContent(
            uiState = VerifyContactUiState(otp = "1234")
        )
    }
}
