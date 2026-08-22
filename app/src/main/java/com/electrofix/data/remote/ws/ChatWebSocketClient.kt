package com.electrofix.data.remote.ws

import com.electrofix.data.remote.RetrofitClient
import com.electrofix.data.remote.dto.ChatMessageDto
import com.electrofix.data.remote.dto.WsOutgoingDto
import com.google.gson.FieldNamingPolicy
import com.google.gson.GsonBuilder
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.util.concurrent.TimeUnit

sealed class ChatSocketEvent {
    data class MessageReceived(val message: ChatMessageDto) : ChatSocketEvent()
    data object Connected : ChatSocketEvent()
    data class Disconnected(val reason: String) : ChatSocketEvent()
    data class Error(val throwable: Throwable) : ChatSocketEvent()
}

/**
 * Klien WebSocket untuk /ws/chat/{orderId}/. Server ASGI (Daphne) HARUS
 * jalan untuk ini berfungsi — lihat catatan di README backend.
 *
 * Base URL WebSocket diturunkan otomatis dari RetrofitClient.BASE_URL
 * (http -> ws, https -> wss).
 */
class ChatWebSocketClient(private val accessToken: String) {

    private val gson = GsonBuilder().setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES).create()
    private var webSocket: WebSocket? = null

    private val client = OkHttpClient.Builder()
        .readTimeout(0, TimeUnit.MILLISECONDS) // WebSocket butuh koneksi tetap terbuka
        .build()

    private fun wsUrl(orderId: String): String {
        val httpBase = RetrofitClient.BASE_URL
        val wsBase = httpBase.replaceFirst("https://", "wss://").replaceFirst("http://", "ws://")
        return "${wsBase}ws/chat/$orderId/"
    }

    fun connect(orderId: String): Flow<ChatSocketEvent> = callbackFlow {
        val request = Request.Builder()
            .url(wsUrl(orderId))
            .addHeader("Authorization", "Bearer $accessToken")
            .build()

        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                trySend(ChatSocketEvent.Connected)
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                try {
                    val dto = gson.fromJson(text, ChatMessageDto::class.java)
                    trySend(ChatSocketEvent.MessageReceived(dto))
                } catch (e: Exception) {
                    trySend(ChatSocketEvent.Error(e))
                }
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                webSocket.close(1000, null)
                trySend(ChatSocketEvent.Disconnected(reason))
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                trySend(ChatSocketEvent.Error(t))
            }
        })

        awaitClose { webSocket?.close(1000, "closed by client") }
    }

    fun send(text: String, imageUrl: String = "") {
        val payload = gson.toJson(WsOutgoingDto(text = text, imageUrl = imageUrl))
        webSocket?.send(payload)
    }

    fun disconnect() {
        webSocket?.close(1000, "closed by client")
        webSocket = null
    }
}
