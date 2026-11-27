package com.example.studentpsychologicalsupport.push

import android.Manifest
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.studentpsychologicalsupport.MainActivity
import com.example.studentpsychologicalsupport.R
import com.example.studentpsychologicalsupport.data.local.SessionManager
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Service lắng nghe thông báo FCM nền (SE1-37, SE1-38).
 * Tuyệt đối không log token hay dữ liệu nhạy cảm.
 */
class AppFirebaseMessagingService : FirebaseMessagingService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val tokenSyncManager by lazy { FcmTokenSyncManager() }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        val sessionManager = SessionManager.getInstanceOrNull() ?: SessionManager.getInstance(applicationContext)
        if (!sessionManager.isLoggedIn()) return

        serviceScope.launch {
            tokenSyncManager.syncToken(token, sessionManager)
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        val type = message.data[KEY_TYPE] ?: TYPE_SOS_ALERT
        val alertId = message.data[KEY_ALERT_ID]?.takeIf { it.isNotBlank() } ?: DEFAULT_ALERT_ID
        showEmergencyNotification(type, alertId)
    }

    private fun showEmergencyNotification(type: String, alertId: String) {
        NotificationChannels.createEmergencyChannel(applicationContext)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val isStudentUpdate = type == TYPE_SOS_STATUS_UPDATE
        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_NOTIFICATION_TYPE, type)
            if (!isStudentUpdate) {
                putExtra(EXTRA_ALERT_ID, alertId)
            }
        }

        val notifId = if (isStudentUpdate) TYPE_SOS_STATUS_UPDATE.hashCode() else alertId.hashCode()
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            notifId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = if (isStudentUpdate) {
            getString(R.string.notification_sos_update_title)
        } else {
            getString(R.string.notification_sos_title)
        }
        val body = if (isStudentUpdate) {
            getString(R.string.notification_sos_update_body)
        } else {
            getString(R.string.notification_sos_body)
        }

        val notification = NotificationCompat.Builder(applicationContext, NotificationChannels.SOS_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(applicationContext).notify(notifId, notification)
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val KEY_TYPE = "type"
        const val KEY_ALERT_ID = "alertId"
        const val TYPE_SOS_ALERT = "SOS_ALERT"
        const val TYPE_SOS_STATUS_UPDATE = "SOS_STATUS_UPDATE"
        const val EXTRA_NOTIFICATION_TYPE = "extra_notification_type"
        const val EXTRA_ALERT_ID = "extra_sos_alert_id"
        private const val DEFAULT_ALERT_ID = "al-01"
    }
}
