package com.electrofix.ui.screens.shared

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.*
import com.electrofix.data.model.UserRole
import com.electrofix.ui.components.common.*
import com.electrofix.ui.theme.*
import kotlinx.coroutines.delay

// ── Splash Screen ─────────────────────────────────────────

@Composable
fun SplashScreen(onNavigate: () -> Unit) {
    val alpha by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(800),
        label = "splash_alpha"
    )
    val scale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(Spring.DampingRatioMediumBouncy),
        label = "splash_scale"
    )

    LaunchedEffect(Unit) {
        delay(2200)
        onNavigate()
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF070E1A), Color(0xFF0D2550), Color(0xFF070E1A)),
                    start = Offset(0f, 0f), end = Offset(0f, Float.POSITIVE_INFINITY)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Glow orb
        Box(
            Modifier
                .size(200.dp)
                .offset(y = (-80).dp)
                .blur(60.dp)
                .background(Blue600.copy(.25f), CircleShape)
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .alpha(alpha)
                .scale(scale)
        ) {
            // Logo tile
            Box(
                Modifier
                    .size(80.dp)
                    .clip(ShapeXl)
                    .background(
                        Brush.linearGradient(listOf(Blue600, Color(0xFF1D4ED8)))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text("⚡", fontSize = 40.sp)
            }
            Spacer(Modifier.height(20.dp))
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(color = Color(0xFFF0F6FF))) { append("Electro") }
                    withStyle(SpanStyle(color = Amber400)) { append("Fix") }
                },
                fontSize = 34.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.5).sp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Servis elektronik cepat & transparan",
                fontSize = 14.sp,
                color = Color(0xFF8BA8CC)
            )
            Spacer(Modifier.height(40.dp))
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                strokeWidth = 2.dp,
                color = Blue600.copy(.5f)
            )
        }
    }
}

// ── Role Select Screen ────────────────────────────────────

@Composable
fun RoleSelectScreen(
    onCustomerSelected: () -> Unit,
    onTechnicianSelected: () -> Unit,
    onAdminSelected: () -> Unit = {}
) {
    var selectedRole by remember { mutableStateOf<UserRole?>(null) }

    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF070E1A), Color(0xFF0D2550)),
                    start = Offset(0f, 0f), end = Offset(0f, Float.POSITIVE_INFINITY)
                )
            )
    ) {
        // Circuit-like decorative lines
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width; val h = size.height
            val stroke = androidx.compose.ui.graphics.drawscope.Stroke(2f)
            val paint = Color.White.copy(.05f)
            drawLine(paint, Offset(w * .1f, 0f), Offset(w * .1f, h * .3f), 2f)
            drawLine(paint, Offset(w * .1f, h * .3f), Offset(w * .4f, h * .3f), 2f)
            drawLine(paint, Offset(w * .4f, h * .3f), Offset(w * .4f, h * .55f), 2f)
            drawCircle(paint, 8f, Offset(w * .1f, h * .3f))
            drawCircle(paint, 8f, Offset(w * .4f, h * .55f))
            drawLine(paint, Offset(w * .9f, h * .15f), Offset(w * .9f, h * .45f), 2f)
            drawLine(paint, Offset(w * .6f, h * .45f), Offset(w * .9f, h * .45f), 2f)
            drawCircle(paint, 8f, Offset(w * .9f, h * .45f))
        }

        // Glow orb
        Box(
            Modifier
                .size(240.dp)
                .align(Alignment.TopCenter)
                .offset(y = (-40).dp)
                .blur(80.dp)
                .background(Blue600.copy(.2f), CircleShape)
        )

        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(Modifier.height(60.dp))

            Box(
                Modifier
                    .size(80.dp)
                    .clip(ShapeXl)
                    .background(Brush.linearGradient(listOf(Blue600, Color(0xFF1D4ED8)))),
                contentAlignment = Alignment.Center
            ) { Text("⚡", fontSize = 40.sp) }

            Spacer(Modifier.height(20.dp))
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(color = Color(0xFFF0F6FF))) { append("Electro") }
                    withStyle(SpanStyle(color = Amber400)) { append("Fix") }
                },
                fontSize = 30.sp, fontWeight = FontWeight.ExtraBold
            )
            Text("Servis elektronik cepat & transparan",
                fontSize = 14.sp, color = Color(0xFF8BA8CC),
                modifier = Modifier.padding(top = 6.dp, bottom = 40.dp)
            )

            Text("Masuk sebagai",
                fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                color = Color(0xFF4A6585), letterSpacing = .8.sp,
                modifier = Modifier.padding(bottom = 14.dp)
            )

            // Customer role card
            RoleCard(
                emoji     = "👤",
                emojiColor= Blue600,
                title     = "Pelanggan",
                subtitle  = "Ajukan servis & lacak progress",
                selected  = selectedRole == UserRole.CUSTOMER,
                onClick   = { selectedRole = UserRole.CUSTOMER }
            )
            Spacer(Modifier.height(10.dp))
            // Technician role card
            RoleCard(
                emoji     = "🔧",
                emojiColor= Amber500,
                title     = "Teknisi",
                subtitle  = "Terima & kerjakan pesanan servis",
                selected  = selectedRole == UserRole.TECHNICIAN,
                onClick   = { selectedRole = UserRole.TECHNICIAN }
            )
            Spacer(Modifier.height(10.dp))
            // Admin role card
            RoleCard(
                emoji     = "🛡️",
                emojiColor= Purple500,
                title     = "Admin",
                subtitle  = "Verifikasi pendaftaran & kelola akun",
                selected  = selectedRole == UserRole.ADMIN,
                onClick   = { selectedRole = UserRole.ADMIN }
            )

            Spacer(Modifier.height(24.dp))

            EfButton(
                text    = "Lanjutkan →",
                onClick = {
                    when (selectedRole) {
                        UserRole.CUSTOMER    -> onCustomerSelected()
                        UserRole.TECHNICIAN  -> onTechnicianSelected()
                        UserRole.ADMIN       -> onAdminSelected()
                        null -> {}
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled  = selectedRole != null
            )
            Spacer(Modifier.height(80.dp))
        }
    }
}

@Composable
private fun RoleCard(
    emoji: String, emojiColor: Color, title: String,
    subtitle: String, selected: Boolean, onClick: () -> Unit
) {
    val bg     = if (selected) Blue600.copy(.15f) else Color.White.copy(.05f)
    val border = if (selected) Blue600.copy(.5f)  else Color.White.copy(.10f)
    val borderW = if (selected) 1.5.dp else 1.dp

    Row(
        Modifier
            .fillMaxWidth()
            .clip(ShapeXl)
            .background(bg)
            .border(borderW, border, ShapeXl)
            .clickable { onClick() }
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            Modifier
                .size(50.dp)
                .clip(ShapeMd)
                .background(emojiColor.copy(.18f)),
            contentAlignment = Alignment.Center
        ) { Text(emoji, fontSize = 24.sp) }

        Column {
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFFF0F6FF))
            Text(subtitle, fontSize = 12.sp, color = Color(0xFF8BA8CC), modifier = Modifier.padding(top = 2.dp))
        }
    }
}
