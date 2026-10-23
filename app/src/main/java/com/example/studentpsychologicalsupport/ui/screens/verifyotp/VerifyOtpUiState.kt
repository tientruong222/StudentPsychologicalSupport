package com.example.studentpsychologicalsupport.ui.screens.verifyotp

/**
 * Trạng thái giao diện màn hình Xác thực OTP (1.5).
 */
data class VerifyOtpUiState(
    val email: String = "",
    val otpDigits: List<String> = List(6) { "" },
    val remainingSeconds: Int = 300,
    val isLoading: Boolean = false,
    val isVerified: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null
) {
    val otpString: String
        get() = otpDigits.joinToString("")

    val isSubmitEnabled: Boolean
        get() = otpDigits.all { it.isNotBlank() } && !isLoading

    val formattedRemainingTime: String
        get() {
            val mins = remainingSeconds / 60
            val secs = remainingSeconds % 60
            return "%02d:%02d".format(mins, secs)
        }
}
