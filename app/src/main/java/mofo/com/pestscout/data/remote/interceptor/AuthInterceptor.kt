package mofo.com.pestscout.data.remote.interceptor

import mofo.com.pestscout.data.local.TokenManager
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class AuthInterceptor @Inject constructor(
    private val tokenManager: TokenManager
) : Interceptor {

    companion object {
        private val PUBLIC_PATHS = listOf(
            "auth/login",
            "auth/register",
            "auth/refresh",
            "auth/bootstrap",
            "auth/forgot-password",
            "auth/reset-password"
        )
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val path = request.url.encodedPath

        // Skip auth header for public endpoints
        if (PUBLIC_PATHS.any { path.contains(it) }) {
            return chain.proceed(request)
        }

        val token = tokenManager.getAccessToken()
        if (token.isNullOrBlank()) {
            return chain.proceed(request)
        }

        val authenticatedRequest = request.newBuilder()
            .header("Authorization", "Bearer $token")
            .build()

        return chain.proceed(authenticatedRequest)
    }
}
