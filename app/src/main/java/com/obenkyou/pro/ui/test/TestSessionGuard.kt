package com.obenkyou.pro.ui.test

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette

/**
 * Guard sesi tes yang dipakai ulang oleh seluruh layar tes (Kanji: Find & Recognise,
 * Kosakata, Partikel, Kana, Angka).
 *
 * 1. Saat layar tes dibuka dan masih tersimpan progres sesi untuk (kategori, mode)
 *    yang sama, munculkan pilihan **Lanjutkan Tes** atau **Mulai Ulang (New)**.
 * 2. Saat pengguna menekan tombol Back di tengah sesi yang belum selesai,
 *    munculkan peringatan **Simpan Progres** atau **Buang Progres**.
 *
 * Nilai balik fungsi ini harus dipakai sebagai aksi tombol back pada TopBar layar tes,
 * agar setiap jalur keluar melewati konfirmasi. [moduleLabel] adalah nama modul + mode
 * (misal "Find Kanji — Tebak Karakter") sehingga popup terlihat jelas milik modul yang mana:
 * progres Find Kanji dan Recognise Kanji memang tersimpan terpisah.
 */
@Composable
fun rememberTestExitGuard(
    session: TestSessionState,
    moduleLabel: String,
    onExit: () -> Unit,
    promptResumeOnEntry: Boolean = true
): () -> Unit {
    val hasUnfinishedSession = !session.finished && session.index > 0

    // rememberSaveable: progres tersimpan tidak boleh memicu dialog berulang kali
    // ketika pengguna kembali dari layar detail tanpa keluar dari sesi tes.
    var resumePrompted by rememberSaveable { mutableStateOf(false) }
    var showResumeDialog by rememberSaveable { mutableStateOf(false) }
    var showLeaveDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (resumePrompted) return@LaunchedEffect
        resumePrompted = true
        if (promptResumeOnEntry && hasUnfinishedSession) showResumeDialog = true
    }

    // Satu-satunya jalur keluar layar tes. Sesi yang sudah tuntas langsung dibersihkan,
    // supaya membuka modul tes berikutnya memulai sesi baru, bukan layar hasil tes lama.
    val onBack: () -> Unit = {
        when {
            session.finished -> {
                session.restart()
                onExit()
            }
            hasUnfinishedSession -> showLeaveDialog = true
            else -> onExit()
        }
    }

    BackHandler(enabled = !showResumeDialog && !showLeaveDialog) {
        onBack()
    }

    if (showResumeDialog) {
        ResumeTestSessionDialog(
            moduleLabel = moduleLabel,
            answeredCount = session.index,
            total = session.total,
            score = session.score,
            errors = session.errors,
            onContinue = { showResumeDialog = false },
            onStartOver = {
                showResumeDialog = false
                session.restart()
            }
        )
    }

    if (showLeaveDialog) {
        LeaveTestSessionDialog(
            moduleLabel = moduleLabel,
            answeredCount = session.index,
            total = session.total,
            onSaveProgress = {
                showLeaveDialog = false
                onExit()
            },
            onDiscardProgress = {
                showLeaveDialog = false
                session.restart()
                onExit()
            },
            onCancel = { showLeaveDialog = false }
        )
    }

    return onBack
}

/**
 * Dialog saat masuk kembali ke modul tes yang masih menyimpan progres.
 * Progres statistik item memang sudah otomatis tersimpan, jadi "Lanjutkan"
 * melanjutkan hitungan soal, sedangkan "Mulai Ulang (New)" mengosongkan sesi.
 */
@Composable
fun ResumeTestSessionDialog(
    moduleLabel: String,
    answeredCount: Int,
    total: Int,
    score: Int,
    errors: Int,
    onContinue: () -> Unit,
    onStartOver: () -> Unit
) {
    val palette = LocalObenkyouPalette.current

    AlertDialog(
        // Back / ketuk di luar = pilihan aman: lanjutkan sesi lama tanpa menghapus progres.
        onDismissRequest = onContinue,
        containerColor = palette.surface,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = "Lanjutkan Sesi Tes?",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = palette.textPrimary
            )
        },
        text = {
            Column {
                ModuleLabelChip(moduleLabel)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Kamu masih punya sesi tes yang belum selesai di modul ini.",
                    fontSize = 13.sp,
                    color = palette.textSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ResumeStatChip(modifier = Modifier.weight(1f), label = "Soal", value = "$answeredCount/$total")
                    ResumeStatChip(modifier = Modifier.weight(1f), label = "Benar", value = "$score")
                    ResumeStatChip(modifier = Modifier.weight(1f), label = "Salah", value = "$errors")
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Pilih \"Lanjutkan Tes\" untuk meneruskan dari soal berikutnya, " +
                        "atau \"Mulai Ulang (New)\" untuk mengosongkan sesi lama dan mulai dari awal.",
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = palette.textSecondary
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onContinue,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.primary,
                    contentColor = palette.onPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Lanjutkan Tes", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onStartOver,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, palette.outline)
            ) {
                Icon(
                    imageVector = Icons.Default.RestartAlt,
                    contentDescription = null,
                    tint = palette.textSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Mulai Ulang (New)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = palette.textPrimary
                )
            }
        }
    )
}

/**
 * Dialog peringatan ketika meninggalkan tes di tengah sesi.
 * "Simpan Progres" menutup layar dan menyisakan sesi tersimpan (bisa dilanjutkan
 * nanti), sedangkan "Buang Progres" menghapus sesi tersebut.
 */
@Composable
fun LeaveTestSessionDialog(
    moduleLabel: String,
    answeredCount: Int,
    total: Int,
    onSaveProgress: () -> Unit,
    onDiscardProgress: () -> Unit,
    onCancel: () -> Unit
) {
    val palette = LocalObenkyouPalette.current

    AlertDialog(
        onDismissRequest = onCancel,
        containerColor = palette.surface,
        shape = RoundedCornerShape(20.dp),
        icon = {
            Icon(
                imageVector = Icons.Default.WarningAmber,
                contentDescription = null,
                tint = palette.masteryReview
            )
        },
        title = {
            Text(
                text = "Keluar dari Tes?",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = palette.textPrimary
            )
        },
        text = {
            Column {
                ModuleLabelChip(moduleLabel)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Sesi ini baru diselesaikan $answeredCount dari $total soal. " +
                        "Simpan progresnya supaya bisa dilanjutkan nanti, atau buang sesi ini.",
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = palette.textSecondary
                )
            }
        },
        confirmButton = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = onSaveProgress,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.primary,
                        contentColor = palette.onPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Save,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Simpan Progres", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                OutlinedButton(
                    onClick = onDiscardProgress,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, palette.danger.copy(alpha = 0.6f))
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteForever,
                        contentDescription = null,
                        tint = palette.danger,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Buang Progres",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = palette.danger
                    )
                }

                TextButton(
                    onClick = onCancel,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Batal",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = palette.textSecondary
                    )
                }
            }
        },
        dismissButton = null
    )
}

/**
 * Label modul + mode tes, supaya popup sesi terlihat jelas milik modul yang mana
 * (progres setiap modul & mode disimpan terpisah).
 */
@Composable
private fun ModuleLabelChip(label: String) {
    val palette = LocalObenkyouPalette.current

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(palette.primary.copy(alpha = 0.14f))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = palette.primary
        )
    }
}

@Composable
private fun ResumeStatChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalObenkyouPalette.current

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(palette.surfaceVariant)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
        Text(text = label, fontSize = 10.sp, color = palette.textSecondary)
    }
}
