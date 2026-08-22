package com.electrofix.data.remote

import com.electrofix.data.model.*
import com.electrofix.data.remote.dto.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Konversi DTO jaringan -> model domain yang sudah dipakai di seluruh layar
 * Compose (data/model/Models.kt), supaya UI yang sudah ada tidak perlu diubah.
 */

/** Parse timestamp ISO-8601 dari Django (mis. "2026-08-14T12:34:38.795215+07:00"). */
fun parseIsoDate(raw: String?): Date {
    if (raw.isNullOrBlank()) return Date()
    return try {
        java.time.OffsetDateTime.parse(raw).toInstant().let { Date.from(it) }
    } catch (e: Exception) {
        // fallback untuk format tanpa microseconds/offset, jarang terjadi
        val formats = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSSSSSXXX",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mm:ss"
        )
        for (pattern in formats) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.US)
                if (!pattern.contains("X")) sdf.timeZone = TimeZone.getTimeZone("UTC")
                return sdf.parse(raw) ?: Date()
            } catch (_: Exception) { /* coba format berikutnya */ }
        }
        Date()
    }
}

private fun safeEnum(value: String, default: DeviceCategory): DeviceCategory =
    try { DeviceCategory.valueOf(value) } catch (e: Exception) { default }

fun UserDto.toDomain() = User(
    uid = id,
    name = name,
    email = email,
    phone = phone,
    photoUrl = photoUrl,
    role = try { UserRole.valueOf(role) } catch (e: Exception) { UserRole.CUSTOMER },
    registrationStatus = try { RegistrationStatus.valueOf(registrationStatus) } catch (e: Exception) { RegistrationStatus.PENDING },
    specialization = specialization,
    rating = rating,
    completedOrders = completedOrders,
    isActive = isActive,
    createdAt = parseIsoDate(createdAt)
)

fun StatusHistoryDto.toDomain() = StatusUpdate(
    status = try { OrderStatus.valueOf(status) } catch (e: Exception) { OrderStatus.PENDING },
    note = note,
    timestamp = parseIsoDate(timestamp)
)

fun OrderDto.toDomain() = Order(
    id = id,
    customerId = customer,
    customerName = customerName,
    technicianId = technician ?: "",
    technicianName = technicianName ?: "",
    deviceName = deviceName,
    deviceCategory = safeEnum(deviceCategory, DeviceCategory.OTHER),
    complaint = complaint,
    estimatedPrice = estimatedPrice,
    finalPrice = finalPrice,
    status = try { OrderStatus.valueOf(status) } catch (e: Exception) { OrderStatus.PENDING },
    proofImageUrls = proofImageUrls,
    statusHistory = statusHistory.map { it.toDomain() },
    createdAt = parseIsoDate(createdAt),
    updatedAt = parseIsoDate(updatedAt)
)

fun ChatMessageDto.toDomain() = ChatMessage(
    id = id,
    orderId = order,
    senderId = sender,
    senderName = senderName,
    text = text,
    imageUrl = imageUrl,
    isRead = isRead,
    timestamp = parseIsoDate(timestamp)
)

fun RatingDto.toDomain() = Rating(
    id = id,
    orderId = order,
    customerId = customer,
    technicianId = technician,
    stars = stars,
    review = review,
    proofImageUrls = proofImageUrls,
    createdAt = parseIsoDate(createdAt)
)

fun NotificationDto.toDomain() = AppNotification(
    id = id,
    userId = "", // tidak dikirim server (selalu notifikasi milik caller sendiri)
    title = title,
    body = body,
    type = try { NotificationType.valueOf(type) } catch (e: Exception) { NotificationType.ORDER_UPDATE },
    relatedOrderId = relatedOrderId ?: "",
    isRead = isRead,
    createdAt = parseIsoDate(createdAt)
)

/**
 * Android punya kategori device lebih kaya (CAMERA, SMARTWATCH) daripada
 * backend saat ini (SMARTPHONE/LAPTOP/TABLET/CONSOLE/AUDIO/OTHER). Map ke
 * OTHER supaya request tidak ditolak backend (400) sampai backend di-update.
 */
fun DeviceCategory.toBackendValue(): String = when (this) {
    DeviceCategory.CAMERA, DeviceCategory.SMARTWATCH -> "OTHER"
    else -> this.name
}
