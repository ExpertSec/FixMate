package com.electrofix.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.electrofix.data.model.AppNotification
import com.electrofix.data.repository.ApiResult
import com.electrofix.data.repository.NotificationRepository
import kotlinx.coroutines.launch

class NotificationViewModel(private val repository: NotificationRepository) : ViewModel() {
    var isLoading by mutableStateOf(false); private set
    var errorMessage by mutableStateOf<String?>(null); private set
    val notifications = mutableStateListOf<AppNotification>()

    fun load() {
        viewModelScope.launch {
            isLoading = true; errorMessage = null
            when (val result = repository.getNotifications()) {
                is ApiResult.Success -> { notifications.clear(); notifications.addAll(result.data) }
                is ApiResult.Error -> errorMessage = result.message
            }
            isLoading = false
        }
    }

    fun markRead(notification: AppNotification) {
        viewModelScope.launch {
            when (repository.markRead(notification.id)) {
                is ApiResult.Success -> {
                    val idx = notifications.indexOf(notification)
                    if (idx != -1) notifications[idx] = notification.copy(isRead = true)
                }
                is ApiResult.Error -> {}
            }
        }
    }
}
