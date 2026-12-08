package com.example.studentpsychologicalsupport.data.local

import android.content.Context
import android.content.SharedPreferences
import com.example.studentpsychologicalsupport.core.EmergencyContacts
import com.example.studentpsychologicalsupport.core.PhoneDialerHelper
import com.example.studentpsychologicalsupport.data.remote.NetworkModule
import com.example.studentpsychologicalsupport.data.remote.api.PublicConfigApiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Bộ nhớ đệm số đường dây nóng trường và khung giờ phục vụ lấy từ /api/v1/public/emergency-hotline
 * giúp app luôn có dữ liệu hợp lệ ngay cả khi mở màn hình ngoại tuyến.
 */
object EmergencyHotlineStore {

    private const val PREFS_NAME = "emergency_hotline_prefs"
    private const val KEY_PHONE = "cached_emergency_phone"
    private const val KEY_UNIT_NAME = "cached_unit_name"
    private const val KEY_SERVICE_HOURS = "cached_service_hours"
    const val DEFAULT_SERVICE_HOURS = "Thứ 2 – Thứ 6: 08:00–17:00"

    @Volatile
    private var prefs: SharedPreferences? = null

    @Volatile
    private var cachedPhone: String? = null

    @Volatile
    private var cachedUnitName: String? = null

    @Volatile
    private var cachedServiceHours: String = DEFAULT_SERVICE_HOURS

    private val _hotlineFlow = MutableStateFlow(EmergencyContacts.NATIONAL_EMERGENCY_AMBULANCE_NUMBER)
    val hotlineFlow: StateFlow<String> = _hotlineFlow.asStateFlow()

    private val _serviceHoursFlow = MutableStateFlow(DEFAULT_SERVICE_HOURS)
    val serviceHoursFlow: StateFlow<String> = _serviceHoursFlow.asStateFlow()

    fun init(context: Context) {
        val shared = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = shared
        cachedPhone = PhoneDialerHelper.sanitizePhone(shared.getString(KEY_PHONE, null))
        cachedUnitName = shared.getString(KEY_UNIT_NAME, null)?.takeIf { it.isNotBlank() }
        cachedServiceHours = shared.getString(KEY_SERVICE_HOURS, null)?.takeIf { it.isNotBlank() }
            ?: DEFAULT_SERVICE_HOURS
        _hotlineFlow.value = cachedPhone ?: EmergencyContacts.NATIONAL_EMERGENCY_AMBULANCE_NUMBER
        _serviceHoursFlow.value = cachedServiceHours
    }

    fun getCachedPhone(): String? = cachedPhone

    fun getCachedUnitName(): String? = cachedUnitName

    fun getCachedServiceHours(): String = cachedServiceHours

    fun update(phone: String?, unitName: String? = null, serviceHoursDisplay: String? = null) {
        val sanitized = PhoneDialerHelper.sanitizePhone(phone)
        cachedPhone = sanitized
        cachedUnitName = unitName?.trim()?.takeIf { it.isNotBlank() }
        val normalizedHours = serviceHoursDisplay?.trim()?.takeIf { it.isNotBlank() }
        if (normalizedHours != null) {
            cachedServiceHours = normalizedHours
            _serviceHoursFlow.value = normalizedHours
        }
        _hotlineFlow.value = sanitized ?: EmergencyContacts.NATIONAL_EMERGENCY_AMBULANCE_NUMBER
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
            if (normalizedHours != null) {
                putString(KEY_SERVICE_HOURS, normalizedHours)
            }
            apply()
        }
    }

    fun clearForTesting() {
        prefs = null
        cachedPhone = null
        cachedUnitName = null
        cachedServiceHours = DEFAULT_SERVICE_HOURS
        _hotlineFlow.value = EmergencyContacts.NATIONAL_EMERGENCY_AMBULANCE_NUMBER
        _serviceHoursFlow.value = DEFAULT_SERVICE_HOURS
    }

    suspend fun refreshFromBackend(api: PublicConfigApiService = NetworkModule.publicConfigApiService) {
        try {
            val response = api.getEmergencyHotline()
            val dto = response.body()?.data ?: return
            if (!response.isSuccessful) return
            val sanitized = PhoneDialerHelper.sanitizePhone(dto.emergencyPhone)
            val serviceHours = dto.serviceHoursDisplay?.trim()?.takeIf { it.isNotBlank() }
            if (sanitized != null) {
                update(sanitized, dto.unitName, serviceHours)
            } else {
                if (!dto.unitName.isNullOrBlank()) {
                    cachedUnitName = dto.unitName.trim()
                    prefs?.edit()?.putString(KEY_UNIT_NAME, cachedUnitName)?.apply()
                }
                if (serviceHours != null) {
                    cachedServiceHours = serviceHours
                    _serviceHoursFlow.value = serviceHours
                    prefs?.edit()?.putString(KEY_SERVICE_HOURS, serviceHours)?.apply()
                }
            }
        } catch (_: Exception) {
            // Ngoại tuyến / máy chủ chưa bật: giữ nguyên cache cũ hoặc fallback mặc định
        }
    }
}
