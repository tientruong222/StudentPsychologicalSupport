package com.example.studentpsychologicalsupport.push

import androidx.annotation.StringRes
import com.example.studentpsychologicalsupport.R

data class AppointmentNotificationResCopy(
    @StringRes val titleRes: Int,
    @StringRes val bodyRes: Int
)

/**
 * Helper ánh xạ trạng thái cập nhật lịch hẹn từ payload FCM sang thông điệp mặc định an toàn.
 */
object AppointmentNotificationCopy {

    fun resolveResources(status: String?): AppointmentNotificationResCopy {
        return when (status?.trim()?.uppercase()) {
            "CONFIRMED" -> AppointmentNotificationResCopy(
                titleRes = R.string.notification_appointment_confirmed_title,
                bodyRes = R.string.notification_appointment_confirmed_body
            )
            "KEPT" -> AppointmentNotificationResCopy(
                titleRes = R.string.notification_appointment_kept_title,
                bodyRes = R.string.notification_appointment_kept_body
            )
            "REJECTED", "CANCELLED" -> AppointmentNotificationResCopy(
                titleRes = R.string.notification_appointment_cancelled_title,
                bodyRes = R.string.notification_appointment_cancelled_body
            )
            else -> AppointmentNotificationResCopy(
                titleRes = R.string.notification_appointment_default_title,
                bodyRes = R.string.notification_appointment_default_body
            )
        }
    }
}
