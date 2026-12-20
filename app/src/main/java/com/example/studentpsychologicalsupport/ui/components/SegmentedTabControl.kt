package com.example.studentpsychologicalsupport.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.studentpsychologicalsupport.ui.theme.StudentPsychologicalSupportTheme
import com.example.studentpsychologicalsupport.ui.theme.appColors
import com.example.studentpsychologicalsupport.ui.theme.pressScale
import com.example.studentpsychologicalsupport.ui.theme.spacing

/**
 * Thanh chuyển Tab phân đoạn (Segmented Tab Control) chuẩn Stitch:
 * - Dùng cho chuyển tab 2 vị trí ("Sắp tới" / "Đã qua" trong màn Lịch hẹn).
 * - Chiều cao thanh chuẩn 48dp đảm bảo touch target (AGENTS.md mục 2).
 */
@Composable
fun SegmentedTabControl(
    tabs: List<String>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(MaterialTheme.spacing.buttonHeight)
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.appColors.surfaceLow)
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEachIndexed { index, title ->
            val isSelected = index == selectedIndex
            val interactionSource = remember { MutableInteractionSource() }
            val bgColor by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent,
                animationSpec = tween(durationMillis = 180),
                label = "segmentBg"
            )
            val textColor by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                animationSpec = tween(durationMillis = 180),
                label = "segmentText"
            )
            val elevation by animateDpAsState(
                targetValue = if (isSelected) 2.dp else 0.dp,
                animationSpec = tween(durationMillis = 180),
                label = "segmentElevation"
            )

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .pressScale(interactionSource, pressedScale = 0.97f)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(
                        interactionSource = interactionSource,
                        indication = ripple()
                    ) { onTabSelected(index) },
                shape = RoundedCornerShape(8.dp),
                color = bgColor,
                shadowElevation = elevation
            ) {
                Box(
                    modifier = Modifier.padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = textColor
                    )
                }
            }
        }
    }
}

@Preview(name = "Segmented Tab Control Preview", showBackground = true)
@Composable
private fun SegmentedTabControlPreview() {
    StudentPsychologicalSupportTheme {
        var selectedTab by remember { mutableIntStateOf(0) }
        Box(modifier = Modifier.padding(16.dp)) {
            SegmentedTabControl(
                tabs = listOf("Sắp tới", "Đã qua"),
                selectedIndex = selectedTab,
                onTabSelected = { selectedTab = it }
            )
        }
    }
}
