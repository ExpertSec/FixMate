package com.electrofix.ui.screens.technician

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.electrofix.data.model.*
import com.electrofix.navigation.Routes
import com.electrofix.ui.components.common.*
import com.electrofix.ui.screens.customer.*
import com.electrofix.ui.theme.*

// ── Technician Home ───────────────────────────────────────

@Composable
fun TechnicianHomeScreen(
    onOrderClick: (String) -> Unit,
    onQueueClick: () -> Unit,
    onNotifClick: () -> Unit,
    onProfileClick: () -> Unit,
    onChatClick: (String) -> Unit = {}
) {
    val ef = MaterialTheme.efColors
    var currentRoute by remember { mutableStateOf(Routes.TECH_HOME) }

    val incoming = listOf(
        Order("EFX-0095","c2","Anwar M.","","","Samsung Galaxy S23",DeviceCategory.SMARTPHONE,"Baterai cepat habis dan sering restart sendiri secara tiba-tiba",200_000L,status=OrderStatus.PENDING),
        Order("EFX-0094","c3","Rina K.","","","MacBook Air M2",DeviceCategory.LAPTOP,"Keyboard beberapa tombol tidak berfungsi setelah terkena tumpahan",500_000L,status=OrderStatus.PENDING)
    )

    Scaffold(
        containerColor = ef.bgBase,
        bottomBar = {
            EfBottomNav(
                items = listOf(
                    BottomNavItem("Beranda","🏠",Routes.TECH_HOME),
                    BottomNavItem("Antrian","📋",Routes.TECH_QUEUE, badgeCount = 5),
                    BottomNavItem("Chat","💬","chat", badgeCount = 2),
                    BottomNavItem("Profil","👤",Routes.TECH_PROFILE)
                ),
                currentRoute = currentRoute,
                onItemClick = {
                    when (it) {
                        Routes.TECH_QUEUE   -> onQueueClick()
                        Routes.TECH_PROFILE -> onProfileClick()
                        "chat" -> onChatClick(incoming.firstOrNull()?.id ?: "")
                        else -> currentRoute = it
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            // Tech header banner
            item {
                Box(
                    Modifier.fillMaxWidth()
                        .background(Brush.linearGradient(listOf(Color(0xFF0D2550), Color(0xFF1A3668))))
                        .padding(20.dp, 16.dp, 20.dp, 20.dp)
                ) {
                    Column {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment     = Alignment.Top
                        ) {
                            Column {
                                Text("Selamat datang", fontSize = 13.sp, color = Color(0xFF8BA8CC))
                                Text("Budi Teknisi 🔧", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFF0F6FF))
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Box(
                                    Modifier.clip(ShapeCircle)
                                        .background(Amber500.copy(.15f))
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text("TEKNISI", fontSize = 10.sp, fontWeight = FontWeight.Bold,
                                        color = Amber400, letterSpacing = .8.sp,
                                        fontFamily = FontFamily.Monospace)
                                }
                                Spacer(Modifier.height(6.dp))
                                Text("⭐ 4.9 · 127 servis", fontSize = 11.sp, color = Color(0xFF8BA8CC),
                                    fontFamily = FontFamily.Monospace)
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TechStatTile("3", "Permintaan Baru", Amber400, Modifier.weight(1f))
                            TechStatTile("5", "Antrian",         Blue400,  Modifier.weight(1f))
                            TechStatTile("8", "Selesai/Bulan",   Green400, Modifier.weight(1f))
                        }
                    }
                }
            }

            // Incoming section header
            item {
                Row(
                    Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("⚡ Permintaan Masuk", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ef.textPrimary, modifier = Modifier.weight(1f))
                    Box(
                        Modifier.clip(ShapeCircle)
                            .background(Amber500.copy(.12f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("3 Baru", fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                            color = Amber400, fontFamily = FontFamily.Monospace)
                    }
                }
            }

            // Incoming cards
            items(incoming) { order ->
                Box(Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                    IncomingRequestCard(
                        order    = order,
                        onAccept = { onOrderClick(order.id) },
                        onReject = {}
                    )
                }
            }
            item { Spacer(Modifier.height(20.dp)) }
        }
    }
}

@Composable
private fun TechStatTile(value: String, label: String, valueColor: Color, modifier: Modifier) {
    Column(
        modifier
            .clip(ShapeMd)
            .background(Color.White.copy(.06f))
            .border(1.dp, Color.White.copy(.08f), ShapeMd)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold,
            color = valueColor, fontFamily = FontFamily.Monospace)
        Text(label, fontSize = 9.sp, fontWeight = FontWeight.Medium,
            color = Color(0xFF8BA8CC), textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            lineHeight = 12.sp)
    }
}

@Composable
fun IncomingRequestCard(
    order: Order,
    onAccept: () -> Unit,
    onReject: () -> Unit
) {
    val ef = MaterialTheme.efColors
    Box(
        Modifier.fillMaxWidth().clip(ShapeLg)
            .background(ef.bgCard)
            .border(1.dp, ef.borderSubtle, ShapeLg)
    ) {
        // Left accent bar
        Box(Modifier.width(3.dp).fillMaxHeight().align(Alignment.CenterStart).background(Amber400))
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 14.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.Top
            ) {
                Column(Modifier.weight(1f)) {
                    MonoText("#${order.id}")
                    Text("${order.deviceCategory.emoji} ${order.deviceName}", fontSize = 15.sp, fontWeight = FontWeight.Bold,
                        color = ef.textPrimary, modifier = Modifier.padding(top = 2.dp))
                    Text("${order.customerName} · 5 menit lalu", fontSize = 12.sp, color = ef.textSecondary, modifier = Modifier.padding(top = 2.dp))
                }
                MonoText("Rp ${"%,d".format(order.estimatedPrice)}", color = ef.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            // Complaint box
            Box(
                Modifier.fillMaxWidth().clip(ShapeSm).background(ef.bgElevated).padding(10.dp, 10.dp)
            ) {
                Text("\"${order.complaint}...\"", fontSize = 13.sp, color = ef.textSecondary, lineHeight = 19.sp, maxLines = 2)
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EfButton("✕ Tolak",  onReject, Modifier.weight(1f), variant = ButtonVariant.DANGER)
                EfButton("✓ Terima Servis", onAccept, Modifier.weight(2f))
            }
        }
    }
}

// ── Technician Queue Screen ───────────────────────────────

@Composable
fun TechnicianQueueScreen(
    onOrderClick: (String) -> Unit,
    onBack: () -> Unit
) {
    val ef = MaterialTheme.efColors
    val queue = listOf(
        Order("EFX-0091","c1","Anwar M.","t1","Budi T.","iPhone 13 Pro",DeviceCategory.SMARTPHONE,"Layar retak",350_000L,status=OrderStatus.IN_PROGRESS),
        Order("EFX-0088","c1","Anwar M.","t1","Budi T.","Laptop Asus ROG",DeviceCategory.LAPTOP,"Overheating",180_000L,status=OrderStatus.IN_QUEUE),
        Order("EFX-0087","c4","Deni S.","t1","Budi T.","PS5 DualSense",DeviceCategory.CONSOLE,"Stick drift",95_000L,status=OrderStatus.IN_QUEUE),
        Order("EFX-0086","c5","Sari W.","t1","Budi T.","Speaker JBL",DeviceCategory.AUDIO,"Tidak ada suara",70_000L,status=OrderStatus.IN_QUEUE),
        Order("EFX-0084","c6","Tono H.","t1","Budi T.","Samsung Watch",DeviceCategory.SMARTWATCH,"Layar blank",150_000L,status=OrderStatus.IN_QUEUE)
    )

    Scaffold(
        containerColor = ef.bgBase,
        topBar = {
            Column {
                Row(
                    Modifier.fillMaxWidth().background(ef.bgSurface).padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) { Text("←", fontSize = 22.sp, color = ef.textPrimary) }
                    Column(Modifier.weight(1f)) {
                        Text("Antrian Servis", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = ef.textPrimary)
                        Text("${queue.size} perangkat menunggu", fontSize = 12.sp, color = ef.textSecondary)
                    }
                    Box(Modifier.clip(ShapeCircle).background(Purple500.copy(.12f)).padding(horizontal = 10.dp, vertical = 4.dp)) {
                        Text("5 Aktif", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Purple500, fontFamily = FontFamily.Monospace)
                    }
                }
                HorizontalDivider(color = ef.borderSubtle)
            }
        }
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Currently active
            item {
                Text("🔧 Sedang Dikerjakan", fontSize = 13.sp, fontWeight = FontWeight.Bold,
                    color = ef.textPrimary, modifier = Modifier.padding(bottom = 8.dp))
            }
            item {
                val active = queue.first { it.status == OrderStatus.IN_PROGRESS }
                Box(
                    Modifier.fillMaxWidth().clip(ShapeLg)
                        .background(Blue600.copy(.08f))
                        .border(1.5.dp, Blue600, ShapeLg)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                MonoText("#${active.id}")
                                Text("${active.deviceCategory.emoji} ${active.deviceName}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = ef.textPrimary)
                                Text("${active.customerName} · 2j 15m pengerjaan", fontSize = 12.sp, color = ef.textSecondary)
                            }
                            EfBadge(active.status)
                        }
                        Spacer(Modifier.height(10.dp))
                        HorizontalDivider(color = ef.borderSubtle)
                        Spacer(Modifier.height(10.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            MonoText("Rp ${"%,d".format(active.estimatedPrice)}", color = ef.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            EfButton("Update Status", { onOrderClick(active.id) }, variant = ButtonVariant.PRIMARY)
                        }
                    }
                }
            }

            // Queue
            item {
                Spacer(Modifier.height(8.dp))
                Text("📋 Antrian Berikutnya", fontSize = 13.sp, fontWeight = FontWeight.Bold,
                    color = ef.textPrimary, modifier = Modifier.padding(bottom = 8.dp))
            }
            itemsIndexed(queue.filter { it.status == OrderStatus.IN_QUEUE }) { i, order ->
                QueueItem(order = order, queueNumber = i + 2, onOrderClick = { onOrderClick(order.id) })
            }
        }
    }
}

@Composable
private fun QueueItem(order: Order, queueNumber: Int, onOrderClick: () -> Unit) {
    val ef = MaterialTheme.efColors
    Row(
        Modifier.fillMaxWidth().clip(ShapeLg).background(ef.bgCard)
            .border(1.dp, ef.borderSubtle, ShapeLg).clickable { onOrderClick() }.padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            Modifier.size(32.dp).clip(ShapeSm).background(Blue600.copy(.12f)),
            contentAlignment = Alignment.Center
        ) { Text("$queueNumber", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Blue600, fontFamily = FontFamily.Monospace) }
        Column(Modifier.weight(1f)) {
            Text("${order.deviceCategory.emoji} ${order.deviceName}", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = ef.textPrimary)
            Text("${order.customerName} · ${order.complaint}", fontSize = 12.sp, color = ef.textSecondary, maxLines = 1)
        }
        MonoText("Rp ${"%,d".format(order.estimatedPrice)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ef.textPrimary)
        Text("›", fontSize = 18.sp, color = ef.textMuted)
    }
}

// ── Technician Order Detail ───────────────────────────────

@Composable
fun TechnicianOrderDetailScreen(
    orderId: String,
    onChatClick: () -> Unit,
    onBack: () -> Unit
) {
    val ef = MaterialTheme.efColors
    var showStatusSheet by remember { mutableStateOf(false) }
    var currentStatus  by remember { mutableStateOf(OrderStatus.IN_PROGRESS) }

    val order = Order(
        id = orderId, deviceName = "iPhone 13 Pro",
        deviceCategory = DeviceCategory.SMARTPHONE,
        complaint = "Layar retak, touch tidak responsif di bagian bawah layar",
        estimatedPrice = 350_000L, customerName = "Anwar Murtado", status = currentStatus
    )

    Scaffold(
        containerColor = ef.bgBase,
        topBar = {
            EfTopBar(
                title      = "Detail Servis",
                onBack     = onBack,
                actionText = "💬 Chat",
                onAction   = onChatClick
            )
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)
            ) {
                // Order info card
                EfCard {
                    MonoText("#${order.id}")
                    Text("${order.deviceCategory.emoji} ${order.deviceName}",
                        fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = ef.textPrimary,
                        modifier = Modifier.padding(top = 4.dp))
                    Text("\"${order.complaint}\"",
                        fontSize = 13.sp, color = ef.textSecondary,
                        modifier = Modifier.padding(top = 8.dp)
                            .clip(ShapeSm).background(ef.bgElevated).padding(10.dp),
                        lineHeight = 19.sp)
                    Spacer(Modifier.height(12.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment     = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            EfAvatar("AM", 34.dp)
                            Text(order.customerName, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = ef.textPrimary)
                        }
                        EfBadge(currentStatus)
                    }
                }
                Spacer(Modifier.height(14.dp))

                // Pricing
                EfCard {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column { Text("Estimasi Harga", fontSize = 12.sp, color = ef.textSecondary)
                            MonoText("Rp ${"%,d".format(order.estimatedPrice)}", color = ef.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold) }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Harga Final", fontSize = 12.sp, color = ef.textSecondary)
                            MonoText("Belum ditentukan", color = ef.textMuted, fontSize = 13.sp)
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    EfButton("Update Status", { showStatusSheet = true }, Modifier.weight(1f))
                    EfButton("💬 Chat", onChatClick, Modifier.weight(1f), variant = ButtonVariant.SECONDARY)
                }
                Spacer(Modifier.height(24.dp))
            }

            // Status bottom sheet
            if (showStatusSheet) {
                StatusUpdateSheet(
                    currentStatus = currentStatus,
                    onStatusSelected = { currentStatus = it; showStatusSheet = false },
                    onDismiss = { showStatusSheet = false }
                )
            }
        }
    }
}

@Composable
private fun StatusUpdateSheet(
    currentStatus: OrderStatus,
    onStatusSelected: (OrderStatus) -> Unit,
    onDismiss: () -> Unit
) {
    val ef = MaterialTheme.efColors
    val options = listOf(
        Triple(OrderStatus.RECEIVED,      "📥", "Barang Diterima"   to "Perangkat sudah di tangan teknisi"),
        Triple(OrderStatus.IN_QUEUE,      "📋", "Dalam Antrian"     to "Menunggu giliran pengerjaan"),
        Triple(OrderStatus.IN_PROGRESS,   "⚙️", "Sedang Dikerjakan" to "Proses perbaikan dimulai"),
        Triple(OrderStatus.QUALITY_CHECK, "🔍", "Quality Check"     to "Verifikasi hasil perbaikan"),
        Triple(OrderStatus.DONE,          "✅", "Selesai"           to "Perbaikan berhasil, siap dikembalikan")
    )

    Box(
        Modifier.fillMaxSize().background(Color.Black.copy(.55f)).clickable { onDismiss() },
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .clip(androidx.compose.foundation.shape.RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(ef.bgSurface)
                .padding(20.dp)
                .clickable {} // prevent dismiss on sheet tap
        ) {
            Box(Modifier.width(40.dp).height(4.dp).clip(ShapeCircle).background(ef.borderColor).align(Alignment.CenterHorizontally))
            Spacer(Modifier.height(16.dp))
            Text("Update Status Servis", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = ef.textPrimary, modifier = Modifier.padding(bottom = 16.dp))
            options.forEach { (status, emoji, labelPair) ->
                val (title, desc) = labelPair
                val isSelected = status == currentStatus
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 5.dp)
                        .clip(ShapeMd)
                        .background(if (isSelected) Blue600.copy(.08f) else ef.bgElevated)
                        .border(if (isSelected) 1.5.dp else 1.dp, if (isSelected) Blue600 else Color.Transparent, ShapeMd)
                        .clickable { onStatusSelected(status) }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(emoji, fontSize = 20.sp)
                    Column(Modifier.weight(1f)) {
                        Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = ef.textPrimary)
                        Text(desc,  fontSize = 12.sp, color = ef.textSecondary, modifier = Modifier.padding(top = 2.dp))
                    }
                    if (isSelected) Text("✓", fontSize = 18.sp, color = Blue600, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(14.dp))
            EfButton("Simpan Status", { onStatusSelected(currentStatus) }, Modifier.fillMaxWidth())
            Spacer(Modifier.height(16.dp))
        }
    }
}

// ── Technician History ────────────────────────────────────

@Composable
fun TechnicianHistoryScreen(onBack: () -> Unit) {
    val ef = MaterialTheme.efColors
    val done = listOf(
        Order("EFX-0085","c4","Deni S.","t1","Budi T.","PS5 DualSense",DeviceCategory.CONSOLE,"Stick drift",95_000L,status=OrderStatus.DONE),
        Order("EFX-0082","c3","Rina K.","t1","Budi T.","Kamera Canon EOS",DeviceCategory.CAMERA,"Shutter macet",450_000L,status=OrderStatus.DONE)
    )

    Scaffold(
        containerColor = ef.bgBase,
        topBar = { EfTopBar("Riwayat Servis", onBack = onBack) }
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Earnings card
            item {
                Box(
                    Modifier.fillMaxWidth().clip(ShapeXl)
                        .background(Brush.linearGradient(listOf(Color(0xFF1A3A6A), Color(0xFF0D2A50))))
                        .padding(20.dp)
                ) {
                    Column {
                        Text("TOTAL PENGHASILAN BULAN INI", fontSize = 11.sp,
                            color = Color(0xFF8BA8CC), fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(bottom = 4.dp))
                        Text("Rp 2.450.000", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFF0F6FF), fontFamily = FontFamily.Monospace)
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                            Column { Text("8", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Green400, fontFamily = FontFamily.Monospace)
                                Text("Selesai", fontSize = 10.sp, color = Color(0xFF8BA8CC)) }
                            Box(Modifier.width(1.dp).height(32.dp).background(Color.White.copy(.1f)))
                            Column { Text("4.9", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Amber400, fontFamily = FontFamily.Monospace)
                                Text("Avg. Rating", fontSize = 10.sp, color = Color(0xFF8BA8CC)) }
                            Box(Modifier.width(1.dp).height(32.dp).background(Color.White.copy(.1f)))
                            Column { Text("1.8j", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Blue400, fontFamily = FontFamily.Monospace)
                                Text("Avg. Waktu", fontSize = 10.sp, color = Color(0xFF8BA8CC)) }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text("Servis Selesai", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ef.textPrimary, modifier = Modifier.padding(bottom = 8.dp))
            }
            items(done) { order ->
                OrderCard(order = order, onCardClick = {})
            }
        }
    }
}

// ── Technician Profile ────────────────────────────────────

@Composable
fun TechnicianProfileScreen(
    isDarkTheme: Boolean,
    onThemeToggle: () -> Unit,
    onLogout: () -> Unit,
    onBack: () -> Unit
) {
    val ef = MaterialTheme.efColors
    Scaffold(
        containerColor = ef.bgBase,
        topBar = { EfTopBar("Profil Teknisi", onBack = onBack) }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())
        ) {
            // Hero
            Column(
                Modifier.fillMaxWidth()
                    .background(Brush.linearGradient(listOf(Color(0xFF0D2550), Color(0xFF1A3668))))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box {
                    EfAvatar("BT", 72.dp, Brush.linearGradient(listOf(Amber500, Color(0xFFD97706))))
                    Box(Modifier.size(26.dp).align(Alignment.BottomEnd).clip(CircleShape).background(Blue600)
                        .border(2.dp, Color(0xFF0D2550), CircleShape).clickable {},
                        contentAlignment = Alignment.Center) { Text("✎", fontSize = 12.sp, color = Color.White) }
                }
                Spacer(Modifier.height(12.dp))
                Box(Modifier.clip(ShapeCircle).background(Amber500.copy(.15f)).padding(horizontal = 12.dp, vertical = 4.dp)) {
                    Text("TEKNISI SENIOR", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Amber400, letterSpacing = .8.sp, fontFamily = FontFamily.Monospace)
                }
                Spacer(Modifier.height(8.dp))
                Text("Budi Teknisi", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFF0F6FF))
                Text("budi.teknisi@electrofix.id", fontSize = 13.sp, color = Color(0xFF8BA8CC), modifier = Modifier.padding(top = 4.dp))
                Spacer(Modifier.height(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    TechProfileStat("127", "Servis", Color(0xFF8BA8CC)); Box(Modifier.width(1.dp).height(32.dp).background(Color.White.copy(.1f)))
                    TechProfileStat("4.9", "Rating", Amber400); Box(Modifier.width(1.dp).height(32.dp).background(Color.White.copy(.1f)))
                    TechProfileStat("98%", "Success", Green400)
                }
            }
            HorizontalDivider(color = ef.borderSubtle)
            Column(Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                ProfileMenuItem("👤", Blue600.copy(.12f), "Edit Profil") {}
                ProfileMenuToggle("🌙", Purple500.copy(.12f), "Tema Gelap", isDarkTheme, onThemeToggle)
                ProfileMenuItem("🔔", Amber500.copy(.12f), "Notifikasi", trailingSwitch = true) {}
                ProfileMenuItem("🔑", MaterialTheme.efColors.bgElevated, "Ubah Password") {}
                EfDivider(Modifier.padding(vertical = 4.dp))
                ProfileMenuItem("🚪", Red500.copy(.08f), "Keluar", textColor = Red400, onClick = onLogout)
            }
        }
    }
}

@Composable
private fun TechProfileStat(value: String, label: String, valueColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = valueColor, fontFamily = FontFamily.Monospace)
        Text(label, fontSize = 10.sp, fontWeight = FontWeight.Medium, color = Color(0xFF8BA8CC), letterSpacing = .5.sp)
    }
}
