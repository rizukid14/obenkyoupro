package com.obenkyou.pro.ui.learn

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.ObenkyouApp
import com.obenkyou.pro.data.AppDatabase
import com.obenkyou.pro.data.HistoryStore
import com.obenkyou.pro.data.AppPreferences
import com.obenkyou.pro.data.ModuleFilterStore
import com.obenkyou.pro.data.entity.KanaEntity
import com.obenkyou.pro.domain.engine.MasteryColorMapper
import com.obenkyou.pro.ui.components.ColoredDot
import com.obenkyou.pro.ui.components.LearnMasteryHeaderCard
import com.obenkyou.pro.ui.animations.EntranceAnimation
import com.obenkyou.pro.ui.animations.entrance
import com.obenkyou.pro.ui.components.bounce
import com.obenkyou.pro.ui.components.bounceClick
import com.obenkyou.pro.ui.components.ConfirmActionDialog
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KanaListScreen(
    kanaType: String, // "HIRAGANA" atau "KATAKANA"
    database: AppDatabase,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalObenkyouPalette.current
    val soundManager = remember { ObenkyouApp.instance.soundEffectManager }
    val scope = rememberCoroutineScope()

    val kanaList by database.kanaDao().getKanaByType(kanaType).collectAsState(initial = emptyList())
    val statsList by database.userStatDao().getStatsByCategory("KANA").collectAsState(initial = emptyList())
    val statsEntityMap = remember(statsList) { statsList.associateBy { it.itemId } }
    val statsMap = remember(statsList) { statsList.associateBy({ it.itemId }, { it.statisticalWeight }) }

    // Memori Kategori Kana
    var selectedCategory by remember { mutableStateOf(ModuleFilterStore.getKanaCategory(context)) }
    var selectedKanaItem by remember { mutableStateOf<KanaEntity?>(null) }
    var pendingKanaReset by remember { mutableStateOf<KanaEntity?>(null) }

    fun updateCategory(cat: String) {
        selectedCategory = cat
        ModuleFilterStore.setKanaCategory(context, cat)
    }

    val filteredKana = remember(kanaList, selectedCategory) {
        if (selectedCategory == "ALL") kanaList
        else kanaList.filter {
            when (selectedCategory) {
                "SEION" -> it.category == "SEION"
                "DAKUON" -> it.category == "DAKUON" || it.category == "HANDAKUON"
                "YOUON" -> it.category == "YOUON"
                else -> true
            }
        }
    }

    val currentPoolKeys = remember(filteredKana) {
        filteredKana.map { AppDatabase.statKey("KANA", it.character) }
    }
    val poolMasteryCounts = remember(currentPoolKeys, statsMap) {
        MasteryColorMapper.calculateItemDistribution(currentPoolKeys, statsMap)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (kanaType == "HIRAGANA") "Hiragana (ひらがな)" else "Katakana (カタカナ)",
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                        Text(
                            text = "${filteredKana.size} Karakter",
                            fontSize = 11.sp,
                            color = palette.textSecondary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = palette.textPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = palette.background
                )
            )
        },
        containerColor = palette.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Category Filter Chips (Scrollable horizontal agar tidak gepeng)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(
                    "ALL" to "Semua",
                    "SEION" to "Dasar (Gojuon)",
                    "DAKUON" to "Dakuon (ﾞ/ﾟ)",
                    "YOUON" to "Kombinasi (Youon)"
                ).forEach { (catKey, label) ->
                    FilterChip(
                        selected = selectedCategory == catKey,
                        onClick = { updateCategory(catKey) },
                        label = { Text(label, fontSize = 12.sp, fontWeight = if (selectedCategory == catKey) FontWeight.Bold else FontWeight.Medium) },
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            LearnMasteryHeaderCard(
                title = "Progres ${if (kanaType == "HIRAGANA") "Hiragana" else "Katakana"}",
                counts = poolMasteryCounts,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
            )

            // Animasi masuk hanya diputar sekali per kana. LazyVerticalGrid membuang komposisi
            // item yang keluar layar, jadi tanpa flag ini scroll naik/turun memicu ulang animasi
            // dan membuat tabel kana tersendat.
            val animatedKana = remember { mutableSetOf<String>() }

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 65.dp),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredKana, key = { it.id }) { item ->
                    val stat = statsEntityMap[AppDatabase.statKey("KANA", item.character)]
                    val weight = stat?.statisticalWeight ?: 100
                    val hasTested = stat != null && (stat.correctCount > 0 || stat.wrongCount > 0)
                    Card(
                        modifier = Modifier
                            .entrance(
                                EntranceAnimation.ZOOM_IN,
                                durationMillis = 180,
                                enabled = remember(item.id) { animatedKana.add(item.id) }
                            )
                            .size(70.dp)
                            .bounceClick {
                                soundManager.playCardTap()
                                selectedKanaItem = item
                            },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = palette.surface),
                        border = BorderStroke(1.dp, palette.outline)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            ColoredDot(
                                weight = weight,
                                hasTested = hasTested,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp),
                                size = 8.dp
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = item.character,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textPrimary
                                )
                                Text(
                                    text = item.romaji,
                                    fontSize = 11.sp,
                                    color = palette.textSecondary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Sheet Progres Belajar Kana
    selectedKanaItem?.let { item ->
        val stat = statsEntityMap[AppDatabase.statKey("KANA", item.character)]
        val weight = stat?.statisticalWeight ?: 100
        val hasTested = stat != null && (stat.correctCount > 0 || stat.wrongCount > 0)
        ModalBottomSheet(
            onDismissRequest = { selectedKanaItem = null },
            containerColor = palette.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = item.character,
                    fontSize = 64.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.primary
                )
                Text(
                    text = "Romaji: ${item.romaji} • Kategori: ${item.category}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = palette.textSecondary
                )

                Spacer(modifier = Modifier.height(10.dp))

                val (statusText, statusColor) = when {
                    !hasTested -> "Belum Diuji" to palette.textSecondary
                    weight < 20 -> "Sudah Dikuasai (Mahir)" to palette.masteryMastered
                    weight < 50 -> "Cukup Lancar" to palette.masteryGood
                    weight < 80 -> "Sedang Belajar" to palette.masteryReview
                    else -> "Perlu Latihan (Sulit)" to palette.masteryHard
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(statusColor.copy(alpha = 0.12f))
                        .border(1.dp, statusColor.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Status: $statusText • Bobot: $weight",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )
                }

                if (hasTested) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Diuji: ${(stat?.correctCount ?: 0) + (stat?.wrongCount ?: 0)}x • Benar: ${stat?.correctCount ?: 0} • Salah: ${stat?.wrongCount ?: 0}",
                        fontSize = 11.5.sp,
                        color = palette.textSecondary
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { selectedKanaItem = null },
                        modifier = Modifier.weight(1f).bounce(),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Tutup", fontWeight = FontWeight.Bold)
                    }

                    if (hasTested) {
                        OutlinedButton(
                            onClick = {
                                soundManager.playCardTap()
                                // Tutup panel detail dulu, lalu minta konfirmasi reset.
                                pendingKanaReset = item
                                selectedKanaItem = null
                            },
                            modifier = Modifier.weight(1f).bounce(),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Reset", color = palette.textSecondary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    pendingKanaReset?.let { kana ->
        ConfirmActionDialog(
            title = "Reset progres kana ini?",
            message = "Bobot, statistik benar/salah, dan riwayat soal untuk '${kana.character}' akan dihapus. " +
                "Kana kembali ke status Belum Diuji dan tindakan ini tidak bisa dibatalkan.",
            confirmLabel = "Reset",
            onConfirm = {
                pendingKanaReset = null
                scope.launch {
                    database.resetItemMastery("KANA", kana.character)
                    // Riwayat item ini ikut dibuang supaya progres yang sudah direset
                    // tidak dipulihkan kembali dari riwayat.
                    HistoryStore.removeItems(context, "KANA", kana.character)
                }
                Toast.makeText(context, "Progres kana direset", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { pendingKanaReset = null }
        )
    }
}
