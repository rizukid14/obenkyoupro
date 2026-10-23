package com.obenkyou.pro.ui.learn

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import com.obenkyou.pro.domain.engine.MasteryColorMapper
import com.obenkyou.pro.ui.components.ColoredDot
import com.obenkyou.pro.ui.components.LearnMasteryHeaderCard
import com.obenkyou.pro.ui.components.MasteryBar
import com.obenkyou.pro.ui.components.masteryColorForWeight
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import com.obenkyou.pro.ui.components.bounce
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.saveable.rememberSaveable
import com.obenkyou.pro.ui.animations.EntranceAnimation
import com.obenkyou.pro.ui.animations.entrance
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.ObenkyouApp
import com.obenkyou.pro.data.AppDatabase
import com.obenkyou.pro.data.ModuleFilterStore
import com.obenkyou.pro.data.entity.GrammarEntity
import com.obenkyou.pro.ui.components.bounceClick
import com.obenkyou.pro.ui.theme.AiPurple
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette

data class RelatableCategoryMeta(
    val name: String,
    val subtitle: String,
    val description: String,
    val icon: ImageVector,
    val previewPatterns: List<String>
)

val CATEGORY_METADATA_LIST = listOf(
    RelatableCategoryMeta(
        name = "Lagi Pengen & Mau Minta Tolong",
        subtitle = "Ekspresi Keinginan & Permohonan Santai s/d Sopan",
        description = "Cara mengungkapkan apa yang kamu mau (~たい, ~ほしい), meminta orang lain melakukan sesuatu (~てほしい), hingga memohon dengan sopan santai (~てください, ~てくれませんか).",
        icon = Icons.Default.AutoAwesome,
        previewPatterns = listOf("〜たい", "〜ほしい", "〜てください", "〜てくれませんか", "〜てほしい")
    ),
    RelatableCategoryMeta(
        name = "Bisa Apa Aja Nih? (Kemampuan)",
        subtitle = "Bentuk Potensial, Kesanggupan & Daya Tangkap",
        description = "Membahas apa yang mampu kamu lakukan (~ことができる, bentuk potensial ~える/~られる), keahlian praktis (~が得意), hingga hal-hal yang tertangkap mata/telinga (~が見える, ~が聞こえる).",
        icon = Icons.Default.School,
        previewPatterns = listOf("〜ことができる", "〜可能形", "〜が見える", "〜が得意", "〜わけがない")
    ),
    RelatableCategoryMeta(
        name = "Boleh Nggak Ya? (Izin & Larangan)",
        subtitle = "Minta Izin & Memberitahu Batasan / Larangan",
        description = "Bagaimana cara meminta izin dengan luwes (~てもいい), melarang dengan tegas atau santai (~てはいけない, ~ちゃだめ), serta etika moral apa yang semestinya dikerjakan (~べきだ).",
        icon = Icons.Default.Lightbulb,
        previewPatterns = listOf("〜てもいい", "〜てはいけない", "〜ちゃだめ", "〜てもかまわない", "〜べきだ")
    ),
    RelatableCategoryMeta(
        name = "Mau Nggak Mau Harus Dikerjain",
        subtitle = "Kewajiban, Keharusan & Hal yang Boleh Dilewati",
        description = "Mengungkapkan hal yang wajib dilakukan tanpa alasan (~なければならない, ~なきゃ), tanggung jawab praktis (~なければいけない), hingga kelonggaran hal yang boleh dilewati (~なくてもいい).",
        icon = Icons.AutoMirrored.Filled.MenuBook,
        previewPatterns = listOf("〜なければならない", "〜なくてもいい", "〜なきゃ", "〜ざるを得ない", "〜ないわけにはいかない")
    ),
    RelatableCategoryMeta(
        name = "Udah Ada Rencana Apa?",
        subtitle = "Niat, Rencana & Keputusan Masa Depan",
        description = "Dari niat yang masih di dalam hati (~つもり, ~ようと思う), rencana yang sudah teragendakan pasti (~予定), sampai keputusan yang disepakati bersama (~ことにする, ~ことになる).",
        icon = Icons.Default.Quiz,
        previewPatterns = listOf("〜つもり", "〜予定", "〜ようと思う", "〜ことにする", "〜ことにしている")
    ),
    RelatableCategoryMeta(
        name = "Gara-gara Apa & Kenapa Sih?",
        subtitle = "Alasan, Dalih, Sebab-Akibat & Penyesalan",
        description = "Menyampaikan alasan logis (~ので), alasan subjektif/santai (~から), tujuan mulia (~ために), kontras rasa kecewa (~のに), hingga ucapan terima kasih (~おかげで) atau kambing hitam (~せいで).",
        icon = Icons.Default.Forum,
        previewPatterns = listOf("〜から", "〜ので", "〜ために", "〜のに", "〜おかげで", "〜せいで")
    ),
    RelatableCategoryMeta(
        name = "Kalau Seandainya...",
        subtitle = "Syarat, Pengandaian & Hubungan Otomatis",
        description = "Memahami 4 jenis 'kalau' dalam bahasa Jepang: ~たら (paling serbaguna), ~ば (kondisi logis/hipotetis), ~なら (topik/saran), ~と (hukum alam/otomatis), dan syarat mutlak (~さえ〜ば).",
        icon = Icons.Default.AutoAwesome,
        previewPatterns = listOf("〜たら", "〜ば", "〜なら", "〜と", "〜ても", "〜さえ〜ば")
    ),
    RelatableCategoryMeta(
        name = "Pernah Gak Sih? & Banding-Bandingan",
        subtitle = "Pengalaman Hidup, Komparasi & Superlatif",
        description = "Menceritakan apa yang pernah kamu alami seumur hidup (~たことがある), membandingkan dua opsi (~より~のほうが), tidak sebanding (~ほど〜ない), hingga memilih yang paling nomor satu (~の中で一番).",
        icon = Icons.Default.School,
        previewPatterns = listOf("〜たことがある", "〜より〜のほうが", "〜の中で一番", "〜ほど〜ない", "〜に比べて")
    ),
    RelatableCategoryMeta(
        name = "Saling Bantu & Budi Baik",
        subtitle = "Memberi, Menerima Jasa & Kebaikan",
        description = "Pilar budaya Jepang dalam hal budi baik: memberi bantuan (~てあげる), orang lain berbuat baik untuk kita (~てくれる), dan memohon bantuan dengan sangat hormat (~ていただく).",
        icon = Icons.Default.Forum,
        previewPatterns = listOf("〜てあげる", "〜てくれる", "〜てもらう", "〜ていただく", "〜てくださる")
    ),
    RelatableCategoryMeta(
        name = "Kelihatannya vs Katanya Sih",
        subtitle = "Dugaan Visual, Kabar Burung & Asumsi Kuat",
        description = "Membedakan apa yang kamu lihat langsung (~そうだ: mendung, kayaknya mau hujan) vs apa yang kamu dengar dari orang lain (~そうだ: katanya besok hujan), dugaan santai (~みたい), hingga asumsi kuat (~はず).",
        icon = Icons.Default.Lightbulb,
        previewPatterns = listOf("〜そうだ", "〜らしい", "〜みたい", "〜はず", "〜に違いない")
    ),
    RelatableCategoryMeta(
        name = "Waduh Kelepasan!",
        subtitle = "Penyesalan, Ketidaksengajaan & Persiapan",
        description = "Saat kamu melakukan kekhilafan tanpa sengaja (~てしまう, ~ちゃった), membiarkan kondisi terbengkalai (~っぱなし), hingga persiapan matang sebelum terjadi apa-apa (~ておく, ~てある).",
        icon = Icons.Default.Quiz,
        previewPatterns = listOf("〜てしまう", "〜ちゃう", "〜ておく", "〜てある", "〜っぱなし", "〜たきり")
    ),
    RelatableCategoryMeta(
        name = "Waktu, Sambil & Saat Ini",
        subtitle = "Kondisi Berjalan, Dua Aksi Sekaligus & Momen Tepat",
        description = "Melakukan dua hal sekaligus (~ながら), selagi ada kesempatan mumpung kondisinya masih ada (~うちに), di sela-sela waktu (~あいだに), hingga fase waktu tepat (~ところ).",
        icon = Icons.AutoMirrored.Filled.MenuBook,
        previewPatterns = listOf("〜とき", "〜ながら", "〜あいだに", "〜うちに", "〜たびに", "〜ところ")
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GrammarListScreen(
    database: AppDatabase,
    onBack: () -> Unit,
    onGrammarSelected: (String) -> Unit,
    onStartCategoryQuiz: (String) -> Unit
) {
    val context = LocalContext.current
    val palette = LocalObenkyouPalette.current
    val soundManager = remember { ObenkyouApp.instance.soundEffectManager }
    val grammarList by database.grammarDao().getAllGrammar().collectAsState(initial = emptyList())
    val statsList by database.userStatDao().getStatsByCategory("GRAMMAR").collectAsState(initial = emptyList())
    val statsEntityMap = remember(statsList) { statsList.associateBy { it.itemId } }
    val statsMap = remember(statsList) { statsList.associateBy({ it.itemId }, { it.statisticalWeight }) }

    // Primary Hub States (rememberSaveable agar tidak hilang saat navigasi ke detail)
    var activeCategory by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedJlpt by rememberSaveable { mutableIntStateOf(ModuleFilterStore.getGrammarJlpt(context)) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showSearchField by rememberSaveable { mutableStateOf(false) }

    // Scroll state yang persisten agar posisi scroll tidak reset ke atas
    val hubListState = rememberLazyListState()
    val categoryDetailListState = rememberLazyListState()
    val searchListState = rememberLazyListState()

    // Animasi masuk hanya diputar sekali per kartu untuk menjaga performa scroll 60/120 FPS
    val animatedGrammar = remember { mutableSetOf<String>() }
    val animatedCategories = remember { mutableSetOf<String>() }

    val currentPoolKeys = remember(grammarList, selectedJlpt) {
        val pool = if (selectedJlpt == 0) grammarList else grammarList.filter { it.jlptLevel == selectedJlpt }
        pool.map { AppDatabase.statKey("GRAMMAR", it.id) }
    }
    val poolMasteryCounts = remember(currentPoolKeys, statsMap) {
        MasteryColorMapper.calculateItemDistribution(currentPoolKeys, statsMap)
    }

    // Intercept back button if inside a category sub-list
    BackHandler(enabled = activeCategory != null || searchQuery.isNotBlank()) {
        if (searchQuery.isNotBlank()) {
            searchQuery = ""
        } else if (activeCategory != null) {
            activeCategory = null
        }
    }

    fun updateJlpt(level: Int) {
        selectedJlpt = level
        ModuleFilterStore.setGrammarJlpt(context, level)
    }

    // Filter items according to search, level, and category
    val searchResults = remember(grammarList, searchQuery) {
        if (searchQuery.isBlank()) emptyList()
        else {
            grammarList.filter { item ->
                item.title.contains(searchQuery, ignoreCase = true) ||
                        item.meaningId.contains(searchQuery, ignoreCase = true) ||
                        item.formula.contains(searchQuery, ignoreCase = true) ||
                        item.explanationId.contains(searchQuery, ignoreCase = true) ||
                        item.category.contains(searchQuery, ignoreCase = true) ||
                        item.dialogueJa.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    val currentCategoryGrammar = remember(grammarList, activeCategory) {
        if (activeCategory == null) emptyList()
        else {
            grammarList.filter { item ->
                item.category.equals(activeCategory, ignoreCase = true)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (searchQuery.isNotBlank()) "Hasil Pencarian"
                            else activeCategory ?: "Tata Bahasa (文法)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = when {
                                searchQuery.isNotBlank() -> "${searchResults.size} pola ditemukan"
                                activeCategory != null -> "${currentCategoryGrammar.size} pola dalam kelompok ini"
                                else -> "${grammarList.size} Pola • 12 Kelompok Tematik"
                            },
                            fontSize = 11.sp,
                            color = palette.textSecondary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (searchQuery.isNotBlank()) {
                                searchQuery = ""
                            } else if (activeCategory != null) {
                                activeCategory = null
                            } else {
                                onBack()
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = palette.textPrimary
                        )
                    }
                },
                actions = {
                    IconButton(onClick = {
                        soundManager.playCardTap()
                        showSearchField = !showSearchField
                    }) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Cari Tata Bahasa",
                            tint = if (showSearchField || searchQuery.isNotBlank()) palette.primary else palette.textPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = palette.background)
            )
        },
        containerColor = palette.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (showSearchField || (activeCategory == null && searchQuery.isBlank())) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                ) {
                    // 1. GLOBAL SEARCH BAR (Hidden by default, dibuka via ikon search di TopAppBar)
                    AnimatedVisibility(
                        visible = showSearchField,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Column {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text("Cari rumus, obrolan, atau nuansa...", fontSize = 13.sp) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = null,
                                        tint = palette.textSecondary
                                    )
                                },
                                trailingIcon = {
                                    if (searchQuery.isNotBlank()) {
                                        IconButton(onClick = { searchQuery = "" }) {
                                            Icon(Icons.Default.Clear, contentDescription = "Hapus", tint = palette.textSecondary)
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }

                    // 2. PROGRES PENGUASAAN & FILTER LEVEL (Hanya di Hub Utama, disembunyikan saat di dalam sub-kategori)
                    if (activeCategory == null && searchQuery.isBlank()) {
                        LearnMasteryHeaderCard(
                            title = "Progres Penguasaan Tata Bahasa${if (selectedJlpt == 0) " (Semua)" else " (JLPT N$selectedJlpt)"}",
                            counts = poolMasteryCounts
                        )

                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier
                                .entrance(EntranceAnimation.FADE_IN_DOWN, durationMillis = 300, delayMillis = 60)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(0 to "Semua", 5 to "N5", 4 to "N4", 3 to "N3").forEach { (level, label) ->
                                val isSelected = selectedJlpt == level
                                val chipInteraction = remember { MutableInteractionSource() }
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        updateJlpt(level)
                                        soundManager.playCardTap()
                                    },
                                    interactionSource = chipInteraction,
                                    modifier = Modifier
                                        .weight(1f)
                                        .bounce(interactionSource = chipInteraction, scaleDown = 0.94f),
                                    label = {
                                        Box(
                                            modifier = Modifier.fillMaxWidth(),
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
                }
            }

            // 3. MAIN CONTENT: Switch between Search Results, Category Hub, and Category Sub-list
            AnimatedContent(
                targetState = when {
                    searchQuery.isNotBlank() -> "SEARCH"
                    activeCategory != null -> "CATEGORY_DETAIL"
                    else -> "CATEGORY_HUB"
                },
                transitionSpec = {
                    (slideInHorizontally(
                        initialOffsetX = { fullWidth -> if (targetState == "CATEGORY_DETAIL") fullWidth else -fullWidth },
                        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)
                    ) + fadeIn(animationSpec = tween(220, easing = FastOutSlowInEasing))) togetherWith
                            (slideOutHorizontally(
                                targetOffsetX = { fullWidth -> if (targetState == "CATEGORY_DETAIL") -fullWidth else fullWidth },
                                animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow)
                            ) + fadeOut(animationSpec = tween(180, easing = FastOutSlowInEasing)))
                },
                label = "grammar_hub_transition"
            ) { mode ->
                when (mode) {
                    "SEARCH" -> {
                        // Tampilan Hasil Pencarian Global
                        if (searchResults.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Tidak ditemukan pola tata bahasa dengan kata kunci \"$searchQuery\"",
                                    fontSize = 13.sp,
                                    color = palette.textSecondary
                                )
                            }
                        } else {
                            LazyColumn(
                                state = searchListState,
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                itemsIndexed(searchResults, key = { _, it -> it.id }) { index, grammar ->
                                    GrammarItemCard(
                                        grammar = grammar,
                                        stat = statsEntityMap[AppDatabase.statKey("GRAMMAR", grammar.id)],
                                        palette = palette,
                                        modifier = Modifier.entrance(
                                            animation = EntranceAnimation.FADE_IN_UP,
                                            durationMillis = 180,
                                            delayMillis = (index * 15).coerceAtMost(60),
                                            enabled = remember(grammar.id) { animatedGrammar.add(grammar.id) }
                                        ),
                                        onClick = {
                                            soundManager.playCardTap()
                                            onGrammarSelected(grammar.id)
                                        }
                                    )
                                }
                            }
                        }
                    }

                    "CATEGORY_DETAIL" -> {
                        // Sub-List: Pola-pola dalam Kategori Terpilih
                        val meta = CATEGORY_METADATA_LIST.firstOrNull { it.name.equals(activeCategory, ignoreCase = true) }
                        LazyColumn(
                            state = categoryDetailListState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Header Banner Kategori
                            item {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .entrance(EntranceAnimation.BOUNCE_IN_DOWN, durationMillis = 200),
                                    shape = RoundedCornerShape(16.dp),
                                    color = palette.surfaceVariant.copy(alpha = 0.7f),
                                    border = BorderStroke(1.dp, palette.outline)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(
                                            text = meta?.subtitle ?: activeCategory ?: "",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.accent
                                        )
                                        if (!meta?.description.isNullOrBlank()) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = meta?.description ?: "",
                                                fontSize = 13.sp,
                                                color = palette.textPrimary,
                                                lineHeight = 18.sp
                                            )
                                        }
                                    }
                                }
                            }

                            if (currentCategoryGrammar.isEmpty()) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(32.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Tidak ada pola dalam kategori ini.",
                                            fontSize = 13.sp,
                                            color = palette.textSecondary
                                        )
                                    }
                                }
                            } else {
                                itemsIndexed(currentCategoryGrammar, key = { _, it -> it.id }) { index, grammar ->
                                    GrammarItemCard(
                                        grammar = grammar,
                                        stat = statsEntityMap[AppDatabase.statKey("GRAMMAR", grammar.id)],
                                        palette = palette,
                                        modifier = Modifier.entrance(
                                            animation = EntranceAnimation.FADE_IN_UP,
                                            durationMillis = 180,
                                            delayMillis = (index * 15).coerceAtMost(60),
                                            enabled = remember(grammar.id) { animatedGrammar.add(grammar.id) }
                                        ),
                                        onClick = {
                                            soundManager.playCardTap()
                                            onGrammarSelected(grammar.id)
                                        }
                                    )
                                }
                            }
                        }
                    }

                    else -> {
                        // PINTU UTAMA: 12 KARTU KATEGORI TEMATIK (CATEGORY HUB)
                        LazyColumn(
                            state = hubListState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            itemsIndexed(CATEGORY_METADATA_LIST, key = { _, it -> it.name }) { index, catMeta ->
                                val itemsInCat = remember(grammarList, catMeta.name, selectedJlpt) {
                                    grammarList.filter { item ->
                                        val matchCat = item.category.equals(catMeta.name, ignoreCase = true)
                                        val matchLvl = selectedJlpt == 0 || item.jlptLevel == selectedJlpt
                                        matchCat && matchLvl
                                    }
                                }
                                val catKeys = remember(itemsInCat) { itemsInCat.map { AppDatabase.statKey("GRAMMAR", it.id) } }
                                val catCounts = remember(catKeys, statsMap) { MasteryColorMapper.calculateItemDistribution(catKeys, statsMap) }

                                CategoryBentoCard(
                                    meta = catMeta,
                                    itemCount = itemsInCat.size,
                                    masteryCounts = catCounts,
                                    palette = palette,
                                    modifier = Modifier.entrance(
                                        animation = EntranceAnimation.FADE_IN_UP,
                                        durationMillis = 180,
                                        delayMillis = (index * 15).coerceAtMost(60),
                                        enabled = remember(catMeta.name) { animatedCategories.add(catMeta.name) }
                                    ),
                                    onClick = {
                                        soundManager.playCardTap()
                                        activeCategory = catMeta.name
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Kartu Utama Kategori (Bento-style Category Card)
 */
@Composable
fun CategoryBentoCard(
    meta: RelatableCategoryMeta,
    itemCount: Int,
    masteryCounts: MasteryColorMapper.MasteryCounts? = null,
    palette: com.obenkyou.pro.ui.theme.ObenkyouThemePalette,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .bounceClick(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.2.dp, palette.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(palette.primary.copy(alpha = 0.12f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = meta.icon,
                            contentDescription = null,
                            tint = palette.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = meta.name,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = meta.subtitle,
                            fontSize = 11.sp,
                            color = palette.accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = palette.surfaceVariant
                ) {
                    Text(
                        text = "$itemCount Pola",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = meta.description,
                fontSize = 12.sp,
                color = palette.textSecondary,
                lineHeight = 17.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            // Mini Mastery Progress Bar jika kategori memiliki data penguasaan
            if (masteryCounts != null && masteryCounts.totalCount > 0) {
                Spacer(modifier = Modifier.height(10.dp))
                MasteryBar(
                    counts = masteryCounts,
                    height = 6,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Chip preview pola di dalam kategori
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    meta.previewPatterns.take(3).forEach { pattern ->
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = palette.surfaceVariant.copy(alpha = 0.6f),
                            border = BorderStroke(0.8.dp, palette.outline.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = pattern,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textPrimary,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Buka",
                    tint = palette.textSecondary,
                    modifier = Modifier
                        .size(18.dp)
                        .padding(start = 4.dp)
                )
            }
        }
    }
}

/**
 * Kartu Ringkas Per-Item Pola Tata Bahasa
 */
@Composable
fun GrammarItemCard(
    grammar: GrammarEntity,
    stat: com.obenkyou.pro.data.entity.UserStatEntity? = null,
    palette: com.obenkyou.pro.ui.theme.ObenkyouThemePalette,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val weight = stat?.statisticalWeight ?: 100
    val hasTested = stat != null && (stat.correctCount > 0 || stat.wrongCount > 0)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .bounceClick(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface),
        border = BorderStroke(1.dp, palette.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = palette.primary.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = "N${grammar.jlptLevel}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.primary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = grammar.category,
                        fontSize = 10.sp,
                        color = palette.accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = grammar.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = grammar.meaningId,
                    fontSize = 12.sp,
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Rumus: ${grammar.formula}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = palette.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                if (hasTested) {
                    Text(
                        text = "Bobot $weight",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = masteryColorForWeight(weight, hasTested = true)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ColoredDot(weight = weight, hasTested = hasTested, size = 9.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Detail",
                        tint = palette.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
