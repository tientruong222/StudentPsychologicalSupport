package com.example.studentpsychologicalsupport

import android.app.Application
import com.example.studentpsychologicalsupport.push.NotificationChannels

/**
 * Application class khởi tạo kênh thông báo SOS ngay khi tiến trình ứng dụng bắt đầu,
 * đảm bảo thông báo FCM khi app bị tắt vẫn dùng đúng NotificationChannel IMPORTANCE_HIGH.
 */
class StudentPsychologicalSupportApp : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationChannels.createEmergencyChannel(this)
    }
}
