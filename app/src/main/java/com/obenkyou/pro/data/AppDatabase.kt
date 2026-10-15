package com.obenkyou.pro.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.obenkyou.pro.data.dao.GrammarDao
import com.obenkyou.pro.data.dao.KanaDao
import com.obenkyou.pro.data.dao.KanjiDao
import com.obenkyou.pro.data.dao.NumberDao
import com.obenkyou.pro.data.dao.ParticleDao
import com.obenkyou.pro.data.dao.UserStatDao
import com.obenkyou.pro.data.dao.VocabDao
import com.obenkyou.pro.data.entity.CompoundEntity
import com.obenkyou.pro.data.entity.GrammarEntity
import com.obenkyou.pro.data.entity.KanaEntity
import com.obenkyou.pro.data.entity.KanjiEntity
import com.obenkyou.pro.data.entity.NumberEntity
import com.obenkyou.pro.data.entity.ParticleEntity
import com.obenkyou.pro.data.entity.UserStatEntity
import com.obenkyou.pro.data.entity.VocabEntity
import com.obenkyou.pro.domain.engine.StatisticalWeightEngine

@Database(
    entities = [
        KanjiEntity::class,
        CompoundEntity::class,
        VocabEntity::class,
        KanaEntity::class,
        NumberEntity::class,
        ParticleEntity::class,
        GrammarEntity::class,
        UserStatEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun kanjiDao(): KanjiDao
    abstract fun vocabDao(): VocabDao
    abstract fun kanaDao(): KanaDao
    abstract fun numberDao(): NumberDao
    abstract fun particleDao(): ParticleDao
    abstract fun grammarDao(): GrammarDao
    abstract fun userStatDao(): UserStatDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * Kunci baris progres yang unik lintas kategori, mis. "KANJI:相" vs "VOCAB:相".
         * Wajib dipakai untuk SEMUA baca/tulis user_stats agar tidak bentrok antar kategori.
         */
        fun statKey(category: String, itemId: String): String = "$category:$itemId"

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                // If existing database was from old prototype (< 500KB), delete it so Room copies full asset
                val dbFile = context.getDatabasePath("obenkyou_pro.db")
                if (dbFile.exists() && dbFile.length() < 500_000) {
                    context.deleteDatabase("obenkyou_pro.db")
                }

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "obenkyou_pro.db"
                )
                    .createFromAsset("databases/obenkyou_pro.db")
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

data class StatUpdateResult(
    val itemId: String,
    val category: String,
    val oldWeight: Int,
    val newWeight: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val isCorrect: Boolean
)

    /**
     * Catat jawaban untuk satu item dan simpan progresnya.
     * Upsert: kalau baris belum ada, dibuat (inilah sebabnya dulu progres hilang —
     * versi lama hanya UPDATE sehingga item tanpa baris tidak pernah tersimpan).
     * Mengembalikan [StatUpdateResult] agar perubahan bobot dapat langsung ditampilkan di state.
     */
    suspend fun recordAnswer(
        category: String,
        itemId: String,
        correct: Boolean
    ): StatUpdateResult = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        val key = statKey(category, itemId)
        val dao = userStatDao()
        val existing = dao.getStat(key)
        val prevCorrect = existing?.correctCount ?: 0
        val prevWrong = existing?.wrongCount ?: 0
        val currentWeight = existing?.statisticalWeight ?: StatisticalWeightEngine.INITIAL_WEIGHT
        val newWeight = if (correct) {
            StatisticalWeightEngine.calculateCorrectWeight(currentWeight, prevCorrect, prevWrong)
        } else {
            StatisticalWeightEngine.calculateWrongWeight(currentWeight, prevCorrect, prevWrong)
        }
        val newCorrect = prevCorrect + if (correct) 1 else 0
        val newWrong = prevWrong + if (correct) 0 else 1
        dao.insertOrUpdate(
            UserStatEntity(
                itemId = key,
                category = category,
                statisticalWeight = newWeight,
                correctCount = newCorrect,
                wrongCount = newWrong,
                lastTestedAt = System.currentTimeMillis()
            )
        )
        StatUpdateResult(
            itemId = itemId,
            category = category,
            oldWeight = currentWeight,
            newWeight = newWeight,
            correctCount = newCorrect,
            wrongCount = newWrong,
            isCorrect = correct
        )
    }

    suspend fun updateItemMastery(
        category: String,
        itemId: String,
        targetWeight: Int
    ) = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        val key = statKey(category, itemId)
        val dao = userStatDao()
        if (targetWeight >= 100) {
            dao.deleteStat(key)
        } else {
            val existing = dao.getStat(key)
            dao.insertOrUpdate(
                UserStatEntity(
                    itemId = key,
                    category = category,
                    statisticalWeight = targetWeight,
                    correctCount = existing?.correctCount ?: 1,
                    wrongCount = existing?.wrongCount ?: 0,
                    lastTestedAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun resetItemMastery(
        category: String,
        itemId: String
    ) = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        val key = statKey(category, itemId)
        userStatDao().deleteStat(key)
    }
}
