package com.example.studentpsychologicalsupport.data.local

/**
 * Trạng thái khôi phục mật khẩu đang dở giữa 3 màn hình: Quên mật khẩu -> Nhập OTP -> Đặt lại mật khẩu.
 * Chỉ giữ trong bộ nhớ (không ghi xuống đĩa) và được xoá ngay khi đổi mật khẩu xong hoặc huỷ bỏ.
 */
object PasswordRecoveryDraft {

    @Volatile var studentCode: String? = null
        private set
    @Volatile var email: String? = null
        private set
    @Volatile var resetToken: String? = null
        private set

    fun start(studentCode: String, email: String) {
        this.studentCode = studentCode
        this.email = email
        this.resetToken = null
    }

    fun markOtpVerified(email: String, resetToken: String) {
        this.email = email
        this.resetToken = resetToken
    }

    fun clear() {
        studentCode = null
        email = null
        resetToken = null
    }
}
