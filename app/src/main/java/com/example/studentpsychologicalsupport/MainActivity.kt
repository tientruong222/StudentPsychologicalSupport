package com.example.studentpsychologicalsupport

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.studentpsychologicalsupport.data.local.SessionManager
import com.example.studentpsychologicalsupport.navigation.AppNavGraph
import com.example.studentpsychologicalsupport.push.AppFirebaseMessagingService
import com.example.studentpsychologicalsupport.ui.theme.StudentPsychologicalSupportTheme

class MainActivity : ComponentActivity() {

    private var pendingAlertId by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SessionManager.getInstance(this)
        pendingAlertId = extractAlertId(intent)
        enableEdgeToEdge()
        setContent {
            StudentPsychologicalSupportTheme {
                AppNavGraph(
                    pendingAlertId = pendingAlertId,
                    onConsumePendingAlertId = { pendingAlertId = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractAlertId(intent)?.let { pendingAlertId = it }
    }

    private fun extractAlertId(intent: Intent?): String? {
        if (intent == null) return null
        return intent.getStringExtra(AppFirebaseMessagingService.EXTRA_ALERT_ID)
            ?: intent.getStringExtra(AppFirebaseMessagingService.KEY_ALERT_ID)
    }
}