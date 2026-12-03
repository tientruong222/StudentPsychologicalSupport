package com.example.studentpsychologicalsupport.ui.screens.addcontact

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.studentpsychologicalsupport.R
import com.example.studentpsychologicalsupport.ui.components.AppTextField
import com.example.studentpsychologicalsupport.ui.components.NoticeCallout
import com.example.studentpsychologicalsupport.ui.components.PrimaryButton
import com.example.studentpsychologicalsupport.ui.components.TopBackBar
import com.example.studentpsychologicalsupport.ui.theme.CardBorder
import com.example.studentpsychologicalsupport.ui.theme.StudentPsychologicalSupportTheme
import com.example.studentpsychologicalsupport.ui.theme.TealPrimary
import com.example.studentpsychologicalsupport.ui.theme.spacing

private val ChevronDownIcon: ImageVector by lazy {
    val pathStr = "M6 8l4 4 4-4"
    ImageVector.Builder(
        name = "ChevronDown",
        defaultWidth = 20.dp,
        defaultHeight = 20.dp,
        viewportWidth = 20f,
        viewportHeight = 20f
    ).addPath(
        pathData = PathParser().parsePathString(pathStr).toNodes(),
        stroke = SolidColor(Color(0xFF374151)),
        strokeLineWidth = 1.8f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
    ).build()
}

private val InfoCircleIcon: ImageVector by lazy {
    val pathStr = "M12 2a10 10 0 1 0 10 10A10 10 0 0 0 12 2zm0 5a1.25 1.25 0 1 1-1.25 1.25A1.25 1.25 0 0 1 12 7zm1.5 9h-3a.75.75 0 0 1 0-1.5h.75v-3.5h-.75a.75.75 0 0 1 0-1.5h2.25v5h.75a.75.75 0 0 1 0 1.5z"
    ImageVector.Builder(
        name = "InfoCircle",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).addPath(
        pathData = PathParser().parsePathString(pathStr).toNodes(),
        fill = SolidColor(Color(0xFF2563EB))
    ).build()
}

/**
 * Màn hình Thêm người liên hệ (Screen 5.2).
 * Vai trò: [UserRole.STUDENT].
 */
@Composable
fun AddContactScreen(
    modifier: Modifier = Modifier,
    viewModel: AddContactViewModel = viewModel(),
    onBackClick: () -> Unit = {},
    onInviteSentSuccess: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            onInviteSentSuccess()
        }
    }

    uiState.issuedCode?.let { code ->
        InvitationCodeDialog(invitation = code, onDismiss = viewModel::dismissIssuedCode)
    }

    AddContactContent(
        modifier = modifier,
        uiState = uiState,
        onBackClick = onBackClick,
        onNameChange = viewModel::onNameChange,
        onRelationshipChange = viewModel::onRelationshipChange,
        onPhoneChange = viewModel::onPhoneChange,
        onPriorityChange = viewModel::onPriorityChange,
        onAllowSosChange = viewModel::onAllowSosChange,
        onSubmit = viewModel::submitInvite
    )
}

@Composable
fun AddContactContent(
    uiState: AddContactUiState,
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    onNameChange: (String) -> Unit = {},
    onRelationshipChange: (String) -> Unit = {},
    onPhoneChange: (String) -> Unit = {},
    onPriorityChange: (Boolean) -> Unit = {},
    onAllowSosChange: (Boolean) -> Unit = {},
    onSubmit: () -> Unit = {}
) {
    val relationshipOptions = listOf("Cha", "Mẹ", "Vợ/Chồng", "Con", "Anh/Chị/Em", "Bạn bè", "Khác")
    var isDropdownExpanded by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopBackBar(
                title = stringResource(R.string.add_contact_title),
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
                    if (uiState.errorMessage != null) {
                        NoticeCallout(text = uiState.errorMessage)
                        Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))
                    }

                    // Field: Họ tên
                    AppTextField(
                        value = uiState.name,
                        onValueChange = onNameChange,
                        label = stringResource(R.string.add_contact_name_label),
                        placeholder = stringResource(R.string.add_contact_name_placeholder),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))

                    // Field: Quan hệ với bạn
                    Text(
                        text = stringResource(R.string.add_contact_relationship_label),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                            .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
                            .clickable { isDropdownExpanded = true }
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = uiState.relationship,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Icon(
                                imageVector = ChevronDownIcon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        DropdownMenu(
                            expanded = isDropdownExpanded,
                            onDismissRequest = { isDropdownExpanded = false }
                        ) {
                            relationshipOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(text = option) },
                                    onClick = {
                                        onRelationshipChange(option)
                                        isDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))

                    // Field: Số điện thoại
                    AppTextField(
                        value = uiState.phoneNumber,
                        onValueChange = onPhoneChange,
                        label = stringResource(R.string.add_contact_phone_label),
                        placeholder = stringResource(R.string.add_contact_phone_placeholder),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))

                    // Card: Thứ tự liên hệ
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
                                text = stringResource(R.string.add_contact_priority_section),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            // Option 1: Liên hệ chính
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onPriorityChange(true) }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                RadioButton(
                                    selected = uiState.isPrimary,
                                    onClick = { onPriorityChange(true) },
                                    colors = RadioButtonDefaults.colors(
                                        selectedColor = TealPrimary
                                    )
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text(
                                        text = stringResource(R.string.add_contact_priority_primary),
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = stringResource(R.string.add_contact_priority_primary_desc),
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            // Option 2: Dự phòng
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onPriorityChange(false) }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                RadioButton(
                                    selected = !uiState.isPrimary,
                                    onClick = { onPriorityChange(false) },
                                    colors = RadioButtonDefaults.colors(
                                        selectedColor = TealPrimary
                                    )
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text(
                                        text = stringResource(R.string.add_contact_priority_backup),
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = stringResource(R.string.add_contact_priority_backup_desc),
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))

                    // Checkbox: SOS Permission
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onAllowSosChange(!uiState.allowSosAlert) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = uiState.allowSosAlert,
                            onCheckedChange = onAllowSosChange,
                            colors = CheckboxDefaults.colors(
                                checkedColor = TealPrimary
                            )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.add_contact_sos_checkbox),
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(MaterialTheme.spacing.medium))

                    // Info Callout
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFEEF4FC))
                            .border(1.dp, Color(0xFFD8E5F8), RoundedCornerShape(12.dp))
                            .padding(MaterialTheme.spacing.medium)
                    ) {
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = InfoCircleIcon,
                                contentDescription = null,
                                tint = Color(0xFF2563EB),
                                modifier = Modifier
                                    .size(18.dp)
                                    .padding(top = 1.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.add_contact_callout_info),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 11.5.sp,
                                    lineHeight = 16.sp
                                ),
                                color = Color(0xFF1E4C7A)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(MaterialTheme.spacing.large))

                    // Submit Button
                    PrimaryButton(
                        text = stringResource(R.string.add_contact_btn_submit),
                        onClick = onSubmit,
                        isLoading = uiState.isLoading,
                        enabled = uiState.isFormValid && !uiState.isLoading,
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
private fun AddContactScreenPreview() {
    StudentPsychologicalSupportTheme {
        AddContactContent(
            uiState = AddContactUiState(
                name = "Nguyễn Văn Hùng",
                phoneNumber = "0912345678",
                isPrimary = false
            )
        )
    }
}
