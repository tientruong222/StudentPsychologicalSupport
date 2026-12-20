package com.example.studentpsychologicalsupport.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.studentpsychologicalsupport.ui.theme.StudentPsychologicalSupportTheme
import com.example.studentpsychologicalsupport.ui.theme.pressScale
import com.example.studentpsychologicalsupport.ui.theme.spacing

/**
 * Mục lựa chọn Radio tùy biến chuẩn Stitch:
 * - Vùng bấm tối thiểu 48dp (AGENTS.md mục 2).
 * - Hỗ trợ tiêu đề và dòng mô tả giải thích.
 */
@Composable
fun AppRadioOption(
    selected: Boolean,
    onClick: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val titleColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        animationSpec = tween(durationMillis = 150),
        label = "radioTitleColor"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .pressScale(interactionSource, pressedScale = 0.99f)
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton,
                interactionSource = interactionSource,
                indication = ripple()
            )
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.Top
    ) {
        RadioButton(
            selected = selected,
            onClick = null, // Event handled by parent Row
            colors = RadioButtonDefaults.colors(
                selectedColor = MaterialTheme.colorScheme.primary,
                unselectedColor = MaterialTheme.colorScheme.outline
            )
        )

        Spacer(modifier = Modifier.width(MaterialTheme.spacing.small))

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(top = 10.dp) // Căn chỉnh chữ thẳng hàng với nút tròn radio
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = titleColor
            )
            if (description != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Preview(name = "App Radio Option Preview", showBackground = true)
@Composable
private fun AppRadioOptionPreview() {
    StudentPsychologicalSupportTheme {
        var selectedIndex by remember { mutableIntStateOf(0) }
        Column(modifier = Modifier.padding(16.dp)) {
            AppRadioOption(
                selected = selectedIndex == 0,
                onClick = { selectedIndex = 0 },
                title = "Liên hệ chính",
                description = "Được báo đầu tiên khi có sự cố khẩn cấp SOS"
            )
            AppRadioOption(
                selected = selectedIndex == 1,
                onClick = { selectedIndex = 1 },
                title = "Dự phòng",
                description = "Được gọi nếu không liên lạc được với người liên hệ chính"
            )
        }
    }
}
