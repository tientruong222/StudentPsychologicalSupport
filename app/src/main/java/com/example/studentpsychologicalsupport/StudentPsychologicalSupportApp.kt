package com.example.studentpsychologicalsupport

import android.app.Application
import com.example.studentpsychologicalsupport.data.local.EmergencyHotlineStore
import com.example.studentpsychologicalsupport.data.local.LocationPrivacyStore
import com.example.studentpsychologicalsupport.push.NotificationChannels
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Application class khởi tạo kênh thông báo SOS ngay khi tiến trình ứng dụng bắt đầu,
 * đồng thời đồng bộ đường dây nóng của đơn vị từ máy chủ.
 */
class StudentPsychologicalSupportApp : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        NotificationChannels.createEmergencyChannel(this)
        EmergencyHotlineStore.init(this)
        LocationPrivacyStore.init(this)
        appScope.launch {
            EmergencyHotlineStore.refreshFromBackend()
        }
    }
}
