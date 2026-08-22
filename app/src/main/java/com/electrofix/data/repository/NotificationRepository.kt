package com.electrofix.data.repository

import com.electrofix.data.model.AppNotification
import com.electrofix.data.remote.ApiService
import com.electrofix.data.remote.toDomain

class NotificationRepository(private val api: ApiService) {
    suspend fun getNotifications(): ApiResult<List<AppNotification>> = safeApiCall {
        api.getNotifications().map { it.toDomain() }
    }

    suspend fun markRead(notificationId: String): ApiResult<String> = safeApiCall {
        api.markNotificationRead(notificationId).message ?: "Ditandai dibaca"
    }
}
