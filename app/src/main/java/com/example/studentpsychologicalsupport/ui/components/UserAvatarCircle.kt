package com.example.studentpsychologicalsupport.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.studentpsychologicalsupport.data.remote.NetworkModule
import com.example.studentpsychologicalsupport.ui.theme.TealLight
import com.example.studentpsychologicalsupport.ui.theme.TealPrimary

internal fun computeAvatarInitials(fullName: String?): String {
    val parts = fullName.orEmpty().trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    if (parts.isEmpty()) return "U"
    if (parts.size == 1) return parts[0].take(1).uppercase()
    return "${parts.first().first()}${parts.last().first()}".uppercase()
}

@Composable
fun UserAvatarCircle(
    avatarUrl: String?,
    fullName: String?,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier,
    containerColor: Color = TealLight,
    contentColor: Color = TealPrimary
) {
    val resolvedUrl = NetworkModule.resolveMediaUrl(avatarUrl)
    val initials = computeAvatarInitials(fullName)
    val fontSize = (size.value * 0.36f).coerceIn(11f, 28f).sp

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            color = contentColor,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold
        )
        if (!resolvedUrl.isNullOrBlank()) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(resolvedUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = fullName?.let { "Ảnh đại diện của $it" } ?: "Ảnh đại diện",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        }
    }
}
