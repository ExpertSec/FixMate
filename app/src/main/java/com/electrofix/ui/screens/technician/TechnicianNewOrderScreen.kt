package com.electrofix.ui.screens.technician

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.electrofix.data.LocalAppContainer
import com.electrofix.data.model.DeviceCategory
import com.electrofix.data.model.User
import com.electrofix.ui.components.common.*
import com.electrofix.ui.theme.*
import com.electrofix.ui.viewmodel.OrderViewModel
import com.electrofix.ui.viewmodel.rememberViewModel

@Composable
fun TechnicianNewOrderScreen(
    onSubmit: (String) -> Unit,
    onBack: () -> Unit
) {
    val ef = MaterialTheme.efColors
    val container = LocalAppContainer.current
    val viewModel: OrderViewModel = rememberViewModel { OrderViewModel(container.orderRepository) }

    LaunchedEffect(Unit) { viewModel.loadApprovedCustomers() }

    var selectedCustomer by remember { mutableStateOf<User?>(null) }
    var showCustomerPicker by remember { mutableStateOf(false) }
    var deviceName  by remember { mutableStateOf("") }
    var complaint   by remember { mutableStateOf("") }
    var priceInput  by remember { mutableStateOf("") }
    var selectedCat by remember { mutableStateOf(DeviceCategory.SMARTPHONE) }
    var showCatSheet by remember { mutableStateOf(false) }

    val isValid = selectedCustomer != null && deviceName.isNotBlank() && priceInput.toLongOrNull() != null

    Scaffold(
        containerColor = ef.bgBase,
        topBar = { EfTopBar("Ajukan Servis Baru", onBack = onBack) },
        bottomBar = {
            Surface(color = ef.bgSurface, border = BorderStroke(1.dp, ef.borderSubtle)) {
                Column(Modifier.padding(20.dp, 12.dp, 20.dp, 28.dp)) {
                    if (viewModel.errorMessage != null) {
                        Text(viewModel.errorMessage ?: "", color = Red400, fontSize = 12.sp, modifier = Modifier.padding(bottom = 8.dp))
                    }
                    Text(
                        "Pelanggan akan menerima notifikasi dan perlu konfirmasi sebelum servis dimulai.",
                        fontSize = 11.sp, color = ef.textMuted, modifier = Modifier.padding(bottom = 10.dp)
                    )
                    EfButton(
                        text = if (viewModel.isLoading) "Mengirim..." else "Kirim Pengajuan ke Pelanggan 🚀",
                        onClick = {
                            val customer = selectedCustomer ?: return@EfButton
                            viewModel.createOrderForCustomer(
                                customerId = customer.uid,
                                deviceName = deviceName,
                                category = selectedCat,
                                complaint = complaint,
                                price = priceInput.toLongOrNull() ?: 0L
                            ) { order -> onSubmit(order.id) }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = isValid && !viewModel.isLoading
                    )
                }
            }
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp)
        ) {
            SectionHeader("Pelanggan Tujuan")
            Spacer(Modifier.height(8.dp))
            Box(
                Modifier.fillMaxWidth().clip(ShapeMd).background(ef.bgCard)
                    .border(1.dp, ef.borderSubtle, ShapeMd)
                    .clickable { showCustomerPicker = true }
                    .padding(14.dp)
            ) {
                if (selectedCustomer == null) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("👤", fontSize = 20.sp)
                        Text("Pilih pelanggan...", fontSize = 14.sp, color = ef.textMuted)
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        EfAvatar(selectedCustomer!!.name.take(2).uppercase(), 36.dp)
                        Column(Modifier.weight(1f)) {
                            Text(selectedCustomer!!.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ef.textPrimary)
                            Text(selectedCustomer!!.email, fontSize = 12.sp, color = ef.textSecondary)
                        }
                        Text("Ganti", fontSize = 12.sp, color = Blue600, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            SectionHeader("Kategori Perangkat")
            Spacer(Modifier.height(8.dp))
            Box(
                Modifier.fillMaxWidth().clip(ShapeMd).background(ef.bgCard)
                    .border(1.dp, ef.borderSubtle, ShapeMd)
                    .clickable { showCatSheet = true }
                    .padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(selectedCat.emoji, fontSize = 20.sp)
                    Text(selectedCat.name, fontSize = 14.sp, color = ef.textPrimary, modifier = Modifier.weight(1f))
                    Text("Ganti", fontSize = 12.sp, color = Blue600, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(Modifier.height(20.dp))
            EfInput(value = deviceName, onValueChange = { deviceName = it }, label = "Nama Barang / Perangkat", placeholder = "cth. iPhone 13 Pro")
            Spacer(Modifier.height(14.dp))
            EfInput(value = complaint, onValueChange = { complaint = it }, label = "Deskripsi / Keluhan (opsional)", placeholder = "cth. Ganti LCD retak", maxLines = 3)
            Spacer(Modifier.height(14.dp))
            EfInput(
                value = priceInput, onValueChange = { priceInput = it.filter { c -> c.isDigit() } },
                label = "Harga Servis (Rp)", placeholder = "cth. 250000",
                leadingIcon = { Text("Rp", fontSize = 14.sp, color = ef.textMuted) }
            )
            Spacer(Modifier.height(32.dp))
        }

        if (showCustomerPicker) {
            Box(
                Modifier.fillMaxSize().background(Color.Black.copy(.55f)).clickable { showCustomerPicker = false },
                contentAlignment = Alignment.BottomCenter
            ) {
                Column(
                    Modifier.fillMaxWidth().fillMaxHeight(0.7f)
                        .clip(ShapeXl.copy(bottomStart = androidx.compose.foundation.shape.CornerSize(0), bottomEnd = androidx.compose.foundation.shape.CornerSize(0)))
                        .background(ef.bgSurface).clickable(enabled = false) {}
                ) {
                    Text(
                        "Pilih Pelanggan", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = ef.textPrimary,
                        modifier = Modifier.padding(20.dp)
                    )
                    HorizontalDivider(color = ef.borderSubtle)
                    if (viewModel.approvedCustomers.isEmpty()) {
                        EmptyState("👥", "Belum ada pelanggan", "Belum ada pelanggan terverifikasi Admin.")
                    } else {
                        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(viewModel.approvedCustomers, key = { it.uid }) { customer ->
                                Row(
                                    Modifier.fillMaxWidth().clip(ShapeMd)
                                        .clickable { selectedCustomer = customer; showCustomerPicker = false }
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    EfAvatar(customer.name.take(2).uppercase(), 40.dp)
                                    Column {
                                        Text(customer.name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = ef.textPrimary)
                                        Text(customer.email, fontSize = 12.sp, color = ef.textSecondary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showCatSheet) {
            Box(
                Modifier.fillMaxSize().background(Color.Black.copy(.55f)).clickable { showCatSheet = false },
                contentAlignment = Alignment.BottomCenter
            ) {
                Column(
                    Modifier.fillMaxWidth()
                        .clip(ShapeXl.copy(bottomStart = androidx.compose.foundation.shape.CornerSize(0), bottomEnd = androidx.compose.foundation.shape.CornerSize(0)))
                        .background(ef.bgSurface).clickable(enabled = false) {}
                        .padding(20.dp)
                ) {
                    Text("Pilih Kategori", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = ef.textPrimary, modifier = Modifier.padding(bottom = 12.dp))
                    DeviceCategory.values().forEach { cat ->
                        Row(
                            Modifier.fillMaxWidth().clip(ShapeMd)
                                .clickable { selectedCat = cat; showCatSheet = false }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(cat.emoji, fontSize = 18.sp)
                            Text(cat.name, fontSize = 14.sp, color = ef.textPrimary)
                        }
                    }
                }
            }
        }
    }
}
