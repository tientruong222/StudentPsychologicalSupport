package com.example.studentpsychologicalsupport.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalLayoutApi::class)
@Preview(
    name = "Theme Preview Phone",
    showBackground = true,
    widthDp = 390,
    heightDp = 844
)
@Composable
fun ThemePreview() {
    StudentPsychologicalSupportTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(MaterialTheme.spacing.screenPadding),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Text(
                    text = "Hệ thống thiết kế Theme",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Hỗ trợ tâm lý sinh viên (Material 3 Light)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                // 1. MATERIAL 3 COLORS
                Text(
                    text = "1. Bảng màu Material 3",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ColorChip("Primary", MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.onPrimary)
                    ColorChip("PrimaryContainer", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                    ColorChip("Secondary", MaterialTheme.colorScheme.secondary, MaterialTheme.colorScheme.onSecondary)
                    ColorChip("Tertiary/Error", MaterialTheme.colorScheme.tertiary, MaterialTheme.colorScheme.onTertiary)
                    ColorChip("TertiaryContainer", MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer)
                    ColorChip("Background", MaterialTheme.colorScheme.background, MaterialTheme.colorScheme.onBackground, hasBorder = true)
                    ColorChip("Surface", MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.onSurface, hasBorder = true)
                    ColorChip("SurfaceVariant", MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
                    ColorChip("Outline", MaterialTheme.colorScheme.outline, Color.Black)
                }

                // 2. APP COLORS (Màu ngoài chuẩn M3)
                Text(
                    text = "2. Màu mở rộng (AppColors)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ColorChip("ConfirmedBg", MaterialTheme.appColors.statusConfirmedBg, MaterialTheme.appColors.statusConfirmedText)
                    ColorChip("PendingBg", MaterialTheme.appColors.statusPendingBg, MaterialTheme.appColors.statusPendingText)
                    ColorChip("CompletedBg", MaterialTheme.appColors.statusCompletedBg, MaterialTheme.appColors.statusCompletedText)
                    ColorChip("CalloutBg", MaterialTheme.appColors.calloutBg, MaterialTheme.appColors.calloutText)
                    ColorChip("TerracottaLight", MaterialTheme.appColors.terracottaLight, MaterialTheme.colorScheme.tertiary)
                    ColorChip("LinkBlue", MaterialTheme.appColors.link, Color.White)
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                // 3. TEXT STYLES (Tiếng Việt có dấu)
                Text(
                    text = "3. Kiểu chữ (Plus Jakarta Sans)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TextStyleRow("displayLarge (32sp)", "Khẩn cấp 32sp", MaterialTheme.typography.displayLarge)
                        TextStyleRow("displayMedium (28sp)", "Khảo sát tâm lý 28sp", MaterialTheme.typography.displayMedium)
                        TextStyleRow("displaySmall (24sp Black)", "SOS CẦN GIÚP 24sp", MaterialTheme.typography.displaySmall)
                        TextStyleRow("headlineLarge (24sp)", "Chào bạn, hôm nay thế nào?", MaterialTheme.typography.headlineLarge)
                        TextStyleRow("headlineMedium (22sp)", "Hỗ trợ tâm lý sinh viên", MaterialTheme.typography.headlineMedium)
                        TextStyleRow("headlineSmall (20sp)", "Kết quả đánh giá sức khỏe", MaterialTheme.typography.headlineSmall)
                        TextStyleRow("titleLarge (18sp)", "Lịch hẹn sắp tới", MaterialTheme.typography.titleLarge)
                        TextStyleRow("titleMedium (16sp)", "Tham vấn trực tiếp chuyên viên", MaterialTheme.typography.titleMedium)
                        TextStyleRow("titleSmall (14sp)", "Mã số sinh viên hoặc email", MaterialTheme.typography.titleSmall)
                        TextStyleRow("bodyLarge (15sp)", "Đặt lịch tham vấn trực tuyến", MaterialTheme.typography.bodyLarge)
                        TextStyleRow("bodyMedium (13sp)", "Chuyên viên trực sẽ tiếp nhận và gọi lại cho bạn.", MaterialTheme.typography.bodyMedium)
                        TextStyleRow("bodySmall (12sp)", "Thông tin của bạn được bảo mật tuyệt đối.", MaterialTheme.typography.bodySmall)
                        TextStyleRow("labelLarge (14sp)", "XÁC NHẬN YÊU CẦU", MaterialTheme.typography.labelLarge)
                        TextStyleRow("labelMedium (12sp)", "ĐÃ XÁC NHẬN · THỨ NĂM", MaterialTheme.typography.labelMedium)
                        TextStyleRow("labelSmall (12sp)", "TRANG CHỦ · LỊCH HẸN", MaterialTheme.typography.labelSmall)
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                // 4. CORNER RADIUS (Shapes)
                Text(
                    text = "4. Các mức bo góc (Shapes)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ShapePreviewBox("XS (4dp)", MaterialTheme.shapes.extraSmall)
                    ShapePreviewBox("S (8dp)", MaterialTheme.shapes.small)
                    ShapePreviewBox("M (12dp)", MaterialTheme.shapes.medium)
                    ShapePreviewBox("L (16dp)", MaterialTheme.shapes.large)
                    ShapePreviewBox("XL (24dp)", MaterialTheme.shapes.extraLarge)
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                // 5. STATUS BADGES
                Text(
                    text = "5. Badge trạng thái",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatusBadge(
                        text = "Đã xác nhận",
                        bgColor = MaterialTheme.appColors.statusConfirmedBg,
                        textColor = MaterialTheme.appColors.statusConfirmedText
                    )
                    StatusBadge(
                        text = "Chờ xác nhận",
                        bgColor = MaterialTheme.appColors.statusPendingBg,
                        textColor = MaterialTheme.appColors.statusPendingText
                    )
                    StatusBadge(
                        text = "Đã qua",
                        bgColor = MaterialTheme.appColors.statusCompletedBg,
                        textColor = MaterialTheme.appColors.statusCompletedText
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                // 6. SOS BUTTON
                Text(
                    text = "6. Nút SOS khẩn cấp (Terracotta)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Vòng hào quang sáng ngoài (Terracotta Light)
                        Box(
                            modifier = Modifier
                                .size(136.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.appColors.terracottaLight),
                            contentAlignment = Alignment.Center
                        ) {
                            // Nút SOS Terracotta chính
                            Box(
                                modifier = Modifier
                                    .size(116.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.tertiary),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "SOS",
                                        style = MaterialTheme.typography.displaySmall,
                                        color = MaterialTheme.colorScheme.onTertiary
                                    )
                                    Text(
                                        text = "Cần giúp ngay",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.95f)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Nhấn một lần. Chuyên viên trực sẽ tiếp nhận và gọi lại cho bạn.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun ColorChip(
    name: String,
    bgColor: Color,
    textColor: Color,
    hasBorder: Boolean = false
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .then(
                if (hasBorder) Modifier.border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                else Modifier
            )
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.labelMedium,
            color = textColor,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun TextStyleRow(
    label: String,
    sampleText: String,
    style: TextStyle
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = sampleText,
            style = style,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun ShapePreviewBox(label: String, shape: Shape) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(shape)
                .background(MaterialTheme.colorScheme.primaryContainer)
                .border(1.dp, MaterialTheme.colorScheme.primary, shape)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun StatusBadge(
    text: String,
    bgColor: Color,
    textColor: Color
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(bgColor)
            .padding(horizontal = 12.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = textColor,
            fontWeight = FontWeight.SemiBold
        )
    }
}
