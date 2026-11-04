package com.example.studentpsychologicalsupport.data.local

/**
 * Dữ liệu đăng ký đang dở giữa 3 màn hình: Đăng ký -> Chấp thuận dữ liệu -> Nhập OTP.
 * Chỉ giữ trong bộ nhớ (mật khẩu không bao giờ ghi xuống đĩa) và được xoá ngay khi kích hoạt xong.
 */
object RegistrationDraft {

    @Volatile var studentCode: String? = null
        private set
    @Volatile var email: String? = null
        private set
    @Volatile var password: String? = null
        private set
    @Volatile var consentScopes: Set<String> = emptySet()

    val isActive: Boolean
        get() = email != null && password != null

    fun start(studentCode: String, email: String, password: String) {
        this.studentCode = studentCode
        this.email = email
        this.password = password
        consentScopes = emptySet()
    }

    fun clear() {
        studentCode = null
        email = null
        password = null
        consentScopes = emptySet()
    }
}
