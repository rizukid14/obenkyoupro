package com.obenkyou.pro.ui.navigation

sealed class Screen(val route: String) {
    object Onboarding : Screen("onboarding")
    object MainMenu : Screen("main_menu")
    
    // Learn Routes
    object KanjiList : Screen("kanji_list")
    object KanjiDetail : Screen("kanji_detail/{char}") {
        fun createRoute(char: String) = "kanji_detail/$char"
    }
    
    object VocabList : Screen("vocab_list")
    object VocabDetail : Screen("vocab_detail/{id}") {
        fun createRoute(id: Int) = "vocab_detail/$id"
    }

    object KanaList : Screen("kana_list/{type}") {
        fun createRoute(type: String) = "kana_list/$type"
    }

    object NumberList : Screen("number_list")

    object ParticleList : Screen("particle_list")
    object GrammarList : Screen("grammar_list")
    object GrammarDetail : Screen("grammar_detail/{id}") {
        fun createRoute(id: String) = "grammar_detail/$id"
    }

    object Settings : Screen("settings")

    object History : Screen("history")

    // Gamification Hub Routes
    object Statistics : Screen("statistics")
    object Achievements : Screen("achievements")
    object Streak : Screen("streak")

    // Custom AI Test Route
    object CustomAiTest : Screen("custom_ai_test/{level}/{type}/{topic}/{count}") {
        fun createRoute(level: String, type: String, topic: String, count: Int): String {
            val safeTopic = if (topic.isBlank()) "general" else android.net.Uri.encode(topic)
            return "custom_ai_test/$level/$type/$safeTopic/$count"
        }
    }

    // Test Routes
    object TestModeSelect : Screen("test_select/{category}") {
        fun createRoute(category: String) = "test_select/$category"
    }

    object PreTestPreview : Screen("pre_test_preview/{category}/{submode}") {
        fun createRoute(category: String, submode: String) = "pre_test_preview/$category/$submode"
    }

    object FindKanjiTest : Screen("test_find_kanji")
    object RecogniseKanjiTest : Screen("test_recognise_kanji")
    object VocabTest : Screen("test_vocab/{submode}") {
        fun createRoute(submode: String) = "test_vocab/$submode"
    }
    object ParticleTest : Screen("test_particle")
    object GrammarTest : Screen("test_grammar/{level}/{category}?tab={tab}") {
        fun createRoute(level: Int = 0, category: String = "ALL", tab: Int = 0): String {
            val safeCategory = if (category.isBlank()) "ALL" else android.net.Uri.encode(category)
            return "test_grammar/$level/$safeCategory?tab=$tab"
        }
    }
    object KanaTest : Screen("test_kana/{type}") {
        fun createRoute(type: String) = "test_kana/$type"
    }
    object NumberTest : Screen("test_number")
}
