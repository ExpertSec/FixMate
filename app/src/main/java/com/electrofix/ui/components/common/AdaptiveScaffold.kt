package com.electrofix.ui.components.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.*
import com.electrofix.ui.theme.*
import com.electrofix.util.WindowWidthClass
import com.electrofix.util.rememberWindowWidthClass

/**
 * AdaptiveScaffold
 * ──────────────────────────────────────────────────────────
 * Compact  → standard single-pane Scaffold
 * Medium+  → dual-pane: permanent sidebar on the left
 *            + content area on the right
 *
 * Usage:
 *   AdaptiveScaffold(
 *       sidebarContent = { SidebarNav(...) },
 *       content        = { LazyColumn { … } }
 *   )
 */
@Composable
fun AdaptiveScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    sidebarContent: @Composable ColumnScope.() -> Unit = {},
    sidebarWidth: Dp = 260.dp,
    content: @Composable (PaddingValues) -> Unit
) {
    val windowClass = rememberWindowWidthClass()
    val ef = MaterialTheme.efColors

    if (windowClass == WindowWidthClass.COMPACT) {
        // ── Phone layout ──────────────────────────────────
        Scaffold(
            modifier             = modifier,
            topBar               = topBar,
            bottomBar            = bottomBar,
            floatingActionButton = floatingActionButton,
            containerColor       = ef.bgBase
        ) { padding ->
            content(padding)
        }
    } else {
        // ── Tablet layout ─────────────────────────────────
        Row(
            modifier
                .fillMaxSize()
                .background(ef.bgBase)
        ) {
            // Permanent sidebar
            Column(
                Modifier
                    .width(sidebarWidth)
                    .fillMaxHeight()
                    .background(ef.bgSurface),
                content = sidebarContent
            )

            // Vertical divider
            Box(
                Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(ef.borderSubtle)
            )

            // Main content pane
            Box(Modifier.weight(1f).fillMaxHeight()) {
                Scaffold(
                    topBar               = topBar,
                    floatingActionButton = floatingActionButton,
                    containerColor       = ef.bgBase
                ) { padding ->
                    content(padding)
                }
            }
        }
    }
}

// ── Tablet Sidebar Navigation ─────────────────────────────

data class SidebarNavItem(
    val emoji: String,
    val label: String,
    val route: String,
    val badgeCount: Int = 0
)

@Composable
fun TabletSidebar(
    appName: String,
    userInitials: String,
    userName: String,
    userSubtitle: String,
    items: List<SidebarNavItem>,
    currentRoute: String,
    onItemClick: (String) -> Unit,
    headerContent: @Composable ColumnScope.() -> Unit = {},
    bottomContent: @Composable ColumnScope.() -> Unit = {}
) {
    val ef = MaterialTheme.efColors

    Column(Modifier.fillMaxHeight()) {
        // App logo
        Column(Modifier.padding(16.dp, 20.dp, 16.dp, 12.dp)) {
            MonoText(
                text      = "⚡ $appName",
                color     = Blue600,
                fontSize  = 16.sp,
                fontWeight= androidx.compose.ui.text.font.FontWeight.Bold
            )
        }

        // User chip
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp)
                .background(ef.bgElevated, ShapeMd)
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment     = androidx.compose.ui.Alignment.CenterVertically
        ) {
            EfAvatar(userInitials, 34.dp)
            Column {
                androidx.compose.material3.Text(
                    userName, fontSize = 13.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    color = ef.textPrimary
                )
                androidx.compose.material3.Text(
                    userSubtitle, fontSize = 10.sp, color = ef.textMuted
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        headerContent()

        // Nav items
        Column(
            Modifier
                .weight(1f)
                .padding(8.dp)
                .verticalScroll(androidx.compose.foundation.rememberScrollState())
        ) {
            items.forEach { item ->
                val isSelected = currentRoute == item.route
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp)
                        .background(
                            if (isSelected) Blue600.copy(.12f) else Color.Transparent,
                            ShapeMd
                        )
                        .then(
                            if (!isSelected) Modifier else Modifier
                        )
                        .clickable(
                            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                            indication = null
                        ) { onItemClick(item.route) }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    androidx.compose.material3.Text(item.emoji, fontSize = 18.sp)
                    androidx.compose.material3.Text(
                        item.label,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) androidx.compose.ui.text.font.FontWeight.SemiBold
                                     else androidx.compose.ui.text.font.FontWeight.Normal,
                        color = if (isSelected) Blue600 else ef.textSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    if (item.badgeCount > 0) {
                        Box(
                            Modifier
                                .background(
                                    if (item.badgeCount > 0) Blue600 else Color.Transparent,
                                    ShapeCircle
                                )
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            androidx.compose.material3.Text(
                                "${item.badgeCount}",
                                fontSize  = 10.sp,
                                color     = Color.White,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Bottom slot (logout, settings)
        HorizontalDivider(color = ef.borderSubtle)
        Column(Modifier.padding(8.dp, 8.dp, 8.dp, 24.dp), content = bottomContent)
    }
}
