package com.electrofix.ui.screens.customer

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.electrofix.data.LocalAppContainer
import com.electrofix.data.model.*
import com.electrofix.navigation.Routes
import com.electrofix.ui.components.common.*
import com.electrofix.ui.theme.*
import com.electrofix.ui.viewmodel.AuthViewModel
import com.electrofix.ui.viewmodel.OrderViewModel
import com.electrofix.ui.viewmodel.rememberViewModel

@Composable
fun CustomerHomeScreen(
    onOrderClick: (String) -> Unit,
    onChatClick: (String) -> Unit,
    onProfileClick: () -> Unit,
    onNotifClick: () -> Unit,
    onOrdersClick: () -> Unit
) {
    val ef = MaterialTheme.efColors
    val container = LocalAppContainer.current
    val orderViewModel: OrderViewModel = rememberViewModel { OrderViewModel(container.orderRepository) }
    val authViewModel: AuthViewModel = rememberViewModel { AuthViewModel(container.authRepository) }
    var currentRoute by remember { mutableStateOf(Routes.CUSTOMER_HOME) }

    LaunchedEffect(Unit) {
        orderViewModel.loadMyOrders()
        authViewModel.loadMe()
    }

    val allOrders = orderViewModel.myOrders
    val activeOrders = allOrders.filter { it.status !in listOf(OrderStatus.DONE, OrderStatus.CANCELLED, OrderStatus.REJECTED, OrderStatus.PENDING_CONFIRMATION) }
    val recentDone = allOrders.filter { it.status == OrderStatus.DONE }.take(3)
    val displayName = authViewModel.loggedInUser?.name ?: "Pelanggan"
    val avatarInitials = displayName.trim().split(" ").filter { it.isNotBlank() }.take(2).map { it.first().uppercaseChar() }.joinToString("")

    Scaffold(
        containerColor = ef.bgBase,
        bottomBar = {
            EfBottomNav(
                items = listOf(
                    BottomNavItem("Beranda","🏠", Routes.CUSTOMER_HOME),
                    BottomNavItem("Pesanan","📋", Routes.CUSTOMER_ORDERS, badgeCount = 2),
                    BottomNavItem("Chat","💬", "chat", badgeCount = 1),
                    BottomNavItem("Profil","👤", Routes.CUSTOMER_PROFILE)
                ),
                currentRoute = currentRoute,
                onItemClick  = {
                    when (it) {
                        Routes.CUSTOMER_ORDERS  -> onOrdersClick()
                        Routes.CUSTOMER_PROFILE -> onProfileClick()
                        "chat" -> onChatClick(activeOrders.firstOrNull()?.id ?: recentDone.firstOrNull()?.id ?: "")
                        else -> currentRoute = it
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            // Header
            item {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.Top
                ) {
                    Column {
                        Text(getGreeting(), fontSize = 13.sp, color = ef.textSecondary)
                        Text(displayName, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = ef.textPrimary)
                    }
                    Box {
                        EfAvatar(avatarInitials.ifBlank { "?" }, 44.dp)
                        Box(
                            Modifier.size(10.dp).align(Alignment.TopEnd)
                                .clip(CircleShape).background(Red500)
                                .border(2.dp, ef.bgBase, CircleShape)
                        )
                    }
                }
            }

            // Stats row
            item {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatTile("${activeOrders.size}", "Aktif",   Amber400, Modifier.weight(1f))
                    StatTile("${recentDone.size}", "Selesai", Green400, Modifier.weight(1f))
                    StatTile("${allOrders.size}","Total", Blue400,  Modifier.weight(1f))
                }
                Spacer(Modifier.height(16.dp))
            }

            // Quick actions
            item {
                Column(Modifier.padding(horizontal = 20.dp)) {
                    SectionHeader("Aksi Cepat")
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        QuickActionTile("🔔","Notifikasi",    Modifier.weight(1f), onNotifClick)
                        QuickActionTile("📍","Lacak Order",   Modifier.weight(1f)) { onOrdersClick() }
                        QuickActionTile("💬","Chat",          Modifier.weight(1f)) {
                            onChatClick(activeOrders.firstOrNull()?.id ?: recentDone.firstOrNull()?.id ?: "")
                        }
                        QuickActionTile("🧾","Riwayat",       Modifier.weight(1f)) {}
                    }
                    Spacer(Modifier.height(20.dp))
                }
            }

            // Needs confirmation (pengajuan dari teknisi)
            val pendingConfirmation = allOrders.filter { it.status == OrderStatus.PENDING_CONFIRMATION }
            if (pendingConfirmation.isNotEmpty()) {
                item {
                    Column(Modifier.padding(horizontal = 20.dp)) {
                        SectionHeader("⚡ Menunggu Konfirmasi Anda")
                    }
                }
                items(pendingConfirmation, key = { it.id }) { order ->
                    Box(Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                        OrderCard(order = order, onCardClick = { onOrderClick(order.id) })
                    }
                }
            }

            // Active orders
            item {
                Column(Modifier.padding(horizontal = 20.dp)) {
                    SectionHeader("Order Aktif", "Lihat semua", onOrdersClick)
                }
            }
            items(activeOrders) { order ->
                Box(Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                    OrderCard(order = order, onCardClick = { onOrderClick(order.id) })
                }
            }

            // Recently done
            item {
                Column(Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                    Spacer(Modifier.height(12.dp))
                    SectionHeader("Baru Selesai")
                }
            }
            items(recentDone) { order ->
                Box(Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                    OrderCard(order = order, onCardClick = { onOrderClick(order.id) })
                }
            }
        }
    }
}

// ── Reusable sub-components ───────────────────────────────

@Composable
private fun StatTile(value: String, label: String, valueColor: Color, modifier: Modifier) {
    val ef = MaterialTheme.efColors
    Column(
        modifier
            .clip(ShapeMd)
            .background(ef.bgCard)
            .border(1.dp, ef.borderSubtle, ShapeMd)
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold,
            color = valueColor, fontFamily = FontFamily.Monospace)
        Text(label, fontSize = 10.sp, fontWeight = FontWeight.SemiBold,
            color = ef.textMuted, letterSpacing = .5.sp)
    }
}

@Composable
private fun QuickActionTile(emoji: String, label: String, modifier: Modifier, onClick: () -> Unit) {
    val ef = MaterialTheme.efColors
    Column(
        modifier
            .clip(ShapeMd)
            .background(ef.bgCard)
            .border(1.dp, ef.borderSubtle, ShapeMd)
            .clickable { onClick() }
            .padding(14.dp, 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(emoji, fontSize = 22.sp)
        Spacer(Modifier.height(6.dp))
        Text(label, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = ef.textSecondary,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            lineHeight = 12.sp)
    }
}

// ── OrderCard (shared) ────────────────────────────────────

@Composable
fun OrderCard(
    order: OrderCardData,
    onCardClick: () -> Unit
) {
    val ef = MaterialTheme.efColors
    Surface(
        modifier = Modifier.fillMaxWidth().clickable { onCardClick() },
        shape    = ShapeLg,
        color    = ef.bgCard,
        border   = BorderStroke(1.dp, ef.borderSubtle)
    ) {
        Column(Modifier.padding(14.dp, 14.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.Top
            ) {
                Column(Modifier.weight(1f)) {
                    MonoText("#${order.id}")
                    Text(
                        "${order.deviceCategory.emoji} ${order.deviceName}",
                        fontSize = 15.sp, fontWeight = FontWeight.Bold, color = ef.textPrimary,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                    Text(order.complaint, fontSize = 12.sp, color = ef.textSecondary,
                        modifier = Modifier.padding(top = 3.dp), maxLines = 2)
                }
                Spacer(Modifier.width(8.dp))
                EfBadge(order.status)
            }
            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = ef.borderSubtle)
            Spacer(Modifier.height(10.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                MonoText(
                    "Rp ${"%,d".format(order.estimatedPrice)}",
                    color     = ef.textPrimary,
                    fontSize  = 14.sp,
                    fontWeight= FontWeight.Bold
                )
                if (order.status == OrderStatus.DONE) {
                    Text("⭐⭐⭐⭐⭐", fontSize = 13.sp)
                } else {
                    Text(
                        "2 jam lalu", fontSize = 11.sp, color = ef.textMuted,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }
    }
}

// Type alias for OrderCard
typealias OrderCardData = Order
// Tambahkan fungsi ini di luar composable, di bagian atas file
private fun getGreeting(): String {
    val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
    return when {
        hour < 11  -> "Selamat Pagi 🌅"
        hour < 15  -> "Selamat Siang ☀️"
        hour < 18  -> "Selamat Sore 🌤️"
        else       -> "Selamat Malam 🌙"
    }
}