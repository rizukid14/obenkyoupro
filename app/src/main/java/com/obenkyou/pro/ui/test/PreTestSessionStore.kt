package com.obenkyou.pro.ui.test

import com.obenkyou.pro.data.entity.KanjiEntity
import com.obenkyou.pro.data.entity.VocabEntity

/**
 * Menyimpan daftar soal terkunci ([KanjiEntity] atau [VocabEntity]) yang telah di-sampling
 * pada layar kisi-kisi (Pre-Test Preview) sebelum masuk ke sesi tes sesungguhnya.
 */
object PreTestSessionStore {
    var lockedKanjiList: List<KanjiEntity>? = null
        private set
    var lockedVocabList: List<VocabEntity>? = null
        private set
    var activeCategory: String? = null
        private set
    var activeSubmode: String? = null
        private set

    fun setLockedKanji(category: String, submode: String, list: List<KanjiEntity>) {
        activeCategory = category
        activeSubmode = submode
        lockedKanjiList = list
        lockedVocabList = null
    }

    fun setLockedVocab(category: String, submode: String, list: List<VocabEntity>) {
        activeCategory = category
        activeSubmode = submode
        lockedVocabList = list
        lockedKanjiList = null
    }

    fun clear() {
        lockedKanjiList = null
        lockedVocabList = null
        activeCategory = null
        activeSubmode = null
    }
}
