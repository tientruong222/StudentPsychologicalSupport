package com.example.studentpsychologicalsupport.data.local

import android.content.Context
import android.content.SharedPreferences
import com.example.studentpsychologicalsupport.core.PhoneDialerHelper
import com.example.studentpsychologicalsupport.data.remote.NetworkModule
import com.example.studentpsychologicalsupport.data.remote.api.PublicConfigApiService

/**
 * Bộ nhớ đệm số đường dây nóng trường lấy từ /api/v1/public/emergency-hotline
 * giúp app luôn có số hợp lệ ngay cả khi mở màn hình ngoại tuyến.
 */
object EmergencyHotlineStore {

    private const val PREFS_NAME = "emergency_hotline_prefs"
    private const val KEY_PHONE = "cached_emergency_phone"
    private const val KEY_UNIT_NAME = "cached_unit_name"

    @Volatile
    private var prefs: SharedPreferences? = null

    @Volatile
    private var cachedPhone: String? = null

    @Volatile
    private var cachedUnitName: String? = null

    fun init(context: Context) {
        val shared = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = shared
        cachedPhone = PhoneDialerHelper.sanitizePhone(shared.getString(KEY_PHONE, null))
        cachedUnitName = shared.getString(KEY_UNIT_NAME, null)?.takeIf { it.isNotBlank() }
    }

    fun getCachedPhone(): String? = cachedPhone

    fun getCachedUnitName(): String? = cachedUnitName

    fun update(phone: String?, unitName: String? = null) {
        val sanitized = PhoneDialerHelper.sanitizePhone(phone)
        cachedPhone = sanitized
        cachedUnitName = unitName?.trim()?.takeIf { it.isNotBlank() }
        prefs?.edit()?.apply {
            if (sanitized != null) {
                putString(KEY_PHONE, sanitized)
            } else {
                remove(KEY_PHONE)
            }
            if (cachedUnitName != null) {
                putString(KEY_UNIT_NAME, cachedUnitName)
            } else {
                remove(KEY_UNIT_NAME)
            }
            apply()
        }
    }

    fun clearForTesting() {
        prefs = null
        cachedPhone = null
        cachedUnitName = null
    }

    suspend fun refreshFromBackend(api: PublicConfigApiService = NetworkModule.publicConfigApiService) {
        try {
            val response = api.getEmergencyHotline()
            val dto = response.body()?.data ?: return
            if (!response.isSuccessful) return
            val sanitized = PhoneDialerHelper.sanitizePhone(dto.emergencyPhone)
            if (sanitized != null) {
                update(sanitized, dto.unitName)
            } else if (!dto.unitName.isNullOrBlank()) {
                cachedUnitName = dto.unitName.trim()
                prefs?.edit()?.putString(KEY_UNIT_NAME, cachedUnitName)?.apply()
            }
        } catch (_: Exception) {
            // Ngoại tuyến / máy chủ chưa bật: giữ nguyên cache cũ hoặc fallback 115
        }
    }
}
