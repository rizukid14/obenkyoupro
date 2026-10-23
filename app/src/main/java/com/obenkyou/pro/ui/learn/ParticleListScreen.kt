package com.obenkyou.pro.ui.learn

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.interaction.MutableInteractionSource
import com.obenkyou.pro.ui.animations.EntranceAnimation
import com.obenkyou.pro.ui.components.bounce
import com.obenkyou.pro.ui.animations.entrance
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.mutableIntStateOf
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
import com.obenkyou.pro.ui.components.AiSenseiModal
import com.obenkyou.pro.ui.components.ColoredDot
import com.obenkyou.pro.ui.components.LearnMasteryHeaderCard
import com.obenkyou.pro.ui.components.bounce
import com.obenkyou.pro.ui.components.masteryColorForWeight
import com.obenkyou.pro.ui.theme.AiPurple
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

    // Filter states
    var searchQuery by remember { mutableStateOf(ModuleFilterStore.getParticleSearch(context)) }
    var selectedJlpt by remember { mutableIntStateOf(0) } // 0 = Semua, 5 = N5, 4 = N4
    var showSearchField by remember { mutableStateOf(searchQuery.isNotBlank()) }

    // AI Sensei Modal state
    var showAiSensei by remember { mutableStateOf(false) }
    var aiTargetParticle by remember { mutableStateOf("") }
    var aiTargetDetail by remember { mutableStateOf("") }

    val hasActiveFilter = selectedJlpt != 0 || searchQuery.isNotBlank()

    fun updateSearch(q: String) {
        searchQuery = q
        ModuleFilterStore.setParticleSearch(context, q)
    }

    fun resetFilters() {
        soundManager.playCardTap()
        updateSearch("")
        showSearchField = false
        selectedJlpt = 0
    }

    val filteredParticles = remember(particles, searchQuery, selectedJlpt) {
        particles.filter { item ->
            val matchJlpt = selectedJlpt == 0 || item.jlptLevel == selectedJlpt
            val matchQuery = searchQuery.isBlank() ||
                    item.particle.contains(searchQuery, ignoreCase = true) ||
                    item.functionSummary.contains(searchQuery, ignoreCase = true) ||
                    item.explanationId.contains(searchQuery, ignoreCase = true) ||
                    item.exampleJa.contains(searchQuery, ignoreCase = true) ||
                    item.exampleId.contains(searchQuery, ignoreCase = true)
            matchJlpt && matchQuery
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Panduan Partikel (助詞)", fontWeight = FontWeight.Bold, color = palette.textPrimary)
                        Text(
                            text = "${filteredParticles.size} Partikel Terdaftar ${if (hasActiveFilter) "• Filter Aktif" else ""}",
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
                actions = {
                    IconButton(onClick = {
                        soundManager.playCardTap()
                        showSearchField = !showSearchField
                    }) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Cari Partikel",
                            tint = if (showSearchField || searchQuery.isNotBlank()) palette.primary else palette.textPrimary
                        )
                    }
                    if (hasActiveFilter) {
                        IconButton(onClick = { resetFilters() }) {
                            Icon(imageVector = Icons.Default.RestartAlt, contentDescription = "Reset Filter", tint = palette.primary)
                        }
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
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp)
            ) {
                // Search Bar (Hidden by default, dibuka via ikon search di TopAppBar)
                AnimatedVisibility(
                    visible = showSearchField,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Column {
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
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }

                // JLPT Level filter chips (Semua Level, N5, N4 - N5 & N4 equal size, langsung terbuka)
                Row(
                    modifier = Modifier
                        .entrance(EntranceAnimation.FADE_IN_DOWN, durationMillis = 300, delayMillis = 60)
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(0 to "Semua Level", 5 to "N5", 4 to "N4").forEach { (level, label) ->
                        val isSelected = selectedJlpt == level
                        val chipModifier = if (level != 0) Modifier.defaultMinSize(minWidth = 56.dp) else Modifier
                        val chipInteraction = remember { MutableInteractionSource() }
                        FilterChip(
                            selected = isSelected,
                            interactionSource = chipInteraction,
                            onClick = {
                                selectedJlpt = level
                                soundManager.playCardTap()
                            },
                            modifier = Modifier.bounce(interactionSource = chipInteraction, scaleDown = 0.94f),
                            label = {
                                Box(
                                    modifier = chipModifier,
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.primary,
                                selectedLabelColor = palette.onPrimary,
                                containerColor = palette.surface,
                                labelColor = palette.textSecondary
                            ),
                            border = BorderStroke(1.dp, if (isSelected) palette.primary else palette.outline)
                        )
                    }
                }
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
                // Animasi masuk kartu hanya diputar sekali per partikel untuk menjaga scroll 60/120 FPS
                val animatedParticles = remember { mutableSetOf<String>() }

                LazyColumn(
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(filteredParticles, key = { _, it -> it.particle }) { index, item ->
                        val statKey = AppDatabase.statKey("PARTICLE", item.particle)
                        val stat = statsEntityMap[statKey]
                        val weight = stat?.statisticalWeight ?: 100
                        val hasTested = stat != null && (stat.correctCount > 0 || stat.wrongCount > 0)
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .entrance(
                                    animation = EntranceAnimation.FADE_IN_UP,
                                    durationMillis = 180,
                                    delayMillis = (index * 15).coerceAtMost(60),
                                    enabled = remember(item.particle) { animatedParticles.add(item.particle) }
                                )
                                .bounce()
                                .clickable {
                                    soundManager.playCardTap()
                                    aiTargetParticle = item.particle
                                    aiTargetDetail = "Fungsi: ${item.functionSummary}. Penjelasan: ${item.explanationId}. Contoh: ${item.exampleJa}"
                                    showAiSensei = true
                                },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = palette.surface),
                            border = BorderStroke(1.dp, palette.outline)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val particleFontSize = when {
                                        item.particle.length >= 3 -> 12.sp
                                        item.particle.length == 2 -> 15.sp
                                        else -> 20.sp
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(width = 48.dp, height = 38.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(palette.surfaceVariant)
                                            .padding(horizontal = 4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = item.particle,
                                            fontSize = particleFontSize,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.primary,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.functionSummary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = palette.textPrimary
                                        )
                                        Text(
                                            text = "JLPT N${item.jlptLevel}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = palette.primary
                                        )
                                    }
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

                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = AiPurple,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Ketuk untuk tanya Kyoben-sensei",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = AiPurple
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAiSensei) {
        AiSenseiModal(
            contextItem = aiTargetParticle,
            contextType = "PARTICLE",
            contextDetail = aiTargetDetail,
            onDismiss = { showAiSensei = false }
        )
    }
}
