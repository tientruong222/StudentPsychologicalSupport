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
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.studentpsychologicalsupport.R
import com.example.studentpsychologicalsupport.ui.theme.StudentPsychologicalSupportTheme
import com.example.studentpsychologicalsupport.ui.theme.appColors

/**
 * Info circle icon vector chuẩn từ file thiết kế Stitch:
 * SVG Path: M13 16h-1v-4h-1m1-4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z
 */
private val InfoCircleIcon: ImageVector by lazy {
    val pathStr = "M13 16h-1v-4h-1m1-4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"
    ImageVector.Builder(
        name = "InfoCircle",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).addPath(
        pathData = PathParser().parsePathString(pathStr).toNodes(),
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.75f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
    ).build()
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
