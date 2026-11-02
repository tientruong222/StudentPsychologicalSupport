package com.example.studentpsychologicalsupport.data.local

import android.content.Context
import android.content.SharedPreferences
import com.example.studentpsychologicalsupport.domain.model.AuthTokens
import com.example.studentpsychologicalsupport.domain.model.UserSession

/**
 * Quản lý lưu trữ phiên đăng nhập và Token JWT ở máy khách (Task SE1-61).
 * Tuân thủ AGENTS.md: Tránh rò rỉ bộ nhớ, cung cấp các hàm lưu, đọc, xoá token an toàn.
 */
class SessionManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREF_NAME = "student_support_auth_prefs"
        private const val KEY_ACCESS_TOKEN = "key_access_token"
        private const val KEY_REFRESH_TOKEN = "key_refresh_token"
        private const val KEY_TOKEN_TYPE = "key_token_type"
        private const val KEY_USER_ID = "key_user_id"
        private const val KEY_USERNAME = "key_username"
        private const val KEY_FULL_NAME = "key_full_name"
        private const val KEY_STUDENT_CODE = "key_student_code"
        private const val KEY_ROLE = "key_role"

        @Volatile
        private var instance: SessionManager? = null

        fun getInstanceOrNull(): SessionManager? = instance

        fun getInstance(context: Context): SessionManager {
            return instance ?: synchronized(this) {
                instance ?: SessionManager(context.applicationContext).also { instance = it }
            }
        }
    }

    /**
     * Lưu trữ toàn bộ thông tin phiên làm việc và cặp JWT tokens khi đăng nhập thành công.
     */
    fun saveSession(session: UserSession) {
        prefs.edit().apply {
            putString(KEY_ACCESS_TOKEN, session.tokens.accessToken)
            putString(KEY_REFRESH_TOKEN, session.tokens.refreshToken)
            putString(KEY_TOKEN_TYPE, session.tokens.tokenType)
            putInt(KEY_USER_ID, session.userId)
            putString(KEY_USERNAME, session.username)
            putString(KEY_FULL_NAME, session.fullName)
            putString(KEY_STUDENT_CODE, session.studentCode)
            putString(KEY_ROLE, session.role)
            apply()
        }
    }

    /**
     * Lấy token truy cập (Access Token) để gửi kèm Header HTTP request.
     */
    fun getAccessToken(): String? = prefs.getString(KEY_ACCESS_TOKEN, null)

    /**
     * Lấy token làm mới (Refresh Token) để xin cấp lại Access Token hoặc đăng xuất.
     */
    fun getRefreshToken(): String? = prefs.getString(KEY_REFRESH_TOKEN, null)

    /**
     * Lấy thông tin phiên làm việc hiện tại của sinh viên đã đăng nhập.
     */
    fun getSession(): UserSession? {
        val accessToken = prefs.getString(KEY_ACCESS_TOKEN, null) ?: return null
        val refreshToken = prefs.getString(KEY_REFRESH_TOKEN, null) ?: return null
        val tokenType = prefs.getString(KEY_TOKEN_TYPE, "Bearer") ?: "Bearer"
        val userId = prefs.getInt(KEY_USER_ID, -1)
        if (userId == -1) return null
        val username = prefs.getString(KEY_USERNAME, "") ?: ""
        val fullName = prefs.getString(KEY_FULL_NAME, null)
        val studentCode = prefs.getString(KEY_STUDENT_CODE, null)
        val role = prefs.getString(KEY_ROLE, "STUDENT") ?: "STUDENT"

        return UserSession(
            userId = userId,
            username = username,
            fullName = fullName,
            studentCode = studentCode,
            role = role,
            tokens = AuthTokens(
                accessToken = accessToken,
                refreshToken = refreshToken,
                tokenType = tokenType
            )
        )
    }

    /**
     * Kiểm tra xem người dùng hiện tại đã đăng nhập hay chưa.
     */
    fun isLoggedIn(): Boolean = !getAccessToken().isNullOrBlank()

    /**
     * Xóa sạch toàn bộ token và thông tin phiên khi đăng xuất (Task SE1-61).
     */
    fun clearSession() {
        prefs.edit().clear().apply()
    }
}
