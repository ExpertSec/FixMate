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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.*
import com.electrofix.data.AppContainer
import com.electrofix.data.LocalAppContainer
import com.electrofix.data.model.UserRole
import com.electrofix.ui.components.common.*
import com.electrofix.ui.theme.*
import com.electrofix.ui.viewmodel.AuthViewModel
import com.electrofix.ui.viewmodel.rememberViewModel

// ── Login Screen ──────────────────────────────────────────

@Composable
fun LoginScreen(
    role: UserRole,
    onLogin: () -> Unit,
    onRegister: () -> Unit,
    onBack: () -> Unit
) {
    val ef = MaterialTheme.efColors
    val container = LocalAppContainer.current
    val viewModel: AuthViewModel = rememberViewModel { AuthViewModel(container.authRepository) }
    var email    by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPass by remember { mutableStateOf(false) }

    val isCustomer = role == UserRole.CUSTOMER
    val isAdmin = role == UserRole.ADMIN
    val accentColor = when (role) {
        UserRole.CUSTOMER   -> Blue600
        UserRole.TECHNICIAN -> Amber500
        UserRole.ADMIN      -> Purple500
    }
    val roleEmoji = when (role) {
        UserRole.CUSTOMER   -> "👤"
        UserRole.TECHNICIAN -> "🔧"
        UserRole.ADMIN      -> "🛡️"
    }
    val roleLabel = when (role) {
        UserRole.CUSTOMER   -> "Masuk sebagai Pelanggan"
        UserRole.TECHNICIAN -> "Masuk sebagai Teknisi"
        UserRole.ADMIN      -> "Masuk sebagai Admin"
    }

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
                ) { Text(roleEmoji, fontSize = 28.sp) }
                Spacer(Modifier.height(10.dp))
                Text(
                    roleLabel,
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

            if (viewModel.errorMessage != null) {
                Text(
                    viewModel.errorMessage ?: "",
                    color = Red400, fontSize = 13.sp, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                )
            }

            EfButton(
                text = if (viewModel.isLoading) "Memproses..." else "Masuk",
                onClick = {
                    if (!viewModel.isLoading) {
                        viewModel.login(email.trim(), password, role) { onLogin() }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !viewModel.isLoading
            )

            if (!isAdmin) {
                Spacer(Modifier.height(14.dp))
                Text(
                    "Akun baru perlu diverifikasi Admin sebelum bisa login.",
                    fontSize = 12.sp, color = ef.textMuted, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    Text("Belum punya akun? ", fontSize = 14.sp, color = ef.textSecondary)
                    Text(
                        "Daftar sekarang",
                        fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Blue600,
                        modifier = Modifier.clickable { onRegister() }
                    )
                }
            } else {
                Spacer(Modifier.height(20.dp))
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
    val container = LocalAppContainer.current
    val viewModel: AuthViewModel = rememberViewModel { AuthViewModel(container.authRepository) }
    var name     by remember { mutableStateOf("") }
    var email    by remember { mutableStateOf("") }
    var phone    by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPw by remember { mutableStateOf("") }
    var specialization by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }
    val isTechnician = role == UserRole.TECHNICIAN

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
            if (isTechnician) {
                Spacer(Modifier.height(14.dp))
                EfInput(value = specialization, onValueChange = { specialization = it }, label = "Keahlian / Spesialisasi",
                    placeholder = "cth. Smartphone & Laptop",
                    leadingIcon = { Text("🔧", fontSize = 16.sp, color = ef.textMuted) })
            }
            Spacer(Modifier.height(14.dp))
            EfInput(value = password, onValueChange = { password = it }, label = "Password", placeholder = "Minimal 8 karakter",
                leadingIcon = { Text("🔒", fontSize = 16.sp, color = ef.textMuted) })
            Spacer(Modifier.height(14.dp))
            EfInput(value = confirmPw, onValueChange = { confirmPw = it }, label = "Konfirmasi Password", placeholder = "Ulangi password",
                leadingIcon = { Text("🔒", fontSize = 16.sp, color = ef.textMuted) })
            Spacer(Modifier.height(16.dp))
            Text(
                "Pendaftaran akan diverifikasi Admin terlebih dahulu sebelum akun Anda bisa digunakan untuk login.",
                fontSize = 12.sp, color = ef.textMuted, lineHeight = 17.sp
            )
            val displayedError = validationError ?: viewModel.errorMessage
            if (displayedError != null) {
                Spacer(Modifier.height(12.dp))
                Text(displayedError, color = Red400, fontSize = 13.sp)
            }
            Spacer(Modifier.height(16.dp))
            EfButton(
                text = if (viewModel.isLoading) "Memproses..." else "Daftar & Ajukan Verifikasi",
                onClick = {
                    validationError = null
                    viewModel.clearError()
                    when {
                        name.isBlank() || email.isBlank() || phone.isBlank() -> validationError = "Lengkapi semua data wajib"
                        isTechnician && specialization.isBlank() -> validationError = "Spesialisasi wajib diisi untuk teknisi"
                        password.length < 8 -> validationError = "Password minimal 8 karakter"
                        password != confirmPw -> validationError = "Konfirmasi password tidak cocok"
                        else -> viewModel.register(
                            name = name.trim(), email = email.trim(), password = password,
                            phone = phone.trim(), role = role, specialization = specialization.trim(),
                            onSuccess = onDone
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !viewModel.isLoading
            )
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
