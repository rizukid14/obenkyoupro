package com.obenkyou.pro.ui.learn

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.graphics.graphicsLayer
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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import com.obenkyou.pro.domain.engine.MasteryColorMapper
import com.obenkyou.pro.domain.engine.VocabPosType
import com.obenkyou.pro.domain.engine.classification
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
import com.obenkyou.pro.ui.components.ColoredDot
import com.obenkyou.pro.ui.components.LearnMasteryHeaderCard
import com.obenkyou.pro.ui.animations.EntranceAnimation
import com.obenkyou.pro.ui.animations.entrance
import com.obenkyou.pro.ui.components.bounce
import com.obenkyou.pro.ui.components.bounceClick
import com.obenkyou.pro.ui.components.masteryColorForWeight
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VocabListScreen(
    database: AppDatabase,
    onVocabSelected: (Int) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalObenkyouPalette.current
    val soundManager = remember { ObenkyouApp.instance.soundEffectManager }

    val vocabList by database.vocabDao().getAllVocab().collectAsState(initial = emptyList())
    val statsList by database.userStatDao().getStatsByCategory("VOCAB").collectAsState(initial = emptyList())
    val statsEntityMap = remember(statsList) { statsList.associateBy { it.itemId } }
    val statsMap = remember(statsList) { statsList.associateBy({ it.itemId }, { it.statisticalWeight }) }

    // Memori & Persistensi Filter Vocab
    var selectedJlpt by remember { mutableIntStateOf(ModuleFilterStore.getVocabJlpt(context)) }
    var searchQuery by remember { mutableStateOf(ModuleFilterStore.getVocabSearch(context)) }
    var selectedMastery by remember { mutableStateOf(ModuleFilterStore.getVocabMastery(context)) }
    var selectedPos by remember { mutableStateOf<VocabPosType?>(null) }
    var showFilters by remember { mutableStateOf(false) }
    var showSearchField by remember { mutableStateOf(searchQuery.isNotBlank()) }

    val hasActiveFilter = selectedJlpt != 0 || searchQuery.isNotBlank() || selectedMastery != "ALL" || selectedPos != null

    fun updateJlpt(level: Int) {
        selectedJlpt = level
        ModuleFilterStore.setVocabJlpt(context, level)
    }

    fun updateSearch(query: String) {
        searchQuery = query
        ModuleFilterStore.setVocabSearch(context, query)
    }

    fun updateMastery(mastery: String) {
        selectedMastery = mastery
        ModuleFilterStore.setVocabMastery(context, mastery)
    }

    fun resetAllFilters() {
        soundManager.playCardTap()
        updateJlpt(0)
        updateSearch("")
        showSearchField = false
        updateMastery("ALL")
        selectedPos = null
        ModuleFilterStore.resetVocabFilters(context)
    }

    val currentPoolKeys = remember(vocabList, selectedJlpt) {
        val pool = if (selectedJlpt == 0) vocabList else vocabList.filter { it.jlptLevel == selectedJlpt }
        pool.map { AppDatabase.statKey("VOCAB", it.word) }
    }
    val poolMasteryCounts = remember(currentPoolKeys, statsMap) {
        MasteryColorMapper.calculateItemDistribution(currentPoolKeys, statsMap)
    }

    val filteredVocab = remember(vocabList, selectedJlpt, searchQuery, selectedMastery, selectedPos, statsEntityMap) {
        val q = searchQuery.trim()
        val filtered = vocabList.filter { item ->
            val matchJlpt = selectedJlpt == 0 || item.jlptLevel == selectedJlpt
            val matchPos = selectedPos == null || item.classification == selectedPos
            val matchSearch = q.isBlank() ||
                    item.word.contains(q) ||
                    item.readingKana.contains(q) ||
                    item.readingRomaji.contains(q, ignoreCase = true) ||
                    item.meaningId.contains(q, ignoreCase = true) ||
                    item.meaningEn.contains(q, ignoreCase = true) ||
                    item.classification.code.equals(q, ignoreCase = true) ||
                    item.classification.indonesianName.contains(q, ignoreCase = true)

            val stat = statsEntityMap[AppDatabase.statKey("VOCAB", item.word)]
            val weight = stat?.statisticalWeight ?: 100
            val hasTested = stat != null && (stat.correctCount > 0 || stat.wrongCount > 0)

            val matchMastery = when (selectedMastery) {
                "RECENT" -> hasTested
                "MASTERED" -> hasTested && weight < 20
                "LEARNING" -> hasTested && weight in 20..79
                "HARD" -> hasTested && weight >= 80
                "UNSEEN" -> !hasTested
                else -> true
            }

            matchJlpt && matchSearch && matchMastery && matchPos
        }

        if (selectedMastery == "RECENT") {
            filtered.sortedByDescending { item ->
                statsEntityMap[AppDatabase.statKey("VOCAB", item.word)]?.lastTestedAt ?: 0L
            }
        } else {
            filtered
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Kamus Kosakata (語彙)", fontWeight = FontWeight.Bold, color = palette.textPrimary)
                        Text(
                            text = "${filteredVocab.size} Kata ${if (hasActiveFilter) "• Filter Aktif" else ""}",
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
                            contentDescription = "Cari Kosakata",
                            tint = if (showSearchField || searchQuery.isNotBlank()) palette.primary else palette.textPrimary
                        )
                    }
                    if (hasActiveFilter) {
                        IconButton(onClick = { resetAllFilters() }) {
                            Icon(
                                imageVector = Icons.Default.RestartAlt,
                                contentDescription = "Reset Filter",
                                tint = palette.primary
                            )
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
                            placeholder = { Text("Cari kata, kana, romaji, atau arti...") },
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

                // 1. Progres Penguasaan Kosakata (Dapat di-collapse/expand agar hemat ruang layar)
                LearnMasteryHeaderCard(
                    title = "Penguasaan Kosakata${if (selectedJlpt == 0) " (Semua)" else " (JLPT N$selectedJlpt)"}",
                    counts = poolMasteryCounts,
                    collapsible = true,
                    initiallyExpanded = false
                )

                Spacer(modifier = Modifier.height(6.dp))

                // 2. Baris toggle panel filter (karena filter > 1: Level JLPT, Status, & Jenis Kata)
                val chevronRotation by animateFloatAsState(
                    targetValue = if (showFilters) 180f else 0f,
                    animationSpec = tween(250),
                    label = "chevron_rot"
                )

                Row(
                    modifier = Modifier
                        .entrance(EntranceAnimation.FADE_IN_DOWN, durationMillis = 300, delayMillis = 40)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(palette.surfaceVariant)
                        .bounceClick { showFilters = !showFilters }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = null,
                            tint = palette.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Filter & Opsi",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                        val activeFilterCount = (if (selectedJlpt != 0) 1 else 0) +
                            (if (selectedMastery != "ALL") 1 else 0) +
                            (if (selectedPos != null) 1 else 0)
                        if (activeFilterCount > 0) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(palette.primary)
                                    .padding(horizontal = 6.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = "$activeFilterCount aktif",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.onPrimary
                                )
                            }
                        }
                    }
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowDown,
                        contentDescription = null,
                        tint = palette.textSecondary,
                        modifier = Modifier
                            .size(20.dp)
                            .graphicsLayer { rotationZ = chevronRotation }
                    )
                }

                AnimatedVisibility(
                    visible = showFilters,
                    enter = expandVertically(tween(280)) + fadeIn(tween(220)),
                    exit = shrinkVertically(tween(240)) + fadeOut(tween(180))
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Spacer(modifier = Modifier.height(8.dp))

                        // JLPT Filter Chips (Scrollable horizontal & tidak gepeng)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(0 to "Semua", 5 to "N5", 4 to "N4", 3 to "N3", 2 to "N2", 1 to "N1").forEach { (level, label) ->
                                val chipInteraction = remember { MutableInteractionSource() }
                                FilterChip(
                                    selected = selectedJlpt == level,
                                    onClick = { updateJlpt(level) },
                                    label = { Text(label, fontSize = 12.sp, fontWeight = if (selectedJlpt == level) FontWeight.Bold else FontWeight.Medium) },
                                    interactionSource = chipInteraction,
                                    modifier = Modifier.bounce(interactionSource = chipInteraction, scaleDown = 0.94f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // POS Classification Filter Chips (Kata Kerja, Benda, Sifat, dll.)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val allPosInteraction = remember { MutableInteractionSource() }
                            FilterChip(
                                selected = selectedPos == null,
                                onClick = { selectedPos = null },
                                label = { Text("Semua Kelas", fontSize = 12.sp, fontWeight = if (selectedPos == null) FontWeight.Bold else FontWeight.Medium) },
                                interactionSource = allPosInteraction,
                                modifier = Modifier.bounce(interactionSource = allPosInteraction, scaleDown = 0.94f),
                                shape = RoundedCornerShape(10.dp)
                            )
                            VocabPosType.entries.forEach { pos ->
                                val posInteraction = remember { MutableInteractionSource() }
                                FilterChip(
                                    selected = selectedPos == pos,
                                    onClick = { selectedPos = if (selectedPos == pos) null else pos },
                                    label = {
                                        Text(
                                            text = "${pos.code} (${pos.indonesianName})",
                                            fontSize = 12.sp,
                                            fontWeight = if (selectedPos == pos) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    interactionSource = posInteraction,
                                    modifier = Modifier.bounce(interactionSource = posInteraction, scaleDown = 0.94f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Mastery Status Filter Chips (Scrollable horizontal & label ringkas)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(
                                Triple("ALL", "Semua Status", null),
                                Triple("RECENT", "Baru Diuji", Icons.Filled.History to palette.primary),
                                Triple("MASTERED", "Mahir", Icons.Filled.CheckCircle to palette.masteryMastered),
                                Triple("LEARNING", "Belajar", Icons.Filled.School to palette.masteryReview),
                                Triple("HARD", "Sulit", Icons.Filled.PriorityHigh to palette.masteryHard),
                                Triple("UNSEEN", "Belum Diuji", Icons.Filled.RadioButtonUnchecked to palette.masteryUnseen)
                            ).forEach { (mKey, label, iconInfo) ->
                                val chipInteraction = remember { MutableInteractionSource() }
                                FilterChip(
                                    selected = selectedMastery == mKey,
                                    onClick = { updateMastery(mKey) },
                                    label = { Text(label, fontSize = 12.sp, fontWeight = if (selectedMastery == mKey) FontWeight.Bold else FontWeight.Medium) },
                                    leadingIcon = if (iconInfo != null) {
                                        {
                                            Icon(
                                                imageVector = iconInfo.first,
                                                contentDescription = null,
                                                tint = iconInfo.second,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    } else null,
                                    interactionSource = chipInteraction,
                                    modifier = Modifier.bounce(interactionSource = chipInteraction, scaleDown = 0.94f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (filteredVocab.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Tidak ada kosakata yang cocok.", color = palette.textSecondary, fontSize = 13.sp)
                        if (hasActiveFilter) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Ketuk untuk reset filter",
                                color = palette.primary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable { resetAllFilters() }
                                    .padding(8.dp)
                            )
                        }
                    }
                }
            } else {
                // Animasi masuk hanya diputar sekali per item. LazyColumn membuang komposisi
                // item yang keluar layar, jadi tanpa flag ini scroll naik/turun memicu ulang
                // animasi dan membuat daftar kosakata tersendat.
                val animatedVocab = remember { mutableSetOf<Int>() }

                LazyColumn(
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredVocab, key = { it.id }) { item ->
                        val statKey = AppDatabase.statKey("VOCAB", item.word)
                        val stat = statsEntityMap[statKey]
                        val weight = stat?.statisticalWeight ?: 100
                        val hasTested = stat != null && (stat.correctCount > 0 || stat.wrongCount > 0)
                        Card(
                            modifier = Modifier
                                .entrance(
                                    EntranceAnimation.FADE_IN_UP,
                                    durationMillis = 200,
                                    enabled = remember(item.id) { animatedVocab.add(item.id) }
                                )
                                .fillMaxWidth()
                                .bounceClick {
                                    soundManager.playCardTap()
                                    onVocabSelected(item.id)
                                },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = palette.surface),
                            border = BorderStroke(1.dp, palette.outline)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ColoredDot(weight = weight, hasTested = hasTested, size = 10.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = item.word,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.textPrimary
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = item.readingKana,
                                            fontSize = 13.sp,
                                            color = palette.kunyomiColor,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = item.meaningId,
                                        fontSize = 13.sp,
                                        color = palette.textSecondary
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    val pos = item.classification
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(pos.getBackgroundColor(palette.isDark))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = pos.code,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = pos.getColor(palette.isDark)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = "N${item.jlptLevel}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.textSecondary
                                    )
                                    if (hasTested) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            ColoredDot(weight = weight, hasTested = true, size = 7.dp)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "Bobot $weight",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = masteryColorForWeight(weight, hasTested = true)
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
}
