package com.example.studentpsychologicalsupport.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.studentpsychologicalsupport.R
import com.example.studentpsychologicalsupport.ui.theme.StudentPsychologicalSupportTheme
import com.example.studentpsychologicalsupport.ui.theme.appColors

/**
 * Info circle icon vector chuẩn từ file thiết kế Stitch.
 */
private val InfoCircleIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "InfoCircle",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.75f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            // Full circle centered at (12, 12), radius 9
            moveTo(12f, 3f)
            arcTo(9f, 9f, 0f, false, true, 12f, 21f)
            arcTo(9f, 9f, 0f, false, true, 12f, 3f)
            close()
            // Vertical stem of 'i'
            moveTo(12f, 16f)
            lineTo(12f, 11.5f)
            // Top dot of 'i'
            moveTo(12f, 8.2f)
            lineTo(12f, 8.1f)
        }
    }.build()
}

/**
 * Khung thông báo/lưu ý dạng hộp bo góc 12dp:
 * - Mặc định dùng bảng màu cảnh báo nhẹ (#FEF3C7 nền vàng nhạt, #92400E chữ nâu vàng đậm).
 * - Icon chữ "i" (info) kèm văn bản cảnh báo/hướng dẫn.
 */
@Composable
fun NoticeCallout(
    text: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.appColors.statusPendingBg,
    textColor: Color = MaterialTheme.appColors.statusPendingText,
    iconColor: Color = MaterialTheme.appColors.statusPendingText
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(backgroundColor)
            .padding(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = InfoCircleIcon,
            contentDescription = stringResource(R.string.info_icon_desc),
            tint = iconColor,
            modifier = Modifier
                .padding(top = 1.dp)
                .size(16.dp)
        )

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = textColor
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun NoticeCalloutPreview() {
    StudentPsychologicalSupportTheme {
        NoticeCallout(
            text = "Nếu mã sinh viên không khớp email trường, tài khoản sẽ không được tạo. Liên hệ đơn vị tham vấn để được hỗ trợ."
        )
    }
}
