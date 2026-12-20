package com.example.studentpsychologicalsupport.ui.screens.safecontacts

import com.example.studentpsychologicalsupport.ui.components.InvitationCodeDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.studentpsychologicalsupport.R
import com.example.studentpsychologicalsupport.domain.model.SafeContact
import com.example.studentpsychologicalsupport.ui.components.AppBadge
import com.example.studentpsychologicalsupport.ui.components.AppBadgeStyle
import com.example.studentpsychologicalsupport.ui.components.NoticeCallout
import com.example.studentpsychologicalsupport.ui.components.PrimaryButton
import com.example.studentpsychologicalsupport.ui.components.SecondaryButton
import com.example.studentpsychologicalsupport.ui.components.TopBackBar
import com.example.studentpsychologicalsupport.ui.theme.CardBorder
import com.example.studentpsychologicalsupport.ui.theme.SecondaryOceanInk
import com.example.studentpsychologicalsupport.ui.theme.StudentPsychologicalSupportTheme
import com.example.studentpsychologicalsupport.ui.theme.TealPrimary
import com.example.studentpsychologicalsupport.ui.theme.appColors
import com.example.studentpsychologicalsupport.ui.theme.spacing

private val LockIcon: ImageVector by lazy {
    val pathStr = "M16.5 10.5V6.75a4.5 4.5 0 10-9 0v3.75m-.75 11.25h10.5a2.25 2.25 0 002.25-2.25v-6.75a2.25 2.25 0 00-2.25-2.25H6.75a2.25 2.25 0 00-2.25 2.25v6.75a2.25 2.25 0 002.25 2.25z"
    ImageVector.Builder(
        name = "LockIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).addPath(
        pathData = PathParser().parsePathString(pathStr).toNodes(),
        stroke = SolidColor(SecondaryOceanInk),
        strokeLineWidth = 1.8f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
    ).build()
}

/**
 * Màn hình Người liên hệ an toàn (Screen 5.1).
 * Vai trò: [UserRole.STUDENT].
 */
@Composable
fun SafeContactsScreen(
    modifier: Modifier = Modifier,
    viewModel: SafeContactsViewModel = viewModel(),
    onBackClick: () -> Unit = {},
    onAddContactClick: () -> Unit = {},
    onContactSettingsClick: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current

    // Quay lại từ màn thêm / cài đặt người liên hệ thì tải lại danh sách (bỏ qua lần ON_RESUME đầu tiên trong ViewModel)
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.onScreenResumed()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    uiState.issuedCode?.let { code ->
        InvitationCodeDialog(invitation = code, onDismiss = viewModel::dismissIssuedCode)
    }

    SafeContactsContent(
        modifier = modifier,
        uiState = uiState,
        onBackClick = onBackClick,
        onAddContactClick = onAddContactClick,
        onContactSettingsClick = onContactSettingsClick,
        onToggleSosPermission = { id, allow -> viewModel.toggleSosPermission(id, allow) },
        onResendInvite = { id -> viewModel.resendInvite(id) }
    )
}

@Composable
fun SafeContactsContent(
    uiState: SafeContactsUiState,
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    onAddContactClick: () -> Unit = {},
    onContactSettingsClick: (String) -> Unit = {},
    onToggleSosPermission: (String, Boolean) -> Unit = { _, _ -> },
    onResendInvite: (String) -> Unit = {}
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopBackBar(
                title = stringResource(R.string.safe_contacts_title),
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
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.primary
                )
            } else if (uiState.isAccessDenied) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(MaterialTheme.spacing.medium),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    NoticeCallout(
                        text = stringResource(R.string.module5_access_denied)
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = MaterialTheme.spacing.medium, vertical = MaterialTheme.spacing.small)
                ) {
                    Text(
                        text = stringResource(R.string.safe_contacts_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))

                    if (uiState.errorMessage != null) {
                        NoticeCallout(text = uiState.errorMessage)
                        Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
                    }

                    if (uiState.userMessage != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.appColors.surfaceContainer)
                                .padding(MaterialTheme.spacing.small)
                        ) {
                            Text(
                                text = uiState.userMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = TealPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
                    }

                    if (uiState.contacts.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White)
                                .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
                                .padding(MaterialTheme.spacing.large),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.safe_contacts_empty),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        uiState.contacts.forEach { contact ->
                            SafeContactCard(
                                contact = contact,
                                onToggleSos = { allow -> onToggleSosPermission(contact.id, allow) },
                                onResend = { onResendInvite(contact.id) },
                                onClick = { onContactSettingsClick(contact.id) }
                            )
                            Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
                        }
                    }

                    Spacer(modifier = Modifier.height(MaterialTheme.spacing.small))

                    // Privacy Banner
                    PrivacyBanner()

                    Spacer(modifier = Modifier.height(MaterialTheme.spacing.large))

                    // Bottom Action Button
                    if (uiState.canAddMore) {
                        PrimaryButton(
                            text = stringResource(R.string.safe_contacts_btn_add),
                            onClick = onAddContactClick,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, MaterialTheme.appColors.cardBorderMuted, RoundedCornerShape(12.dp))
                                .background(Color.Transparent)
                                .padding(vertical = 14.dp, horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.safe_contacts_btn_limit_reached),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 14.sp
                                ),
                                color = MaterialTheme.appColors.textMuted
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(MaterialTheme.spacing.large))
                }
            }
        }
    }
}

@Composable
private fun SafeContactCard(
    contact: SafeContact,
    onToggleSos: (Boolean) -> Unit,
    onResend: () -> Unit,
    onClick: (() -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
            .then(
                if (onClick != null) {
                    Modifier.clickable(onClick = onClick)
                } else {
                    Modifier
                }
            )
            .padding(MaterialTheme.spacing.medium)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (contact.isPrimary) {
                        stringResource(R.string.safe_contacts_primary_label)
                    } else {
                        stringResource(R.string.safe_contacts_backup_label)
                    },
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    ),
                    color = MaterialTheme.appColors.textMuted
                )

                if (contact.isVerified) {
                    AppBadge(
                        text = stringResource(R.string.safe_contacts_verified),
                        style = AppBadgeStyle.Success
                    )
                } else {
                    AppBadge(
                        text = stringResource(R.string.safe_contacts_unverified),
                        style = AppBadgeStyle.Warning
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = contact.name,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                ),
                color = MaterialTheme.appColors.textPrimary
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "${contact.relationship} · ${contact.maskedPhone}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.appColors.textMuted
            )

            if (contact.isVerified) {
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = MaterialTheme.appColors.surfaceLow)
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.safe_contacts_sos_toggle),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.5.sp
                        ),
                        color = MaterialTheme.appColors.textPrimary
                    )

                    Switch(
                        checked = contact.allowSosAlert,
                        onCheckedChange = onToggleSos,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = TealPrimary,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = MaterialTheme.appColors.cardBorderMuted
                        )
                    )
                }

                contact.grantedAt?.let { timestamp ->
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.safe_contacts_granted_format, timestamp),
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                        color = MaterialTheme.appColors.textMuted
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.safe_contacts_unverified_notice),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    ),
                    color = MaterialTheme.appColors.textMuted
                )

                Spacer(modifier = Modifier.height(12.dp))

                SecondaryButton(
                    text = stringResource(R.string.safe_contacts_btn_resend_invite),
                    onClick = onResend,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun PrivacyBanner() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.appColors.secondaryOceanSoft)
            .padding(MaterialTheme.spacing.medium)
    ) {
        Row(
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = LockIcon,
                contentDescription = null,
                tint = MaterialTheme.appColors.secondaryOceanInk,
                modifier = Modifier
                    .size(20.dp)
                    .padding(top = 2.dp)
            )

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = stringResource(R.string.safe_contacts_privacy_notice),
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                ),
                color = MaterialTheme.appColors.secondaryOceanInk
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SafeContactsScreenPreview() {
    StudentPsychologicalSupportTheme {
        SafeContactsContent(
            uiState = SafeContactsUiState(
                contacts = listOf(
                    SafeContact(
                        id = "1",
                        name = "Nguyễn Thị Mai",
                        relationship = "Mẹ",
                        maskedPhone = "09••••• 888",
                        isPrimary = true,
                        isVerified = true,
                        allowSosAlert = true,
                        grantedAt = "14:30 20/10/2026"
                    ),
                    SafeContact(
                        id = "2",
                        name = "Nguyễn Văn Hùng",
                        relationship = "Anh trai",
                        maskedPhone = "03••••• 999",
                        isPrimary = false,
                        isVerified = false,
                        allowSosAlert = false
                    )
                )
            )
        )
    }
}
