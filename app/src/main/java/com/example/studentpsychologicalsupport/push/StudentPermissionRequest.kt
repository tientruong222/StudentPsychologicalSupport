package com.example.studentpsychologicalsupport.push

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.example.studentpsychologicalsupport.data.local.LocationPrivacyStore

/**
 * Xin gộp quyền thông báo (Android 13+) và quyền vị trí sau khi sinh viên đăng nhập.
 * Thiếu quyền vị trí thì SOS không bao giờ kèm tọa độ (LocationHelper trả null) nên người liên hệ không có bản đồ.
 * Gộp vào một lần xin để hai hộp thoại không tranh nhau; chỉ hỏi một lần mỗi phiên chạy app.
 */
@Composable
fun RequestStudentPermissions() {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { }

    LaunchedEffect(Unit) {
        if (StudentPermissionSession.asked) return@LaunchedEffect
        StudentPermissionSession.asked = true
        fun missing(permission: String) =
            ContextCompat.checkSelfPermission(context, permission) != PackageManager.PERMISSION_GRANTED

        val toRequest = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && missing(Manifest.permission.POST_NOTIFICATIONS)) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
            // Chỉ xin vị trí khi sinh viên đang cho phép gửi tọa độ khi bấm SOS
            if (LocationPrivacyStore.shouldAttachLocationOnSos() &&
                missing(Manifest.permission.ACCESS_FINE_LOCATION) &&
                missing(Manifest.permission.ACCESS_COARSE_LOCATION)
            ) {
                add(Manifest.permission.ACCESS_FINE_LOCATION)
                add(Manifest.permission.ACCESS_COARSE_LOCATION)
            }
        }
        if (toRequest.isNotEmpty()) launcher.launch(toRequest.toTypedArray())
    }
}

internal object StudentPermissionSession {
    @Volatile
    var asked: Boolean = false
}
