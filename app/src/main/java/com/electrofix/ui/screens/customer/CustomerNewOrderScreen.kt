package com.electrofix.ui.screens.customer

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.electrofix.data.model.*
import com.electrofix.ui.components.common.*
import com.electrofix.ui.theme.*
import java.util.UUID

@Composable
fun CustomerNewOrderScreen(
    onSubmit: (String) -> Unit,
    onBack: () -> Unit
) {
    val ef = MaterialTheme.efColors

    var deviceName   by remember { mutableStateOf("") }
    var complaint    by remember { mutableStateOf("") }
    var estPrice     by remember { mutableStateOf("") }
    var selectedCat  by remember { mutableStateOf(DeviceCategory.SMARTPHONE) }
    var selectedPay  by remember { mutableStateOf(PaymentMethod.MIDTRANS_BANK_TRANSFER) }
    var imageUris    by remember { mutableStateOf(listOf<String>()) }
    var showCatSheet by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = ef.bgBase,
        topBar = {
            EfTopBar(
                title      = "Ajukan Servis",
                onBack     = onBack,
                actionText = "Draft",
                onAction   = {}
            )
        },
        bottomBar = {
            Surface(
                color  = ef.bgSurface,
                border = BorderStroke(1.dp, ef.borderSubtle)
            ) {
                Column(Modifier.padding(20.dp, 12.dp, 20.dp, 28.dp)) {
                    EfButton(
                        text     = "Kirim Permintaan Servis 🚀",
                        onClick  = { onSubmit(UUID.randomUUID().toString().take(8).uppercase()) },
                        modifier = Modifier.fillMaxWidth(),
                        enabled  = deviceName.isNotBlank() && complaint.isNotBlank()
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
            Spacer(Modifier.height(4.dp))

            // Device name
            EfInput(
                value         = deviceName,
                onValueChange = { deviceName = it },
                label         = "Nama Perangkat",
                placeholder   = "cth. iPhone 13, Laptop Asus...",
                leadingIcon   = { Text(selectedCat.emoji, fontSize = 18.sp) }
            )
            Spacer(Modifier.height(14.dp))

            // Category selector
            Column {
                Text("KATEGORI PERANGKAT", style = MaterialTheme.typography.labelMedium,
                    color = ef.textSecondary, modifier = Modifier.padding(bottom = 8.dp))
                LazyHorizontalCategoryRow(
                    selected  = selectedCat,
                    onSelect  = { selectedCat = it }
                )
            }
            Spacer(Modifier.height(14.dp))

            // Estimated price
            EfInput(
                value         = estPrice,
                onValueChange = { estPrice = it.filter { c -> c.isDigit() } },
                label         = "Estimasi Harga (Rp)",
                placeholder   = "0",
                leadingIcon   = {
                    Text("Rp", fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                        color = ef.textSecondary, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
                }
            )
            Spacer(Modifier.height(14.dp))

            // Complaint
            Column {
                Text("KELUHAN / DESKRIPSI MASALAH", style = MaterialTheme.typography.labelMedium,
                    color = ef.textSecondary, modifier = Modifier.padding(bottom = 6.dp))
                OutlinedTextField(
                    value         = complaint,
                    onValueChange = { complaint = it },
                    placeholder   = { Text("Ceritakan masalah perangkat secara detail...", color = ef.textMuted, fontSize = 14.sp) },
                    modifier      = Modifier.fillMaxWidth().heightIn(min = 100.dp),
                    shape         = ShapeMd,
                    minLines      = 4,
                    textStyle     = LocalTextStyle.current.copy(color = ef.textPrimary, fontSize = 14.sp),
                    colors        = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor   = Blue600,
                        unfocusedBorderColor = ef.borderSubtle,
                        focusedContainerColor   = ef.bgInput,
                        unfocusedContainerColor = ef.bgInput,
                        cursorColor          = Blue600
                    )
                )
            }
            Spacer(Modifier.height(14.dp))

            // Photo upload
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("BUKTI FOTO", style = MaterialTheme.typography.labelMedium, color = ef.textSecondary)
                    Spacer(Modifier.width(6.dp))
                    Text("(opsional)", fontSize = 11.sp, color = ef.textMuted)
                }
                Spacer(Modifier.height(8.dp))
                PhotoUploadRow(
                    imageUris = imageUris,
                    onAddClick = { /* launch image picker */ },
                    onRemove   = { idx -> imageUris = imageUris.toMutableList().also { it.removeAt(idx) } }
                )
            }
            Spacer(Modifier.height(14.dp))

            // Payment method
            Column {
                Text("METODE PEMBAYARAN", style = MaterialTheme.typography.labelMedium,
                    color = ef.textSecondary, modifier = Modifier.padding(bottom = 8.dp))
                PaymentMethodList(selected = selectedPay, onSelect = { selectedPay = it })
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

// ── Category chips ────────────────────────────────────────

@Composable
private fun LazyHorizontalCategoryRow(
    selected: DeviceCategory,
    onSelect: (DeviceCategory) -> Unit
) {
    val ef = MaterialTheme.efColors
    Row(
        Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        DeviceCategory.entries.forEach { cat ->
            val isSelected = cat == selected
            Row(
                Modifier
                    .clip(ShapeCircle)
                    .background(if (isSelected) Blue600 else ef.bgInput)
                    .border(1.dp, if (isSelected) Blue600 else ef.borderSubtle, ShapeCircle)
                    .clickable { onSelect(cat) }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(cat.emoji, fontSize = 16.sp)
                Text(
                    cat.label,
                    fontSize   = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color      = if (isSelected) Color.White else ef.textSecondary
                )
            }
        }
    }
}

// ── Payment method list ───────────────────────────────────

@Composable
fun PaymentMethodList(
    selected: PaymentMethod,
    onSelect: (PaymentMethod) -> Unit
) {
    val ef = MaterialTheme.efColors
    val methods = listOf(
        Triple(PaymentMethod.MIDTRANS_BANK_TRANSFER, "💳", "Transfer Bank"),
        Triple(PaymentMethod.MIDTRANS_GOPAY,         "🟢", "GoPay"),
        Triple(PaymentMethod.MIDTRANS_OVO,           "🟣", "OVO"),
        Triple(PaymentMethod.MIDTRANS_DANA,          "🔵", "DANA"),
        Triple(PaymentMethod.MIDTRANS_QRIS,          "⬜", "QRIS")
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        methods.forEach { (method, icon, label) ->
            val isSel = method == selected
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(ShapeMd)
                    .background(if (isSel) Blue600.copy(.08f) else ef.bgCard)
                    .border(
                        width = if (isSel) 1.5.dp else 1.dp,
                        color = if (isSel) Blue600 else ef.borderSubtle,
                        shape = ShapeMd
                    )
                    .clickable { onSelect(method) }
                    .padding(14.dp),
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    Modifier.size(36.dp).clip(ShapeSm).background(ef.bgInput),
                    contentAlignment = Alignment.Center
                ) { Text(icon, fontSize = 18.sp) }
                Text(label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = ef.textPrimary, modifier = Modifier.weight(1f))
                if (isSel) Text("✓", fontSize = 18.sp, color = Blue600, fontWeight = FontWeight.Bold)
            }
        }
    }
}
