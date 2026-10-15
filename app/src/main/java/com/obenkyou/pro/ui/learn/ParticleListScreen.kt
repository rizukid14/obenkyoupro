package com.obenkyou.pro.ui.learn

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.ObenkyouApp
import com.obenkyou.pro.data.AppDatabase
import com.obenkyou.pro.data.ModuleFilterStore
import com.obenkyou.pro.domain.engine.MasteryColorMapper
import com.obenkyou.pro.ui.components.ColoredDot
import com.obenkyou.pro.ui.components.LearnMasteryHeaderCard
import com.obenkyou.pro.ui.components.masteryColorForWeight
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParticleListScreen(
    database: AppDatabase,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalObenkyouPalette.current
    val soundManager = remember { ObenkyouApp.instance.soundEffectManager }
    val particles by database.particleDao().getAllParticles().collectAsState(initial = emptyList())
    val statsList by database.userStatDao().getStatsByCategory("PARTICLE").collectAsState(initial = emptyList())
    val statsEntityMap = remember(statsList) { statsList.associateBy { it.itemId } }
    val statsMap = remember(statsList) { statsList.associateBy({ it.itemId }, { it.statisticalWeight }) }

    val currentPoolKeys = remember(particles) {
        particles.map { AppDatabase.statKey("PARTICLE", it.particle) }
    }
    val poolMasteryCounts = remember(currentPoolKeys, statsMap) {
        MasteryColorMapper.calculateItemDistribution(currentPoolKeys, statsMap)
    }

    // Memori pencarian partikel
    var searchQuery by remember { mutableStateOf(ModuleFilterStore.getParticleSearch(context)) }

    fun updateSearch(q: String) {
        searchQuery = q
        ModuleFilterStore.setParticleSearch(context, q)
    }

    val filteredParticles = remember(particles, searchQuery) {
        particles.filter { item ->
            searchQuery.isBlank() ||
                    item.particle.contains(searchQuery, ignoreCase = true) ||
                    item.functionSummary.contains(searchQuery, ignoreCase = true) ||
                    item.explanationId.contains(searchQuery, ignoreCase = true)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Panduan Partikel (助詞)", fontWeight = FontWeight.Bold, color = palette.textPrimary)
                        Text(
                            text = "${filteredParticles.size} Partikel Terdaftar",
                            fontSize = 11.sp,
                            color = palette.textSecondary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = palette.textPrimary)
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
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { updateSearch(it) },
                    placeholder = { Text("Cari partikel (misal: は, が, を, に)...") },
                    leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { updateSearch("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Hapus")
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
            }

            LearnMasteryHeaderCard(
                title = "Progres Penguasaan Partikel",
                counts = poolMasteryCounts,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
            )

            if (filteredParticles.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Tidak ada partikel yang cocok.", color = palette.textSecondary, fontSize = 13.sp)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredParticles, key = { it.particle }) { item ->
                        val statKey = AppDatabase.statKey("PARTICLE", item.particle)
                        val stat = statsEntityMap[statKey]
                        val weight = stat?.statisticalWeight ?: 100
                        val hasTested = stat != null && (stat.correctCount > 0 || stat.wrongCount > 0)
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = palette.surface),
                            border = BorderStroke(1.dp, palette.outline)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(palette.surfaceVariant),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = item.particle,
                                            fontSize = 22.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.primary
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = item.functionSummary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = palette.textPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (hasTested) {
                                        Text(
                                            text = "Bobot $weight",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = masteryColorForWeight(weight, hasTested = true)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                    }
                                    ColoredDot(weight = weight, hasTested = hasTested, size = 10.dp)
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = item.explanationId,
                                    fontSize = 13.sp,
                                    color = palette.textSecondary,
                                    lineHeight = 18.sp
                                )

                                Spacer(modifier = Modifier.height(8.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(palette.surfaceVariant)
                                        .padding(10.dp)
                                ) {
                                    Column {
                                        Text(
                                            text = item.exampleJa,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = palette.kunyomiColor
                                        )
                                        Text(
                                            text = item.exampleRomaji,
                                            fontSize = 11.sp,
                                            color = palette.textSecondary
                                        )
                                        Text(
                                            text = item.exampleId,
                                            fontSize = 12.sp,
                                            color = palette.textPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
