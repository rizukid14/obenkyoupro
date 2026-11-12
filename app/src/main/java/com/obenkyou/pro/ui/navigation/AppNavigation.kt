package com.obenkyou.pro.ui.navigation

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.obenkyou.pro.data.AppDatabase
import com.obenkyou.pro.data.HistoryEntry
import com.obenkyou.pro.ui.learn.GrammarDetailScreen
import com.obenkyou.pro.ui.learn.GrammarListScreen
import com.obenkyou.pro.ui.learn.KanaListScreen
import com.obenkyou.pro.ui.learn.KanjiDetailScreen
import com.obenkyou.pro.ui.learn.KanjiListScreen
import com.obenkyou.pro.ui.learn.NumberListScreen
import com.obenkyou.pro.ui.learn.ParticleListScreen
import com.obenkyou.pro.ui.learn.VocabDetailScreen
import com.obenkyou.pro.ui.learn.VocabListScreen
import com.obenkyou.pro.ui.history.HistoryScreen
import com.obenkyou.pro.ui.menu.MainMenuScreen
import com.obenkyou.pro.ui.settings.SettingsScreen
import com.obenkyou.pro.ui.achievements.AchievementsScreen
import com.obenkyou.pro.ui.stats.StatisticsScreen
import com.obenkyou.pro.ui.streak.StreakScreen
import com.obenkyou.pro.ui.test.CustomAiTestScreen
import com.obenkyou.pro.ui.test.FindKanjiTestScreen
import com.obenkyou.pro.ui.test.GrammarTestScreen
import com.obenkyou.pro.ui.test.KanaTestScreen
import com.obenkyou.pro.ui.test.NumberTestScreen
import com.obenkyou.pro.ui.test.ParticleTestScreen
import com.obenkyou.pro.ui.test.RecogniseKanjiTestScreen
import com.obenkyou.pro.ui.test.TestModeSelectScreen
import com.obenkyou.pro.ui.test.VocabTestScreen
import com.obenkyou.pro.ui.test.PreTestPreviewScreen
import androidx.compose.ui.platform.LocalContext
import com.obenkyou.pro.data.AppPreferences
import com.obenkyou.pro.ui.onboarding.OnboardingStoryScreen
import kotlinx.coroutines.launch

@Composable
fun AppNavigation(database: AppDatabase) {
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val startRoute = remember {
        if (!AppPreferences.hasCompletedOnboarding(context)) {
            Screen.Onboarding.route
        } else {
            Screen.MainMenu.route
        }
    }

    NavHost(
        navController = navController,
        startDestination = startRoute,
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { fullWidth -> (fullWidth * 0.12f).toInt() },
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ) + fadeIn(
                animationSpec = tween(280, easing = FastOutSlowInEasing)
            )
        },
        exitTransition = {
            slideOutHorizontally(
                targetOffsetX = { fullWidth -> -(fullWidth * 0.12f).toInt() },
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ) + fadeOut(
                animationSpec = tween(220, easing = FastOutSlowInEasing)
            )
        },
        popEnterTransition = {
            slideInHorizontally(
                initialOffsetX = { fullWidth -> -(fullWidth * 0.12f).toInt() },
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ) + fadeIn(
                animationSpec = tween(280, easing = FastOutSlowInEasing)
            )
        },
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { fullWidth -> (fullWidth * 0.12f).toInt() },
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ) + fadeOut(
                animationSpec = tween(220, easing = FastOutSlowInEasing)
            )
        }
    ) {
        // Onboarding Story Guide (Instagram-style Full Screen)
        composable(Screen.Onboarding.route) {
            OnboardingStoryScreen(
                onFinish = {
                    AppPreferences.setCompletedOnboarding(context, true)
                    navController.navigate(Screen.MainMenu.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        // Main Menu
        composable(Screen.MainMenu.route) {
            MainMenuScreen(
                database = database,
                onNavigateToLearn = { category ->
                    when (category) {
                        "KANJI" -> navController.navigate(Screen.KanjiList.route)
                        "VOCAB" -> navController.navigate(Screen.VocabList.route)
                        "HIRAGANA" -> navController.navigate(Screen.KanaList.createRoute("HIRAGANA"))
                        "KATAKANA" -> navController.navigate(Screen.KanaList.createRoute("KATAKANA"))
                        "NUMBERS" -> navController.navigate(Screen.NumberList.route)
                        "PARTICLES" -> navController.navigate(Screen.ParticleList.route)
                        "GRAMMAR" -> navController.navigate(Screen.GrammarList.route)
                    }
                },
                onNavigateToTest = { category ->
                    when (category) {
                        "KANJI" -> navController.navigate(Screen.TestModeSelect.createRoute("KANJI"))
                        "VOCAB" -> navController.navigate(Screen.TestModeSelect.createRoute("VOCAB"))
                        "HIRAGANA" -> navController.navigate(Screen.KanaTest.createRoute("HIRAGANA"))
                        "KATAKANA" -> navController.navigate(Screen.KanaTest.createRoute("KATAKANA"))
                        "NUMBERS" -> navController.navigate(Screen.NumberTest.route)
                        "PARTICLES" -> navController.navigate(Screen.ParticleTest.route)
                        "GRAMMAR" -> navController.navigate(Screen.TestModeSelect.createRoute("GRAMMAR"))
                        else -> navController.navigate(Screen.TestModeSelect.createRoute("KANJI"))
                    }
                },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                onNavigateToHistory = { navController.navigate(Screen.History.route) },
                onNavigateToAchievements = { navController.navigate(Screen.Achievements.route) },
                onNavigateToStreak = { navController.navigate(Screen.Streak.route) },
                onNavigateToStatistics = { navController.navigate(Screen.Statistics.route) },
                onNavigateToCustomAiTest = { level, type, topic, count ->
                    navController.navigate(Screen.CustomAiTest.createRoute(level, type, topic, count))
                }
            )
        }

        // Learn Screens
        composable(Screen.KanjiList.route) {
            KanjiListScreen(
                database = database,
                onKanjiSelected = { char ->
                    navController.navigate(Screen.KanjiDetail.createRoute(char))
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.KanjiDetail.route,
            arguments = listOf(navArgument("char") { type = NavType.StringType })
        ) { backStackEntry ->
            val char = backStackEntry.arguments?.getString("char") ?: "宇"
            KanjiDetailScreen(
                kanjiChar = char,
                database = database,
                onBack = { navController.popBackStack() },
                onNavigateKanji = { newChar ->
                    navController.navigate(Screen.KanjiDetail.createRoute(newChar)) {
                        popUpTo(Screen.KanjiDetail.route) { inclusive = true }
                    }
                },
                onStartQuiz = {
                    navController.navigate(Screen.TestModeSelect.createRoute("KANJI"))
                },
                onHome = {
                    // Lompat ke daftar kanji sekaligus membuang seluruh rantai drilldown kanji.
                    val popped = navController.popBackStack(Screen.KanjiList.route, inclusive = false)
                    if (!popped) {
                        navController.navigate(Screen.KanjiList.route) {
                            launchSingleTop = true
                            popUpTo(Screen.MainMenu.route) { inclusive = false }
                        }
                    }
                }
            )
        }

        composable(Screen.VocabList.route) {
            VocabListScreen(
                database = database,
                onVocabSelected = { id ->
                    navController.navigate(Screen.VocabDetail.createRoute(id))
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.VocabDetail.route,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id") ?: 1
            VocabDetailScreen(
                vocabId = id,
                database = database,
                onBack = { navController.popBackStack() },
                onNavigateKanji = { char ->
                    navController.navigate(Screen.KanjiDetail.createRoute(char))
                },
                onStartQuiz = {
                    navController.navigate(Screen.TestModeSelect.createRoute("VOCAB"))
                }
            )
        }

        composable(
            route = Screen.KanaList.route,
            arguments = listOf(navArgument("type") { type = NavType.StringType })
        ) { backStackEntry ->
            val type = backStackEntry.arguments?.getString("type") ?: "HIRAGANA"
            KanaListScreen(
                kanaType = type,
                database = database,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.ParticleList.route) {
            ParticleListScreen(
                database = database,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.GrammarList.route) {
            GrammarListScreen(
                database = database,
                onBack = { navController.popBackStack() },
                onGrammarSelected = { id ->
                    navController.navigate(Screen.GrammarDetail.createRoute(id))
                },
                onStartCategoryQuiz = { category ->
                    navController.navigate(Screen.GrammarTest.createRoute(level = 0, category = category))
                }
            )
        }

        composable(
            route = Screen.GrammarDetail.route,
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id") ?: ""
            GrammarDetailScreen(
                grammarId = id,
                database = database,
                onBack = { navController.popBackStack() },
                onStartQuiz = { category ->
                    navController.navigate(Screen.GrammarTest.createRoute(level = 0, category = category))
                }
            )
        }

        composable(Screen.NumberList.route) {
            NumberListScreen(
                database = database,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onNavigateToOnboarding = { navController.navigate(Screen.Onboarding.route) }
            )
        }

        composable(Screen.History.route) {
            HistoryScreen(
                onBack = { navController.popBackStack() },
                onOpenItem = { entry ->
                    when (entry.category) {
                        "KANJI" -> navController.navigate(Screen.KanjiDetail.createRoute(entry.itemId))

                        "VOCAB" -> scope.launch {
                            val vocab = database.vocabDao().getVocabByWord(entry.itemId)
                            if (vocab != null) {
                                navController.navigate(Screen.VocabDetail.createRoute(vocab.id))
                            } else {
                                navController.navigate(Screen.VocabList.route)
                            }
                        }

                        "PARTICLE" -> navController.navigate(Screen.ParticleList.route)

                        "GRAMMAR" -> navController.navigate(Screen.GrammarList.route)

                        "KANA" -> navController.navigate(Screen.KanaList.createRoute(kanaTypeOf(entry)))

                        "NUMBER" -> navController.navigate(Screen.NumberList.route)
                    }
                }
            )
        }

        composable(Screen.Statistics.route) {
            StatisticsScreen(
                database = database,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Achievements.route) {
            AchievementsScreen(
                database = database,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Streak.route) {
            StreakScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.CustomAiTest.route,
            arguments = listOf(
                navArgument("level") { type = NavType.StringType },
                navArgument("type") { type = NavType.StringType },
                navArgument("topic") { type = NavType.StringType },
                navArgument("count") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val level = backStackEntry.arguments?.getString("level") ?: "N5"
            val type = backStackEntry.arguments?.getString("type") ?: "KANJI"
            val rawTopic = backStackEntry.arguments?.getString("topic") ?: "general"
            val topic = if (rawTopic == "general" || rawTopic == "none") "" else android.net.Uri.decode(rawTopic)
            val count = backStackEntry.arguments?.getInt("count") ?: 10

            CustomAiTestScreen(
                jlptLevel = level,
                questionType = type,
                storyTopic = topic,
                questionCount = count,
                database = database,
                onBack = { navController.popBackStack() }
            )
        }

        // Test Mode Select
        composable(
            route = Screen.TestModeSelect.route,
            arguments = listOf(navArgument("category") { type = NavType.StringType })
        ) { backStackEntry ->
            val category = backStackEntry.arguments?.getString("category") ?: "KANJI"
            TestModeSelectScreen(
                category = category,
                database = database,
                onNavigateToTest = { mode ->
                    when {
                        mode == "FIND_KANJI" -> navController.navigate(Screen.PreTestPreview.createRoute("KANJI", "FIND_KANJI"))
                        mode == "RECOGNISE_KANJI" -> navController.navigate(Screen.PreTestPreview.createRoute("KANJI", "RECOGNISE_KANJI"))
                        mode == "VOCAB_FIND" -> navController.navigate(Screen.PreTestPreview.createRoute("VOCAB", "VOCAB_FIND"))
                        mode == "VOCAB_RECOGNISE" -> navController.navigate(Screen.PreTestPreview.createRoute("VOCAB", "VOCAB_RECOGNISE"))
                        mode == "PARTICLE_QUIZ" -> navController.navigate(Screen.ParticleTest.route)
                        mode.startsWith("GRAMMAR_QUIZ:") -> {
                            val parts = mode.split(":")
                            val lvl = parts.getOrNull(1)?.toIntOrNull() ?: 0
                            val cat = parts.getOrNull(2) ?: "ALL"
                            navController.navigate(Screen.GrammarTest.createRoute(lvl, cat, tab = 0))
                        }
                        mode.startsWith("GRAMMAR_KUMITATE:") -> {
                            val parts = mode.split(":")
                            val lvl = parts.getOrNull(1)?.toIntOrNull() ?: 0
                            val cat = parts.getOrNull(2) ?: "ALL"
                            navController.navigate(Screen.GrammarTest.createRoute(lvl, cat, tab = 1))
                        }
                        mode.startsWith("GRAMMAR_AI:") -> {
                            val parts = mode.split(":")
                            val lvlInt = parts.getOrNull(1)?.toIntOrNull() ?: 0
                            val cat = parts.getOrNull(2) ?: "ALL"
                            val lvlStr = if (lvlInt == 0) "N5" else "N$lvlInt"
                            val topicStr = if (cat == "ALL") "Tata Bahasa Percakapan Jepang" else cat
                            navController.navigate(Screen.CustomAiTest.createRoute(lvlStr, "GRAMMAR", topicStr, 10))
                        }
                        else -> navController.navigate(Screen.FindKanjiTest.route)
                    }
                },
                onResumeTest = { mode ->
                    when {
                        mode == "FIND_KANJI" -> navController.navigate(Screen.FindKanjiTest.route)
                        mode == "RECOGNISE_KANJI" -> navController.navigate(Screen.RecogniseKanjiTest.route)
                        mode == "VOCAB_FIND" -> navController.navigate(Screen.VocabTest.createRoute("VOCAB_FIND"))
                        mode == "VOCAB_RECOGNISE" -> navController.navigate(Screen.VocabTest.createRoute("VOCAB_RECOGNISE"))
                        else -> navController.navigate(Screen.FindKanjiTest.route)
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        // Pre-Test Preview (Kisi-kisi Ujian)
        composable(
            route = Screen.PreTestPreview.route,
            arguments = listOf(
                navArgument("category") { type = NavType.StringType },
                navArgument("submode") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val category = backStackEntry.arguments?.getString("category") ?: "VOCAB"
            val submode = backStackEntry.arguments?.getString("submode") ?: "VOCAB_RECOGNISE"
            PreTestPreviewScreen(
                category = category,
                submode = submode,
                database = database,
                onStartTest = {
                    when (submode) {
                        "FIND_KANJI" -> navController.navigate(Screen.FindKanjiTest.route) {
                            popUpTo(Screen.PreTestPreview.route) { inclusive = true }
                        }
                        "RECOGNISE_KANJI" -> navController.navigate(Screen.RecogniseKanjiTest.route) {
                            popUpTo(Screen.PreTestPreview.route) { inclusive = true }
                        }
                        "VOCAB_FIND" -> navController.navigate(Screen.VocabTest.createRoute("VOCAB_FIND")) {
                            popUpTo(Screen.PreTestPreview.route) { inclusive = true }
                        }
                        "VOCAB_RECOGNISE" -> navController.navigate(Screen.VocabTest.createRoute("VOCAB_RECOGNISE")) {
                            popUpTo(Screen.PreTestPreview.route) { inclusive = true }
                        }
                        else -> navController.navigate(Screen.FindKanjiTest.route) {
                            popUpTo(Screen.PreTestPreview.route) { inclusive = true }
                        }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        // Test Screens
        composable(Screen.FindKanjiTest.route) {
            FindKanjiTestScreen(
                database = database,
                onBack = { navController.popBackStack() },
                onNavigateToLearnKanji = { char ->
                    navController.navigate(Screen.KanjiDetail.createRoute(char))
                }
            )
        }

        composable(Screen.RecogniseKanjiTest.route) {
            RecogniseKanjiTestScreen(
                database = database,
                onBack = { navController.popBackStack() },
                onNavigateToLearnKanji = { char ->
                    navController.navigate(Screen.KanjiDetail.createRoute(char))
                }
            )
        }

        composable(
            route = Screen.VocabTest.route,
            arguments = listOf(navArgument("submode") { type = NavType.StringType })
        ) { backStackEntry ->
            val submode = backStackEntry.arguments?.getString("submode") ?: "VOCAB_FIND"
            VocabTestScreen(
                submode = submode,
                database = database,
                onBack = { navController.popBackStack() },
                onNavigateToLearnVocab = { word ->
                    scope.launch {
                        val vocab = database.vocabDao().getVocabByWord(word)
                        if (vocab != null) {
                            navController.navigate(Screen.VocabDetail.createRoute(vocab.id))
                        } else {
                            navController.navigate(Screen.VocabList.route)
                        }
                    }
                }
            )
        }

        composable(Screen.ParticleTest.route) {
            ParticleTestScreen(
                database = database,
                onBack = { navController.popBackStack() },
                onNavigateToLearnParticles = {
                    navController.navigate(Screen.ParticleList.route)
                }
            )
        }

        composable(
            route = Screen.GrammarTest.route,
            arguments = listOf(
                navArgument("level") { type = NavType.IntType; defaultValue = 0 },
                navArgument("category") { type = NavType.StringType; defaultValue = "ALL" },
                navArgument("tab") { type = NavType.IntType; defaultValue = 0 }
            )
        ) { backStackEntry ->
            val level = backStackEntry.arguments?.getInt("level") ?: 0
            val rawCategory = backStackEntry.arguments?.getString("category") ?: "ALL"
            val category = if (rawCategory == "ALL" || rawCategory == "none") "ALL" else android.net.Uri.decode(rawCategory)
            val tab = backStackEntry.arguments?.getInt("tab") ?: 0
            GrammarTestScreen(
                database = database,
                jlptLevel = level,
                categoryScope = category,
                initialTab = tab,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.KanaTest.route,
            arguments = listOf(navArgument("type") { type = NavType.StringType })
        ) { backStackEntry ->
            val type = backStackEntry.arguments?.getString("type") ?: "HIRAGANA"
            KanaTestScreen(
                kanaType = type,
                database = database,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.NumberTest.route) {
            NumberTestScreen(
                database = database,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

/**
 * Tentukan HIRAGANA atau KATAKANA dari karakter pada entri riwayat. Entri riwayat tidak
 * menyimpan jenis skripnya, jadi dibaca dari rentang Unicode blok kana.
 */
private fun kanaTypeOf(entry: HistoryEntry): String {
    val code = entry.displayName.firstOrNull()?.code ?: 0
    return if (code in 0x30A0..0x30FF) "KATAKANA" else "HIRAGANA"
}
