package mofo.com.pestscout.data.remote.interceptor

import kotlinx.serialization.json.Json
import mofo.com.pestscout.data.local.SessionExpiredEvent
import mofo.com.pestscout.data.local.TokenManager
import mofo.com.pestscout.data.remote.dto.ErrorResponseDto
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class SessionExpiryInterceptor @Inject constructor(
    private val tokenManager: TokenManager,
    private val sessionExpiredEvent: SessionExpiredEvent,
    private val json: Json
) : Interceptor {

    companion object {
        private const val MAX_ERROR_BODY_BYTES = 64L * 1024L

        private val PUBLIC_PATHS = listOf(
            "auth/login",
            "auth/register",
            "auth/refresh",
            "auth/bootstrap",
            "auth/forgot-password",
            "auth/reset-password",
            "auth/session/claim"
        )
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)
        val path = request.url.encodedPath

        if (!tokenManager.isLoggedIn() || PUBLIC_PATHS.any { path.contains(it) }) {
            return response
        }

        if (isTerminalSessionFailure(response)) {
            tokenManager.clearSession()
            sessionExpiredEvent.fire()
        }

        return response
    }

    private fun isTerminalSessionFailure(response: Response): Boolean {
        if (response.code == 401) {
            return true
        }

        if (response.code != 403 && response.code != 409) {
            return false
        }

        val error = parseError(response)
        val normalized = buildString {
            append(error?.errorCode.orEmpty())
            append(' ')
            append(error?.message.orEmpty())
            append(' ')
            append(error?.details?.joinToString(" ").orEmpty())
        }.lowercase()

        return SESSION_FAILURE_MARKERS.any { normalized.contains(it) }
    }

    private fun parseError(response: Response): ErrorResponseDto? {
        val rawBody = response.peekBody(MAX_ERROR_BODY_BYTES).string()
        if (rawBody.isBlank()) {
            return null
        }

        return try {
            json.decodeFromString<ErrorResponseDto>(rawBody)
        } catch (_: Exception) {
            null
        }
    }

    private val SESSION_FAILURE_MARKERS = listOf(
        "session claimed",
        "session invalid",
        "invalid session",
        "session expired",
        "session revoked",
        "another session",
        "another device",
        "logged out",
        "log in again",
        "login again",
        "token expired",
        "expired token",
        "invalid token",
        "refresh token",
        "jwt expired",
        "unauthorized"
    )
}
