package com.electrofix.ui.screens.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.electrofix.data.model.UserRole
import com.electrofix.ui.components.common.EfButton
import com.electrofix.ui.theme.*

// ── Pending Approval Screen ────────────────────────────────
// Ditampilkan setelah Pelanggan/Teknisi menyelesaikan registrasi.
// Akun berstatus RegistrationStatus.PENDING sampai divalidasi oleh Admin.

@Composable
fun PendingApprovalScreen(
    role: UserRole,
    onBackToLogin: () -> Unit
) {
    val ef = MaterialTheme.efColors
    val roleLabel = if (role == UserRole.TECHNICIAN) "teknisi" else "pelanggan"

    Column(
        Modifier
            .fillMaxSize()
            .background(ef.bgBase)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(Amber500.copy(.15f)),
            contentAlignment = Alignment.Center
        ) { Text("⏳", fontSize = 44.sp) }

        Spacer(Modifier.height(24.dp))
        Text(
            "Menunggu Verifikasi Admin",
            fontSize = 20.sp, fontWeight = FontWeight.ExtraBold,
            color = ef.textPrimary, textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(10.dp))
        Text(
            "Pendaftaran akun $roleLabel Anda sudah kami terima dan sedang " +
                "ditinjau oleh Admin. Anda akan bisa login setelah akun disetujui.",
            fontSize = 14.sp, color = ef.textSecondary,
            textAlign = TextAlign.Center, lineHeight = 20.sp
        )
        Spacer(Modifier.height(32.dp))
        EfButton("Kembali ke Login", onBackToLogin, Modifier.fillMaxWidth())
    }
}
