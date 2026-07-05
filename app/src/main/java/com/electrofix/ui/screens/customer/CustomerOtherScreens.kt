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
import com.electrofix.data.model.*
import com.electrofix.ui.components.common.*
import com.electrofix.ui.theme.*

// ── Rating Screen ─────────────────────────────────────────

@Composable
fun CustomerRatingScreen(
    orderId: String,
    onDone: () -> Unit,
    onBack: () -> Unit
) {
    val ef = MaterialTheme.efColors
    var rating    by remember { mutableStateOf(5) }
    var review    by remember { mutableStateOf("") }
    var imageUris by remember { mutableStateOf(listOf<String>()) }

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
                    EfButton("Kirim Ulasan ⭐", onDone, Modifier.fillMaxWidth())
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
                Text("Budi Teknisi", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ef.textPrimary)
                Text("Teknisi Senior · 127 servis selesai", fontSize = 13.sp, color = ef.textSecondary, modifier = Modifier.padding(top = 4.dp))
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
    val tabs = listOf("Semua", "Aktif", "Selesai", "Ditolak")
    var selectedTab by remember { mutableStateOf(0) }

    val allOrders = listOf(
        Order("EFX-0091","c1","Anwar M.","t1","Budi T.","iPhone 13 Pro",DeviceCategory.SMARTPHONE,"Layar retak",350_000L,status=OrderStatus.IN_PROGRESS),
        Order("EFX-0088","c1","Anwar M.","t1","Budi T.","Laptop Asus ROG",DeviceCategory.LAPTOP,"Overheating",180_000L,status=OrderStatus.IN_QUEUE),
        Order("EFX-0085","c1","Anwar M.","t1","Budi T.","PS5 DualSense",DeviceCategory.CONSOLE,"Stick drift",95_000L,status=OrderStatus.DONE),
        Order("EFX-0082","c1","Anwar M.","t1","Budi T.","Kamera Canon EOS",DeviceCategory.CAMERA,"Shutter macet",450_000L,status=OrderStatus.DONE)
    )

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

            LazyColumn(
                contentPadding      = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(allOrders) { order ->
                    OrderCard(order = order, onCardClick = { onOrderClick(order.id) })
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
                        "AM", 72.dp,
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
                Text("Anwar Murtado", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = ef.textPrimary)
                Text("anwar.murtado@email.com", fontSize = 13.sp, color = ef.textSecondary, modifier = Modifier.padding(top = 4.dp))
                Spacer(Modifier.height(16.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ProfileStat("7", "Pesanan")
                    Box(Modifier.width(1.dp).height(32.dp).background(ef.borderSubtle))
                    ProfileStat("5", "Selesai")
                    Box(Modifier.width(1.dp).height(32.dp).background(ef.borderSubtle))
                    ProfileStat("4.8", "Rating")
                }
            }
            EfDivider()

            // Menu items
            Column(Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                ProfileMenuItem("👤", Blue600.copy(.12f), "Edit Profil", "Anwar Murtado") {}
                ProfileMenuItem("💳", Green500.copy(.12f), "Metode Pembayaran", "Midtrans", onClick = onPaymentClick)
                ProfileMenuItem("🔔", Amber500.copy(.12f), "Notifikasi", trailingSwitch = true) {}
                ProfileMenuToggle("🌙", Purple500.copy(.12f), "Tema Gelap", isDarkTheme, onThemeToggle)
                ProfileMenuItem("🔑", ef.bgElevated, "Ubah Password") {}
                EfDivider(Modifier.padding(vertical = 4.dp))
                ProfileMenuItem("🚪", Red500.copy(.08f), "Keluar", textColor = Red400, onClick = onLogout)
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
