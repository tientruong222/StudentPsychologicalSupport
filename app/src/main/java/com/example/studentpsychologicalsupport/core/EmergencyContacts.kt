package com.example.studentpsychologicalsupport.core

/**
 * Nơi DUY NHẤT lưu trữ các số điện thoại / đường dây nóng khẩn cấp.
 * Tuân thủ AGENTS.md mục 5: Không tự bịa số điện thoại;
 * Sử dụng placeholder TODO_PROVIDE_BY_OWNER khi chủ dự án chưa cung cấp số thực tế.
 * Khi số trường chưa có, dự phòng số cấp cứu y tế quốc gia 115 (NATIONAL_EMERGENCY_AMBULANCE_NUMBER).
 */
object EmergencyContacts {
    const val CAMPUS_EMERGENCY_HOTLINE_DISPLAY = "[Số khẩn cấp]"
    const val CAMPUS_EMERGENCY_PHONE_NUMBER = "TODO_PROVIDE_BY_OWNER"

    /** Số cấp cứu y tế khẩn cấp quốc gia (dự phòng) */
    const val NATIONAL_EMERGENCY_AMBULANCE_NUMBER = "115"

    fun getEffectiveEmergencyNumber(): String {
        return if (CAMPUS_EMERGENCY_PHONE_NUMBER.isNotBlank() &&
            CAMPUS_EMERGENCY_PHONE_NUMBER != "TODO_PROVIDE_BY_OWNER"
        ) {
            CAMPUS_EMERGENCY_PHONE_NUMBER
        } else {
            NATIONAL_EMERGENCY_AMBULANCE_NUMBER
        }
    }
}
