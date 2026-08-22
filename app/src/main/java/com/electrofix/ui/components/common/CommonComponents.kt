package com.electrofix.ui.components.common

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.compose.material3.ButtonDefaults
//import androidx.tv.material3.OutlinedButtonDefaults
//import androidx.tv.material3.OutlinedButtonDefaults
import com.electrofix.data.model.OrderStatus
import com.electrofix.ui.theme.*

// ── EfBadge ───────────────────────────────────────────────

@Composable
fun EfBadge(status: OrderStatus) {
    val (label, bg, tint) = when (status) {
        OrderStatus.PENDING_CONFIRMATION -> Triple("Menunggu Konfirmasi", Amber500.copy(.12f), Amber400)
        OrderStatus.PENDING        -> Triple("Menunggu",      Amber500.copy(.12f), Amber400)
        OrderStatus.ACCEPTED       -> Triple("Diterima",      Blue600.copy(.12f),  Blue400)
        OrderStatus.RECEIVED       -> Triple("Barang Diterima", Blue600.copy(.12f), Blue400)
        OrderStatus.IN_QUEUE       -> Triple("Antrian",       Purple500.copy(.12f), Purple500)
        OrderStatus.IN_PROGRESS    -> Triple("Dikerjakan",    Blue600.copy(.12f),  Blue400)
        OrderStatus.QUALITY_CHECK  -> Triple("QC",            Amber500.copy(.12f), Amber400)
        OrderStatus.DONE           -> Triple("Selesai",       Green500.copy(.12f), Green400)
        OrderStatus.REJECTED       -> Triple("Ditolak",       Red500.copy(.12f),   Red400)
        OrderStatus.CANCELLED      -> Triple("Dibatalkan",    Red500.copy(.12f),   Red400)
    }

    val isActive = status == OrderStatus.IN_PROGRESS
    val infiniteTransition = rememberInfiniteTransition(label = "badge")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 1f, targetValue = if (isActive) 0.3f else 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "dot"
    )

    Surface(
        shape = CircleShape,
        color = bg,
        modifier = Modifier.wrapContentWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = if (isActive) alpha else 1f))
            )
            Text(
                text = label,
                color = tint,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

// ── EfTopBar ──────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EfTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    actionText: String? = null,
    onAction: (() -> Unit)? = null
) {
    val ef = MaterialTheme.efColors
    TopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = ef.textPrimary
            )
        },
        navigationIcon = if (onBack != null) {{
            IconButton(onClick = onBack) {
                Text("←", fontSize = 22.sp, color = ef.textPrimary)
            }
        }} else ({}),
        actions = {
            if (actionText != null && onAction != null) {
                TextButton(onClick = onAction) {
                    Text(
                        text = actionText,
                        color = Blue600,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = ef.bgSurface
        )
    )
    HorizontalDivider(color = ef.borderSubtle, thickness = 1.dp)
}

// ── EfButton ──────────────────────────────────────────────

@Composable
fun EfButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    variant: ButtonVariant = ButtonVariant.PRIMARY
) {
    val ef = MaterialTheme.efColors
    when (variant) {
        ButtonVariant.PRIMARY -> Button(
            onClick  = onClick,
            modifier = modifier.height(50.dp),
            enabled  = enabled,
            shape    = ShapeMd,
            colors   = ButtonDefaults.buttonColors(
                containerColor = Blue600,
                contentColor   = Color.White
            )
        ) { Text(text, fontWeight = FontWeight.SemiBold, fontSize = 15.sp) }

        ButtonVariant.SECONDARY -> OutlinedButton(
            onClick  = onClick,
            modifier = modifier.height(46.dp),
            enabled  = enabled,
            shape    = ShapeMd,
            colors   = ButtonDefaults.outlinedButtonColors(
                contentColor   = Blue600,
                containerColor = Blue600.copy(.08f)
            ),
            border = BorderStroke(1.dp, ef.borderColor)
        ) { Text(text, fontWeight = FontWeight.SemiBold, fontSize = 13.sp) }

        ButtonVariant.DANGER -> Button(
            onClick  = onClick,
            modifier = modifier.height(46.dp),
            enabled  = enabled,
            shape    = ShapeMd,
            colors   = ButtonDefaults.buttonColors(
                containerColor = Red500.copy(.12f),
                contentColor   = Red400
            )
        ) { Text(text, fontWeight = FontWeight.SemiBold, fontSize = 13.sp) }
    }
}

enum class ButtonVariant { PRIMARY, SECONDARY, DANGER }

// ── EfInput ───────────────────────────────────────────────

@Composable
fun EfInput(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String = "",
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null,
    maxLines: Int = 1,
    readOnly: Boolean = false
) {
    val ef = MaterialTheme.efColors
    Column(modifier = modifier) {
        Text(
            text     = label.uppercase(),
            style    = MaterialTheme.typography.labelMedium,
            color    = ef.textSecondary,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        OutlinedTextField(
            value         = value,
            onValueChange = onValueChange,
            placeholder   = { Text(placeholder, color = ef.textMuted, fontSize = 14.sp) },
            leadingIcon   = leadingIcon,
            maxLines      = maxLines,
            readOnly      = readOnly,
            modifier      = Modifier.fillMaxWidth(),
            shape         = ShapeMd,
            textStyle     = LocalTextStyle.current.copy(
                color    = ef.textPrimary,
                fontSize = 14.sp
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor   = Blue600,
                unfocusedBorderColor = ef.borderSubtle,
                focusedContainerColor   = ef.bgInput,
                unfocusedContainerColor = ef.bgInput,
                cursorColor          = Blue600
            )
        )
    }
}

// ── EfCard ────────────────────────────────────────────────

@Composable
fun EfCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val ef = MaterialTheme.efColors
    val base = Modifier
        .fillMaxWidth()
        .clip(ShapeLg)
        .background(ef.bgCard)
        .border(1.dp, ef.borderSubtle, ShapeLg)
    Surface(
        modifier = (if (onClick != null) base.clickable { onClick() } else base).then(modifier),
        color    = Color.Transparent,
        shape    = ShapeLg
    ) {
        Column(Modifier.padding(16.dp), content = content)
    }
}

// ── EfAvatar ──────────────────────────────────────────────

@Composable
fun EfAvatar(
    initials: String,
    size: Dp = 42.dp,
    gradient: Brush = Brush.linearGradient(listOf(Blue600, Color(0xFF1D4ED8)))
) {
    Box(
        Modifier
            .size(size)
            .clip(CircleShape)
            .background(gradient),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text       = initials.take(2).uppercase(),
            color      = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize   = (size.value * 0.35f).sp
        )
    }
}

// ── Shimmer Loading ───────────────────────────────────────

@Composable
fun ShimmerBox(
    modifier: Modifier = Modifier,
    shape: Shape = ShapeMd
) {
    val ef = MaterialTheme.efColors
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim by transition.animateFloat(
        initialValue = 0f, targetValue = 1000f,
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing)),
        label = "shimmer_anim"
    )
    Box(
        modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(ef.bgElevated, ef.bgInput, ef.bgElevated),
                    start  = Offset(translateAnim - 300f, 0f),
                    end    = Offset(translateAnim, 0f)
                )
            )
    )
}

// ── Section Header ────────────────────────────────────────

@Composable
fun SectionHeader(
    title: String,
    action: String? = null,
    onAction: (() -> Unit)? = null
) {
    val ef = MaterialTheme.efColors
    Row(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment     = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = ef.textPrimary, fontWeight = FontWeight.Bold)
        if (action != null && onAction != null) {
            Text(
                text     = action,
                color    = Blue600,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable { onAction() }
            )
        }
    }
}

// ── EfDivider ─────────────────────────────────────────────

@Composable
fun EfDivider(modifier: Modifier = Modifier) {
    val ef = MaterialTheme.efColors
    HorizontalDivider(modifier, color = ef.borderSubtle, thickness = 1.dp)
}

// ── Mono text (IDs, prices) ───────────────────────────────

@Composable
fun MonoText(
    text: String,
    color: Color = MaterialTheme.efColors.textMuted,
    fontSize: TextUnit = 11.sp,
    fontWeight: FontWeight = FontWeight.SemiBold
) = Text(text, color = color, fontSize = fontSize, fontWeight = fontWeight, fontFamily = FontFamily.Monospace)

// ── Star Rating ───────────────────────────────────────────

@Composable
fun StarRating(
    rating: Int,
    onRatingChange: ((Int) -> Unit)? = null,
    size: Dp = 32.dp
) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        (1..5).forEach { i ->
            Text(
                text     = "★",
                fontSize = size.value.sp,
                color    = if (i <= rating) Amber400 else MaterialTheme.efColors.borderSubtle.copy(alpha = .4f),
                modifier = if (onRatingChange != null) Modifier.clickable { onRatingChange(i) } else Modifier
            )
        }
    }
}

// ── Bottom Nav Bar ────────────────────────────────────────

data class BottomNavItem(
    val label: String,
    val emoji: String,
    val route: String,
    val badgeCount: Int = 0
)

@Composable
fun EfBottomNav(
    items: List<BottomNavItem>,
    currentRoute: String,
    onItemClick: (String) -> Unit
) {
    val ef = MaterialTheme.efColors
    NavigationBar(
        containerColor = ef.bgSurface,
        tonalElevation = 0.dp
    ) {
        items.forEach { item ->
            NavigationBarItem(
                selected = currentRoute == item.route,
                onClick  = { onItemClick(item.route) },
                icon     = {
                    BadgedBox(badge = {
                        if (item.badgeCount > 0) Badge(containerColor = Red500) {
                            Text(item.badgeCount.toString(), color = Color.White, fontSize = 9.sp)
                        }
                    }) {
                        Text(item.emoji, fontSize = 20.sp)
                    }
                },
                label = {
                    Text(
                        item.label, fontSize = 10.sp,
                        color = if (currentRoute == item.route) Blue600 else ef.textMuted
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor   = Blue600,
                    unselectedIconColor = ef.textMuted,
                    indicatorColor      = Blue600.copy(.12f)
                )
            )
        }
    }
    HorizontalDivider(color = ef.borderSubtle, thickness = 1.dp)
}

// ── Empty State ───────────────────────────────────────────

@Composable
fun EmptyState(
    emoji: String,
    title: String,
    description: String,
    action: (@Composable () -> Unit)? = null
) {
    val ef = MaterialTheme.efColors
    Column(
        Modifier
            .fillMaxWidth()
            .padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(emoji, fontSize = 48.sp)
        Spacer(Modifier.height(12.dp))
        Text(title, style = MaterialTheme.typography.headlineSmall, color = ef.textPrimary, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(description, fontSize = 13.sp, color = ef.textSecondary, textAlign = TextAlign.Center, lineHeight = 20.sp)
        if (action != null) { Spacer(Modifier.height(20.dp)); action() }
    }
}

// ── Photo Upload Row ──────────────────────────────────────

@Composable
fun PhotoUploadRow(
    imageUris: List<String>,
    onAddClick: () -> Unit,
    onRemove: (Int) -> Unit
) {
    val ef = MaterialTheme.efColors
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        imageUris.forEachIndexed { i, _ ->
            Box(
                Modifier
                    .size(70.dp)
                    .clip(ShapeMd)
                    .background(ef.bgElevated)
                    .border(1.dp, ef.borderSubtle, ShapeMd)
            ) {
                // AsyncImage would go here (Coil)
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("🖼", fontSize = 24.sp)
                }
                Box(
                    Modifier
                        .size(18.dp)
                        .align(Alignment.TopEnd)
                        .offset((-4).dp, 4.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(.7f))
                        .clickable { onRemove(i) },
                    contentAlignment = Alignment.Center
                ) {
                    Text("✕", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        // Add button
        Box(
            Modifier
                .size(70.dp)
                .clip(ShapeMd)
                .background(Blue600.copy(.08f))
                .border(2.dp, Blue600.copy(.3f), ShapeMd)
                .clickable { onAddClick() },
            contentAlignment = Alignment.Center
        ) {
            Text("+", fontSize = 28.sp, color = Blue600, fontWeight = FontWeight.Light)
        }
    }
}
