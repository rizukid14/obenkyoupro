package com.obenkyou.pro.ui.learn

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.obenkyou.pro.ObenkyouApp
import com.obenkyou.pro.data.AppDatabase
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import com.obenkyou.pro.domain.engine.MasteryColorMapper
import com.obenkyou.pro.ui.animations.EntranceAnimation
import com.obenkyou.pro.ui.animations.entrance
import com.obenkyou.pro.ui.components.ColoredDot
import com.obenkyou.pro.ui.components.LearnMasteryHeaderCard
import com.obenkyou.pro.ui.components.bounceClick
import com.obenkyou.pro.ui.components.masteryColorForWeight
import com.obenkyou.pro.ui.theme.LocalObenkyouPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NumberListScreen(
    database: AppDatabase,
    onBack: () -> Unit
) {
    val palette = LocalObenkyouPalette.current
    val soundManager = remember { ObenkyouApp.instance.soundEffectManager }

    val numberList by database.numberDao().getAllNumbers().collectAsState(initial = emptyList())
    val statsList by database.userStatDao().getStatsByCategory("NUMBER").collectAsState(initial = emptyList())
    val statsEntityMap = remember(statsList) { statsList.associateBy { it.itemId } }
    val statsMap = remember(statsList) { statsList.associateBy({ it.itemId }, { it.statisticalWeight }) }

    val currentPoolKeys = remember(numberList) {
        numberList.map { AppDatabase.statKey("NUMBER", it.id) }
    }
    val poolMasteryCounts = remember(currentPoolKeys, statsMap) {
        MasteryColorMapper.calculateItemDistribution(currentPoolKeys, statsMap)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Angka & Counter (数字)", fontWeight = FontWeight.Bold, color = palette.textPrimary)
                        Text("${numberList.size} Angka", fontSize = 11.sp, color = palette.textSecondary)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = palette.textPrimary)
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
            LearnMasteryHeaderCard(
                title = "Progres Penguasaan Angka",
                counts = poolMasteryCounts,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )

            val animatedNumbers = remember { mutableSetOf<String>() }

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 100.dp),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(numberList, key = { it.id }) { item ->
                    val statKey = AppDatabase.statKey("NUMBER", item.id)
                    val stat = statsEntityMap[statKey]
                    val weight = stat?.statisticalWeight ?: 100
                    val hasTested = stat != null && (stat.correctCount > 0 || stat.wrongCount > 0)
                    Card(
                        modifier = Modifier
                            .entrance(
                                EntranceAnimation.ZOOM_IN,
                                durationMillis = 180,
                                enabled = remember(item.id) { animatedNumbers.add(item.id) }
                            )
                            .size(100.dp)
                            .bounceClick { soundManager.playCardTap() },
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
                                    .padding(6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = item.kanji,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textPrimary
                                )
                                Text(
                                    text = item.arabic,
                                    fontSize = 12.sp,
                                    color = palette.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = item.romaji,
                                    fontSize = 10.sp,
                                    color = palette.textSecondary
                                )
                                if (hasTested) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Bobot $weight",
                                        fontSize = 9.sp,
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
