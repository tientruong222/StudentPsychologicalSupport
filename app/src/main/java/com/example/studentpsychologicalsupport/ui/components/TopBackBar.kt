package com.example.studentpsychologicalsupport.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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

/**
 * Chevron icon quay lại vector chuẩn từ file thiết kế Stitch:
 * SVG Path: M15 19l-7-7 7-7
 */
private val ChevronBackIcon: ImageVector by lazy {
    val pathStr = "M15 19l-7-7 7-7"
    ImageVector.Builder(
        name = "ChevronBack",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).addPath(
        pathData = PathParser().parsePathString(pathStr).toNodes(),
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2.5f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
    ).build()
}

/**
 * Thanh điều hướng đỉnh màn hình tái sử dụng:
 * - Nút quay lại với vùng chạm tối thiểu 48dp theo AGENTS.md mục 2.
 * - Tiêu đề màn hình in đậm (titleMedium / 17-18sp).
 */
@Composable
fun TopBackBar(
    title: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    actions: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBackClick,
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = ChevronBackIcon,
                contentDescription = stringResource(R.string.action_back_desc),
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.width(4.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f)
        )

        if (actions != null) {
            actions()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TopBackBarPreview() {
    StudentPsychologicalSupportTheme {
        TopBackBar(
            title = "Đăng ký tài khoản",
            onBackClick = {}
        )
    }
}
