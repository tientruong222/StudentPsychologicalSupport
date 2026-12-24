package com.example.studentpsychologicalsupport.data.remote

import com.example.studentpsychologicalsupport.data.local.SessionManager
import com.example.studentpsychologicalsupport.data.remote.dto.ApiResponseDto
import com.example.studentpsychologicalsupport.data.remote.dto.LoginResponseDto
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import java.io.IOException

/**
 * Access token hết hạn (401) thì dùng refresh token xin cặp token mới rồi gửi lại request một lần.
 *
 * @param endSessionOnReject máy chủ từ chối refresh token thì kết thúc phiên. SOS truyền false để màn hình
 * gọi khẩn cấp không bị thay bằng màn hình đăng nhập.
 */
class TokenAuthenticator(
    private val sessionManager: () -> SessionManager?,
    private val endSessionOnReject: Boolean,
    private val refresh: (refreshToken: String) -> retrofit2.Response<ApiResponseDto<LoginResponseDto>>
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        val sentHeader = response.request.header("Authorization") ?: return null
        if (response.priorResponse != null) return null
        val session = sessionManager() ?: return null
        val accessToken = synchronized(LOCK) { currentOrRefreshedToken(session, sentHeader) } ?: return null
        return response.request.newBuilder().header("Authorization", "Bearer $accessToken").build()
    }

    private fun currentOrRefreshedToken(session: SessionManager, sentHeader: String): String? {
        val current = session.getAccessToken() ?: return null
        // Request khác vừa làm mới xong: dùng lại, vì mỗi refresh token chỉ dùng được một lần
        if (sentHeader != "Bearer $current") return current

        val refreshToken = session.getRefreshToken() ?: return null
        val result = refresh(refreshToken)
        val data = result.body()?.data
        return when {
            // Người dùng đã đăng xuất trong lúc chờ
            session.getRefreshToken() != refreshToken -> null
            result.isSuccessful && data != null -> {
                session.updateTokens(data.accessToken, data.refreshToken)
                data.accessToken
            }
            result.code() == 401 || result.code() == 403 -> {
                if (endSessionOnReject) session.expireSession()
                null
            }
            // Báo như lỗi mạng để SOS đang chờ được gửi lại, không bị coi là mất phiên
            else -> throw IOException("Không làm mới được phiên đăng nhập (${result.code()})")
        }
    }

    private companion object {
        /** Chung cho mọi client: hai lần làm mới cùng lúc bằng một refresh token sẽ bị máy chủ thu hồi phiên. */
        val LOCK = Any()
    }
}
