package com.example.studentpsychologicalsupport.core

import com.example.studentpsychologicalsupport.data.local.EmergencyHotlineStore

/**
 * Nơi DUY NHẤT lưu trữ các số điện thoại / đường dây nóng khẩn cấp.
 * Tuân thủ AGENTS.md mục 5: Không tự bịa số điện thoại;
 * Ưu tiên lấy số động đã cache từ /api/v1/public/emergency-hotline, nếu không có mới dùng 115.
 */
object EmergencyContacts {
    const val CAMPUS_EMERGENCY_HOTLINE_DISPLAY = "[Số khẩn cấp]"
    const val CAMPUS_EMERGENCY_PHONE_NUMBER = "TODO_PROVIDE_BY_OWNER"

    /** Số cấp cứu y tế khẩn cấp quốc gia (dự phòng) */
    const val NATIONAL_EMERGENCY_AMBULANCE_NUMBER = "115"

    fun getEffectiveEmergencyNumber(): String {
        return PhoneDialerHelper.sanitizePhone(EmergencyHotlineStore.getCachedPhone())
            ?: PhoneDialerHelper.sanitizePhone(CAMPUS_EMERGENCY_PHONE_NUMBER)
            ?: NATIONAL_EMERGENCY_AMBULANCE_NUMBER
    }
}
