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
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Immutable
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.GridView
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
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.ObenkyouApp
import com.obenkyou.pro.data.AppDatabase
import com.obenkyou.pro.data.ModuleFilterStore
import com.obenkyou.pro.data.entity.KanjiEntity
import com.obenkyou.pro.ui.components.ColoredDot
import com.obenkyou.pro.ui.components.LearnMasteryHeaderCard
import com.obenkyou.pro.ui.components.bounce
import com.obenkyou.pro.ui.animations.EntranceAnimation
import com.obenkyou.pro.ui.animations.entrance
import com.obenkyou.pro.ui.components.bounceClick
import com.obenkyou.pro.ui.components.masteryColorForWeight
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette

private val kanjiGridNoFontPaddingStyle = TextStyle(
    platformStyle = PlatformTextStyle(includeFontPadding = false)
)

@Immutable
data class KanjiGridUiModel(
    val kanji: String,
    val readingText: String,
    val cleanMeaning: String,
    val weight: Int,
    val hasTested: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KanjiListScreen(
    database: AppDatabase,
    onKanjiSelected: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalObenkyouPalette.current
    val soundManager = remember { ObenkyouApp.instance.soundEffectManager }

    val kanjiList by database.kanjiDao().getAllKanji().collectAsState(initial = emptyList())
    val statsList by database.userStatDao().getStatsByCategory("KANJI").collectAsState(initial = emptyList())
    val statsEntityMap = remember(statsList) { statsList.associateBy { it.itemId } }
    val statsMap = remember(statsList) { statsList.associateBy({ it.itemId }, { it.statisticalWeight }) }

    // Memori & Persistensi Filter antar Navigasi (Multi-Select JLPT Levels)
    var selectedJlptLevels by remember { mutableStateOf(ModuleFilterStore.getKanjiJlptSet(context)) }
    var searchQuery by remember { mutableStateOf(ModuleFilterStore.getKanjiSearch(context)) }
    var isGridView by remember { mutableStateOf(ModuleFilterStore.getKanjiIsGrid(context)) }
    var selectedMastery by remember { mutableStateOf(ModuleFilterStore.getKanjiMastery(context)) }
    var showFilters by remember { mutableStateOf(false) }
    var showSearchField by remember { mutableStateOf(searchQuery.isNotBlank()) }

    // Animasi masuk kartu hanya diputar SEKALI per kanji, yaitu saat kartu itu benar-benar
    // baru muncul. Tanpa ini, LazyColumn/LazyVerticalGrid membuang komposisi item yang keluar
    // layar, sehingga scroll ke atas/bawah memicu ulang animasi dan membuat daftar tersendat.
    val animatedKanji = remember { mutableSetOf<String>() }

    val hasActiveFilter = selectedJlptLevels.isNotEmpty() || searchQuery.isNotBlank() || selectedMastery != "ALL"

    fun updateJlptLevels(levels: Set<Int>) {
        selectedJlptLevels = levels
        ModuleFilterStore.setKanjiJlptSet(context, levels)
    }

    fun toggleJlptLevel(level: Int) {
        val next = if (level == 0) {
            emptySet()
        } else if (selectedJlptLevels.contains(level)) {
            selectedJlptLevels - level
        } else {
            selectedJlptLevels + level
        }
        updateJlptLevels(next)
    }

    fun updateSearch(query: String) {
        searchQuery = query
        ModuleFilterStore.setKanjiSearch(context, query)
    }

    fun updateGrid(grid: Boolean) {
        isGridView = grid
        ModuleFilterStore.setKanjiIsGrid(context, grid)
    }

    fun updateMastery(mastery: String) {
        selectedMastery = mastery
        ModuleFilterStore.setKanjiMastery(context, mastery)
    }

    fun resetAllFilters() {
        soundManager.playCardTap()
        updateJlptLevels(emptySet())
        updateSearch("")
        showSearchField = false
        updateMastery("ALL")
        ModuleFilterStore.resetKanjiFilters(context)
    }

    val currentPoolKeys = remember(kanjiList, selectedJlptLevels) {
        val pool = if (selectedJlptLevels.isEmpty()) kanjiList else kanjiList.filter { selectedJlptLevels.contains(it.jlptLevel) }
        pool.map { AppDatabase.statKey("KANJI", it.kanji) }
    }
    val poolMasteryCounts = remember(currentPoolKeys, statsMap) {
        MasteryColorMapper.calculateItemDistribution(currentPoolKeys, statsMap)
    }

    val filteredKanji = remember(kanjiList, selectedJlptLevels, searchQuery, selectedMastery, statsEntityMap) {
        val filtered = kanjiList.filter { item ->
            val matchJlpt = selectedJlptLevels.isEmpty() || selectedJlptLevels.contains(item.jlptLevel)
            val matchSearch = searchQuery.isBlank() ||
                    item.kanji.contains(searchQuery) ||
                    item.meaningId.contains(searchQuery, ignoreCase = true) ||
                    item.meaningEn.contains(searchQuery, ignoreCase = true) ||
                    item.onyomi.contains(searchQuery) ||
                    item.kunyomi.contains(searchQuery)

            val stat = statsEntityMap[AppDatabase.statKey("KANJI", item.kanji)]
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

            matchJlpt && matchSearch && matchMastery
        }

        if (selectedMastery == "RECENT") {
            filtered.sortedByDescending { item ->
                statsEntityMap[AppDatabase.statKey("KANJI", item.kanji)]?.lastTestedAt ?: 0L
            }
        } else {
            filtered
        }
    }

    val gridItems = remember(filteredKanji, statsEntityMap) {
        filteredKanji.map { item ->
            val statKey = AppDatabase.statKey("KANJI", item.kanji)
            val stat = statsEntityMap[statKey]
            val weight = stat?.statisticalWeight ?: 100
            val hasTested = stat != null && (stat.correctCount > 0 || stat.wrongCount > 0)
            val firstOn = extractFirstReading(item.onyomi)
            val firstKun = extractFirstReading(item.kunyomi)
            val readingText = when {
                firstOn != null && firstKun != null -> "$firstOn・$firstKun"
                firstOn != null -> firstOn
                firstKun != null -> firstKun
                else -> ""
            }
            val cleanMeaning = item.meaningId.ifBlank { item.meaningEn }
                .split('/', ',').firstOrNull()?.trim() ?: ""

            KanjiGridUiModel(
                kanji = item.kanji,
                readingText = readingText,
                cleanMeaning = cleanMeaning,
                weight = weight,
                hasTested = hasTested
            )
        }
    }
    val gridState = rememberLazyGridState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Kamus Kanji (漢字)", fontWeight = FontWeight.Bold, color = palette.textPrimary)
                        Text(
                            text = "${filteredKanji.size} Karakter ${if (hasActiveFilter) "• Filter Aktif" else ""}",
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
                            contentDescription = "Cari Kanji",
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
                    IconButton(onClick = {
                        soundManager.playCardTap()
                        updateGrid(!isGridView)
                    }) {
                        Icon(
                            imageVector = if (isGridView) Icons.AutoMirrored.Filled.List else Icons.Default.GridView,
                            contentDescription = "Toggle View",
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
            // Kontrol Atas: Search & Progres & Filter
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
                            placeholder = { Text("Cari kanji, bacaan, atau arti...") },
                            leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null) },
                            trailingIcon = {
                                if (searchQuery.isNotBlank()) {
                                    IconButton(onClick = { updateSearch("") }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Hapus teks")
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

                // 1. Progres Penguasaan Kanji (Selalu tampil di atas, berdiri sendiri)
                val jlptHeaderTitle = when {
                    selectedJlptLevels.isEmpty() -> "Penguasaan Kanji (Semua)"
                    selectedJlptLevels.size == 1 -> "Penguasaan Kanji (JLPT N${selectedJlptLevels.first()})"
                    else -> "Penguasaan Kanji (" + selectedJlptLevels.sortedDescending().joinToString(" + ") { "N$it" } + ")"
                }

                LearnMasteryHeaderCard(
                    title = jlptHeaderTitle,
                    counts = poolMasteryCounts,
                    collapsible = true,
                    initiallyExpanded = false
                )

                Spacer(modifier = Modifier.height(6.dp))

                // 2. Baris toggle panel filter (karena filter > 1: Level JLPT & Status Penguasaan)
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
                            text = "Filter Level & Status",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                        val activeFilterCount = (if (selectedJlptLevels.isNotEmpty()) 1 else 0) +
                            (if (selectedMastery != "ALL") 1 else 0)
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

                        // JLPT Multi-Select Filter Chips (Scrollable horizontal & tidak gepeng)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(0 to "Semua", 5 to "N5", 4 to "N4", 3 to "N3", 2 to "N2", 1 to "N1").forEach { (level, label) ->
                                val isSelected = if (level == 0) selectedJlptLevels.isEmpty() else selectedJlptLevels.contains(level)
                                val chipInteraction = remember { MutableInteractionSource() }
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        soundManager.playCardTap()
                                        toggleJlptLevel(level)
                                    },
                                    label = { Text(label, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) },
                                    interactionSource = chipInteraction,
                                    modifier = Modifier.bounce(interactionSource = chipInteraction, scaleDown = 0.94f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Mastery Status Filter Chips (Scrollable horizontal & label ringkas - Single Selection)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(
                                Triple("ALL", "Semua", null),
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

            // Grid atau List View
            if (filteredKanji.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Tidak ada kanji yang cocok dengan filter.", color = palette.textSecondary, fontSize = 13.sp)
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
            } else if (isGridView) {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 76.dp),
                    state = gridState,
                    contentPadding = PaddingValues(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(gridItems, key = { it.kanji }) { item ->
                        KanjiGridItem(
                            item = item,
                            onClick = {
                                soundManager.playCardTap()
                                onKanjiSelected(item.kanji)
                            }
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredKanji, key = { it.kanji }) { item ->
                        val statKey = AppDatabase.statKey("KANJI", item.kanji)
                        val stat = statsEntityMap[statKey]
                        val weight = stat?.statisticalWeight ?: 100
                        val hasTested = stat != null && (stat.correctCount > 0 || stat.wrongCount > 0)
                        val playEntrance = remember(item.kanji) { animatedKanji.add(item.kanji) }
                        KanjiListItem(item = item, weight = weight, hasTested = hasTested, playEntrance = playEntrance, onClick = {
                            soundManager.playCardTap()
                            onKanjiSelected(item.kanji)
                        })
                    }
                }
            }
        }
    }
}

@Composable
fun KanjiGridItem(
    item: KanjiGridUiModel,
    onClick: () -> Unit
) {
    val palette = LocalObenkyouPalette.current
    val dotColor = when {
        !item.hasTested -> palette.masteryEmpty
        item.weight < 20 -> palette.masteryMastered
        item.weight < 50 -> palette.masteryGood
        item.weight < 80 -> palette.masteryReview
        else -> palette.masteryHard
    }
    val outlineColor = palette.outline

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(76.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(palette.surface)
            .border(1.dp, outlineColor, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .drawBehind {
                val radius = 3.dp.toPx()
                val padding = 6.dp.toPx()
                val center = Offset(size.width - padding, padding)
                drawCircle(
                    color = dotColor,
                    radius = radius,
                    center = center
                )
                drawCircle(
                    color = outlineColor.copy(alpha = 0.5f),
                    radius = radius,
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )
            }
            .padding(horizontal = 4.dp, vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = item.kanji,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = palette.textPrimary,
            lineHeight = 22.sp,
            style = kanjiGridNoFontPaddingStyle
        )
        if (item.readingText.isNotBlank()) {
            Text(
                text = item.readingText,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Medium,
                color = palette.onyomiColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 11.sp,
                style = kanjiGridNoFontPaddingStyle
            )
        }
        if (item.cleanMeaning.isNotBlank()) {
            Text(
                text = item.cleanMeaning,
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Normal,
                color = palette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 11.sp,
                style = kanjiGridNoFontPaddingStyle
            )
        }
    }
}

@Composable
fun KanjiListItem(
    item: KanjiEntity,
    weight: Int,
    hasTested: Boolean = false,
    playEntrance: Boolean = true,
    onClick: () -> Unit
) {
    val palette = LocalObenkyouPalette.current

    Card(
        modifier = Modifier
            .entrance(EntranceAnimation.FADE_IN_UP, durationMillis = 200, enabled = playEntrance)
            .fillMaxWidth()
            .bounceClick { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ColoredDot(weight = weight, hasTested = hasTested, size = 10.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = item.kanji,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.width(14.dp))

            // ON di atas, KUN di bawah — masing-masing dibatasi satu baris supaya tinggi kartu
            // tetap seragam walau kanji punya banyak bacaan (mis. 生). Daftar bacaan lengkap
            // tetap bisa dilihat di halaman Detail Kanji.
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.meaningId,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "ON  ${readingsPreview(item.onyomi)}",
                    fontSize = 12.sp,
                    color = palette.onyomiColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "KUN ${readingsPreview(item.kunyomi)}",
                    fontSize = 12.sp,
                    color = palette.kunyomiColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "N${item.jlptLevel}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textSecondary
                )
                if (hasTested) {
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

/**
 * Ambil maksimal dua bacaan pertama dari kolom bacaan (yang isinya dipisah koma, mis.
 * "いえ, のき" atau "-"). Ini yang membuat tinggi baris daftar kanji tetap seragam.
 */
private fun readingsPreview(readings: String): String {
    val parts = readings
        .split(',', '、', '・')
        .map { it.trim() }
        .filter { it.isNotEmpty() && it != "-" }
    return if (parts.isEmpty()) "—" else parts.take(2).joinToString(" / ")
}

/**
 * Mengambil satu bacaan utama pertama, membersihkan tanda baca okurigana (.) dan strip (-).
 */
private fun extractFirstReading(readings: String): String? {
    return readings
        .replace('、', ',')
        .split(',', '・', '/')
        .map { it.trim().trim('-', '・').replace(".", "") }
        .firstOrNull { it.isNotBlank() && it != "-" }
}
