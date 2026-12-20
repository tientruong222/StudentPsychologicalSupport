package com.example.studentpsychologicalsupport.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.studentpsychologicalsupport.ui.theme.StudentPsychologicalSupportTheme
import com.example.studentpsychologicalsupport.ui.theme.appColors
import com.example.studentpsychologicalsupport.ui.theme.pressScale

/**
 * Thẻ thông tin viền bo 16dp kèm liên kết hành động nổi bật.
 * Được sử dụng cho các khối thông báo, hộp xác minh người liên hệ, hoặc hướng dẫn bổ sung.
 */
@Composable
fun ActionCard(
    title: String,
    description: String,
    actionText: String,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            val linkInteraction = remember { MutableInteractionSource() }
            Text(
                text = actionText,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                ),
                color = MaterialTheme.appColors.link,
                modifier = Modifier
                    .pressScale(linkInteraction, pressedScale = 0.96f)
                    .clickable(
                        interactionSource = linkInteraction,
                        indication = ripple(color = MaterialTheme.appColors.link),
                        onClick = onActionClick
                    )
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ActionCardPreview() {
    StudentPsychologicalSupportTheme {
        ActionCard(
            title = "Bạn được mời làm người liên hệ?",
            description = "Xác minh số điện thoại để nhận cảnh báo khi sinh viên cần giúp.",
            actionText = "Xác minh bằng số điện thoại",
            onActionClick = {}
        )
    }
}
