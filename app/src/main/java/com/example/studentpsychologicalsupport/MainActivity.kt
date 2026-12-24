package com.example.studentpsychologicalsupport

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.example.studentpsychologicalsupport.data.local.SessionManager
import com.example.studentpsychologicalsupport.navigation.AppNavGraph
import com.example.studentpsychologicalsupport.navigation.Routes
import com.example.studentpsychologicalsupport.push.AppFirebaseMessagingService
import com.example.studentpsychologicalsupport.ui.theme.StudentPsychologicalSupportTheme

class MainActivity : ComponentActivity() {

    private var pendingAlertId by mutableStateOf<String?>(null)
    private var pendingNotificationType by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val sessionManager = SessionManager.getInstance(this)
        updatePendingFromIntent(intent)
        enableEdgeToEdge()
        setContent {
            // Giữ nguyên khi xoay màn hình để khớp ngăn xếp điều hướng đã lưu
            val startDestination = rememberSaveable { Routes.startFor(sessionManager.getSession()?.role) }
            StudentPsychologicalSupportTheme {
                AppNavGraph(
                    startDestination = startDestination,
                    pendingAlertId = pendingAlertId,
                    pendingNotificationType = pendingNotificationType,
                    onConsumePendingAlertId = {
                        pendingAlertId = null
                        pendingNotificationType = null
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        updatePendingFromIntent(intent)
    }

    private fun updatePendingFromIntent(intent: Intent?) {
        if (intent == null) return
        val type = intent.getStringExtra(AppFirebaseMessagingService.EXTRA_NOTIFICATION_TYPE)
            ?: intent.getStringExtra(AppFirebaseMessagingService.KEY_TYPE)
        val alertId = intent.getStringExtra(AppFirebaseMessagingService.EXTRA_ALERT_ID)
            ?: intent.getStringExtra(AppFirebaseMessagingService.KEY_ALERT_ID)
        val appointmentId = intent.getStringExtra(AppFirebaseMessagingService.EXTRA_APPOINTMENT_ID)
            ?: intent.getStringExtra(AppFirebaseMessagingService.KEY_APPOINTMENT_ID)
        val requestId = intent.getStringExtra(AppFirebaseMessagingService.EXTRA_REQUEST_ID)
            ?: intent.getStringExtra(AppFirebaseMessagingService.KEY_REQUEST_ID)
        if (!type.isNullOrBlank()) {
            pendingNotificationType = type
        }
        if (!appointmentId.isNullOrBlank() && pendingNotificationType.isNullOrBlank()) {
            pendingNotificationType = AppFirebaseMessagingService.TYPE_APPOINTMENT_UPDATE
        }
        if (!requestId.isNullOrBlank() && pendingNotificationType.isNullOrBlank()) {
            pendingNotificationType = AppFirebaseMessagingService.TYPE_SUPPORT_REQUEST_UPDATE
        }
        if (!alertId.isNullOrBlank()) {
            pendingAlertId = alertId
            if (pendingNotificationType.isNullOrBlank()) {
                pendingNotificationType = AppFirebaseMessagingService.TYPE_SOS_ALERT
            }
        }
    }
}