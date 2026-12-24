package com.example.studentpsychologicalsupport.navigation

/**
 * Định nghĩa tập trung toàn bộ Route trong ứng dụng theo ARCHITECTURE.md mục 2, 6 và 11.
 * Chia theo 3 đồ thị con (nested navigation graphs):
 * - [Auth]: Luồng xác thực & onboarding dành cho sinh viên và người liên hệ.
 * - [Student]: Không gian chính và toàn bộ tính năng dành cho vai trò STUDENT.
 * - [Contact]: Không gian cảnh báo dành cho vai trò CONTACT (người liên hệ an toàn).
 */
object Routes {

    /** Nơi mở ứng dụng theo vai trò của phiên đã lưu; chưa có phiên thì vào đăng nhập. */
    fun startFor(role: String?): String = when {
        role == null -> Auth.ROOT
        role.equals("CONTACT", ignoreCase = true) -> Contact.ROOT
        else -> Student.ROOT
    }
    // Nhánh 1: Xác thực & Khởi tạo (Authentication Graph)
    object Auth {
        const val ROOT = "auth_graph"
        const val LOGIN = "login"
        const val REGISTER = "register"
        const val DATA_PRIVACY = "dataprivacy"
        const val CONTACT_REGISTER = "contactregister"
        const val FORGOT_PASSWORD = "forgotpassword"
        const val VERIFY_OTP = "verifyotp/{email}"
        fun verifyOtp(email: String): String = "verifyotp/${android.net.Uri.encode(email)}"
        const val RESET_PASSWORD = "resetpassword/{email}"
        fun resetPassword(email: String): String = "resetpassword/${android.net.Uri.encode(email)}"
        const val VERIFY_REGISTRATION = "verifyregistration/{email}"
        fun verifyRegistration(email: String): String = "verifyregistration/${android.net.Uri.encode(email)}"
    }

    // Nhánh 2: Không gian của Sinh viên (Student Graph)
    object Student {
        const val ROOT = "student_graph"

        // 4 tab chính gắn với Bottom Navigation Bar
        const val HOME = "home"
        const val APPOINTMENTS = "appointments"
        const val PROFILE = "profile"
        const val STUDENT_DETAIL = "studentdetail"

        // Màn hình chức năng (tham vấn, hỗ trợ, khảo sát, người liên hệ)
        const val BOOKING = "booking"
        const val SUPPORT_REQUEST = "supportrequest"
        const val REQUEST_SENT = "requestsent"
        const val SURVEY = "survey"
        const val SURVEY_RESULT = "surveyresult"
        const val SAFE_CONTACTS = "safecontacts"
        const val ADD_CONTACT = "addcontact"

        // Module 6: Tình huống khẩn cấp (từ nút SOS)
        const val SOS_SENT = "sossent"
        const val SOS_FAILED = "sosfailed"
        const val SOS_OFF_HOURS = "sosoffhours"

        // Module 7: Màn hình bổ sung & Cài đặt hệ thống
        const val PERSONAL_INFO = "personalinfo"
        const val CHANGE_PASSWORD = "changepassword"
        const val CONTACT_SETTINGS = "contactsettings/{contactId}"
        fun contactSettings(contactId: String): String = "contactsettings/${android.net.Uri.encode(contactId)}"
        const val LOCATION_SETTINGS = "locationsettings"
    }

    // Nhánh 3: Không gian của Người liên hệ (Contact Graph)
    object Contact {
        const val ROOT = "contact_graph"
        const val ALERTS = "alerts"
        const val ACCEPT_INVITATION = "acceptinvitation"
        const val EMERGENCY_ALERT = "emergencyalert/{alertId}"

        fun emergencyAlert(alertId: String): String = "emergencyalert/$alertId"
    }

    // Tiện ích hệ thống chung
    object Common {
        const val NETWORK_ERROR = "networkerror"
    }
}
