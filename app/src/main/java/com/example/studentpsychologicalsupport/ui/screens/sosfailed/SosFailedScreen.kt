package com.example.studentpsychologicalsupport.ui.screens.sosfailed

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.studentpsychologicalsupport.R
import com.example.studentpsychologicalsupport.core.EmergencyContacts
import com.example.studentpsychologicalsupport.core.PhoneDialerHelper
import com.example.studentpsychologicalsupport.data.fake.FakeSosRepository
import com.example.studentpsychologicalsupport.domain.model.SosStatus
import com.example.studentpsychologicalsupport.ui.components.SecondaryButton
import com.example.studentpsychologicalsupport.ui.components.SecondaryButtonStyle
import com.example.studentpsychologicalsupport.ui.components.TopBackBar
import com.example.studentpsychologicalsupport.ui.theme.CardBorder
import com.example.studentpsychologicalsupport.ui.theme.StudentPsychologicalSupportTheme
import com.example.studentpsychologicalsupport.ui.theme.Terracotta
import com.example.studentpsychologicalsupport.ui.theme.spacing

@Composable
fun SosFailedScreen(
    context: android.content.Context = androidx.compose.ui.platform.LocalContext.current,
    isUnauthorized: Boolean = false,
    viewModel: SosFailedViewModel = remember(context, isUnauthorized) {
        SosFailedViewModel(
            repository = com.example.studentpsychologicalsupport.data.repository.RemoteSosRepository(
                context = context
            ),
            initialIsUnauthorized = isUnauthorized
        )
    },
    onNavigateBack: () -> Unit = {},
    onRetrySuccess: (isOffHours: Boolean) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.awaitAutoResend()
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

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            onRetrySuccess(uiState.event?.status == SosStatus.OFF_HOURS)
        }
    }

    SosFailedContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onNavigateBack = onNavigateBack,
        onRetry = { viewModel.retrySos() },
        onCallEmergencyHotline = {
            val phone = EmergencyContacts.getEffectiveEmergencyNumber()
            PhoneDialerHelper.openDialer(context, phone)
        }
    )
}

@Composable
fun SosFailedContent(
    uiState: SosFailedUiState,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onNavigateBack: () -> Unit = {},
    onRetry: () -> Unit = {},
    onCallEmergencyHotline: () -> Unit = {}
) {
    val spacing = MaterialTheme.spacing
    val wifiOffIcon = remember {
        ImageVector.Builder(
            name = "WifiOff",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            addPath(
                pathData = PathParser().parsePathString(
                    "M23.64 7c-.45-.34-4.93-3.66-11.64-3.66-3.23 0-6.02.8-8.1 1.94L1.39 2.73 0 4.12l4.89 4.89C2.43 10.3 1.05 11.43.36 12l11.63 14.49.01.01.01-.01 5.37-6.69 4.5 4.5 1.39-1.39-2.67-2.67L23.64 7zM12 21.5L3.27 10.63c.8-.62 2.4-1.63 4.89-2.18l8.9 8.9L12 21.5z"
                ).toNodes(),
                fill = SolidColor(Terracotta)
            )
        }.build()
    }

    Scaffold(
        topBar = {
            TopBackBar(
                title = stringResource(R.string.sos_failed_title),
                onBackClick = onNavigateBack
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(spacing.medium),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing.medium)
        ) {
            Spacer(modifier = Modifier.height(spacing.small))

            // Biểu tượng lỗi mạng lớn
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(Terracotta.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = wifiOffIcon,
                    contentDescription = null,
                    tint = Terracotta,
                    modifier = Modifier.size(44.dp)
                )
            }

            // Badge CHƯA GỬI ĐƯỢC
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(Terracotta.copy(alpha = 0.12f))
                    .border(1.dp, Terracotta.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                    .padding(horizontal = spacing.medium, vertical = 6.dp)
            ) {
                Text(
                    text = stringResource(R.string.sos_failed_badge),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Terracotta
                )
            }

            // Tiêu đề giải thích
            Text(
                text = stringResource(R.string.sos_failed_headline),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground
            )

            // Card thông báo lưu hàng đợi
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
                    Text(
                        text = if (uiState.isUnauthorized) "Phiên đăng nhập đã hết hạn" else "Lưu hàng đợi tự động",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (uiState.isUnauthorized)
                            "Phiên làm việc của bạn đã hết hạn và hệ thống chưa hỗ trợ tự làm mới phiên. Yêu cầu SOS không thể tự gửi lại. Vui lòng bấm gọi đường dây khẩn cấp bên dưới để được trợ giúp ngay lập tức!"
                        else
                            stringResource(R.string.sos_failed_queue_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Lời nhắc gọi trực tiếp
            Text(
                text = stringResource(R.string.sos_failed_call_label),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground
            )

            // Nút gọi điện khẩn cấp ngay (Terracotta đỏ khẩn cấp)
            Button(
                onClick = onCallEmergencyHotline,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(spacing.buttonHeight),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Terracotta,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = stringResource(R.string.sos_failed_btn_hotline),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            // Nút thử gửi lại ngay
            SecondaryButton(
                text = stringResource(R.string.sos_failed_btn_retry),
                onClick = onRetry,
                style = SecondaryButtonStyle.OutlineNeutral,
                enabled = !uiState.isRetrying,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(spacing.medium))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SosFailedScreenPreview() {
    StudentPsychologicalSupportTheme {
        SosFailedContent(uiState = SosFailedUiState())
    }
}
