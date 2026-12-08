package com.example.studentpsychologicalsupport.data.local

import android.content.Context
import android.content.SharedPreferences
import com.example.studentpsychologicalsupport.domain.model.LocationPrivacyMode
import com.example.studentpsychologicalsupport.domain.model.LocationPrivacySettings

/**
 * Lưu trữ cục bộ cấu hình quyền chia sẻ vị trí GPS khi kích hoạt SOS.
 */
object LocationPrivacyStore {

    private const val PREFS_NAME = "location_privacy_prefs"
    private const val KEY_GPS_MASTER = "gps_master_enabled"
    private const val KEY_PRIVACY_MODE = "privacy_mode"

    @Volatile
    private var prefs: SharedPreferences? = null

    @Volatile
    private var cachedSettings = LocationPrivacySettings()

    fun init(context: Context) {
        val shared = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = shared
        val master = shared.getBoolean(KEY_GPS_MASTER, true)
        val modeName = shared.getString(KEY_PRIVACY_MODE, LocationPrivacyMode.SOS_ONLY.name)
        val mode = runCatching { LocationPrivacyMode.valueOf(modeName ?: "") }
            .getOrDefault(LocationPrivacyMode.SOS_ONLY)
        cachedSettings = LocationPrivacySettings(isGpsMasterEnabled = master, privacyMode = mode)
    }

    fun load(): LocationPrivacySettings = cachedSettings

    fun save(settings: LocationPrivacySettings) {
        cachedSettings = settings
        prefs?.edit()?.apply {
            putBoolean(KEY_GPS_MASTER, settings.isGpsMasterEnabled)
            putString(KEY_PRIVACY_MODE, settings.privacyMode.name)
            apply()
        }
    }

    fun shouldAttachLocationOnSos(): Boolean {
        val s = cachedSettings
        return s.isGpsMasterEnabled && s.privacyMode != LocationPrivacyMode.NEVER
    }

    fun resetForTesting() {
        prefs = null
        cachedSettings = LocationPrivacySettings()
    }
}
