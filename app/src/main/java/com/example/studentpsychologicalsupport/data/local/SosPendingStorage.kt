package com.example.studentpsychologicalsupport.data.local

import android.content.Context
import android.content.SharedPreferences

data class PendingSos(
    val idempotencyKey: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val triggeredAt: Long = System.currentTimeMillis()
)

/**
 * Quản lý lưu trữ bền vững tín hiệu SOS đang chờ gửi khi mất kết nối mạng.
 * Đảm bảo:
 * - Lưu khóa idempotencyKey, tọa độ GPS, và thời điểm triggeredAt.
 * - Cho phép các lượt thử gửi lại (Worker, nút thử lại) dùng lại khóa này.
 * - Xóa sạch dữ liệu (bao gồm tọa độ) khi gửi thành công hoặc hết hạn cửa sổ hiệu lực.
 * - Hỗ trợ in-memory testing cho JVM Unit Test.
 */
open class SosPendingStorage {

    private val prefs: SharedPreferences?
    private val inMemoryMap: MutableMap<String, Any?>?

    constructor(context: Context) {
        this.prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        this.inMemoryMap = null
    }

    constructor(inMemoryMap: MutableMap<String, Any?> = mutableMapOf()) {
        this.prefs = null
        this.inMemoryMap = inMemoryMap
    }

    companion object {
        private const val PREF_NAME = "student_support_sos_pending"
        private const val KEY_IDEMPOTENCY = "key_sos_idempotency"
        private const val KEY_LATITUDE = "key_sos_latitude"
        private const val KEY_LONGITUDE = "key_sos_longitude"
        private const val KEY_TRIGGERED_AT = "key_sos_triggered_at"

        /**
         * Cửa sổ hiệu lực mặc định: 15 phút (900.000 ms).
         * Sau thời gian này, cảnh báo SOS khẩn cấp được coi là quá hạn và sinh viên được hướng dẫn gọi trực tiếp.
         */
        const val DEFAULT_EXPIRATION_WINDOW_MILLIS: Long = 15 * 60 * 1000L

        @Volatile
        private var instance: SosPendingStorage? = null

        fun getInstanceOrNull(): SosPendingStorage? = instance

        fun setInstanceForTesting(testInstance: SosPendingStorage?) {
            instance = testInstance
        }

        fun getInstance(context: Context): SosPendingStorage {
            return instance ?: synchronized(this) {
                instance ?: SosPendingStorage(context.applicationContext).also { instance = it }
            }
        }
    }

    open fun getPendingSos(): PendingSos? {
        if (inMemoryMap != null) {
            val key = inMemoryMap[KEY_IDEMPOTENCY] as? String ?: return null
            val lat = inMemoryMap[KEY_LATITUDE] as? Double
            val lng = inMemoryMap[KEY_LONGITUDE] as? Double
            val triggeredAt = (inMemoryMap[KEY_TRIGGERED_AT] as? Long) ?: 0L
            return PendingSos(key, lat, lng, triggeredAt)
        }

        val key = prefs?.getString(KEY_IDEMPOTENCY, null) ?: return null
        val lat = if (prefs?.contains(KEY_LATITUDE) == true) {
            java.lang.Double.longBitsToDouble(prefs.getLong(KEY_LATITUDE, 0L))
        } else null
        val lng = if (prefs?.contains(KEY_LONGITUDE) == true) {
            java.lang.Double.longBitsToDouble(prefs.getLong(KEY_LONGITUDE, 0L))
        } else null
        val triggeredAt = prefs?.getLong(KEY_TRIGGERED_AT, 0L) ?: 0L

        return PendingSos(
            idempotencyKey = key,
            latitude = lat,
            longitude = lng,
            triggeredAt = triggeredAt
        )
    }

    open fun savePendingSos(pending: PendingSos) {
        if (inMemoryMap != null) {
            inMemoryMap[KEY_IDEMPOTENCY] = pending.idempotencyKey
            inMemoryMap[KEY_LATITUDE] = pending.latitude
            inMemoryMap[KEY_LONGITUDE] = pending.longitude
            inMemoryMap[KEY_TRIGGERED_AT] = pending.triggeredAt
            return
        }

        prefs?.edit()?.apply {
            putString(KEY_IDEMPOTENCY, pending.idempotencyKey)
            if (pending.latitude != null) {
                putLong(KEY_LATITUDE, java.lang.Double.doubleToRawLongBits(pending.latitude))
            } else {
                remove(KEY_LATITUDE)
            }
            if (pending.longitude != null) {
                putLong(KEY_LONGITUDE, java.lang.Double.doubleToRawLongBits(pending.longitude))
            } else {
                remove(KEY_LONGITUDE)
            }
            putLong(KEY_TRIGGERED_AT, pending.triggeredAt)
            apply()
        }
    }

    open fun clearPendingSos() {
        if (inMemoryMap != null) {
            inMemoryMap.clear()
            return
        }
        prefs?.edit()?.clear()?.apply()
    }

    open fun isExpired(pending: PendingSos, expirationWindowMillis: Long = DEFAULT_EXPIRATION_WINDOW_MILLIS): Boolean {
        val elapsed = System.currentTimeMillis() - pending.triggeredAt
        return elapsed > expirationWindowMillis
    }
}
