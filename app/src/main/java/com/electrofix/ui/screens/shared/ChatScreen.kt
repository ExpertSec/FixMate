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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.electrofix.data.LocalAppContainer
import com.electrofix.data.model.ChatMessage
import com.electrofix.ui.components.common.*
import com.electrofix.ui.theme.*
import com.electrofix.ui.viewmodel.ChatViewModel
import com.electrofix.ui.viewmodel.OrderViewModel
import com.electrofix.ui.viewmodel.rememberViewModel
import kotlinx.coroutines.launch

@Composable
fun ChatScreen(
    orderId: String,
    isCustomer: Boolean,
    onBack: () -> Unit
) {
    val ef = MaterialTheme.efColors
    val container = LocalAppContainer.current
    val chatViewModel: ChatViewModel = rememberViewModel {
        ChatViewModel(container.chatRepository) { container.authRepository.currentAccessToken() }
    }
    val orderViewModel: OrderViewModel = rememberViewModel { OrderViewModel(container.orderRepository) }

    var inputText by remember { mutableStateOf("") }
    var myUserId by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()
    val scope     = rememberCoroutineScope()

    LaunchedEffect(orderId) {
        myUserId = container.authRepository.currentUserId()
        chatViewModel.loadHistoryThenConnect(orderId)
        orderViewModel.loadOrderDetail(orderId)
    }

    val messages = chatViewModel.messages
    val order = orderViewModel.selectedOrder
    val otherPartyName = if (isCustomer) (order?.technicianName?.ifBlank { "Teknisi" } ?: "Teknisi") else (order?.customerName ?: "Pelanggan")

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
                        initials = otherPartyName.take(2).uppercase(),
                        size     = 42.dp,
                        gradient = Brush.linearGradient(
                            if (isCustomer) listOf(Amber500, Color(0xFFD97706))
                            else listOf(Blue600, Color(0xFF1D4ED8))
                        )
                    )
                    Column(Modifier.weight(1f)) {
                        Text(
                            otherPartyName,
                            fontSize = 15.sp, fontWeight = FontWeight.Bold, color = ef.textPrimary
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(Modifier.size(6.dp).clip(CircleShape).background(if (chatViewModel.isConnected) Green400 else ef.textMuted))
                            Text(if (chatViewModel.isConnected) "Online sekarang" else "Menyambungkan...", fontSize = 11.sp, color = if (chatViewModel.isConnected) Green400 else ef.textMuted)
                        }
                    }
                }
                HorizontalDivider(color = ef.borderSubtle)
                // Order context chip
                if (order != null) {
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
                            Text(order.deviceCategory.emoji, fontSize = 16.sp)
                            Column(Modifier.weight(1f)) {
                                MonoText("#${order.id.take(8)}", color = Blue400)
                                Text(order.deviceName, fontSize = 12.sp, color = ef.textSecondary)
                            }
                            EfBadge(order.status)
                        }
                    }
                    HorizontalDivider(color = ef.borderSubtle)
                }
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
                                    chatViewModel.sendMessage(inputText)
                                    inputText = ""
                                    scope.launch { if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1) }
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
        if (chatViewModel.isLoading && messages.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Blue600)
            }
            return@Scaffold
        }
        if (chatViewModel.errorMessage != null && !chatViewModel.isConnected) {
            Column(
                Modifier.fillMaxSize().padding(padding).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("⚠️", fontSize = 32.sp)
                Spacer(Modifier.height(8.dp))
                Text(chatViewModel.errorMessage ?: "", color = ef.textSecondary, fontSize = 13.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(16.dp))
                EfButton("Coba Lagi", { chatViewModel.loadHistoryThenConnect(orderId) })
            }
            return@Scaffold
        }
        LazyColumn(
            state          = listState,
            modifier       = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text("Belum ada pesan. Mulai percakapan!", fontSize = 13.sp, color = ef.textMuted)
                    }
                }
            }
            items(messages, key = { it.id }) { msg ->
                ChatBubble(msg = msg, isOwn = msg.senderId == myUserId)
            }
        }
    }
}

// ── Chat bubble ───────────────────────────────────────────

@Composable
private fun ChatBubble(msg: ChatMessage, isOwn: Boolean) {
    val ef = MaterialTheme.efColors
    val timeFmt = remember { java.text.SimpleDateFormat("HH:mm", java.util.Locale("id", "ID")) }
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
            MonoText(timeFmt.format(msg.timestamp), fontSize = 10.sp)
        }
    }
}
