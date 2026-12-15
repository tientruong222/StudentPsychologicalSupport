package com.example.studentpsychologicalsupport.ui.screens.sosoffhours

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.example.studentpsychologicalsupport.data.local.EmergencyHotlineStore
import com.example.studentpsychologicalsupport.data.repository.RemoteSosRepository
import com.example.studentpsychologicalsupport.domain.model.SosStatus
import com.example.studentpsychologicalsupport.ui.components.AppTextArea
import com.example.studentpsychologicalsupport.ui.components.SecondaryButton
import com.example.studentpsychologicalsupport.ui.components.SecondaryButtonStyle
import com.example.studentpsychologicalsupport.ui.components.TopBackBar
import com.example.studentpsychologicalsupport.ui.theme.CardBorder
import com.example.studentpsychologicalsupport.ui.theme.StudentPsychologicalSupportTheme
import com.example.studentpsychologicalsupport.ui.theme.TealPrimary
import com.example.studentpsychologicalsupport.ui.theme.Terracotta
import com.example.studentpsychologicalsupport.ui.theme.spacing

@Composable
fun SosOffHoursScreen(
    context: android.content.Context = LocalContext.current,
    viewModel: SosOffHoursViewModel = remember(context) {
        SosOffHoursViewModel(RemoteSosRepository(context = context))
    },
    onNavigateBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val hotline by EmergencyHotlineStore.hotlineFlow.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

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

    SosOffHoursContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        hotlineDisplay = hotline,
        onNavigateBack = onNavigateBack,
        onNoteChanged = viewModel::onNoteChanged,
        onSubmitNote = viewModel::submitNote,
        onCallEmergencyHotline = {
            val phone = EmergencyContacts.getEffectiveEmergencyNumber()
            PhoneDialerHelper.openDialer(context, phone)
        }
    )
}

@Composable
fun SosOffHoursContent(
    uiState: SosOffHoursUiState,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    hotlineDisplay: String = EmergencyContacts.NATIONAL_EMERGENCY_AMBULANCE_NUMBER,
    onNavigateBack: () -> Unit = {},
    onNoteChanged: (String) -> Unit = {},
    onSubmitNote: () -> Unit = {},
    onCallEmergencyHotline: () -> Unit = {}
) {
    val spacing = MaterialTheme.spacing
    val moonIcon = remember {
        ImageVector.Builder(
            name = "Moon",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            addPath(
                pathData = PathParser().parsePathString(
                    "M12.3 2a10 10 0 0 0-.19 14 9.92 9.92 0 0 0 7.9 3.89 10 10 0 0 0 2-.2A10 10 0 1 1 12.3 2z"
                ).toNodes(),
                fill = SolidColor(TealPrimary)
            )
        }.build()
    }

    Scaffold(
        topBar = {
            TopBackBar(
                title = stringResource(R.string.sos_off_hours_title),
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
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(spacing.medium)
            ) {
                // Biểu tượng ngoài giờ
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(TealPrimary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = moonIcon,
                        contentDescription = null,
                        tint = TealPrimary,
                        modifier = Modifier.size(36.dp)
                    )
                }

                // Badge NGOÀI GIỜ PHỤC VỤ
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                            RoundedCornerShape(16.dp)
                        )
                        .padding(horizontal = spacing.medium, vertical = 6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.sos_off_hours_badge),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Tiêu đề
                Text(
                    text = stringResource(R.string.sos_off_hours_headline),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onBackground
                )

                // Card ca trực tiếp theo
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
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.sos_off_hours_next_shift_label),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = uiState.event?.nextShiftTime
                                    ?: stringResource(R.string.sos_off_hours_next_shift_value),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = TealPrimary
                            )
                        }

                        Text(
                            text = stringResource(R.string.sos_off_hours_disclaimer),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Banner cảnh báo nguy cơ tức thì
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Terracotta.copy(alpha = 0.1f))
                        .border(1.dp, Terracotta.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .padding(spacing.medium)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.small)) {
                        Text(
                            text = stringResource(R.string.sos_off_hours_warning_title),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Terracotta
                        )
                        Text(
                            text = stringResource(R.string.sos_off_hours_warning_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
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
                                text = "${stringResource(R.string.sos_off_hours_btn_call)} ($hotlineDisplay)",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // Lời nhắn cho ca sáng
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
                            value = uiState.noteInput,
                            onValueChange = onNoteChanged,
                            label = stringResource(R.string.sos_off_hours_note_label),
                            placeholder = stringResource(R.string.sos_off_hours_note_placeholder),
                            minLines = 3,
                            maxLines = 5
                        )
                        SecondaryButton(
                            text = if (uiState.isNoteSaved) "Đã lưu lời nhắn" else stringResource(R.string.sos_off_hours_btn_send_note),
                            onClick = onSubmitNote,
                            style = SecondaryButtonStyle.OutlinePrimary,
                            enabled = uiState.noteInput.isNotBlank() && !uiState.isNoteSubmitting,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(spacing.medium))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SosOffHoursScreenPreview() {
    StudentPsychologicalSupportTheme {
        SosOffHoursContent(
            uiState = SosOffHoursUiState(
                event = FakeSosRepository.createMockSosEvent(SosStatus.OFF_HOURS)
            )
        )
    }
}
