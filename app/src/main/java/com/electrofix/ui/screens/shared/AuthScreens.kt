package com.electrofix.ui.screens.shared

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.*
import com.electrofix.data.model.UserRole
import com.electrofix.ui.components.common.*
import com.electrofix.ui.theme.*

// ── Login Screen ──────────────────────────────────────────

@Composable
fun LoginScreen(
    role: UserRole,
    onLogin: () -> Unit,
    onRegister: () -> Unit,
    onBack: () -> Unit
) {
    val ef = MaterialTheme.efColors
    var email    by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }

    val isCustomer = role == UserRole.CUSTOMER
    val accentColor = if (isCustomer) Blue600 else Amber500

    Column(
        Modifier
            .fillMaxSize()
            .background(ef.bgBase)
            .verticalScroll(rememberScrollState())
    ) {
        // Header banner
        Box(
            Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF0A1628), Color(0xFF0D2550)),
                        start = Offset(0f, 0f), end = Offset(Float.POSITIVE_INFINITY, 200f)
                    )
                )
        ) {
            // Glow
            Box(Modifier.size(120.dp).align(Alignment.TopEnd).offset(20.dp, (-30).dp).blur(50.dp).background(accentColor.copy(.2f), CircleShape))
            IconButton(onClick = onBack, Modifier.padding(8.dp)) {
                Text("←", fontSize = 22.sp, color = Color(0xFFF0F6FF))
            }
            Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier.size(60.dp).clip(ShapeLg).background(accentColor.copy(.2f)),
                    contentAlignment = Alignment.Center
                ) { Text(if (isCustomer) "👤" else "🔧", fontSize = 28.sp) }
                Spacer(Modifier.height(10.dp))
                Text(
                    if (isCustomer) "Masuk sebagai Pelanggan" else "Masuk sebagai Teknisi",
                    fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFFF0F6FF)
                )
            }
        }

        Column(Modifier.padding(24.dp)) {
            Spacer(Modifier.height(8.dp))

            EfInput(
                value = email, onValueChange = { email = it },
                label = "Email", placeholder = "nama@email.com",
                leadingIcon = { Text("✉", fontSize = 16.sp, color = ef.textMuted) }
            )
            Spacer(Modifier.height(14.dp))

            EfInput(
                value = password, onValueChange = { password = it },
                label = "Password", placeholder = "Masukkan password",
                leadingIcon = { Text("🔒", fontSize = 16.sp, color = ef.textMuted) }
            )
            Spacer(Modifier.height(8.dp))

            Text(
                "Lupa password?", color = Blue600,
                fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.align(Alignment.End).clickable { }
            )
            Spacer(Modifier.height(24.dp))

            EfButton("Masuk", onLogin, Modifier.fillMaxWidth())
            Spacer(Modifier.height(20.dp))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                Text("Belum punya akun? ", fontSize = 14.sp, color = ef.textSecondary)
                Text(
                    "Daftar sekarang",
                    fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Blue600,
                    modifier = Modifier.clickable { onRegister() }
                )
            }
        }
    }
}

// ── Register Screen ───────────────────────────────────────

@Composable
fun RegisterScreen(
    role: UserRole,
    onDone: () -> Unit,
    onBack: () -> Unit
) {
    val ef = MaterialTheme.efColors
    var name     by remember { mutableStateOf("") }
    var email    by remember { mutableStateOf("") }
    var phone    by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPw by remember { mutableStateOf("") }

    Column(
        Modifier
            .fillMaxSize()
            .background(ef.bgBase)
    ) {
        EfTopBar(
            title  = if (role == UserRole.CUSTOMER) "Daftar Pelanggan" else "Daftar Teknisi",
            onBack = onBack
        )
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            EfInput(value = name, onValueChange = { name = it }, label = "Nama Lengkap", placeholder = "Nama lengkap Anda",
                leadingIcon = { Text("👤", fontSize = 16.sp, color = ef.textMuted) })
            Spacer(Modifier.height(14.dp))
            EfInput(value = email, onValueChange = { email = it }, label = "Email", placeholder = "nama@email.com",
                leadingIcon = { Text("✉", fontSize = 16.sp, color = ef.textMuted) })
            Spacer(Modifier.height(14.dp))
            EfInput(value = phone, onValueChange = { phone = it }, label = "Nomor HP", placeholder = "08xxxxxxxxxx",
                leadingIcon = { Text("📞", fontSize = 16.sp, color = ef.textMuted) })
            Spacer(Modifier.height(14.dp))
            EfInput(value = password, onValueChange = { password = it }, label = "Password", placeholder = "Minimal 8 karakter",
                leadingIcon = { Text("🔒", fontSize = 16.sp, color = ef.textMuted) })
            Spacer(Modifier.height(14.dp))
            EfInput(value = confirmPw, onValueChange = { confirmPw = it }, label = "Konfirmasi Password", placeholder = "Ulangi password",
                leadingIcon = { Text("🔒", fontSize = 16.sp, color = ef.textMuted) })
            Spacer(Modifier.height(28.dp))
            EfButton("Buat Akun", onDone, Modifier.fillMaxWidth())
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                Text("Sudah punya akun? ", fontSize = 14.sp, color = ef.textSecondary)
                Text("Masuk", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Blue600,
                    modifier = Modifier.clickable { onBack() })
            }
            Spacer(Modifier.height(40.dp))
        }
    }
}
