package com.electrofix.data.repository

import com.electrofix.data.model.User
import com.electrofix.data.model.UserRole
import com.electrofix.data.remote.ApiService
import com.electrofix.data.remote.dto.ModerationRequestDto
import com.electrofix.data.remote.toDomain

class AdminRepository(private val api: ApiService) {

    suspend fun getPendingRegistrations(role: UserRole): ApiResult<List<User>> = safeApiCall {
        api.getPendingRegistrations(role.name).map { it.toDomain() }
    }

    suspend fun approveRegistration(userId: String): ApiResult<String> = safeApiCall {
        api.moderateRegistration(userId, ModerationRequestDto("APPROVE")).message ?: "Berhasil disetujui"
    }

    suspend fun rejectRegistration(userId: String): ApiResult<String> = safeApiCall {
        api.moderateRegistration(userId, ModerationRequestDto("REJECT")).message ?: "Berhasil ditolak"
    }

    suspend fun getTechnicians(): ApiResult<List<User>> = safeApiCall {
        api.getTechnicians().map { it.toDomain() }
    }

    suspend fun setTechnicianActive(technicianId: String, active: Boolean): ApiResult<String> = safeApiCall {
        val action = if (active) "ACTIVATE" else "DEACTIVATE"
        api.setTechnicianActive(technicianId, ModerationRequestDto(action)).message ?: "Berhasil diperbarui"
    }
}
