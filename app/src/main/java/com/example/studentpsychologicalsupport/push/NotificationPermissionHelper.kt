package com.example.studentpsychologicalsupport.push

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

/**
 * Xin quyền POST_NOTIFICATIONS trên Android 13+ sau khi người dùng đã đăng nhập (SE1-36).
 * Không xin quyền lúc mở app; nếu bị từ chối thì trả về trạng thái để hiển thị callout nhắc nhở, không crash.
 */
@Composable
fun rememberNotificationPermissionState(): Boolean {
    val context = LocalContext.current
    var isDenied by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            } else {
                false
            }
        )
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        isDenied = !granted
    }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && isDenied) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    return isDenied
}
