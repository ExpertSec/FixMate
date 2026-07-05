package com.electrofix.ui.components.tracking

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.electrofix.data.model.OrderStatus
import com.electrofix.ui.theme.*

/**
 * Horizontal compact tracker — used inside tablet detail pane
 * and order cards on expanded screens.
 */
@Composable
fun HorizontalPcbTrack(
    currentStatus: OrderStatus,
    modifier: Modifier = Modifier
) {
    val ef = MaterialTheme.efColors
    val steps = listOf(
        OrderStatus.PENDING       to "Terkirim",
        OrderStatus.ACCEPTED      to "Diterima",
        OrderStatus.IN_PROGRESS   to "Dikerjakan",
        OrderStatus.QUALITY_CHECK to "QC",
        OrderStatus.DONE          to "Selesai"
    )
    val currentIdx = steps.indexOfFirst { it.first == currentStatus }.coerceAtLeast(0)

    Row(
        modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        steps.forEachIndexed { i, (_, label) ->
            val isDone   = i < currentIdx
            val isActive = i == currentIdx

            // Node
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.wrapContentWidth()
            ) {
                HNodeCircle(isDone = isDone, isActive = isActive, number = i + 1)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = label,
                    fontSize = 9.sp,
                    fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                    color = when {
                        isActive -> Blue400
                        isDone   -> Green400
                        else     -> ef.textMuted
                    },
                    maxLines = 1
                )
            }

            // Connector line
            if (i < steps.size - 1) {
                Box(
                    Modifier
                        .weight(1f)
                        .height(2.dp)
                        .padding(bottom = 18.dp) // align with node center
                        .background(
                            when {
                                i < currentIdx     -> Brush.horizontalGradient(listOf(Green500.copy(.7f), Green500.copy(.7f)))
                                i == currentIdx    -> Brush.horizontalGradient(listOf(Blue600, ef.borderSubtle))
                                else               -> Brush.horizontalGradient(listOf(ef.borderSubtle, ef.borderSubtle))
                            }
                        )
                )
            }
        }
    }
}

@Composable
private fun HNodeCircle(isDone: Boolean, isActive: Boolean, number: Int) {
    val glowAlpha by rememberInfiniteTransition(label = "hglow").animateFloat(
        initialValue = .3f, targetValue = .8f,
        animationSpec = infiniteRepeatable(tween(1600), RepeatMode.Reverse),
        label = "hglow_a"
    )

    val bg = when {
        isDone   -> Green500
        isActive -> Blue600
        else     -> Color.Transparent
    }
    val borderColor = when {
        isDone   -> Green500
        isActive -> Blue600
        else     -> MaterialTheme.efColors.borderColor
    }

    Box(
        Modifier
            .size(26.dp)
            .clip(CircleShape)
            .background(bg)
            .border(1.5.dp, borderColor, CircleShape)
            .then(
                if (isActive) Modifier.background(
                    Blue600.copy(glowAlpha * .3f), CircleShape
                ) else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (isDone) "✓" else "$number",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = when {
                isDone || isActive -> Color.White
                else               -> MaterialTheme.efColors.textMuted
            },
            fontFamily = FontFamily.Monospace
        )
    }
}
