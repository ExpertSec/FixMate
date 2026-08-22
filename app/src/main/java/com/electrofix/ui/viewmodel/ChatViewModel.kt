package com.electrofix.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.electrofix.data.model.ChatMessage
import com.electrofix.data.remote.toDomain
import com.electrofix.data.remote.ws.ChatSocketEvent
import com.electrofix.data.remote.ws.ChatWebSocketClient
import com.electrofix.data.repository.ApiResult
import com.electrofix.data.repository.ChatRepository
import kotlinx.coroutines.launch

class ChatViewModel(
    private val repository: ChatRepository,
    private val accessTokenProvider: suspend () -> String?
) : ViewModel() {

    var isLoading by mutableStateOf(false); private set
    var errorMessage by mutableStateOf<String?>(null); private set
    var isConnected by mutableStateOf(false); private set

    val messages = mutableStateListOf<ChatMessage>()

    private var socketClient: ChatWebSocketClient? = null

    fun loadHistoryThenConnect(orderId: String) {
        viewModelScope.launch {
            isLoading = true; errorMessage = null
            when (val result = repository.getHistory(orderId)) {
                is ApiResult.Success -> { messages.clear(); messages.addAll(result.data) }
                is ApiResult.Error -> errorMessage = result.message
            }
            isLoading = false
            connect(orderId)
        }
    }

    private fun connect(orderId: String) {
        socketClient?.disconnect() // tutup koneksi lama dulu kalau ada, hindari koneksi menumpuk
        viewModelScope.launch {
            val token = accessTokenProvider() ?: run {
                errorMessage = "Sesi login habis, silakan login ulang."
                return@launch
            }
            val client = ChatWebSocketClient(token)
            socketClient = client
            client.connect(orderId).collect { event ->
                when (event) {
                    is ChatSocketEvent.Connected -> { isConnected = true; errorMessage = null }
                    is ChatSocketEvent.MessageReceived -> {
                        val incoming = event.message.toDomain()
                        // hindari duplikat kalau pesan yang sama (dari echo konfirmasi pengirim) sudah ada
                        if (messages.none { it.id == incoming.id }) messages.add(incoming)
                    }
                    is ChatSocketEvent.Disconnected -> isConnected = false
                    is ChatSocketEvent.Error -> {
                        isConnected = false
                        errorMessage = "Tidak bisa tersambung ke chat. Pastikan kamu adalah peserta pesanan ini dan server aktif."
                    }
                }
            }
        }
    }

    fun sendMessage(text: String, imageUrl: String = "") {
        socketClient?.send(text, imageUrl)
    }

    override fun onCleared() {
        super.onCleared()
        socketClient?.disconnect()
    }
}
