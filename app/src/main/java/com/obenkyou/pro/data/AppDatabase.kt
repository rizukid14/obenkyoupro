package com.obenkyou.pro.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.util.Log
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import java.io.File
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
    version = 4,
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
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "obenkyou_pro.db"
                )
                    .createFromAsset("databases/obenkyou_pro.db")
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                INSTANCE = instance
                instance
            }
        }

        /**
         * Schema tidak berubah antara v1 dan v2; hanya nomor versi database yang
         * disesuaikan dengan asset. Migration kosong ini menjaga progres user
         * (user_stats) agar tidak dihapus oleh destructive migration.
         */
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // No-op: tabel dan kolom identik antara versi 1 dan 2.
            }
        }

        /**
         * v2 → v3: tabel `particles` mendapat kolom `jlptLevel` supaya soal isian
         * rumpang bisa disaring sesuai level JLPT yang dipilih user. Hanya menambah
         * kolom, jadi progres user (user_stats) tetap utuh.
         */
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `particles` ADD COLUMN `jlptLevel` INTEGER NOT NULL DEFAULT 5")
            }
        }

        /**
         * v3 → v4: tabel `grammar` mendapat kolom pengelompokan cerdas, dialog obrolan nyata,
         * dan pertanyaan latihan kuis rumpang. Progres user (user_stats) tetap aman.
         */
        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `grammar` ADD COLUMN `category` TEXT NOT NULL DEFAULT 'Lainnya'")
                db.execSQL("ALTER TABLE `grammar` ADD COLUMN `dialogueJa` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `grammar` ADD COLUMN `dialogueKana` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `grammar` ADD COLUMN `dialogueId` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `grammar` ADD COLUMN `testQuestionJa` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `grammar` ADD COLUMN `testOptions` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `grammar` ADD COLUMN `testExplanation` TEXT NOT NULL DEFAULT ''")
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
        android.util.Log.d(
            "ObenkyouPro",
            "recordAnswer category=$category key=$key correct=$correct weight=$currentWeight->$newWeight correct#$newCorrect wrong#$newWrong"
        )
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
        val verify = dao.getStat(key)
        android.util.Log.d(
            "ObenkyouPro",
            "READBACK key=$key found=${verify != null} weight=${verify?.statisticalWeight} correct=${verify?.correctCount} wrong=${verify?.wrongCount}"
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

    /**
     * Memperbarui dataset referensi (partikel & tata bahasa) langsung dari asset
     * ke SQLite lokal tanpa menyentuh progres pengguna (user_stats, user_history).
     */
    suspend fun syncCatalogFromAsset(context: Context) = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        val tempFile = File(context.cacheDir, "seed_asset_sync.db")
        try {
            context.assets.open("databases/obenkyou_pro.db").use { input ->
                tempFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }

            val seedDb = SQLiteDatabase.openDatabase(
                tempFile.absolutePath,
                null,
                SQLiteDatabase.OPEN_READONLY
            )

            try {
                // 1. Sync Particles (35 item)
                val particleList = mutableListOf<ParticleEntity>()
                val particleCursor = seedDb.rawQuery(
                    "SELECT particle, functionSummary, explanationId, exampleJa, exampleKana, exampleRomaji, exampleId, testOptions, jlptLevel FROM particles",
                    null
                )
                particleCursor.use { cursor ->
                    while (cursor.moveToNext()) {
                        particleList.add(
                            ParticleEntity(
                                particle = cursor.getString(0) ?: "",
                                functionSummary = cursor.getString(1) ?: "",
                                explanationId = cursor.getString(2) ?: "",
                                exampleJa = cursor.getString(3) ?: "",
                                exampleKana = cursor.getString(4) ?: "",
                                exampleRomaji = cursor.getString(5) ?: "",
                                exampleId = cursor.getString(6) ?: "",
                                testOptions = cursor.getString(7) ?: "",
                                jlptLevel = cursor.getInt(8)
                            )
                        )
                    }
                }
                if (particleList.isNotEmpty()) {
                    particleDao().insertParticles(particleList)
                }

                // 2. Sync Grammar (82 item)
                val grammarList = mutableListOf<GrammarEntity>()
                val grammarCursor = seedDb.rawQuery(
                    "SELECT id, title, formula, meaningId, jlptLevel, explanationId, exampleJa, exampleKana, exampleId, category, dialogueJa, dialogueKana, dialogueId, testQuestionJa, testOptions, testExplanation FROM grammar",
                    null
                )
                grammarCursor.use { cursor ->
                    while (cursor.moveToNext()) {
                        grammarList.add(
                            GrammarEntity(
                                id = cursor.getString(0) ?: "",
                                title = cursor.getString(1) ?: "",
                                formula = cursor.getString(2) ?: "",
                                meaningId = cursor.getString(3) ?: "",
                                jlptLevel = cursor.getInt(4),
                                explanationId = cursor.getString(5) ?: "",
                                exampleJa = cursor.getString(6) ?: "",
                                exampleKana = cursor.getString(7) ?: "",
                                exampleId = cursor.getString(8) ?: "",
                                category = cursor.getString(9) ?: "Lainnya",
                                dialogueJa = cursor.getString(10) ?: "",
                                dialogueKana = cursor.getString(11) ?: "",
                                dialogueId = cursor.getString(12) ?: "",
                                testQuestionJa = cursor.getString(13) ?: "",
                                testOptions = cursor.getString(14) ?: "",
                                testExplanation = cursor.getString(15) ?: ""
                            )
                        )
                    }
                }
                if (grammarList.isNotEmpty()) {
                    grammarDao().insertGrammar(grammarList)
                }

                Log.d("ObenkyouPro", "Catalog sync success: ${particleList.size} particles, ${grammarList.size} grammar loaded into Room")
            } finally {
                seedDb.close()
            }
        } catch (e: Exception) {
            Log.e("ObenkyouPro", "syncCatalogFromAsset failed", e)
        } finally {
            if (tempFile.exists()) {
                tempFile.delete()
            }
        }
    }
}
