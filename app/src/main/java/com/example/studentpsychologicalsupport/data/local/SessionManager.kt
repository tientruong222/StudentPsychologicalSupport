package com.example.studentpsychologicalsupport.data.local

import android.content.Context
import android.content.SharedPreferences
import com.example.studentpsychologicalsupport.domain.model.AuthTokens
import com.example.studentpsychologicalsupport.domain.model.UserSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Quản lý lưu trữ phiên đăng nhập và Token JWT ở máy khách (Task SE1-61).
 * Tuân thủ AGENTS.md: Tránh rò rỉ bộ nhớ, cung cấp các hàm lưu, đọc, xoá token an toàn.
 */
open class SessionManager {

    private val prefs: SharedPreferences?
    private val inMemoryMap: MutableMap<String, Any?>?

    private val _sessionExpired = MutableStateFlow(false)
    val sessionExpired: StateFlow<Boolean> = _sessionExpired

    constructor(context: Context) {
        this.prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        this.inMemoryMap = null
    }

    /**
     * Dành cho Unit Test hoặc môi trường kiểm thử JVM không có Context Android.
     */
    constructor(inMemoryMap: MutableMap<String, Any?> = mutableMapOf()) {
        this.prefs = null
        this.inMemoryMap = inMemoryMap
    }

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
        private const val KEY_AVATAR_URL = "key_avatar_url"

        @Volatile
        private var instance: SessionManager? = null

        fun getInstanceOrNull(): SessionManager? = instance

        fun setInstanceForTesting(testInstance: SessionManager?) {
            instance = testInstance
        }

        fun getInstance(context: Context): SessionManager {
            return instance ?: synchronized(this) {
                instance ?: SessionManager(context.applicationContext).also { instance = it }
            }
        }
    }

    /**
     * Lưu trữ toàn bộ thông tin phiên làm việc và cặp JWT tokens khi đăng nhập thành công.
     */
    open fun saveSession(session: UserSession) {
        _sessionExpired.value = false
        prefs?.edit()?.apply {
            putString(KEY_ACCESS_TOKEN, session.tokens.accessToken)
            putString(KEY_REFRESH_TOKEN, session.tokens.refreshToken)
            putString(KEY_TOKEN_TYPE, session.tokens.tokenType)
            putInt(KEY_USER_ID, session.userId)
            putString(KEY_USERNAME, session.username)
            putString(KEY_FULL_NAME, session.fullName)
            putString(KEY_STUDENT_CODE, session.studentCode)
            putString(KEY_ROLE, session.role)
            putString(KEY_AVATAR_URL, session.avatarUrl)
            apply()
        }
        inMemoryMap?.apply {
            put(KEY_ACCESS_TOKEN, session.tokens.accessToken)
            put(KEY_REFRESH_TOKEN, session.tokens.refreshToken)
            put(KEY_TOKEN_TYPE, session.tokens.tokenType)
            put(KEY_USER_ID, session.userId)
            put(KEY_USERNAME, session.username)
            put(KEY_FULL_NAME, session.fullName)
            put(KEY_STUDENT_CODE, session.studentCode)
            put(KEY_ROLE, session.role)
            put(KEY_AVATAR_URL, session.avatarUrl)
        }
    }

    /** Thay cặp token sau khi làm mới. Ghi đĩa ngay: mất token mới thì token cũ trên đĩa đã bị thu hồi. */
    open fun updateTokens(accessToken: String, refreshToken: String) {
        prefs?.edit()
            ?.putString(KEY_ACCESS_TOKEN, accessToken)
            ?.putString(KEY_REFRESH_TOKEN, refreshToken)
            ?.commit()
        inMemoryMap?.apply {
            put(KEY_ACCESS_TOKEN, accessToken)
            put(KEY_REFRESH_TOKEN, refreshToken)
        }
    }

    open fun updateAvatarUrl(avatarUrl: String?) {
        prefs?.edit()?.apply {
            if (avatarUrl.isNullOrBlank()) remove(KEY_AVATAR_URL) else putString(KEY_AVATAR_URL, avatarUrl)
            apply()
        }
        inMemoryMap?.apply {
            if (avatarUrl.isNullOrBlank()) remove(KEY_AVATAR_URL) else put(KEY_AVATAR_URL, avatarUrl)
        }
    }

    /**
     * Lấy token truy cập (Access Token) để gửi kèm Header HTTP request.
     */
    open fun getAccessToken(): String? =
        prefs?.getString(KEY_ACCESS_TOKEN, null) ?: (inMemoryMap?.get(KEY_ACCESS_TOKEN) as? String)

    /**
     * Lấy token làm mới (Refresh Token) để xin cấp lại Access Token hoặc đăng xuất.
     */
    open fun getRefreshToken(): String? =
        prefs?.getString(KEY_REFRESH_TOKEN, null) ?: (inMemoryMap?.get(KEY_REFRESH_TOKEN) as? String)

    /**
     * Lấy thông tin phiên làm việc hiện tại của sinh viên đã đăng nhập.
     */
    open fun getSession(): UserSession? {
        val accessToken = getAccessToken() ?: return null
        val refreshToken = getRefreshToken() ?: return null
        val tokenType = prefs?.getString(KEY_TOKEN_TYPE, "Bearer")
            ?: (inMemoryMap?.get(KEY_TOKEN_TYPE) as? String)
            ?: "Bearer"
        val userId = prefs?.getInt(KEY_USER_ID, -1)
            ?: (inMemoryMap?.get(KEY_USER_ID) as? Int)
            ?: -1
        if (userId == -1) return null
        val username = prefs?.getString(KEY_USERNAME, "")
            ?: (inMemoryMap?.get(KEY_USERNAME) as? String)
            ?: ""
        val fullName = prefs?.getString(KEY_FULL_NAME, null)
            ?: (inMemoryMap?.get(KEY_FULL_NAME) as? String)
        val studentCode = prefs?.getString(KEY_STUDENT_CODE, null)
            ?: (inMemoryMap?.get(KEY_STUDENT_CODE) as? String)
        val role = prefs?.getString(KEY_ROLE, "STUDENT")
            ?: (inMemoryMap?.get(KEY_ROLE) as? String)
            ?: "STUDENT"
        val avatarUrl = prefs?.getString(KEY_AVATAR_URL, null)
            ?: (inMemoryMap?.get(KEY_AVATAR_URL) as? String)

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
            ),
            avatarUrl = avatarUrl
        )
    }

    /**
     * Kiểm tra xem người dùng hiện tại đã đăng nhập hay chưa.
     */
    open fun isLoggedIn(): Boolean = !getAccessToken().isNullOrBlank()

    /**
     * Xóa sạch toàn bộ token và thông tin phiên khi đăng xuất (Task SE1-61).
     */
    open fun clearSession() {
        prefs?.edit()?.clear()?.apply()
        inMemoryMap?.clear()
    }

    /** Máy chủ không còn chấp nhận phiên này: xóa và báo giao diện quay về đăng nhập. */
    open fun expireSession() {
        clearSession()
        _sessionExpired.value = true
    }
}
