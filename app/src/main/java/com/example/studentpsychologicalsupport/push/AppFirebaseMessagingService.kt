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
        if (type == TYPE_APPOINTMENT_UPDATE) {
            FcmRefreshBus.emit(type = type, targetId = message.data[KEY_APPOINTMENT_ID])
            showAppointmentNotification(message)
            return
        }
        if (type == TYPE_SUPPORT_REQUEST_UPDATE) {
            FcmRefreshBus.emit(type = type, targetId = message.data[KEY_REQUEST_ID])
            showSupportRequestNotification(message)
            return
        }
        val alertId = message.data[KEY_ALERT_ID]?.takeIf { it.isNotBlank() }
        FcmRefreshBus.emit(type = type, targetId = alertId ?: message.data[KEY_REQUEST_ID])
        showEmergencyNotification(type, alertId, message)
    }

    private fun showSupportRequestNotification(message: RemoteMessage) {
        NotificationChannels.createAppointmentChannel(applicationContext)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val requestId = message.data[KEY_REQUEST_ID]?.takeIf { it.isNotBlank() }
        val title = message.notification?.title?.takeIf { it.isNotBlank() }
            ?: message.data[KEY_TITLE]?.takeIf { it.isNotBlank() }
            ?: "Cập nhật yêu cầu hỗ trợ"
        val body = message.notification?.body?.takeIf { it.isNotBlank() }
            ?: message.data[KEY_BODY]?.takeIf { it.isNotBlank() }
            ?: "Yêu cầu hỗ trợ của bạn vừa được chuyên viên cập nhật."

        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_NOTIFICATION_TYPE, TYPE_SUPPORT_REQUEST_UPDATE)
            if (requestId != null) {
                putExtra(EXTRA_REQUEST_ID, requestId)
            }
        }

        val notifId = (TYPE_SUPPORT_REQUEST_UPDATE + (requestId ?: "")).hashCode()
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            notifId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(applicationContext, NotificationChannels.APPOINTMENT_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_support)
            .setColor(0xFF0D9488.toInt())
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(applicationContext).notify(notifId, notification)
    }

    private fun showAppointmentNotification(message: RemoteMessage) {
        NotificationChannels.createAppointmentChannel(applicationContext)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val appointmentId = message.data[KEY_APPOINTMENT_ID]?.takeIf { it.isNotBlank() }
        val fallbackCopy = AppointmentNotificationCopy.resolveResources(message.data[KEY_STATUS])
        val title = message.notification?.title?.takeIf { it.isNotBlank() }
            ?: message.data[KEY_TITLE]?.takeIf { it.isNotBlank() }
            ?: getString(fallbackCopy.titleRes)
        val body = message.notification?.body?.takeIf { it.isNotBlank() }
            ?: message.data[KEY_BODY]?.takeIf { it.isNotBlank() }
            ?: getString(fallbackCopy.bodyRes)

        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_NOTIFICATION_TYPE, TYPE_APPOINTMENT_UPDATE)
            if (appointmentId != null) {
                putExtra(EXTRA_APPOINTMENT_ID, appointmentId)
            }
        }

        val notifId = (TYPE_APPOINTMENT_UPDATE + (appointmentId ?: "")).hashCode()
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            notifId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(applicationContext, NotificationChannels.APPOINTMENT_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_support)
            .setColor(0xFF0D9488.toInt())
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(applicationContext).notify(notifId, notification)
    }

    private fun showEmergencyNotification(type: String, alertId: String?, message: RemoteMessage) {
        NotificationChannels.createEmergencyChannel(applicationContext)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val isStudentUpdate = type == TYPE_SOS_STATUS_UPDATE
        val isContactUpdate = type == TYPE_CONTACT_ALERT_UPDATE
        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_NOTIFICATION_TYPE, type)
            if (!isStudentUpdate && !alertId.isNullOrBlank()) {
                putExtra(EXTRA_ALERT_ID, alertId)
            }
        }

        val notifId = when {
            isStudentUpdate -> TYPE_SOS_STATUS_UPDATE.hashCode()
            isContactUpdate -> (TYPE_CONTACT_ALERT_UPDATE + (alertId ?: "")).hashCode()
            else -> (alertId ?: type).hashCode()
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            notifId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = when {
            isContactUpdate -> message.notification?.title?.takeIf { it.isNotBlank() }
                ?: message.data[KEY_TITLE]?.takeIf { it.isNotBlank() }
                ?: "Cập nhật sự kiện SOS"
            isStudentUpdate -> getString(R.string.notification_sos_update_title)
            else -> getString(R.string.notification_sos_title)
        }
        val body = when {
            isContactUpdate -> message.notification?.body?.takeIf { it.isNotBlank() }
                ?: message.data[KEY_BODY]?.takeIf { it.isNotBlank() }
                ?: "Thông tin chuyên viên phụ trách hoặc trạng thái sự kiện vừa được cập nhật."
            isStudentUpdate -> getString(R.string.notification_sos_update_body)
            else -> getString(R.string.notification_sos_body)
        }

        val notification = NotificationCompat.Builder(applicationContext, NotificationChannels.SOS_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_support)
            .setColor(0xFFA73310.toInt())
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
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
        const val KEY_APPOINTMENT_ID = "appointmentId"
        const val KEY_REQUEST_ID = "requestId"
        const val KEY_STATUS = "status"
        const val KEY_TITLE = "title"
        const val KEY_BODY = "body"
        const val TYPE_SOS_ALERT = "SOS_ALERT"
        const val TYPE_CONTACT_ALERT_UPDATE = "CONTACT_ALERT_UPDATE"
        const val TYPE_SOS_STATUS_UPDATE = "SOS_STATUS_UPDATE"
        const val TYPE_APPOINTMENT_UPDATE = "APPOINTMENT_STATUS_UPDATE"
        const val TYPE_SUPPORT_REQUEST_UPDATE = "SUPPORT_REQUEST_UPDATE"
        const val EXTRA_NOTIFICATION_TYPE = "extra_notification_type"
        const val EXTRA_ALERT_ID = "extra_sos_alert_id"
        const val EXTRA_APPOINTMENT_ID = "extra_appointment_id"
        const val EXTRA_REQUEST_ID = "extra_request_id"
    }
}
