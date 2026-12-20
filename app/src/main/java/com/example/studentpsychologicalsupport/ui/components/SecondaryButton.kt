package com.example.studentpsychologicalsupport.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.studentpsychologicalsupport.ui.theme.StudentPsychologicalSupportTheme
import com.example.studentpsychologicalsupport.ui.theme.appColors
import com.example.studentpsychologicalsupport.ui.theme.pressScale
import com.example.studentpsychologicalsupport.ui.theme.spacing

enum class SecondaryButtonStyle {
    OutlinePrimary, // Viền Teal, chữ Teal
    OutlineNeutral, // Viền xám trung tính, chữ đen/xám đậm
    OutlineDestructive // Viền đỏ gạch (Terracotta), chữ đỏ gạch
}

/**
 * Nút hành động phụ (Secondary / Outlined Action Button) chuẩn Stitch.
 * - Chiều cao chuẩn 48dp theo AGENTS.md mục 2.
 * - Bo góc 12dp (MaterialTheme.shapes.medium).
 */
@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    style: SecondaryButtonStyle = SecondaryButtonStyle.OutlineNeutral
) {
    val borderColor: Color
    val contentColor: Color

    when (style) {
        SecondaryButtonStyle.OutlinePrimary -> {
            borderColor = MaterialTheme.colorScheme.primary
            contentColor = MaterialTheme.colorScheme.primary
        }
        SecondaryButtonStyle.OutlineNeutral -> {
            borderColor = MaterialTheme.colorScheme.outline
            contentColor = MaterialTheme.colorScheme.onSurface
        }
        SecondaryButtonStyle.OutlineDestructive -> {
            borderColor = MaterialTheme.appColors.sosRed
            contentColor = MaterialTheme.appColors.sosRed
        }
    }

    val interactionSource = remember { MutableInteractionSource() }

    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(
            width = if (style == SecondaryButtonStyle.OutlinePrimary) 1.5.dp else 1.dp,
            color = if (enabled) borderColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = contentColor,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(MaterialTheme.spacing.buttonHeight)
            .pressScale(interactionSource, enabled = enabled)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
    }
}

@Preview(name = "Secondary Button Styles", showBackground = true)
@Composable
private fun SecondaryButtonPreview() {
    StudentPsychologicalSupportTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SecondaryButton(
                text = "Đề nghị đổi lịch",
                onClick = {},
                style = SecondaryButtonStyle.OutlinePrimary
            )
            SecondaryButton(
                text = "Hủy lịch hẹn",
                onClick = {},
                style = SecondaryButtonStyle.OutlineNeutral
            )
            SecondaryButton(
                text = "Từ chối lời mời",
                onClick = {},
                style = SecondaryButtonStyle.OutlineDestructive
            )
            SecondaryButton(
                text = "Nút vô hiệu hóa",
                onClick = {},
                enabled = false
            )
        }
    }
}
