package com.electrofix.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Breakpoints
 * ─────────────────────────────
 * Compact  : width < 600dp   → phone portrait
 * Medium   : 600..840dp      → phone landscape / small tablet
 * Expanded : > 840dp         → tablet / large tablet
 */
enum class WindowWidthClass { COMPACT, MEDIUM, EXPANDED }

@Composable
fun rememberWindowWidthClass(): WindowWidthClass {
    val config = LocalConfiguration.current
    return when {
        config.screenWidthDp < 600  -> WindowWidthClass.COMPACT
        config.screenWidthDp < 840  -> WindowWidthClass.MEDIUM
        else                         -> WindowWidthClass.EXPANDED
    }
}

/** True when device is tablet-sized or larger */
@Composable
fun isTablet(): Boolean = rememberWindowWidthClass() != WindowWidthClass.COMPACT

/**
 * Returns a responsive horizontal padding:
 *  - Compact  → 0dp  (caller applies its own 20dp padding)
 *  - Medium   → extra 24dp each side
 *  - Expanded → centres content in a 860dp max-width container
 */
@Composable
fun adaptiveHorizontalPadding(): Dp {
    return when (rememberWindowWidthClass()) {
        WindowWidthClass.COMPACT  -> 0.dp
        WindowWidthClass.MEDIUM   -> 24.dp
        WindowWidthClass.EXPANDED -> 64.dp
    }
}

/**
 * Adaptive column count for order grids:
 *  - Compact  → 1 column
 *  - Medium   → 2 columns
 *  - Expanded → 3 columns
 */
@Composable
fun adaptiveGridColumns(): Int = when (rememberWindowWidthClass()) {
    WindowWidthClass.COMPACT  -> 1
    WindowWidthClass.MEDIUM   -> 2
    WindowWidthClass.EXPANDED -> 3
}
