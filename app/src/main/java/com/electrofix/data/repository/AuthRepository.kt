package com.electrofix.data.repository

import com.electrofix.data.local.TokenManager
import com.electrofix.data.model.User
import com.electrofix.data.model.UserRole
import com.electrofix.data.remote.ApiService
import com.electrofix.data.remote.dto.LoginRequestDto
import com.electrofix.data.remote.dto.RegisterRequestDto
import com.electrofix.data.remote.toDomain
import kotlinx.coroutines.flow.Flow

class AuthRepository(private val api: ApiService, private val tokenManager: TokenManager) {

    val isLoggedInFlow: Flow<Boolean> = tokenManager.isLoggedInFlow
    val userRoleFlow: Flow<String?> = tokenManager.userRoleFlow

    suspend fun register(
        name: String, email: String, password: String, phone: String,
        role: UserRole, specialization: String = ""
    ): ApiResult<User> = safeApiCall {
        api.register(RegisterRequestDto(name, email, password, phone, role.name, specialization)).toDomain()
    }

    suspend fun login(email: String, password: String): ApiResult<User> = safeApiCall {
        val response = api.login(LoginRequestDto(email, password))
        tokenManager.saveSession(
            accessToken = response.access,
            refreshToken = response.refresh,
            userId = response.user.id,
            role = response.user.role,
            name = response.user.name
        )
        response.user.toDomain()
    }

    suspend fun me(): ApiResult<User> = safeApiCall { api.me().toDomain() }

    suspend fun logout() = tokenManager.clearSession()

    suspend fun currentUserId(): String? = tokenManager.getUserId()
    suspend fun currentUserRole(): String? = tokenManager.getUserRole()
    suspend fun currentAccessToken(): String? = tokenManager.getAccessToken()
}
