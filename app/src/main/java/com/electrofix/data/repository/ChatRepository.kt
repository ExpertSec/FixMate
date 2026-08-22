package com.electrofix.data.repository

import com.electrofix.data.model.ChatMessage
import com.electrofix.data.remote.ApiService
import com.electrofix.data.remote.toDomain

class ChatRepository(private val api: ApiService) {
    suspend fun getHistory(orderId: String): ApiResult<List<ChatMessage>> = safeApiCall {
        api.getChatHistory(orderId).map { it.toDomain() }
    }
}
