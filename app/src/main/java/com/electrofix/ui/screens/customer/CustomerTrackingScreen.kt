package com.electrofix.ui.screens.customer

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import com.electrofix.ui.components.common.*
import com.electrofix.ui.theme.*
import com.electrofix.ui.viewmodel.OrderViewModel
import com.electrofix.ui.viewmodel.rememberViewModel
import java.text.SimpleDateFormat
import java.util.Locale

// Status step data
data class TrackingStep(
    val status: OrderStatus,
    val title: String,
    val description: String,
    val timeLabel: String = "",
    val isDone: Boolean = false,
    val isActive: Boolean = false
)

private val STEP_DEFINITIONS = listOf(
    OrderStatus.PENDING_CONFIRMATION to ("Menunggu Konfirmasi Anda" to "Teknisi mengajukan servis, mohon konfirmasi"),
    OrderStatus.ACCEPTED to ("Dikonfirmasi" to "Anda menerima pengajuan servis"),
    OrderStatus.IN_PROGRESS to ("Sedang Dikerjakan" to "Teknisi sedang mengerjakan perangkat Anda"),
    OrderStatus.QUALITY_CHECK to ("Quality Check" to "Verifikasi hasil perbaikan"),
    OrderStatus.DONE to ("Selesai & Siap Diambil" to "Perangkat siap dikembalikan")
)

private fun buildTrackingSteps(order: Order): List<TrackingStep> {
    val historyByStatus = order.statusHistory.associateBy { it.status }
    val timeFmt = SimpleDateFormat("dd MMM, HH:mm", Locale("id", "ID"))
    val currentIndex = STEP_DEFINITIONS.indexOfFirst { it.first == order.status }.takeIf { it != -1 } ?: 0
    return STEP_DEFINITIONS.mapIndexed { idx, (status, texts) ->
        val hist = historyByStatus[status]
        TrackingStep(
            status = status,
            title = texts.first,
            description = texts.second,
            timeLabel = hist?.let { timeFmt.format(it.timestamp) } ?: "",
            isDone = idx < currentIndex || status == OrderStatus.DONE && order.status == OrderStatus.DONE,
            isActive = idx == currentIndex && order.status != OrderStatus.DONE
        )
    }
}

@Composable
fun CustomerTrackingScreen(
    orderId: String,
    onChatClick: () -> Unit,
    onRateClick: () -> Unit,
    onBack: () -> Unit
) {
    val ef = MaterialTheme.efColors
    val container = LocalAppContainer.current
    val viewModel: OrderViewModel = rememberViewModel { OrderViewModel(container.orderRepository) }

    LaunchedEffect(orderId) { viewModel.loadOrderDetail(orderId) }
    val order = viewModel.selectedOrder

    Scaffold(
        containerColor = ef.bgBase,
        topBar = {
            EfTopBar(
                title      = "Lacak Servis",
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
        val steps = buildTrackingSteps(order)
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(12.dp))

            // Hero card
            TrackingHeroCard(order)

            Spacer(Modifier.height(20.dp))

            // PCB-style progress track
            Column(Modifier.padding(horizontal = 20.dp)) {
                Text(
                    "Progress Servis",
                    fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ef.textPrimary,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                PcbTrack(steps = steps)
            }

            Spacer(Modifier.height(20.dp))

            // Actions
            Column(Modifier.padding(horizontal = 20.dp)) {
                if (order.status == OrderStatus.PENDING_CONFIRMATION) {
                    Text(
                        "Teknisi ${order.technicianName} mengajukan servis ini seharga Rp ${"%,d".format(order.estimatedPrice)}. Konfirmasi untuk melanjutkan.",
                        fontSize = 13.sp, color = ef.textSecondary, lineHeight = 19.sp,
                        modifier = Modifier.padding(bottom = 14.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        EfButton(
                            "✕ Tolak",
                            { viewModel.respondToOrder(order.id, accept = false) { onBack() } },
                            Modifier.weight(1f), variant = ButtonVariant.DANGER
                        )
                        EfButton(
                            "✓ Terima",
                            { viewModel.respondToOrder(order.id, accept = true) { viewModel.loadOrderDetail(order.id) } },
                            Modifier.weight(1f)
                        )
                    }
                } else if (order.status == OrderStatus.DONE) {
                    EfButton(
                        text     = "⭐ Beri Rating & Ulasan",
                        onClick  = onRateClick,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    EfButton(
                        text     = "💬 Chat dengan Teknisi",
                        onClick  = onChatClick,
                        modifier = Modifier.fillMaxWidth(),
                        variant  = ButtonVariant.SECONDARY
                    )
                }
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}

// ── Hero card ─────────────────────────────────────────────

@Composable
private fun TrackingHeroCard(order: Order) {
    val ef = MaterialTheme.efColors
    Box(
        Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .clip(ShapeXl)
            .background(Brush.linearGradient(listOf(ef.bgSurface, ef.bgElevated)))
            .border(1.dp, ef.borderSubtle, ShapeXl)
            .padding(20.dp)
    ) {
        // Subtle gradient overlay
        Box(
            Modifier
                .matchParentSize()
                .background(
                    Brush.linearGradient(listOf(Blue600.copy(.06f), Color.Transparent))
                )
        )
        Column {
            MonoText("#${order.id}", color = MaterialTheme.efColors.textMuted)
            Spacer(Modifier.height(4.dp))
            Text(
                "${order.deviceCategory.emoji} ${order.deviceName}",
                fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = ef.textPrimary
            )
            Text(order.complaint, fontSize = 12.sp, color = ef.textSecondary,
                modifier = Modifier.padding(top = 4.dp))
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                MonoText(
                    "Rp ${"%,d".format(if (order.finalPrice > 0) order.finalPrice else order.estimatedPrice)}",
                    color = Blue600, fontSize = 16.sp, fontWeight = FontWeight.Bold
                )
                EfBadge(order.status)
            }
            // Technician chip
            if (order.technicianName.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    EfAvatar(
                        initials = order.technicianName.take(2),
                        size     = 34.dp,
                        gradient = Brush.linearGradient(listOf(Amber500, Color(0xFFD97706)))
                    )
                    Column {
                        Text(order.technicianName, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = ef.textPrimary)
                        Text("Teknisi", fontSize = 11.sp, color = ef.textSecondary)
                    }
                }
            }
        }
    }
}

// ── PCB Track — Signature element ─────────────────────────

@Composable
fun PcbTrack(steps: List<TrackingStep>) {
    val ef = MaterialTheme.efColors
    Column {
        steps.forEachIndexed { i, step ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Left: node + line
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(28.dp)
                ) {
                    PcbNode(step)
                    if (i < steps.size - 1) {
                        PcbLine(
                            isDone   = step.isDone,
                            isActive = step.isActive
                        )
                    }
                }
                // Right: content
                Column(Modifier.padding(top = 2.dp, bottom = if (i < steps.size - 1) 28.dp else 0.dp)) {
                    Text(
                        step.title,
                        fontSize   = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color      = if (step.isDone || step.isActive) ef.textPrimary else ef.textMuted
                    )
                    if (step.description.isNotEmpty()) {
                        Text(
                            step.description,
                            fontSize = 12.sp,
                            color    = if (step.isDone || step.isActive) ef.textSecondary else ef.textMuted,
                            modifier = Modifier.padding(top = 2.dp),
                            lineHeight = 18.sp
                        )
                    }
                    if (step.timeLabel.isNotEmpty()) {
                        Row(
                            Modifier.padding(top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MonoText(step.timeLabel, fontSize = 10.sp)
                            if (step.isActive) {
                                Text("· ", fontSize = 10.sp, color = ef.textMuted)
                                PulsingText("Aktif sekarang", Blue400)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PcbNode(step: TrackingStep) {
    val glowAlpha by rememberInfiniteTransition(label = "glow").animateFloat(
        initialValue = .3f, targetValue = .8f,
        animationSpec = infiniteRepeatable(tween(1800), RepeatMode.Reverse),
        label = "glow_anim"
    )

    val (bg, text, glow) = when {
        step.isDone   -> Triple(Green500, "✓", Green500.copy(glowAlpha * .4f))
        step.isActive -> Triple(Blue600,  "⚙", Blue600.copy(glowAlpha * .4f))
        else          -> Triple(Color.Transparent, "${step.status.ordinal + 1}", Color.Transparent)
    }

    Box(
        Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(bg)
            .then(
                if (!step.isDone && !step.isActive)
                    Modifier.border(2.dp, MaterialTheme.efColors.borderColor, CircleShape)
                else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        // Glow ring for active
        if (step.isActive) {
            Box(
                Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(glow)
            )
        }
        Text(
            text,
            fontSize   = 11.sp,
            fontWeight = FontWeight.Bold,
            color      = if (step.isDone || step.isActive) Color.White else MaterialTheme.efColors.textMuted
        )
    }
}

@Composable
private fun PcbLine(isDone: Boolean, isActive: Boolean) {
    val ef = MaterialTheme.efColors
    val lineColor = when {
        isDone   -> Green500.copy(.6f)
        isActive -> Brush.verticalGradient(listOf(Green500, Blue600))
        else     -> null
    }
    Box(
        Modifier
            .width(2.dp)
            .height(44.dp)
            .then(
                if (lineColor != null)
                    Modifier.background(lineColor as? Color ?: ef.borderSubtle)
                else Modifier.background(ef.borderSubtle)
            )
    )
}

@Composable
private fun PulsingText(text: String, color: Color) {
    val alpha by rememberInfiniteTransition(label = "pulse").animateFloat(
        initialValue = 1f, targetValue = .4f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "pulse_alpha"
    )
    Text(text, fontSize = 10.sp, color = color.copy(alpha), fontFamily = FontFamily.Monospace)
}
