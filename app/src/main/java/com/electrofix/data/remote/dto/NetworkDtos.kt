package com.electrofix.data.remote.dto

/**
 * DTO jaringan — nama properti Kotlin sengaja ditulis camelCase yang persis
 * ber-korespondensi ke key snake_case dari backend Django lewat
 * FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES (lihat RetrofitClient.gson).
 * Contoh: photoUrl -> "photo_url", createdAt -> "created_at".
 * TIDAK perlu @SerializedName selama penamaan konsisten mengikuti pola ini.
 */

// ── Auth ────────────────────────────────────────────────────

data class RegisterRequestDto(
    val name: String,
    val email: String,
    val password: String,
    val phone: String,
    val role: String,
    val specialization: String = ""
)

data class LoginRequestDto(val email: String, val password: String)

data class RefreshRequestDto(val refresh: String)

data class TokenResponseDto(val access: String, val refresh: String, val user: UserDto)

data class RefreshResponseDto(val access: String)

data class UserDto(
    val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val photoUrl: String,
    val role: String,
    val registrationStatus: String,
    val specialization: String,
    val rating: Double,
    val completedOrders: Int,
    val isActive: Boolean,
    val createdAt: String
)

data class ModerationRequestDto(val action: String)

data class MessageResponseDto(val message: String? = null, val detail: Any? = null)

// ── Orders ──────────────────────────────────────────────────

data class OrderCreateForCustomerRequestDto(
    val customerId: String,
    val deviceName: String,
    val deviceCategory: String,
    val complaint: String,
    val price: Long
)

data class OrderRespondRequestDto(val action: String) // "ACCEPT" | "REJECT"

data class OrderStatusUpdateRequestDto(val status: String, val note: String = "")

data class StatusHistoryDto(val status: String, val note: String, val timestamp: String)

data class OrderDto(
    val id: String,
    val customer: String,
    val customerName: String,
    val technician: String?,
    val technicianName: String?,
    val deviceName: String,
    val deviceCategory: String,
    val complaint: String,
    val estimatedPrice: Long,
    val finalPrice: Long,
    val status: String,
    val proofImageUrls: List<String>,
    val statusHistory: List<StatusHistoryDto>,
    val createdAt: String,
    val updatedAt: String
)

// ── Chat ────────────────────────────────────────────────────

data class ChatMessageDto(
    val id: String,
    val order: String,
    val sender: String,
    val senderName: String,
    val text: String,
    val imageUrl: String,
    val isRead: Boolean,
    val timestamp: String
)

/** Payload yang dikirim ke server lewat WebSocket (bukan lewat Retrofit). */
data class WsOutgoingDto(val text: String = "", val imageUrl: String = "")

// ── Ratings ─────────────────────────────────────────────────

data class RatingCreateRequestDto(
    val orderId: String,
    val stars: Int,
    val review: String = "",
    val proofImageUrls: List<String> = emptyList()
)

data class RatingDto(
    val id: String,
    val order: String,
    val customer: String,
    val technician: String,
    val stars: Int,
    val review: String,
    val proofImageUrls: List<String>,
    val createdAt: String
)

// ── Notifications ───────────────────────────────────────────

data class NotificationDto(
    val id: String,
    val title: String,
    val body: String,
    val type: String,
    val relatedOrderId: String?,
    val isRead: Boolean,
    val createdAt: String
)

// ── Upload ──────────────────────────────────────────────────

data class UploadResponseDto(val url: String)
