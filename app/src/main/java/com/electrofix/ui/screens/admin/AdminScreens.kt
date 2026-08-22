package com.electrofix.ui.screens.admin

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
import com.electrofix.data.model.RegistrationStatus
import com.electrofix.data.model.User
import com.electrofix.data.model.UserRole
import com.electrofix.navigation.Routes
import com.electrofix.ui.components.common.*
import com.electrofix.ui.theme.*
import com.electrofix.ui.viewmodel.AdminViewModel
import com.electrofix.ui.viewmodel.AuthViewModel
import com.electrofix.ui.viewmodel.rememberViewModel

private fun initialsOf(name: String): String =
    name.trim().split(" ").filter { it.isNotBlank() }.take(2).map { it.first() }.joinToString("")

// ── Admin Home / Dashboard ─────────────────────────────────

@Composable
fun AdminHomeScreen(
    onVerificationClick: () -> Unit,
    onTechniciansClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val ef = MaterialTheme.efColors
    val container = LocalAppContainer.current
    val viewModel: AdminViewModel = rememberViewModel { AdminViewModel(container.adminRepository) }
    var currentRoute by remember { mutableStateOf(Routes.ADMIN_HOME) }

    LaunchedEffect(Unit) {
        viewModel.loadPendingRegistrations()
        viewModel.loadTechnicians()
    }

    val pendingTechCount = viewModel.pendingTechnicians.size
    val pendingCustomerCount = viewModel.pendingCustomers.size
    val activeTechCount = viewModel.technicians.count { it.isActive }

    Scaffold(
        containerColor = ef.bgBase,
        bottomBar = {
            EfBottomNav(
                items = listOf(
                    BottomNavItem("Beranda", "🏠", Routes.ADMIN_HOME),
                    BottomNavItem("Verifikasi", "✅", Routes.ADMIN_VERIFICATION,
                        badgeCount = pendingTechCount + pendingCustomerCount),
                    BottomNavItem("Teknisi", "🔧", Routes.ADMIN_TECHNICIANS),
                    BottomNavItem("Profil", "👤", Routes.ADMIN_PROFILE)
                ),
                currentRoute = currentRoute,
                onItemClick = {
                    when (it) {
                        Routes.ADMIN_VERIFICATION -> onVerificationClick()
                        Routes.ADMIN_TECHNICIANS  -> onTechniciansClick()
                        Routes.ADMIN_PROFILE      -> onProfileClick()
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
            item {
                Box(
                    Modifier.fillMaxWidth()
                        .background(Brush.linearGradient(listOf(Color(0xFF2E1065), Color(0xFF0D2550))))
                        .padding(20.dp, 16.dp, 20.dp, 20.dp)
                ) {
                    Column {
                        Text("Selamat datang", fontSize = 13.sp, color = Color(0xFF8BA8CC))
                        Text("Admin ElectroFix 🛡️", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFF0F6FF))
                        Spacer(Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AdminStatTile("$pendingTechCount", "Teknisi Baru", Amber400, Modifier.weight(1f))
                            AdminStatTile("$pendingCustomerCount", "Pelanggan Baru", Blue400, Modifier.weight(1f))
                            AdminStatTile("$activeTechCount", "Teknisi Aktif", Green400, Modifier.weight(1f))
                        }
                    }
                }
            }

            item {
                Column(Modifier.padding(20.dp)) {
                    SectionHeader("Aksi Cepat")
                    AdminQuickAction(
                        emoji = "✅", tint = Amber500,
                        title = "Verifikasi Pendaftaran",
                        subtitle = "${pendingTechCount + pendingCustomerCount} akun menunggu persetujuan",
                        onClick = onVerificationClick
                    )
                    Spacer(Modifier.height(10.dp))
                    AdminQuickAction(
                        emoji = "🔧", tint = Blue600,
                        title = "Kelola Teknisi",
                        subtitle = "${viewModel.technicians.size} teknisi terdaftar di sistem",
                        onClick = onTechniciansClick
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminStatTile(value: String, label: String, valueColor: Color, modifier: Modifier) {
    Column(
        modifier
            .clip(ShapeMd)
            .background(Color.White.copy(.06f))
            .border(1.dp, Color.White.copy(.08f), ShapeMd)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = valueColor, fontFamily = FontFamily.Monospace)
        Text(label, fontSize = 9.sp, fontWeight = FontWeight.Medium, color = Color(0xFF8BA8CC),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center, lineHeight = 12.sp)
    }
}

@Composable
private fun AdminQuickAction(emoji: String, tint: Color, title: String, subtitle: String, onClick: () -> Unit) {
    val ef = MaterialTheme.efColors
    Row(
        Modifier.fillMaxWidth().clip(ShapeLg).background(ef.bgCard)
            .border(1.dp, ef.borderSubtle, ShapeLg).clickable { onClick() }.padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(Modifier.size(44.dp).clip(ShapeMd).background(tint.copy(.14f)), contentAlignment = Alignment.Center) {
            Text(emoji, fontSize = 20.sp)
        }
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ef.textPrimary)
            Text(subtitle, fontSize = 12.sp, color = ef.textSecondary, modifier = Modifier.padding(top = 2.dp))
        }
        Text("›", fontSize = 20.sp, color = ef.textMuted)
    }
}

// ── Admin Verification (Teknisi & Pelanggan) ──────────────

private enum class VerificationTab { TECHNICIAN, CUSTOMER }

@Composable
fun AdminVerificationScreen(onBack: () -> Unit) {
    val ef = MaterialTheme.efColors
    val container = LocalAppContainer.current
    val viewModel: AdminViewModel = rememberViewModel { AdminViewModel(container.adminRepository) }
    var tab by remember { mutableStateOf(VerificationTab.TECHNICIAN) }

    LaunchedEffect(Unit) { viewModel.loadPendingRegistrations() }

    val pendingTechnicians = viewModel.pendingTechnicians
    val pendingCustomers = viewModel.pendingCustomers

    Scaffold(
        containerColor = ef.bgBase,
        topBar = { EfTopBar("Verifikasi Pendaftaran", onBack = onBack) }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Row(
                Modifier.fillMaxWidth().padding(16.dp, 16.dp, 16.dp, 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                VerificationTabChip(
                    label = "Teknisi (${pendingTechnicians.size})",
                    selected = tab == VerificationTab.TECHNICIAN,
                    modifier = Modifier.weight(1f)
                ) { tab = VerificationTab.TECHNICIAN }
                VerificationTabChip(
                    label = "Pelanggan (${pendingCustomers.size})",
                    selected = tab == VerificationTab.CUSTOMER,
                    modifier = Modifier.weight(1f)
                ) { tab = VerificationTab.CUSTOMER }
            }

            val list = if (tab == VerificationTab.TECHNICIAN) pendingTechnicians else pendingCustomers

            if (viewModel.isLoading && list.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Purple500)
                }
            } else if (list.isEmpty()) {
                EmptyState(
                    emoji = "🎉",
                    title = "Tidak ada antrean",
                    description = "Semua pendaftaran ${if (tab == VerificationTab.TECHNICIAN) "teknisi" else "pelanggan"} sudah diverifikasi."
                )
            } else {
                LazyColumn(
                    Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(list, key = { it.uid }) { user ->
                        PendingRegistrationCard(
                            user = user,
                            onApprove = { viewModel.approve(user) },
                            onReject = { viewModel.reject(user) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VerificationTabChip(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val ef = MaterialTheme.efColors
    Box(
        modifier
            .clip(ShapeMd)
            .background(if (selected) Purple500.copy(.14f) else ef.bgElevated)
            .border(if (selected) 1.5.dp else 1.dp, if (selected) Purple500 else ef.borderSubtle, ShapeMd)
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
            color = if (selected) Purple500 else ef.textSecondary)
    }
}

@Composable
private fun PendingRegistrationCard(user: User, onApprove: () -> Unit, onReject: () -> Unit) {
    val ef = MaterialTheme.efColors
    EfCard {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            EfAvatar(initialsOf(user.name), 44.dp, Brush.linearGradient(
                if (user.role == UserRole.TECHNICIAN) listOf(Amber500, Color(0xFFD97706)) else listOf(Blue600, Color(0xFF1D4ED8))
            ))
            Column(Modifier.weight(1f)) {
                Text(user.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ef.textPrimary)
                Text(user.email, fontSize = 12.sp, color = ef.textSecondary)
                if (user.role == UserRole.TECHNICIAN && user.specialization.isNotEmpty()) {
                    Text("🔧 ${user.specialization}", fontSize = 11.sp, color = ef.textMuted, modifier = Modifier.padding(top = 2.dp))
                }
            }
            Box(Modifier.clip(ShapeCircle).background(Amber500.copy(.12f)).padding(horizontal = 10.dp, vertical = 4.dp)) {
                Text("PENDING", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Amber400,
                    letterSpacing = .6.sp, fontFamily = FontFamily.Monospace)
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            EfButton("✕ Tolak", onReject, Modifier.weight(1f), variant = ButtonVariant.DANGER)
            EfButton("✓ Setujui", onApprove, Modifier.weight(1f))
        }
    }
}

// ── Admin Technician Management (banyak teknisi) ──────────

@Composable
fun AdminTechnicianListScreen(onBack: () -> Unit) {
    val ef = MaterialTheme.efColors
    val container = LocalAppContainer.current
    val viewModel: AdminViewModel = rememberViewModel { AdminViewModel(container.adminRepository) }

    LaunchedEffect(Unit) { viewModel.loadTechnicians() }

    val technicians = viewModel.technicians

    Scaffold(
        containerColor = ef.bgBase,
        topBar = { EfTopBar("Kelola Teknisi", onBack = onBack) }
    ) { padding ->
        if (viewModel.isLoading && technicians.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Purple500)
            }
            return@Scaffold
        }
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text(
                    "${technicians.size} teknisi terdaftar",
                    fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ef.textPrimary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }
            items(technicians, key = { it.uid }) { tech ->
                TechnicianManageCard(
                    technician = tech,
                    onToggleActive = { viewModel.toggleTechnicianActive(tech) }
                )
            }
        }
    }
}

@Composable
private fun TechnicianManageCard(technician: User, onToggleActive: () -> Unit) {
    val ef = MaterialTheme.efColors
    EfCard {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            EfAvatar(initialsOf(technician.name), 44.dp, Brush.linearGradient(listOf(Amber500, Color(0xFFD97706))))
            Column(Modifier.weight(1f)) {
                Text(technician.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ef.textPrimary)
                Text(technician.specialization, fontSize = 12.sp, color = ef.textSecondary)
                Text(
                    "⭐ ${technician.rating} · ${technician.completedOrders} servis selesai",
                    fontSize = 11.sp, color = ef.textMuted, fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            Box(
                Modifier.clip(ShapeCircle)
                    .background((if (technician.isActive) Green500 else Red500).copy(.12f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    if (technician.isActive) "AKTIF" else "NONAKTIF",
                    fontSize = 10.sp, fontWeight = FontWeight.Bold,
                    color = if (technician.isActive) Green400 else Red400,
                    letterSpacing = .6.sp, fontFamily = FontFamily.Monospace
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        EfButton(
            if (technician.isActive) "Nonaktifkan Akun" else "Aktifkan Kembali",
            onToggleActive, Modifier.fillMaxWidth(),
            variant = if (technician.isActive) ButtonVariant.DANGER else ButtonVariant.SECONDARY
        )
    }
}

// ── Admin Profile ───────────────────────────────────────────

@Composable
fun AdminProfileScreen(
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

    Scaffold(
        containerColor = ef.bgBase,
        topBar = { EfTopBar("Profil Admin", onBack = onBack) }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())) {
            Column(
                Modifier.fillMaxWidth()
                    .background(Brush.linearGradient(listOf(Color(0xFF2E1065), Color(0xFF0D2550))))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                EfAvatar("AD", 72.dp, Brush.linearGradient(listOf(Purple500, Color(0xFF6D28D9))))
                Spacer(Modifier.height(12.dp))
                Box(Modifier.clip(ShapeCircle).background(Purple500.copy(.15f)).padding(horizontal = 12.dp, vertical = 4.dp)) {
                    Text("ADMINISTRATOR", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Purple500,
                        letterSpacing = .8.sp, fontFamily = FontFamily.Monospace)
                }
                Spacer(Modifier.height(8.dp))
                Text(me?.name ?: "Memuat...", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFF0F6FF))
                Text(me?.email ?: "", fontSize = 13.sp, color = Color(0xFF8BA8CC), modifier = Modifier.padding(top = 4.dp))
            }
            HorizontalDivider(color = ef.borderSubtle)
            Column(Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                AdminProfileMenuItem("🌙", Purple500.copy(.12f), "Tema Gelap")
                AdminProfileMenuItem("🔔", Amber500.copy(.12f), "Notifikasi")
                AdminProfileMenuItem("🔑", ef.bgElevated, "Ubah Password")
                EfDivider(Modifier.padding(vertical = 4.dp))
                Row(
                    Modifier.fillMaxWidth().clip(ShapeMd).clickable { authViewModel.logout(onLogout) }.padding(vertical = 12.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(Modifier.size(38.dp).clip(ShapeMd).background(Red500.copy(.08f)), contentAlignment = Alignment.Center) {
                        Text("🚪", fontSize = 16.sp)
                    }
                    Text("Keluar", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Red400)
                }
            }
        }
    }
}

@Composable
private fun AdminProfileMenuItem(emoji: String, bg: Color, label: String) {
    val ef = MaterialTheme.efColors
    Row(
        Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(Modifier.size(38.dp).clip(ShapeMd).background(bg), contentAlignment = Alignment.Center) {
            Text(emoji, fontSize = 16.sp)
        }
        Text(label, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = ef.textPrimary, modifier = Modifier.weight(1f))
        Text("›", fontSize = 18.sp, color = ef.textMuted)
    }
}
