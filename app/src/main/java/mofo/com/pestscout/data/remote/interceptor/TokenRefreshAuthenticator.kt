package mofo.com.pestscout.data.remote.interceptor

import mofo.com.pestscout.data.local.SessionExpiredEvent
import mofo.com.pestscout.data.local.TokenManager
import mofo.com.pestscout.data.remote.dto.RefreshTokenRequestDto
import kotlinx.serialization.json.Json
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject
import javax.inject.Provider

/**
 * OkHttp Authenticator that intercepts 401 responses and attempts
 * a single token refresh before retrying the original request.
 *
 * Uses Provider<OkHttpClient> to avoid circular dependency with the
 * OkHttpClient that includes this authenticator.
 */
class TokenRefreshAuthenticator @Inject constructor(
    private val tokenManager: TokenManager,
    private val json: Json,
    private val sessionExpiredEvent: SessionExpiredEvent
) : Authenticator {

    @Volatile
    private var isRefreshing = false

    override fun authenticate(route: Route?, response: Response): Request? {
        // Don't retry if we've already attempted refresh for this chain
        if (responseCount(response) >= 2) {
            tokenManager.clearSession()
            sessionExpiredEvent.fire()
            return null
        }

        // Don't try to refresh the refresh endpoint itself
        if (response.request.url.encodedPath.contains("auth/refresh")) {
            tokenManager.clearSession()
            sessionExpiredEvent.fire()
            return null
        }

        val refreshToken = tokenManager.getRefreshToken() ?: run {
            tokenManager.clearSession()
            sessionExpiredEvent.fire()
            return null
        }

        synchronized(this) {
            // If another thread already refreshed, retry with the new token
            val currentToken = tokenManager.getAccessToken()
            val requestToken = response.request.header("Authorization")
                ?.removePrefix("Bearer ")

            if (currentToken != null && currentToken != requestToken) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $currentToken")
                    .build()
            }

            if (isRefreshing) return null
            isRefreshing = true
        }

        try {
            val newToken = performTokenRefresh(refreshToken, response.request)
                ?: run {
                    tokenManager.clearSession()
                    sessionExpiredEvent.fire()
                    return null
                }

            return response.request.newBuilder()
                .header("Authorization", "Bearer $newToken")
                .build()

        } finally {
            synchronized(this) { isRefreshing = false }
        }
    }

    private fun performTokenRefresh(refreshToken: String, originalRequest: Request): String? {
        val refreshBody = json.encodeToString(
            RefreshTokenRequestDto.serializer(),
            RefreshTokenRequestDto(refreshToken)
        )

        // Build a minimal OkHttp client without the auth interceptor to avoid loops
        val refreshClient = OkHttpClient.Builder()
            .build()

        val baseUrl = originalRequest.url.scheme + "://" +
                originalRequest.url.host +
                (if (originalRequest.url.port != 80 && originalRequest.url.port != 443)
                    ":${originalRequest.url.port}" else "")

        val refreshRequest = Request.Builder()
            .url("$baseUrl/api/auth/refresh")
            .post(refreshBody.toRequestBody("application/json".toMediaType()))
            .build()

        return try {
            val refreshResponse = refreshClient.newCall(refreshRequest).execute()
            if (refreshResponse.isSuccessful) {
                val body = refreshResponse.body?.string() ?: return null
                val loginResponse = json.decodeFromString(
                    mofo.com.pestscout.data.remote.dto.LoginResponseDto.serializer(),
                    body
                )
                tokenManager.saveTokens(loginResponse.token, loginResponse.refreshToken)
                tokenManager.saveUser(loginResponse.user)
                loginResponse.token
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}