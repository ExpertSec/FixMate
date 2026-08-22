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
import com.electrofix.data.LocalAppContainer
import com.electrofix.data.model.*
import com.electrofix.ui.components.common.*
import com.electrofix.ui.theme.*
import com.electrofix.ui.viewmodel.NotificationViewModel
import com.electrofix.ui.viewmodel.rememberViewModel

@Composable
fun NotificationsScreen(
    isCustomer: Boolean,
    onBack: () -> Unit
) {
    val ef = MaterialTheme.efColors
    val container = LocalAppContainer.current
    val viewModel: NotificationViewModel = rememberViewModel { NotificationViewModel(container.notificationRepository) }

    LaunchedEffect(Unit) { viewModel.load() }

    val notifications = viewModel.notifications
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
                            modifier = Modifier.clickable {
                                notifications.filter { !it.isRead }.forEach { viewModel.markRead(it) }
                            }
                        )
                    }
                }
                HorizontalDivider(color = ef.borderSubtle)
            }
        }
    ) { padding ->
        if (viewModel.isLoading && notifications.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Blue600)
            }
        } else if (notifications.isEmpty()) {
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
                    items(notifications.filter { !it.isRead }, key = { it.id }) { notif ->
                        NotifItem(notif = notif, isUnread = true, onClick = { viewModel.markRead(notif) })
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
                items(notifications.filter { it.isRead }, key = { it.id }) { notif ->
                    NotifItem(notif = notif, isUnread = false, onClick = {})
                }
            }
        }
    }
}

@Composable
private fun NotifItem(notif: AppNotification, isUnread: Boolean, onClick: () -> Unit) {
    val ef = MaterialTheme.efColors
    val timeFmt = remember { java.text.SimpleDateFormat("dd MMM, HH:mm", java.util.Locale("id", "ID")) }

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
            .clickable { onClick() }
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
                timeFmt.format(notif.createdAt),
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
