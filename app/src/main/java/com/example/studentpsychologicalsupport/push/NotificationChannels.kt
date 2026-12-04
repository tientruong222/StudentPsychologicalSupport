package com.example.studentpsychologicalsupport.push

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import com.example.studentpsychologicalsupport.R

object NotificationChannels {

    const val SOS_CHANNEL_ID = "sos_emergency_alerts"
    const val APPOINTMENT_CHANNEL_ID = "appointment_updates"

    fun createEmergencyChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val existing = manager.getNotificationChannel(SOS_CHANNEL_ID)
        if (existing != null) return

        val channel = NotificationChannel(
            SOS_CHANNEL_ID,
            context.getString(R.string.notification_channel_sos_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = context.getString(R.string.notification_channel_sos_description)
            enableVibration(true)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        manager.createNotificationChannel(channel)
    }

    fun createAppointmentChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val existing = manager.getNotificationChannel(APPOINTMENT_CHANNEL_ID)
        if (existing != null) return

        val channel = NotificationChannel(
            APPOINTMENT_CHANNEL_ID,
            context.getString(R.string.notification_channel_appointment_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = context.getString(R.string.notification_channel_appointment_description)
            enableVibration(true)
        }
        manager.createNotificationChannel(channel)
    }
}
