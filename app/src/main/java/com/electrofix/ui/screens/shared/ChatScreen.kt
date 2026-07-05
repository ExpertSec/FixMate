package com.electrofix.ui.screens.shared

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.electrofix.data.model.ChatMessage
import com.electrofix.ui.components.common.*
import com.electrofix.ui.theme.*
import kotlinx.coroutines.launch
import java.util.Date

@Composable
fun ChatScreen(
    orderId: String,
    isCustomer: Boolean,
    onBack: () -> Unit
) {
    val ef = MaterialTheme.efColors
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val scope     = rememberCoroutineScope()

    // Dummy messages
    val messages = remember {
        mutableStateListOf(
            ChatMessage("1", orderId, "tech", "Budi T.", "Halo Pak Anwar, permintaan servis iPhone 13 Pro sudah saya terima ya 👍", timestamp = Date()),
            ChatMessage("2", orderId, "cust", "Anwar M.", "Terima kasih Pak Budi. Kira-kira berapa lama ya pengerjaannya?", timestamp = Date()),
            ChatMessage("3", orderId, "tech", "Budi T.", "Estimasi 2-3 jam Pak, tergantung ketersediaan spare part layar. Saya foto kondisi awal dulu ya.", timestamp = Date()),
            ChatMessage("4", orderId, "tech", "Budi T.", "Kondisi layar awal sudah didokumentasikan 📸", timestamp = Date()),
            ChatMessage("5", orderId, "cust", "Anwar M.", "Oke siap Pak. Kalau spare part tersedia, langsung dikerjakan ya 🙏", timestamp = Date()),
            ChatMessage("6", orderId, "tech", "Budi T.", "Siap Pak! Spare part sudah ada, sekarang mulai proses penggantian layar 🔧", timestamp = Date())
        )
    }

    val myId = if (isCustomer) "cust" else "tech"

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
    }

    Scaffold(
        containerColor = ef.bgBase,
        topBar = {
            // Custom chat header
            Column {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(ef.bgSurface)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconButton(onClick = onBack, Modifier.size(36.dp)) {
                        Text("←", fontSize = 22.sp, color = ef.textPrimary)
                    }
                    EfAvatar(
                        initials = if (isCustomer) "BT" else "AM",
                        size     = 42.dp,
                        gradient = Brush.linearGradient(
                            if (isCustomer) listOf(Amber500, Color(0xFFD97706))
                            else listOf(Blue600, Color(0xFF1D4ED8))
                        )
                    )
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (isCustomer) "Budi Teknisi" else "Anwar Murtado",
                            fontSize = 15.sp, fontWeight = FontWeight.Bold, color = ef.textPrimary
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(Modifier.size(6.dp).clip(CircleShape).background(Green400))
                            Text("Online sekarang", fontSize = 11.sp, color = Green400)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            Modifier.size(36.dp).clip(ShapeMd).background(ef.bgInput).clickable { },
                            contentAlignment = Alignment.Center
                        ) { Text("📞", fontSize = 16.sp) }
                        Box(
                            Modifier.size(36.dp).clip(ShapeMd).background(ef.bgInput).clickable { },
                            contentAlignment = Alignment.Center
                        ) { Text("⋮", fontSize = 18.sp, color = ef.textPrimary) }
                    }
                }
                HorizontalDivider(color = ef.borderSubtle)
                // Order context chip
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(ef.bgSurface)
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(ShapeSm)
                            .background(Blue600.copy(.08f))
                            .border(1.dp, ef.borderColor, ShapeSm)
                            .padding(10.dp, 8.dp),
                        verticalAlignment     = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("📱", fontSize = 16.sp)
                        Column(Modifier.weight(1f)) {
                            MonoText("#$orderId", color = Blue400)
                            Text("iPhone 13 Pro · Sedang Dikerjakan", fontSize = 12.sp, color = ef.textSecondary)
                        }
                        EfBadge(com.electrofix.data.model.OrderStatus.IN_PROGRESS)
                    }
                }
                HorizontalDivider(color = ef.borderSubtle)
            }
        },
        bottomBar = {
            Column(
                Modifier
                    .background(ef.bgSurface)
                    .border(BorderStroke(1.dp, ef.borderSubtle), ShapeMd)
                    .padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 28.dp)
            ) {
                Row(
                    verticalAlignment     = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        Modifier
                            .size(40.dp)
                            .clip(ShapeMd)
                            .background(ef.bgInput)
                            .border(1.dp, ef.borderSubtle, ShapeMd)
                            .clickable { },
                        contentAlignment = Alignment.Center
                    ) { Text("📎", fontSize = 18.sp) }

                    OutlinedTextField(
                        value         = inputText,
                        onValueChange = { inputText = it },
                        placeholder   = { Text("Tulis pesan...", color = ef.textMuted, fontSize = 14.sp) },
                        modifier      = Modifier.weight(1f),
                        shape         = ShapeXxl,
                        maxLines      = 4,
                        textStyle     = LocalTextStyle.current.copy(color = ef.textPrimary, fontSize = 14.sp),
                        colors        = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor   = Blue600,
                            unfocusedBorderColor = ef.borderSubtle,
                            focusedContainerColor   = ef.bgInput,
                            unfocusedContainerColor = ef.bgInput,
                            cursorColor = Blue600
                        )
                    )

                    Box(
                        Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(if (inputText.isNotBlank()) Blue600 else ef.bgInput)
                            .clickable {
                                if (inputText.isNotBlank()) {
                                    messages.add(
                                        ChatMessage(
                                            id       = messages.size.toString(),
                                            orderId  = orderId,
                                            senderId = myId,
                                            text     = inputText
                                        )
                                    )
                                    inputText = ""
                                    scope.launch { listState.animateScrollToItem(messages.size - 1) }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("➤", fontSize = 16.sp, color = if (inputText.isNotBlank()) Color.White else ef.textMuted)
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            state          = listState,
            modifier       = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Box(
                        Modifier.clip(ShapeCircle).background(ef.bgElevated).padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        MonoText("Hari ini, 07:30", fontSize = 10.sp)
                    }
                }
            }
            items(messages) { msg ->
                ChatBubble(msg = msg, isOwn = msg.senderId == myId)
            }
        }
    }
}

// ── Chat bubble ───────────────────────────────────────────

@Composable
private fun ChatBubble(msg: ChatMessage, isOwn: Boolean) {
    val ef = MaterialTheme.efColors
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = if (isOwn) Arrangement.End else Arrangement.Start
    ) {
        Column(
            horizontalAlignment = if (isOwn) Alignment.End else Alignment.Start,
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Box(
                Modifier
                    .clip(
                        if (isOwn)
                            androidx.compose.foundation.shape.RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp)
                        else
                            androidx.compose.foundation.shape.RoundedCornerShape(18.dp, 18.dp, 18.dp, 4.dp)
                    )
                    .background(if (isOwn) Blue600 else ef.bgElevated)
                    .padding(10.dp, 10.dp)
            ) {
                Text(
                    msg.text,
                    fontSize   = 14.sp,
                    color      = if (isOwn) Color.White else ef.textPrimary,
                    lineHeight = 20.sp
                )
            }
            Spacer(Modifier.height(3.dp))
            MonoText("09:00", fontSize = 10.sp)
        }
    }
}
