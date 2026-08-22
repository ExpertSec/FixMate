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
import com.electrofix.data.LocalAppContainer
import com.electrofix.data.model.*
import com.electrofix.navigation.Routes
import com.electrofix.ui.components.common.*
import com.electrofix.ui.screens.customer.*
import com.electrofix.ui.theme.*
import com.electrofix.ui.viewmodel.AuthViewModel
import com.electrofix.ui.viewmodel.OrderViewModel
import com.electrofix.ui.viewmodel.rememberViewModel

// ── Technician Home ───────────────────────────────────────

@Composable
fun TechnicianHomeScreen(
    onOrderClick: (String) -> Unit,
    onQueueClick: () -> Unit,
    onNotifClick: () -> Unit,
    onProfileClick: () -> Unit,
    onNewOrderClick: () -> Unit = {},
    onChatClick: (String) -> Unit = {}
) {
    val ef = MaterialTheme.efColors
    val container = LocalAppContainer.current
    val orderViewModel: OrderViewModel = rememberViewModel { OrderViewModel(container.orderRepository) }
    val authViewModel: AuthViewModel = rememberViewModel { AuthViewModel(container.authRepository) }
    var currentRoute by remember { mutableStateOf(Routes.TECH_HOME) }

    LaunchedEffect(Unit) {
        orderViewModel.loadMyOrders()
        authViewModel.loadMe()
    }

    val awaitingConfirmation = orderViewModel.myOrders.filter { it.status == OrderStatus.PENDING_CONFIRMATION }
    val activeOrders = orderViewModel.myOrders.filter {
        it.status !in listOf(OrderStatus.DONE, OrderStatus.CANCELLED, OrderStatus.REJECTED, OrderStatus.PENDING_CONFIRMATION)
    }
    val me = authViewModel.loggedInUser

    Scaffold(
        containerColor = ef.bgBase,
        bottomBar = {
            EfBottomNav(
                items = listOf(
                    BottomNavItem("Beranda","🏠",Routes.TECH_HOME),
                    BottomNavItem("Antrian","📋",Routes.TECH_QUEUE, badgeCount = activeOrders.size),
                    BottomNavItem("Chat","💬","chat"),
                    BottomNavItem("Profil","👤",Routes.TECH_PROFILE)
                ),
                currentRoute = currentRoute,
                onItemClick = {
                    when (it) {
                        Routes.TECH_QUEUE   -> onQueueClick()
                        Routes.TECH_PROFILE -> onProfileClick()
                        "chat" -> onChatClick(activeOrders.firstOrNull()?.id ?: "")
                        else -> currentRoute = it
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick        = onNewOrderClick,
                containerColor = Blue600,
                contentColor   = Color.White,
                shape          = ShapeCircle,
                modifier       = Modifier.size(54.dp)
            ) { Text("+", fontSize = 24.sp, fontWeight = FontWeight.Light) }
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
                                Text("${me?.name ?: "Teknisi"} 🔧", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFF0F6FF))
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
                                Text("⭐ ${me?.rating ?: 0.0} · ${me?.completedOrders ?: 0} servis", fontSize = 11.sp, color = Color(0xFF8BA8CC),
                                    fontFamily = FontFamily.Monospace)
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TechStatTile("${awaitingConfirmation.size}", "Menunggu Konfirmasi", Amber400, Modifier.weight(1f))
                            TechStatTile("${activeOrders.size}", "Antrian Saya",         Blue400,  Modifier.weight(1f))
                            TechStatTile("${me?.completedOrders ?: 0}", "Selesai",   Green400, Modifier.weight(1f))
                        }
                    }
                }
            }

            item {
                Box(Modifier.padding(20.dp)) {
                    EfButton("➕ Ajukan Servis Baru", onNewOrderClick, Modifier.fillMaxWidth())
                }
            }

            // Awaiting confirmation section header
            item {
                Row(
                    Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("⚡ Menunggu Konfirmasi Pelanggan", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ef.textPrimary, modifier = Modifier.weight(1f))
                    Box(
                        Modifier.clip(ShapeCircle)
                            .background(Amber500.copy(.12f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("${awaitingConfirmation.size}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                            color = Amber400, fontFamily = FontFamily.Monospace)
                    }
                }
            }

            if (awaitingConfirmation.isEmpty() && !orderViewModel.isLoading) {
                item {
                    EmptyState(emoji = "📭", title = "Tidak ada pengajuan tertunda", description = "Pengajuan servis yang belum dikonfirmasi pelanggan akan muncul di sini.")
                }
            }

            items(awaitingConfirmation, key = { it.id }) { order ->
                Box(Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                    OrderCard(order = order, onCardClick = { onOrderClick(order.id) })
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

// ── Technician Queue Screen ───────────────────────────────

@Composable
fun TechnicianQueueScreen(
    onOrderClick: (String) -> Unit,
    onBack: () -> Unit
) {
    val ef = MaterialTheme.efColors
    val container = LocalAppContainer.current
    val viewModel: OrderViewModel = rememberViewModel { OrderViewModel(container.orderRepository) }

    LaunchedEffect(Unit) { viewModel.loadMyOrders() }

    val queue = viewModel.myOrders.filter {
        it.status !in listOf(OrderStatus.DONE, OrderStatus.CANCELLED, OrderStatus.REJECTED, OrderStatus.PENDING_CONFIRMATION)
    }
    val activeOrder = queue.firstOrNull { it.status == OrderStatus.IN_PROGRESS }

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
                        Text("${queue.size} Aktif", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Purple500, fontFamily = FontFamily.Monospace)
                    }
                }
                HorizontalDivider(color = ef.borderSubtle)
            }
        }
    ) { padding ->
        if (viewModel.isLoading && queue.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Blue600)
            }
            return@Scaffold
        }
        if (queue.isEmpty()) {
            EmptyState(emoji = "🎉", title = "Antrian kosong", description = "Belum ada pesanan yang kamu tangani.")
            return@Scaffold
        }
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Currently active
            if (activeOrder != null) {
                item {
                    Text("🔧 Sedang Dikerjakan", fontSize = 13.sp, fontWeight = FontWeight.Bold,
                        color = ef.textPrimary, modifier = Modifier.padding(bottom = 8.dp))
                }
                item {
                    Box(
                        Modifier.fillMaxWidth().clip(ShapeLg)
                            .background(Blue600.copy(.08f))
                            .border(1.5.dp, Blue600, ShapeLg)
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    MonoText("#${activeOrder.id}")
                                    Text("${activeOrder.deviceCategory.emoji} ${activeOrder.deviceName}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = ef.textPrimary)
                                    Text(activeOrder.customerName, fontSize = 12.sp, color = ef.textSecondary)
                                }
                                EfBadge(activeOrder.status)
                            }
                            Spacer(Modifier.height(10.dp))
                            HorizontalDivider(color = ef.borderSubtle)
                            Spacer(Modifier.height(10.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                MonoText("Rp ${"%,d".format(activeOrder.estimatedPrice)}", color = ef.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                EfButton("Update Status", { onOrderClick(activeOrder.id) }, variant = ButtonVariant.PRIMARY)
                            }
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
            val rest = queue.filter { it.id != activeOrder?.id }
            itemsIndexed(rest, key = { _, o -> o.id }) { i, order ->
                QueueItem(order = order, queueNumber = i + 1, onOrderClick = { onOrderClick(order.id) })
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
    val container = LocalAppContainer.current
    val viewModel: OrderViewModel = rememberViewModel { OrderViewModel(container.orderRepository) }
    var showStatusSheet by remember { mutableStateOf(false) }
    var finalPriceInput by remember { mutableStateOf("") }
    var showPriceDialog by remember { mutableStateOf(false) }

    LaunchedEffect(orderId) { viewModel.loadOrderDetail(orderId) }
    val order = viewModel.selectedOrder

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
        if (order == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                if (viewModel.isLoading) CircularProgressIndicator(color = Blue600)
                else Text(viewModel.errorMessage ?: "Pesanan tidak ditemukan", color = ef.textSecondary)
            }
            return@Scaffold
        }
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
                            EfAvatar(order.customerName.take(2).uppercase(), 34.dp)
                            Text(order.customerName, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = ef.textPrimary)
                        }
                        EfBadge(order.status)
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
                            if (order.finalPrice > 0) {
                                MonoText("Rp ${"%,d".format(order.finalPrice)}", color = Green400, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            } else {
                                Text(
                                    "Tetapkan harga", color = Blue600, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.clickable { finalPriceInput = ""; showPriceDialog = true }
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))

                if (order.status == OrderStatus.PENDING_CONFIRMATION) {
                    Box(
                        Modifier.fillMaxWidth().clip(ShapeMd).background(Amber500.copy(.10f))
                            .border(1.dp, Amber500.copy(.3f), ShapeMd).padding(14.dp)
                    ) {
                        Text(
                            "⏳ Menunggu konfirmasi ${order.customerName}. Kamu bisa mulai update status setelah pelanggan menerima pengajuan ini.",
                            fontSize = 13.sp, color = ef.textSecondary, lineHeight = 19.sp
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    EfButton("💬 Chat", onChatClick, Modifier.fillMaxWidth(), variant = ButtonVariant.SECONDARY)
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        EfButton("Update Status", { showStatusSheet = true }, Modifier.weight(1f))
                        EfButton("💬 Chat", onChatClick, Modifier.weight(1f), variant = ButtonVariant.SECONDARY)
                    }
                }
                Spacer(Modifier.height(24.dp))
            }

            // Status bottom sheet
            if (showStatusSheet) {
                StatusUpdateSheet(
                    currentStatus = order.status,
                    onStatusSelected = { newStatus ->
                        viewModel.updateStatus(order.id, newStatus)
                        showStatusSheet = false
                    },
                    onDismiss = { showStatusSheet = false }
                )
            }

            // Set final price dialog
            if (showPriceDialog) {
                AlertDialog(
                    onDismissRequest = { showPriceDialog = false },
                    title = { Text("Tetapkan Harga Final") },
                    text = {
                        OutlinedTextField(
                            value = finalPriceInput,
                            onValueChange = { finalPriceInput = it.filter { c -> c.isDigit() } },
                            label = { Text("Harga (Rp)") },
                            singleLine = true
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            finalPriceInput.toLongOrNull()?.let { viewModel.setFinalPrice(order.id, it) }
                            showPriceDialog = false
                        }) { Text("Simpan") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showPriceDialog = false }) { Text("Batal") }
                    }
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
    val container = LocalAppContainer.current
    val viewModel: OrderViewModel = rememberViewModel { OrderViewModel(container.orderRepository) }
    val authViewModel: AuthViewModel = rememberViewModel { AuthViewModel(container.authRepository) }

    LaunchedEffect(Unit) {
        viewModel.loadMyOrders()
        authViewModel.loadMe()
    }

    val done = viewModel.myOrders.filter { it.status == OrderStatus.DONE }
    val totalEarnings = done.sumOf { if (it.finalPrice > 0) it.finalPrice else it.estimatedPrice }
    val me = authViewModel.loggedInUser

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
                        Text("TOTAL PENGHASILAN", fontSize = 11.sp,
                            color = Color(0xFF8BA8CC), fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(bottom = 4.dp))
                        Text("Rp ${"%,d".format(totalEarnings)}", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFF0F6FF), fontFamily = FontFamily.Monospace)
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                            Column { Text("${done.size}", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Green400, fontFamily = FontFamily.Monospace)
                                Text("Selesai", fontSize = 10.sp, color = Color(0xFF8BA8CC)) }
                            Box(Modifier.width(1.dp).height(32.dp).background(Color.White.copy(.1f)))
                            Column { Text("${me?.rating ?: 0.0}", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Amber400, fontFamily = FontFamily.Monospace)
                                Text("Avg. Rating", fontSize = 10.sp, color = Color(0xFF8BA8CC)) }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text("Servis Selesai", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ef.textPrimary, modifier = Modifier.padding(bottom = 8.dp))
            }
            if (done.isEmpty() && !viewModel.isLoading) {
                item { EmptyState(emoji = "🧾", title = "Belum ada riwayat", description = "Servis yang sudah selesai akan muncul di sini.") }
            }
            items(done, key = { it.id }) { order ->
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
    val container = LocalAppContainer.current
    val authViewModel: AuthViewModel = rememberViewModel { AuthViewModel(container.authRepository) }

    LaunchedEffect(Unit) { authViewModel.loadMe() }
    val me = authViewModel.loggedInUser
    val initials = (me?.name ?: "").trim().split(" ").filter { it.isNotBlank() }.take(2).map { it.first().uppercaseChar() }.joinToString("")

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
                    EfAvatar(initials.ifBlank { "?" }, 72.dp, Brush.linearGradient(listOf(Amber500, Color(0xFFD97706))))
                    Box(Modifier.size(26.dp).align(Alignment.BottomEnd).clip(CircleShape).background(Blue600)
                        .border(2.dp, Color(0xFF0D2550), CircleShape).clickable {},
                        contentAlignment = Alignment.Center) { Text("✎", fontSize = 12.sp, color = Color.White) }
                }
                Spacer(Modifier.height(12.dp))
                Box(Modifier.clip(ShapeCircle).background(Amber500.copy(.15f)).padding(horizontal = 12.dp, vertical = 4.dp)) {
                    Text(
                        (me?.specialization ?: "TEKNISI").uppercase(), fontSize = 10.sp, fontWeight = FontWeight.Bold,
                        color = Amber400, letterSpacing = .8.sp, fontFamily = FontFamily.Monospace
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(me?.name ?: "Memuat...", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFF0F6FF))
                Text(me?.email ?: "", fontSize = 13.sp, color = Color(0xFF8BA8CC), modifier = Modifier.padding(top = 4.dp))
                Spacer(Modifier.height(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    TechProfileStat("${me?.completedOrders ?: 0}", "Servis", Color(0xFF8BA8CC)); Box(Modifier.width(1.dp).height(32.dp).background(Color.White.copy(.1f)))
                    TechProfileStat("${me?.rating ?: 0.0}", "Rating", Amber400)
                }
            }
            HorizontalDivider(color = ef.borderSubtle)
            Column(Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                ProfileMenuItem("👤", Blue600.copy(.12f), "Edit Profil") {}
                ProfileMenuToggle("🌙", Purple500.copy(.12f), "Tema Gelap", isDarkTheme, onThemeToggle)
                ProfileMenuItem("🔔", Amber500.copy(.12f), "Notifikasi", trailingSwitch = true) {}
                ProfileMenuItem("🔑", MaterialTheme.efColors.bgElevated, "Ubah Password") {}
                EfDivider(Modifier.padding(vertical = 4.dp))
                ProfileMenuItem("🚪", Red500.copy(.08f), "Keluar", textColor = Red400, onClick = { authViewModel.logout(onLogout) })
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
