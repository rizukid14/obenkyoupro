package com.obenkyou.pro.ui.test

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.obenkyou.pro.data.SessionState
import com.obenkyou.pro.data.SessionStore

import androidx.compose.runtime.mutableStateListOf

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
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * State sesi tes yang persisten: mencatat jumlah soal terjawab, skor, error, dan status selesai.
 * Dipakai fitur hasil & resume.
 */
@Stable
class TestSessionState(
    private val context: Context,
    private val category: String,
    private val mode: String
) {
    private var indexState by mutableIntStateOf(0)
    private var scoreState by mutableIntStateOf(0)
    private var errorsState by mutableIntStateOf(0)
    private var finishedState by mutableStateOf(false)
    val testedItems = mutableStateListOf<TestedItemResult>()

    val index: Int get() = indexState
    val score: Int get() = scoreState
    val errors: Int get() = errorsState
    val finished: Boolean get() = finishedState
    val total: Int get() = if (category.equals("KANJI", ignoreCase = true)) SESSION_LENGTH_KANJI else SESSION_LENGTH
    val isComplete: Boolean get() = indexState >= total

    init {
        SessionStore.load(context, category, mode)?.let { s ->
            indexState = s.index
            scoreState = s.score
            errorsState = s.errors
            finishedState = s.finished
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
        newWeight: Int
    ) {
        val existingIndex = testedItems.indexOfFirst { it.itemId == itemId }
        val item = TestedItemResult(
            itemId = itemId,
            displayName = displayName,
            subtext = subtext,
            wasCorrect = wasCorrect,
            oldWeight = oldWeight,
            newWeight = newWeight
        )
        if (existingIndex >= 0) {
            testedItems[existingIndex] = item
        } else {
            testedItems.add(item)
        }
    }

    fun finish() {
        finishedState = true
        persist()
    }

    fun restart() {
        indexState = 0
        scoreState = 0
        errorsState = 0
        finishedState = false
        testedItems.clear()
        persist()
    }

    private fun persist() {
        SessionStore.save(
            context, category, mode,
            SessionState(indexState, scoreState, errorsState, total, finishedState)
        )
    }
}

@Composable
fun rememberTestSession(category: String, mode: String): TestSessionState {
    val context = LocalContext.current
    return remember(category, mode) { TestSessionState(context, category, mode) }
}
