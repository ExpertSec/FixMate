package com.electrofix.data.model

import java.util.Date

// ── Enums ─────────────────────────────────────────────────

enum class UserRole { CUSTOMER, TECHNICIAN, ADMIN }

// Status verifikasi akun oleh Admin. Pelanggan & Teknisi wajib PENDING saat
// mendaftar dan baru bisa login setelah di-APPROVED oleh Admin.
enum class RegistrationStatus { PENDING, APPROVED, REJECTED }

enum class OrderStatus {
    PENDING_CONFIRMATION, // menunggu pelanggan konfirmasi pengajuan dari teknisi
    PENDING,        // legacy, tidak dipakai lagi untuk order baru
    ACCEPTED,       // technician accepted
    RECEIVED,       // device physically received
    IN_QUEUE,       // waiting in work queue
    IN_PROGRESS,    // currently being repaired
    QUALITY_CHECK,  // final check before done
    DONE,           // completed
    REJECTED,       // technician rejected
    CANCELLED       // customer cancelled
}

enum class PaymentMethod {
    MIDTRANS_BANK_TRANSFER,
    MIDTRANS_GOPAY,
    MIDTRANS_OVO,
    MIDTRANS_DANA,
    MIDTRANS_QRIS
}

enum class PaymentStatus { PENDING, PAID, FAILED, REFUNDED }

// ── User ──────────────────────────────────────────────────

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val photoUrl: String = "",
    val role: UserRole = UserRole.CUSTOMER,
    // Admin dibuat oleh sistem (bukan self-register) sehingga default APPROVED;
    // Customer & Technician default PENDING saat pertama kali daftar.
    val registrationStatus: RegistrationStatus = RegistrationStatus.APPROVED,
    val specialization: String = "",   // hanya dipakai jika role == TECHNICIAN
    val rating: Double = 0.0,          // hanya dipakai jika role == TECHNICIAN
    val completedOrders: Int = 0,      // hanya dipakai jika role == TECHNICIAN
    val isActive: Boolean = true,      // admin bisa nonaktifkan akun teknisi
    val createdAt: Date = Date()
)

// ── Order ─────────────────────────────────────────────────

data class Order(
    val id: String = "",
    val customerId: String = "",
    val customerName: String = "",
    val technicianId: String = "",
    val technicianName: String = "",
    val deviceName: String = "",
    val deviceCategory: DeviceCategory = DeviceCategory.SMARTPHONE,
    val complaint: String = "",
    val estimatedPrice: Long = 0L,
    val finalPrice: Long = 0L,
    val status: OrderStatus = OrderStatus.PENDING,
    val paymentMethod: PaymentMethod = PaymentMethod.MIDTRANS_BANK_TRANSFER,
    val paymentStatus: PaymentStatus = PaymentStatus.PENDING,
    val proofImageUrls: List<String> = emptyList(),
    val statusHistory: List<StatusUpdate> = emptyList(),
    val createdAt: Date = Date(),
    val updatedAt: Date = Date()
)

data class StatusUpdate(
    val status: OrderStatus = OrderStatus.PENDING,
    val note: String = "",
    val timestamp: Date = Date()
)

enum class DeviceCategory(val label: String, val emoji: String) {
    SMARTPHONE("Smartphone", "📱"),
    LAPTOP("Laptop", "💻"),
    CONSOLE("Konsol", "🎮"),
    TABLET("Tablet", "📟"),
    CAMERA("Kamera", "📷"),
    AUDIO("Audio", "🎧"),
    SMARTWATCH("Smartwatch", "⌚"),
    OTHER("Lainnya", "🔌")
}

// ── Chat ──────────────────────────────────────────────────

data class ChatMessage(
    val id: String = "",
    val orderId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val text: String = "",
    val imageUrl: String = "",
    val isRead: Boolean = false,
    val timestamp: Date = Date()
) {
    val isImage: Boolean get() = imageUrl.isNotEmpty()
}

data class ChatRoom(
    val orderId: String = "",
    val customerId: String = "",
    val customerName: String = "",
    val technicianId: String = "",
    val technicianName: String = "",
    val lastMessage: String = "",
    val lastMessageTime: Date = Date(),
    val unreadCount: Int = 0
)

// ── Rating ────────────────────────────────────────────────

data class Rating(
    val id: String = "",
    val orderId: String = "",
    val customerId: String = "",
    val technicianId: String = "",
    val stars: Int = 5,
    val review: String = "",
    val proofImageUrls: List<String> = emptyList(),
    val createdAt: Date = Date()
)

// ── Notification ──────────────────────────────────────────

data class AppNotification(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val body: String = "",
    val type: NotificationType = NotificationType.ORDER_UPDATE,
    val relatedOrderId: String = "",
    val isRead: Boolean = false,
    val createdAt: Date = Date()
)

enum class NotificationType {
    ORDER_UPDATE, CHAT_MESSAGE, PAYMENT, RATING
}
