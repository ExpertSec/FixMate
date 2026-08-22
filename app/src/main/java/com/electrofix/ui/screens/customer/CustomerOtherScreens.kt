package com.electrofix.ui.screens.customer

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.electrofix.data.LocalAppContainer
import com.electrofix.data.model.*
import com.electrofix.ui.components.common.*
import com.electrofix.ui.theme.*
import com.electrofix.ui.viewmodel.AuthViewModel
import com.electrofix.ui.viewmodel.OrderViewModel
import com.electrofix.ui.viewmodel.rememberViewModel
import kotlinx.coroutines.launch

// ── Rating Screen ─────────────────────────────────────────

@Composable
fun CustomerRatingScreen(
    orderId: String,
    onDone: () -> Unit,
    onBack: () -> Unit
) {
    val ef = MaterialTheme.efColors
    val container = LocalAppContainer.current
    val orderViewModel: OrderViewModel = rememberViewModel { OrderViewModel(container.orderRepository) }
    val scope = rememberCoroutineScope()
    var rating    by remember { mutableStateOf(5) }
    var review    by remember { mutableStateOf("") }
    var imageUris by remember { mutableStateOf(listOf<String>()) }
    var isSubmitting by remember { mutableStateOf(false) }
    var submitError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(orderId) { orderViewModel.loadOrderDetail(orderId) }
    val order = orderViewModel.selectedOrder

    val ratingLabel = when (rating) {
        1 -> "Sangat Buruk 😞"
        2 -> "Kurang Baik 😕"
        3 -> "Cukup 😐"
        4 -> "Baik 😊"
        5 -> "Luar Biasa! 🌟"
        else -> ""
    }

    Scaffold(
        containerColor = ef.bgBase,
        topBar = { EfTopBar("Beri Ulasan", onBack = onBack) },
        bottomBar = {
            Surface(color = ef.bgSurface, border = BorderStroke(1.dp, ef.borderSubtle)) {
                Column(Modifier.padding(20.dp, 12.dp, 20.dp, 28.dp)) {
                    if (submitError != null) {
                        Text(submitError ?: "", color = Red400, fontSize = 12.sp, modifier = Modifier.padding(bottom = 8.dp))
                    }
                    EfButton(
                        text = if (isSubmitting) "Mengirim..." else "Kirim Ulasan ⭐",
                        onClick = {
                            isSubmitting = true; submitError = null
                            scope.launch {
                                when (val result = container.ratingRepository.createRating(orderId, rating, review, imageUris)) {
                                    is com.electrofix.data.repository.ApiResult.Success -> onDone()
                                    is com.electrofix.data.repository.ApiResult.Error -> submitError = result.message
                                }
                                isSubmitting = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isSubmitting
                    )
                }
            }
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            // Success banner
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(ShapeLg)
                    .background(Green500.copy(.10f))
                    .border(1.dp, Green500.copy(.20f), ShapeLg)
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🎉", fontSize = 24.sp)
                Column {
                    Text("Servis Selesai!", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Green400)
                    Text("Perangkat Anda sudah siap diambil", fontSize = 12.sp, color = ef.textSecondary)
                }
            }

            Spacer(Modifier.height(16.dp))

            // Technician card
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(ShapeXl)
                    .background(ef.bgCard)
                    .border(1.dp, ef.borderSubtle, ShapeXl)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    Modifier.size(72.dp).clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Blue600, Color(0xFF1D4ED8)))),
                    contentAlignment = Alignment.Center
                ) { Text("🔧", fontSize = 32.sp) }
                Spacer(Modifier.height(12.dp))
                Text(order?.technicianName?.ifBlank { "Teknisi" } ?: "Teknisi", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ef.textPrimary)
                Text("${order?.deviceName ?: ""} · Rp ${"%,d".format(order?.finalPrice ?: order?.estimatedPrice ?: 0)}", fontSize = 13.sp, color = ef.textSecondary, modifier = Modifier.padding(top = 4.dp))
                EfDivider(Modifier.padding(vertical = 14.dp))
                Text("Bagaimana pengalaman Anda?", fontSize = 13.sp, color = ef.textSecondary)
                Spacer(Modifier.height(12.dp))
                StarRating(rating = rating, onRatingChange = { rating = it }, size = 36.dp)
                Spacer(Modifier.height(8.dp))
                Text(ratingLabel, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Amber400)
            }

            Spacer(Modifier.height(16.dp))

            // Review text
            Column {
                Text("ULASAN ANDA", style = MaterialTheme.typography.labelMedium, color = ef.textSecondary, modifier = Modifier.padding(bottom = 6.dp))
                OutlinedTextField(
                    value = review, onValueChange = { review = it },
                    placeholder = { Text("Ceritakan pengalaman servis Anda...", color = ef.textMuted, fontSize = 14.sp) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 100.dp),
                    shape = ShapeMd, minLines = 4,
                    textStyle = LocalTextStyle.current.copy(color = ef.textPrimary, fontSize = 14.sp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Blue600, unfocusedBorderColor = ef.borderSubtle,
                        focusedContainerColor = ef.bgInput, unfocusedContainerColor = ef.bgInput, cursorColor = Blue600
                    )
                )
            }
            Spacer(Modifier.height(14.dp))

            // Photo upload
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("FOTO HASIL SERVIS", style = MaterialTheme.typography.labelMedium, color = ef.textSecondary)
                Spacer(Modifier.width(6.dp))
                Text("(opsional)", fontSize = 11.sp, color = ef.textMuted)
            }
            Spacer(Modifier.height(8.dp))
            PhotoUploadRow(imageUris = imageUris, onAddClick = {}, onRemove = { idx ->
                imageUris = imageUris.toMutableList().also { it.removeAt(idx) }
            })
            Spacer(Modifier.height(24.dp))
        }
    }
}

// ── Orders List Screen ────────────────────────────────────

@Composable
fun CustomerOrdersScreen(
    onOrderClick: (String) -> Unit,
    onBack: () -> Unit
) {
    val ef = MaterialTheme.efColors
    val container = LocalAppContainer.current
    val orderViewModel: OrderViewModel = rememberViewModel { OrderViewModel(container.orderRepository) }
    val tabs = listOf("Semua", "Aktif", "Selesai", "Ditolak")
    var selectedTab by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) { orderViewModel.loadMyOrders() }

    val allOrders = orderViewModel.myOrders
    val filteredOrders = when (selectedTab) {
        1 -> allOrders.filter { it.status !in listOf(OrderStatus.DONE, OrderStatus.CANCELLED, OrderStatus.REJECTED) }
        2 -> allOrders.filter { it.status == OrderStatus.DONE }
        3 -> allOrders.filter { it.status in listOf(OrderStatus.REJECTED, OrderStatus.CANCELLED) }
        else -> allOrders
    }

    Scaffold(
        containerColor = ef.bgBase,
        topBar = { EfTopBar("Pesanan Saya", onBack = onBack) }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            // Tab row
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor   = ef.bgSurface,
                contentColor     = Blue600,
                edgePadding      = 16.dp,
                indicator        = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = Blue600
                    )
                }
            ) {
                tabs.forEachIndexed { i, tab ->
                    Tab(
                        selected = selectedTab == i,
                        onClick  = { selectedTab = i },
                        text     = {
                            Text(tab, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                                color = if (selectedTab == i) Blue600 else ef.textMuted)
                        }
                    )
                }
            }
            HorizontalDivider(color = ef.borderSubtle)

            if (orderViewModel.isLoading && allOrders.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Blue600)
                }
            } else if (filteredOrders.isEmpty()) {
                EmptyState(emoji = "📋", title = "Belum ada pesanan", description = "Pesanan servis Anda akan muncul di sini.")
            } else {
                LazyColumn(
                    contentPadding      = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredOrders, key = { it.id }) { order ->
                        OrderCard(order = order, onCardClick = { onOrderClick(order.id) })
                    }
                }
            }
        }
    }
}

// ── Customer Profile Screen ───────────────────────────────

@Composable
fun CustomerProfileScreen(
    isDarkTheme: Boolean,
    onThemeToggle: () -> Unit,
    onPaymentClick: () -> Unit,
    onLogout: () -> Unit,
    onBack: () -> Unit
) {
    val ef = MaterialTheme.efColors
    val container = LocalAppContainer.current
    val authViewModel: AuthViewModel = rememberViewModel { AuthViewModel(container.authRepository) }
    val orderViewModel: OrderViewModel = rememberViewModel { OrderViewModel(container.orderRepository) }

    LaunchedEffect(Unit) {
        authViewModel.loadMe()
        orderViewModel.loadMyOrders()
    }

    val user = authViewModel.loggedInUser
    val doneCount = orderViewModel.myOrders.count { it.status == OrderStatus.DONE }
    val initials = (user?.name ?: "").trim().split(" ").filter { it.isNotBlank() }.take(2).map { it.first().uppercaseChar() }.joinToString().replace(", ", "")

    Scaffold(
        containerColor = ef.bgBase,
        topBar = { EfTopBar("Profil", onBack = onBack) }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // Hero
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(ef.bgSurface, ef.bgElevated)))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box {
                    EfAvatar(
                        initials.ifBlank { "?" }, 72.dp,
                        Brush.linearGradient(listOf(Blue600, Color(0xFF1D4ED8)))
                    )
                    Box(
                        Modifier
                            .size(26.dp).align(Alignment.BottomEnd)
                            .clip(CircleShape).background(Blue600)
                            .border(2.dp, ef.bgBase, CircleShape)
                            .clickable { },
                        contentAlignment = Alignment.Center
                    ) { Text("✎", fontSize = 12.sp, color = Color.White) }
                }
                Spacer(Modifier.height(12.dp))
                Text(user?.name ?: "Memuat...", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = ef.textPrimary)
                Text(user?.email ?: "", fontSize = 13.sp, color = ef.textSecondary, modifier = Modifier.padding(top = 4.dp))
                Spacer(Modifier.height(16.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ProfileStat("${orderViewModel.myOrders.size}", "Pesanan")
                    Box(Modifier.width(1.dp).height(32.dp).background(ef.borderSubtle))
                    ProfileStat("$doneCount", "Selesai")
                }
            }
            EfDivider()

            // Menu items
            Column(Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                ProfileMenuItem("👤", Blue600.copy(.12f), "Edit Profil", user?.name ?: "") {}
                ProfileMenuItem("💳", Green500.copy(.12f), "Metode Pembayaran", "Midtrans", onClick = onPaymentClick)
                ProfileMenuItem("🔔", Amber500.copy(.12f), "Notifikasi", trailingSwitch = true) {}
                ProfileMenuToggle("🌙", Purple500.copy(.12f), "Tema Gelap", isDarkTheme, onThemeToggle)
                ProfileMenuItem("🔑", ef.bgElevated, "Ubah Password") {}
                EfDivider(Modifier.padding(vertical = 4.dp))
                ProfileMenuItem("🚪", Red500.copy(.08f), "Keluar", textColor = Red400, onClick = { authViewModel.logout(onLogout) })
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun ProfileStat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.efColors.textPrimary,
            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
        Text(label, fontSize = 10.sp, fontWeight = FontWeight.Medium,
            color = MaterialTheme.efColors.textMuted, letterSpacing = .5.sp)
    }
}

@Composable
fun ProfileMenuItem(
    emoji: String, iconBg: Color, label: String,
    value: String = "", textColor: Color = MaterialTheme.efColors.textPrimary,
    trailingSwitch: Boolean = false, onClick: () -> Unit
) {
    val ef = MaterialTheme.efColors
    Row(
        Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(Modifier.size(38.dp).clip(ShapeSm).background(iconBg), contentAlignment = Alignment.Center) {
            Text(emoji, fontSize = 18.sp)
        }
        Text(label, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = textColor, modifier = Modifier.weight(1f))
        if (trailingSwitch) {
            var checked by remember { mutableStateOf(true) }
            Switch(checked = checked, onCheckedChange = { checked = it },
                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Blue600))
        } else {
            if (value.isNotEmpty()) Text(value, fontSize = 13.sp, color = ef.textMuted)
            Text("›", fontSize = 20.sp, color = ef.textMuted)
        }
    }
    EfDivider()
}

@Composable
fun ProfileMenuToggle(emoji: String, iconBg: Color, label: String, checked: Boolean, onToggle: () -> Unit) {
    val ef = MaterialTheme.efColors
    Row(
        Modifier
            .fillMaxWidth()
            .clickable { onToggle() }
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(Modifier.size(38.dp).clip(ShapeSm).background(iconBg), contentAlignment = Alignment.Center) {
            Text(emoji, fontSize = 18.sp)
        }
        Text(label, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = ef.textPrimary, modifier = Modifier.weight(1f))
        Switch(
            checked = checked, onCheckedChange = { onToggle() },
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Blue600)
        )
    }
    EfDivider()
}

// ── Payment Methods Screen ────────────────────────────────

@Composable
fun CustomerPaymentMethodsScreen(onBack: () -> Unit) {
    val ef = MaterialTheme.efColors
    var selected by remember { mutableStateOf(PaymentMethod.MIDTRANS_BANK_TRANSFER) }

    Scaffold(
        containerColor = ef.bgBase,
        topBar = { EfTopBar("Metode Pembayaran", onBack = onBack) }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(20.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            Text("Pilih metode pembayaran default", fontSize = 13.sp, color = ef.textSecondary,
                modifier = Modifier.padding(bottom = 16.dp))
            PaymentMethodList(selected = selected, onSelect = { selected = it })
        }
    }
}

@Composable
private fun PaymentMethodList(selected: PaymentMethod, onSelect: (PaymentMethod) -> Unit) {
    val ef = MaterialTheme.efColors
    val options = listOf(
        Triple(PaymentMethod.MIDTRANS_BANK_TRANSFER, "🏦", "Transfer Bank" to "Virtual account semua bank"),
        Triple(PaymentMethod.MIDTRANS_GOPAY, "🟢", "GoPay" to "Bayar via aplikasi Gojek"),
        Triple(PaymentMethod.MIDTRANS_OVO, "🟣", "OVO" to "Bayar via aplikasi OVO"),
        Triple(PaymentMethod.MIDTRANS_DANA, "🔵", "DANA" to "Bayar via aplikasi DANA"),
        Triple(PaymentMethod.MIDTRANS_QRIS, "🔳", "QRIS" to "Scan QR, semua e-wallet & bank")
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        options.forEach { (method, emoji, texts) ->
            val (title, subtitle) = texts
            val isSelected = method == selected
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(ShapeMd)
                    .background(if (isSelected) Blue600.copy(.08f) else ef.bgCard)
                    .border(if (isSelected) 1.5.dp else 1.dp, if (isSelected) Blue600 else ef.borderSubtle, ShapeMd)
                    .clickable { onSelect(method) }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    Modifier.size(40.dp).clip(ShapeMd).background(ef.bgElevated),
                    contentAlignment = Alignment.Center
                ) { Text(emoji, fontSize = 18.sp) }

                Column(Modifier.weight(1f)) {
                    Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = ef.textPrimary)
                    Text(subtitle, fontSize = 12.sp, color = ef.textSecondary, modifier = Modifier.padding(top = 2.dp))
                }

                Box(
                    Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) Blue600 else Color.Transparent)
                        .border(1.5.dp, if (isSelected) Blue600 else ef.borderSubtle, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) Text("✓", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
