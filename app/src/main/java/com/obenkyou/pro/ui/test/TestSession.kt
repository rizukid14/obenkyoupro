package com.obenkyou.pro.ui.test

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.obenkyou.pro.ObenkyouApp
import com.obenkyou.pro.data.AppPreferences
import com.obenkyou.pro.data.SessionState
import com.obenkyou.pro.data.SessionStore
import com.obenkyou.pro.domain.engine.SessionXpBreakdown

/** Panjang satu sesi tes (jumlah soal). */
const val SESSION_LENGTH = 20
const val SESSION_LENGTH_KANJI = 25

/**
 * Log item yang telah diuji dalam sesi tes aktif beserta transisi bobot statistiknya.
 */
data class TestedItemResult(
    val itemId: String,
    val displayName: String,
    val subtext: String = "",
    val wasCorrect: Boolean,
    val oldWeight: Int,
    val newWeight: Int,
    val correctAnswer: String = "",
    val selectedAnswer: String? = null,
    val earnedXp: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * State sesi tes yang persisten: mencatat jumlah soal terjawab, skor, error, dan status selesai.
 * Dipakai fitur hasil & resume.
 */
@Stable
class TestSessionState(
    private val context: Context,
    val category: String,
    val mode: String,
    val customTotal: Int? = null
) {
    private var indexState by mutableIntStateOf(0)
    private var scoreState by mutableIntStateOf(0)
    private var errorsState by mutableIntStateOf(0)
    private var finishedState by mutableStateOf(false)
    val testedItems = mutableStateListOf<TestedItemResult>()

    /** Rincian bonus XP sesi (hanya diberikan 1x saat finish()). */
    var sessionBonus: SessionXpBreakdown? by mutableStateOf(null)
        private set

    val index: Int get() = indexState
    val score: Int get() = scoreState
    val errors: Int get() = errorsState
    val finished: Boolean get() = finishedState
    val total: Int get() = customTotal ?: AppPreferences.getTestQuestionCount(context)
    val isComplete: Boolean get() = indexState >= total

    init {
        val saved = SessionStore.load(context, category, mode)
        if (saved != null) {
            // Sesi tuntas yang berasal dari proses lain adalah sisa sesi lama (aplikasi ditutup
            // saat layar hasil terbuka). Dibuang supaya modul tes berikutnya mulai dari sesi baru.
            if (saved.finished && !SessionStore.isFinishedInProcess(category, mode)) {
                SessionStore.clear(context, category, mode)
            } else {
                indexState = saved.index
                scoreState = saved.score
                errorsState = saved.errors
                finishedState = saved.finished
                val restoredItems = SessionStore.loadTestedItems(context, category, mode)
                if (restoredItems.isNotEmpty()) {
                    testedItems.clear()
                    testedItems.addAll(restoredItems)
                }
                if (saved.finished) {
                    val answered = saved.score + saved.errors
                    sessionBonus = ObenkyouApp.instance.calculateSessionCompletionXp(answered, saved.score)
                }
            }
        }
    }

    fun record(correct: Boolean) {
        indexState += 1
        if (correct) scoreState += 1 else errorsState += 1
        persist()
    }

    fun recordItemResult(
        itemId: String,
        displayName: String,
        subtext: String = "",
        wasCorrect: Boolean,
        oldWeight: Int,
        newWeight: Int,
        correctAnswer: String = "",
        selectedAnswer: String? = null,
        earnedXp: Int = 0
    ) {
        val existingIndex = testedItems.indexOfFirst { it.itemId == itemId }
        val item = TestedItemResult(
            itemId = itemId,
            displayName = displayName,
            subtext = subtext,
            wasCorrect = wasCorrect,
            oldWeight = oldWeight,
            newWeight = newWeight,
            correctAnswer = correctAnswer,
            selectedAnswer = selectedAnswer,
            earnedXp = earnedXp
        )
        if (existingIndex >= 0) {
            testedItems[existingIndex] = item
        } else {
            testedItems.add(item)
        }
        SessionStore.saveTestedItems(context, category, mode, testedItems)
    }

    /**
     * Menyelesaikan sesi secara idempoten:
     * Menghitung dan memberikan bonus XP sesi tepat satu kali.
     */
    fun finish(): SessionXpBreakdown {
        if (!finishedState) {
            finishedState = true
            SessionStore.markFinishedInProcess(category, mode)
            persist()
            val answered = scoreState + errorsState
            val bonus = ObenkyouApp.instance.awardSessionCompletionXp(answered, scoreState)
            sessionBonus = bonus
            return bonus
        }
        return sessionBonus ?: ObenkyouApp.instance.calculateSessionCompletionXp(scoreState + errorsState, scoreState)
    }

    fun restart() {
        indexState = 0
        scoreState = 0
        errorsState = 0
        finishedState = false
        sessionBonus = null
        testedItems.clear()
        SessionStore.clearFinishedInProcess(category, mode)
        SessionStore.clearFanfarePlayed(category, mode)
        SessionStore.clear(context, category, mode)
        persist()
    }

    private fun persist() {
        SessionStore.save(
            context, category, mode,
            SessionState(indexState, scoreState, errorsState, total, finishedState)
        )
        if (testedItems.isNotEmpty()) {
            SessionStore.saveTestedItems(context, category, mode, testedItems)
        }
    }
}

@Composable
fun rememberTestSession(
    category: String,
    mode: String,
    customTotal: Int? = null
): TestSessionState {
    val context = LocalContext.current
    return remember(category, mode, customTotal) {
        TestSessionState(context, category, mode, customTotal)
    }
}
