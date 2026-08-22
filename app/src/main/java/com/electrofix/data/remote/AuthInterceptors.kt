package com.electrofix.data.remote

import com.electrofix.data.local.TokenManager
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.Response
import okhttp3.Route

/** Endpoint yang tidak butuh (dan tidak boleh dikirimi) header Authorization. */
private val PUBLIC_PATHS = listOf("/api/auth/register/", "/api/auth/login/", "/api/auth/refresh/", "/health/")

/** Menempelkan `Authorization: Bearer <token>` ke setiap request selain endpoint publik. */
class AuthInterceptor(private val tokenManager: TokenManager) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val path = request.url.encodedPath
        if (PUBLIC_PATHS.any { path.endsWith(it) }) return chain.proceed(request)

        val token = runBlocking { tokenManager.getAccessToken() }
        val newRequest = if (!token.isNullOrBlank()) {
            request.newBuilder().addHeader("Authorization", "Bearer $token").build()
        } else request
        return chain.proceed(newRequest)
    }
}

/**
 * Kalau server balas 401 (access token kedaluwarsa), coba refresh token sekali
 * pakai refresh token yang tersimpan, lalu ulangi request dengan token baru.
 * Kalau refresh juga gagal, biarkan 401 diteruskan (repository akan
 * menganggap sesi habis dan mengarahkan user ke layar login).
 */
class TokenAuthenticator(
    private val tokenManager: TokenManager,
    private val authApiProvider: () -> ApiService
) : Authenticator {
    override fun authenticate(route: Route?, response: Response): okhttp3.Request? {
        if (response.request.header("Authorization-Retry") != null) return null // sudah pernah dicoba, jangan infinite loop

        val refreshToken = runBlocking { tokenManager.getRefreshToken() } ?: return null
        val newAccessToken = try {
            runBlocking { authApiProvider().refreshToken(com.electrofix.data.remote.dto.RefreshRequestDto(refreshToken)) }.access
        } catch (e: Exception) {
            null
        } ?: return null

        runBlocking { tokenManager.updateAccessToken(newAccessToken) }

        return response.request.newBuilder()
            .header("Authorization", "Bearer $newAccessToken")
            .header("Authorization-Retry", "1")
            .build()
    }
}
