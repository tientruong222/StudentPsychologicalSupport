package com.example.studentpsychologicalsupport.ui.screens.dataprivacy

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.studentpsychologicalsupport.data.local.EmergencyHotlineStore
import com.example.studentpsychologicalsupport.domain.model.ConsentScopes
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.studentpsychologicalsupport.R
import com.example.studentpsychologicalsupport.ui.components.PrimaryButton
import com.example.studentpsychologicalsupport.ui.components.TopBackBar
import com.example.studentpsychologicalsupport.ui.theme.StudentPsychologicalSupportTheme
import com.example.studentpsychologicalsupport.ui.theme.spacing

/**
 * Màn hình Quyền sử dụng dữ liệu (Data Privacy) - Module 1 (Xác thực & Khởi tạo).
 * Thiết kế chuẩn Stitch Screen ID: afe74f3c37f14c6b812de8c0c7635444.
 */
@Composable
fun DataPrivacyScreen(
    modifier: Modifier = Modifier,
    viewModel: DataPrivacyViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    onBackClick: () -> Unit = {},
    onConfirmSuccess: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val serviceHours by EmergencyHotlineStore.serviceHoursFlow.collectAsState()

    DataPrivacyContent(
        uiState = uiState,
        onConsentChange = viewModel::onConsentChange,
        onBackClick = onBackClick,
        onConfirmConsent = {
            viewModel.confirmConsent(onSuccess = onConfirmSuccess)
        },
        serviceHoursDisplay = serviceHours,
        modifier = modifier
    )
}

/**
 * Phần hiển thị thuần túy (Stateless Composable) hỗ trợ Preview và Test UI.
 */
@Composable
fun DataPrivacyContent(
    uiState: DataPrivacyUiState,
    onConsentChange: (scope: String, checked: Boolean) -> Unit,
    onBackClick: () -> Unit,
    onConfirmConsent: () -> Unit,
    modifier: Modifier = Modifier,
    serviceHoursDisplay: String = EmergencyHotlineStore.DEFAULT_SERVICE_HOURS
) {
    val spacing = MaterialTheme.spacing
    val colorScheme = MaterialTheme.colorScheme

    Scaffold(
        topBar = {
            TopBackBar(
                title = stringResource(R.string.privacy_top_bar_title),
                onBackClick = onBackClick
            )
        },
        containerColor = colorScheme.background,
        modifier = modifier.fillMaxSize()
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spacing.large, vertical = spacing.medium)
        ) {
            // Tiêu đề phân đoạn "Trước khi bắt đầu"
            Text(
                text = stringResource(R.string.privacy_section_heading),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(spacing.medium))

            // Thẻ thông tin chính sách (Policy Information Card)
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = colorScheme.surface),
                border = BorderStroke(1.dp, colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(spacing.large),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    PolicyItem(
                        title = stringResource(R.string.privacy_item_why_collect_title),
                        description = stringResource(R.string.privacy_item_why_collect_desc)
                    )
                    PolicyItem(
                        title = stringResource(R.string.privacy_item_who_can_view_title),
                        description = stringResource(R.string.privacy_item_who_can_view_desc)
                    )
                    PolicyItem(
                        title = stringResource(R.string.privacy_item_when_notify_contacts_title),
                        description = stringResource(R.string.privacy_item_when_notify_contacts_desc)
                    )
                    PolicyItem(
                        title = stringResource(R.string.privacy_item_service_hours_title),
                        description = stringResource(R.string.privacy_item_service_hours_desc, serviceHoursDisplay)
                    )
                }
            }

            Spacer(modifier = Modifier.height(spacing.extraLarge))

            // Danh sách các checkbox đồng ý
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(spacing.medium)
            ) {
                // Mỗi checkbox ứng với 1 phạm vi chấp thuận trong DB (FR-03), cùng thứ tự 4 mục chính sách bên trên
                listOf(
                    ConsentScopes.DATA_PURPOSE to R.string.privacy_consent_data_purpose,
                    ConsentScopes.PROFILE_VIEWERS to R.string.privacy_consent_profile_viewers,
                    ConsentScopes.ALERT_CONDITIONS to R.string.privacy_consent_alert_conditions,
                    ConsentScopes.WORKING_HOURS to R.string.privacy_consent_working_hours
                ).forEach { (scope, label) ->
                    ConsentCheckboxItem(
                        checked = scope in uiState.grantedScopes,
                        onCheckedChange = { onConsentChange(scope, it) },
                        title = stringResource(label)
                    )
                }
            }

            Spacer(modifier = Modifier.height(spacing.extraLarge + spacing.small))

            // Ghi chú chân trang
            Text(
                text = stringResource(R.string.privacy_footer_note),
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
                lineHeight = MaterialTheme.typography.bodySmall.lineHeight
            )

            Spacer(modifier = Modifier.height(spacing.medium))

            uiState.errorMessage?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = colorScheme.error
                )
                Spacer(modifier = Modifier.height(spacing.small))
            }

            // Nút "Xác nhận và tiếp tục": chỉ bật khi đã đồng ý đủ 4 phạm vi
            PrimaryButton(
                text = stringResource(R.string.privacy_btn_confirm_continue),
                onClick = onConfirmConsent,
                enabled = uiState.isConfirmEnabled,
                isLoading = uiState.isLoading,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(spacing.large))
        }
    }
}

/**
 * Mục nội dung chi tiết trong Thẻ chính sách.
 */
@Composable
private fun PolicyItem(
    title: String,
    description: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            lineHeight = MaterialTheme.typography.bodySmall.lineHeight
        )
    }
}

/**
 * Dòng tùy chọn Checkbox có vùng bấm lớn (tối thiểu 48dp) và hỗ trợ tiếp cận (Accessibility).
 */
@Composable
private fun ConsentCheckboxItem(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    val interactionSource = remember { MutableInteractionSource() }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .toggleable(
                value = checked,
                onValueChange = onCheckedChange,
                role = Role.Checkbox,
                interactionSource = interactionSource,
                indication = ripple()
            )
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = null, // Sự kiện toggle do Row xử lý
            colors = CheckboxDefaults.colors(
                checkedColor = MaterialTheme.colorScheme.primary,
                uncheckedColor = MaterialTheme.colorScheme.outline,
                checkmarkColor = MaterialTheme.colorScheme.onPrimary
            )
        )

        Spacer(modifier = Modifier.width(MaterialTheme.spacing.small))

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(top = 10.dp) // Căn chỉnh dòng text ngang hàng với ô checkbox
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Preview(name = "DataPrivacy Screen - Default", showBackground = true)
@Composable
private fun DataPrivacyScreenDefaultPreview() {
    StudentPsychologicalSupportTheme {
        DataPrivacyContent(
            uiState = DataPrivacyUiState(),
            onConsentChange = { _, _ -> },
            onBackClick = {},
            onConfirmConsent = {}
        )
    }
}

@Preview(name = "DataPrivacy Screen - All Checked", showBackground = true)
@Composable
private fun DataPrivacyScreenAllCheckedPreview() {
    StudentPsychologicalSupportTheme {
        DataPrivacyContent(
            uiState = DataPrivacyUiState(grantedScopes = ConsentScopes.ALL),
            onConsentChange = { _, _ -> },
            onBackClick = {},
            onConfirmConsent = {}
        )
    }
}
