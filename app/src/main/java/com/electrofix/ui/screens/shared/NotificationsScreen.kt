package com.electrofix.ui.screens.shared

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.electrofix.data.model.*
import com.electrofix.ui.components.common.*
import com.electrofix.ui.theme.*

@Composable
fun NotificationsScreen(
    isCustomer: Boolean,
    onBack: () -> Unit
) {
    val ef = MaterialTheme.efColors

    val notifications = if (isCustomer) listOf(
        AppNotification("1","c1","Status Diperbarui","Teknisi mulai mengerjakan iPhone 13 Pro Anda 🔧",NotificationType.ORDER_UPDATE,"EFX-0091",isRead=false),
        AppNotification("2","c1","Pesan Baru","Budi Teknisi: Spare part sudah ada, mulai dikerjakan ya Pak",NotificationType.CHAT_MESSAGE,"EFX-0091",isRead=false),
        AppNotification("3","c1","Pembayaran Dikonfirmasi","Pembayaran Rp 95.000 untuk servis PS5 berhasil",NotificationType.PAYMENT,"EFX-0085",isRead=true),
        AppNotification("4","c1","Servis Selesai","PS5 DualSense Anda sudah selesai diperbaiki ✅",NotificationType.ORDER_UPDATE,"EFX-0085",isRead=true),
        AppNotification("5","c1","Permintaan Diterima","Budi Teknisi menerima servis Laptop Asus ROG",NotificationType.ORDER_UPDATE,"EFX-0088",isRead=true)
    ) else listOf(
        AppNotification("1","t1","Permintaan Servis Baru","Samsung Galaxy S23 dari Anwar M. menunggu konfirmasi",NotificationType.ORDER_UPDATE,"EFX-0095",isRead=false),
        AppNotification("2","t1","Pesan Baru","Anwar M.: Pak, sudah selesai belum?",NotificationType.CHAT_MESSAGE,"EFX-0091",isRead=false),
        AppNotification("3","t1","Ulasan Baru ⭐⭐⭐⭐⭐","Deni S. memberikan bintang 5 untuk servis PS5 DualSense",NotificationType.RATING,"EFX-0085",isRead=true),
        AppNotification("4","t1","Pembayaran Diterima","Rp 450.000 dari Rina K. (#EFX-0082) berhasil masuk",NotificationType.PAYMENT,"EFX-0082",isRead=true),
        AppNotification("5","t1","Permintaan Baru","MacBook Air M2 dari Rina K. menunggu konfirmasi",NotificationType.ORDER_UPDATE,"EFX-0094",isRead=true)
    )

    val unreadCount = notifications.count { !it.isRead }

    Scaffold(
        containerColor = ef.bgBase,
        topBar = {
            Column {
                Row(
                    Modifier.fillMaxWidth().background(ef.bgSurface).padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) { Text("←", fontSize = 22.sp, color = ef.textPrimary) }
                    Text("Notifikasi", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold,
                        color = ef.textPrimary, modifier = Modifier.weight(1f))
                    if (unreadCount > 0) {
                        Text(
                            "Tandai semua dibaca",
                            fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Blue600,
                            modifier = Modifier.clickable { }
                        )
                    }
                }
                HorizontalDivider(color = ef.borderSubtle)
            }
        }
    ) { padding ->
        if (notifications.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                EmptyState("🔔", "Belum Ada Notifikasi", "Notifikasi terbaru akan muncul di sini")
            }
        } else {
            LazyColumn(
                Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                if (unreadCount > 0) {
                    item {
                        Text(
                            "Baru ($unreadCount)",
                            fontSize = 11.sp, fontWeight = FontWeight.Bold,
                            color = ef.textMuted, letterSpacing = .8.sp,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                        )
                    }
                    items(notifications.filter { !it.isRead }) { notif ->
                        NotifItem(notif = notif, isUnread = true)
                    }
                    item {
                        Text(
                            "Sebelumnya",
                            fontSize = 11.sp, fontWeight = FontWeight.Bold,
                            color = ef.textMuted, letterSpacing = .8.sp,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                        )
                    }
                }
                items(notifications.filter { it.isRead }) { notif ->
                    NotifItem(notif = notif, isUnread = false)
                }
            }
        }
    }
}

@Composable
private fun NotifItem(notif: AppNotification, isUnread: Boolean) {
    val ef = MaterialTheme.efColors

    val (iconEmoji, iconBg) = when (notif.type) {
        NotificationType.ORDER_UPDATE  -> "📋" to Blue600.copy(.12f)
        NotificationType.CHAT_MESSAGE  -> "💬" to Green500.copy(.12f)
        NotificationType.PAYMENT       -> "💰" to Purple500.copy(.12f)
        NotificationType.RATING        -> "⭐" to Amber500.copy(.12f)
    }

    Row(
        Modifier
            .fillMaxWidth()
            .background(if (isUnread) ef.bgElevated else Color.Transparent)
            .clickable { }
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment     = Alignment.Top
    ) {
        Box(
            Modifier.size(42.dp).clip(ShapeMd).background(iconBg),
            contentAlignment = Alignment.Center
        ) { Text(iconEmoji, fontSize = 18.sp) }

        Column(Modifier.weight(1f)) {
            Text(notif.title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = ef.textPrimary)
            Text(notif.body, fontSize = 12.sp, color = ef.textSecondary,
                modifier = Modifier.padding(top = 2.dp), lineHeight = 18.sp)
            Text(
                "5 menit lalu",
                fontSize = 10.sp, color = ef.textMuted,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (isUnread) {
            Box(
                Modifier.size(8.dp).clip(CircleShape).background(Blue600)
                    .align(Alignment.Top).padding(top = 4.dp)
            )
        }
    }
    HorizontalDivider(
        color = ef.borderSubtle,
        modifier = Modifier.padding(horizontal = 20.dp)
    )
}
