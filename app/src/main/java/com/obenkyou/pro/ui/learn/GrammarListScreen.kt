package com.obenkyou.pro.ui.learn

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Forum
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
import com.obenkyou.pro.data.entity.GrammarEntity
import com.obenkyou.pro.ui.components.AiSenseiModal
import com.obenkyou.pro.ui.components.GrammarDetailDialog
import com.obenkyou.pro.ui.components.bounce
import com.obenkyou.pro.ui.theme.AiPurple
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette

private val RELATABLE_CATEGORIES = listOf(
    "Semua Kategori",
    "Lagi Pengen & Mau Minta Tolong",
    "Bisa Apa Aja Nih? (Kemampuan)",
    "Boleh Nggak Ya? (Izin & Larangan)",
    "Mau Nggak Mau Harus Dikerjain",
    "Udah Ada Rencana Apa?",
    "Gara-gara Apa & Kenapa Sih?",
    "Kalau Seandainya...",
    "Pernah Gak Sih? & Banding-Bandingan",
    "Saling Bantu & Budi Baik",
    "Kelihatannya vs Katanya Sih",
    "Waduh Kelepasan!"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GrammarListScreen(
    database: AppDatabase,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalObenkyouPalette.current
    val soundManager = remember { ObenkyouApp.instance.soundEffectManager }
    val grammarList by database.grammarDao().getAllGrammar().collectAsState(initial = emptyList())

    // Filter states
    var selectedJlpt by remember { mutableIntStateOf(ModuleFilterStore.getGrammarJlpt(context)) }
    var selectedCategory by remember { mutableStateOf("Semua Kategori") }
    var searchQuery by remember { mutableStateOf(ModuleFilterStore.getGrammarSearch(context)) }

    // Dialog & AI Sensei states
    var selectedGrammarForDetail by remember { mutableStateOf<GrammarEntity?>(null) }
    var showAiSenseiModal by remember { mutableStateOf(false) }
    var aiSenseiTargetItem by remember { mutableStateOf("") }
    var aiSenseiTargetDetail by remember { mutableStateOf<String?>(null) }

    val hasActiveFilter = selectedJlpt != 0 || selectedCategory != "Semua Kategori" || searchQuery.isNotBlank()

    fun updateJlpt(level: Int) {
        selectedJlpt = level
        ModuleFilterStore.setGrammarJlpt(context, level)
    }

    fun updateSearch(query: String) {
        searchQuery = query
        ModuleFilterStore.setGrammarSearch(context, query)
    }

    fun resetFilters() {
        soundManager.playCardTap()
        updateJlpt(0)
        selectedCategory = "Semua Kategori"
        updateSearch("")
        ModuleFilterStore.resetGrammarFilters(context)
    }

    val filteredGrammar = remember(grammarList, selectedJlpt, selectedCategory, searchQuery) {
        grammarList.filter { item ->
            val matchJlpt = selectedJlpt == 0 || item.jlptLevel == selectedJlpt
            val matchCategory = selectedCategory == "Semua Kategori" || item.category == selectedCategory
            val matchSearch = searchQuery.isBlank() ||
                    item.title.contains(searchQuery, ignoreCase = true) ||
                    item.meaningId.contains(searchQuery, ignoreCase = true) ||
                    item.formula.contains(searchQuery, ignoreCase = true) ||
                    item.explanationId.contains(searchQuery, ignoreCase = true) ||
                    item.category.contains(searchQuery, ignoreCase = true) ||
                    item.dialogueJa.contains(searchQuery, ignoreCase = true)
            matchJlpt && matchCategory && matchSearch
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Tata Bahasa (文法 JLPT)", fontWeight = FontWeight.Bold, color = palette.textPrimary)
                        Text(
                            text = "${filteredGrammar.size} Pola Terdaftar ${if (hasActiveFilter) "• Filter Aktif" else ""}",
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
                // 1. Search Box
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { updateSearch(it) },
                    placeholder = { Text("Cari rumus, obrolan, atau nuansa...") },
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

                Spacer(modifier = Modifier.height(8.dp))

                // 2. Filter Level JLPT
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(0 to "Semua Level", 5 to "JLPT N5", 4 to "JLPT N4", 3 to "JLPT N3").forEach { (level, label) ->
                        val isSelected = selectedJlpt == level
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                updateJlpt(level)
                                soundManager.playCardTap()
                            },
                            label = { Text(label, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) },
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

                Spacer(modifier = Modifier.height(6.dp))

                // 3. Filter Kategori Tematik Santai
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RELATABLE_CATEGORIES.forEach { categoryName ->
                        val isSelected = selectedCategory == categoryName
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedCategory = categoryName
                                soundManager.playCardTap()
                            },
                            label = {
                                Text(
                                    text = categoryName,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.accent,
                                selectedLabelColor = palette.onPrimary,
                                containerColor = palette.surfaceVariant.copy(alpha = 0.6f),
                                labelColor = palette.textPrimary
                            ),
                            border = BorderStroke(1.dp, if (isSelected) palette.accent else palette.outline.copy(alpha = 0.5f))
                        )
                    }
                }
            }

            if (filteredGrammar.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Tidak ada tata bahasa yang cocok.", color = palette.textSecondary, fontSize = 13.sp)
                        if (hasActiveFilter) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Ketuk untuk reset filter",
                                color = palette.primary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable { resetFilters() }
                                    .padding(8.dp)
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredGrammar, key = { it.id }) { item ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .bounce()
                                .clickable {
                                    soundManager.playCardTap()
                                    selectedGrammarForDetail = item
                                },
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = palette.surface),
                            border = BorderStroke(1.dp, palette.outline)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = item.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = palette.primary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(palette.primary.copy(alpha = 0.12f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "N${item.jlptLevel}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = palette.primary
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(2.dp))

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(palette.surfaceVariant)
                                            .padding(horizontal = 6.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            text = item.category,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = palette.textSecondary
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = item.meaningId,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.kunyomiColor
                                    )
                                }

                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Rumus: ${item.formula}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = palette.textSecondary
                                )

                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = item.explanationId,
                                    fontSize = 12.sp,
                                    color = palette.textPrimary,
                                    lineHeight = 17.sp,
                                    maxLines = 2
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                // Footer petunjuk interaksi & cuplikan dialog
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (item.dialogueJa.isNotBlank()) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.Forum,
                                                contentDescription = null,
                                                tint = palette.accent,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "Ada obrolan nyata",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = palette.accent
                                            )
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.width(1.dp))
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "Ketuk untuk obrolan & tanya AI",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.primary
                                        )
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = null,
                                            tint = palette.primary,
                                            modifier = Modifier.size(16.dp)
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

    // Detail Dialog
    selectedGrammarForDetail?.let { grammar ->
        GrammarDetailDialog(
            grammar = grammar,
            onAskAiSensei = {
                aiSenseiTargetItem = grammar.title
                aiSenseiTargetDetail = "Rumus: ${grammar.formula}. Makna: ${grammar.meaningId}. Kategori: ${grammar.category}. Nuansa: ${grammar.explanationId}"
                showAiSenseiModal = true
            },
            onDismiss = { selectedGrammarForDetail = null }
        )
    }

    // AI Sensei Modal
    if (showAiSenseiModal) {
        AiSenseiModal(
            contextItem = aiSenseiTargetItem,
            contextType = "GRAMMAR",
            contextDetail = aiSenseiTargetDetail,
            onDismiss = { showAiSenseiModal = false }
        )
    }
}
