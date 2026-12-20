package com.example.studentpsychologicalsupport.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.studentpsychologicalsupport.ui.theme.StudentPsychologicalSupportTheme
import com.example.studentpsychologicalsupport.ui.theme.appColors

enum class AppBadgeStyle {
    Success, // Xanh ngọc nhạt (Đã xác nhận, Đang hỗ trợ, Đã tiếp nhận, Hoàn tất)
    Warning, // Vàng hổ phách (Chờ xác nhận, Chưa xác minh, Chờ tiếp nhận)
    Info,    // Xanh dương nhạt (Được chia sẻ, Đã chuyển lịch hẹn, Phiên bản)
    Danger,  // Đỏ gạch nhạt (Chưa phản hồi, Yêu cầu khẩn)
    Neutral  // Xám trung tính (Đã kết thúc, Đã qua)
}

/**
 * Huy hiệu trạng thái dạng viên thuốc (Status Badge / Pill) chuẩn Stitch.
 */
@Composable
fun AppBadge(
    text: String,
    modifier: Modifier = Modifier,
    style: AppBadgeStyle = AppBadgeStyle.Neutral
) {
    val appColors = MaterialTheme.appColors
    val backgroundColor: Color
    val textColor: Color

    when (style) {
        AppBadgeStyle.Success -> {
            backgroundColor = appColors.statusConfirmedBg
            textColor = appColors.statusConfirmedText
        }
        AppBadgeStyle.Warning -> {
            backgroundColor = appColors.statusPendingBg
            textColor = appColors.statusPendingText
        }
        AppBadgeStyle.Info -> {
            backgroundColor = appColors.secondaryOceanSoft
            textColor = appColors.secondaryOceanInk
        }
        AppBadgeStyle.Danger -> {
            backgroundColor = appColors.sosRedSoft
            textColor = appColors.sosRedInk
        }
        AppBadgeStyle.Neutral -> {
            backgroundColor = appColors.statusCompletedBg
            textColor = appColors.statusCompletedText
        }
    }

    Box(
        modifier = modifier
            .background(color = backgroundColor, shape = CircleShape)
            .padding(horizontal = 10.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = textColor
        )
    }
}

@Preview(name = "App Badges Preview", showBackground = true)
@Composable
private fun AppBadgePreview() {
    StudentPsychologicalSupportTheme {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
        ) {
            AppBadge(text = "Đã xác nhận", style = AppBadgeStyle.Success)
            AppBadge(text = "Chờ xác nhận", style = AppBadgeStyle.Warning)
            AppBadge(text = "Được chia sẻ", style = AppBadgeStyle.Info)
            AppBadge(text = "Chưa phản hồi", style = AppBadgeStyle.Danger)
            AppBadge(text = "Đã kết thúc", style = AppBadgeStyle.Neutral)
        }
    }
}
