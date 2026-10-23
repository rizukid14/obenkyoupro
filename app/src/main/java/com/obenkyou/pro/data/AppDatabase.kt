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
import com.obenkyou.pro.data.dao.QuizQuestionDao
import com.obenkyou.pro.data.dao.UserStatDao
import com.obenkyou.pro.data.dao.VocabDao
import com.obenkyou.pro.data.dao.VocabSentenceDao
import com.obenkyou.pro.data.entity.CompoundEntity
import com.obenkyou.pro.data.entity.GrammarEntity
import com.obenkyou.pro.data.entity.KanaEntity
import com.obenkyou.pro.data.entity.KanjiEntity
import com.obenkyou.pro.data.entity.NumberEntity
import com.obenkyou.pro.data.entity.ParticleEntity
import com.obenkyou.pro.data.entity.QuizQuestionEntity
import com.obenkyou.pro.data.entity.UserStatEntity
import com.obenkyou.pro.data.entity.VocabEntity
import com.obenkyou.pro.data.entity.VocabSentenceEntity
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
        QuizQuestionEntity::class,
        UserStatEntity::class,
        VocabSentenceEntity::class
    ],
    version = 6,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun kanjiDao(): KanjiDao
    abstract fun vocabDao(): VocabDao
    abstract fun vocabSentenceDao(): VocabSentenceDao
    abstract fun kanaDao(): KanaDao
    abstract fun numberDao(): NumberDao
    abstract fun particleDao(): ParticleDao
    abstract fun grammarDao(): GrammarDao
    abstract fun quizQuestionDao(): QuizQuestionDao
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
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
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

        /**
         * v4 → v5: menambahkan tabel `quiz_questions` sebagai bank soal kuis komprehensif
         * (Grammar, Particles, Vocabulary) dengan ratusan soal kontekstual rumpang.
         * Progres user (user_stats) tetap aman 100%.
         */
        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `quiz_questions` (
                        `id` TEXT NOT NULL,
                        `module` TEXT NOT NULL,
                        `targetItemId` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `jlptLevel` INTEGER NOT NULL,
                        `questionJa` TEXT NOT NULL,
                        `questionKana` TEXT NOT NULL,
                        `translationId` TEXT NOT NULL,
                        `correctAnswer` TEXT NOT NULL,
                        `options` TEXT NOT NULL,
                        `explanation` TEXT NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_quiz_questions_module_jlptLevel` ON `quiz_questions` (`module`, `jlptLevel`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_quiz_questions_targetItemId` ON `quiz_questions` (`targetItemId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_quiz_questions_module_category` ON `quiz_questions` (`module`, `category`)")
            }
        }

        /**
         * v5 → v6: menambahkan tabel `vocab_sentences` untuk menyimpan contoh kalimat
         * kontekstual lengkap dengan penjelasan situasi, romaji, dan terjemahan Indonesia.
         * Progres user (user_stats) tetap aman 100%.
         */
        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `vocab_sentences` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `vocabId` INTEGER NOT NULL,
                        `word` TEXT NOT NULL,
                        `situation` TEXT NOT NULL,
                        `sentenceJa` TEXT NOT NULL,
                        `sentenceKana` TEXT NOT NULL,
                        `sentenceRomaji` TEXT NOT NULL,
                        `translationId` TEXT NOT NULL,
                        `orderIndex` INTEGER NOT NULL,
                        FOREIGN KEY(`vocabId`) REFERENCES `vocabulary`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_vocab_sentences_vocabId` ON `vocab_sentences` (`vocabId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_vocab_sentences_word` ON `vocab_sentences` (`word`)")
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

    /**
     * Menyimpan hasil jawaban seluruh sesi tes ke Room database SQLite HANYA saat
     * sesi tes benar-benar selesai (tuntas). Menjamin bahwa bila sesi di-discard atau
     * di-save di tengah jalan sebelum selesai, status penguasaan belum bertambah.
     */
    suspend fun commitSessionAnswers(
        category: String,
        items: List<com.obenkyou.pro.ui.test.TestedItemResult>
    ) = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        val dao = userStatDao()
        for (item in items) {
            val key = statKey(category, item.itemId)
            val existing = dao.getStat(key)
            val prevCorrect = existing?.correctCount ?: 0
            val prevWrong = existing?.wrongCount ?: 0
            val currentWeight = existing?.statisticalWeight ?: StatisticalWeightEngine.INITIAL_WEIGHT
            val newWeight = if (item.wasCorrect) {
                StatisticalWeightEngine.calculateCorrectWeight(currentWeight, prevCorrect, prevWrong)
            } else {
                StatisticalWeightEngine.calculateWrongWeight(currentWeight, prevCorrect, prevWrong)
            }
            val newCorrect = prevCorrect + if (item.wasCorrect) 1 else 0
            val newWrong = prevWrong + if (item.wasCorrect) 0 else 1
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
        }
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

                // 3. Sync Vocabulary fixes (69 entries yang diperbaiki arti & strukturnya)
                val vocabFixList = mutableListOf<VocabEntity>()
                val vocabFixIds = listOf(
                    1016, 1281, 1647, 3092, 3465, 3486, 3535, 3542, 3543, 3544, 3546, 3629, 3630, 3631, 3634,
                    3640, 3644, 3661, 3674, 3676, 3681, 3748, 4018, 4191, 4218, 4295, 4331, 4336, 4364, 4402,
                    4419, 4423, 4429, 4432, 4513, 4552, 4700, 4724, 4770, 4852, 4976, 5154, 5158, 5231, 5420,
                    5482, 5982, 5983, 6142, 6150, 6231, 6234, 6276, 6412, 6413, 6414, 6415, 6437, 6495, 6549,
                    6567, 6582, 6584, 6711, 6934, 6937, 6983, 7774, 8106
                )
                val idInClause = vocabFixIds.joinToString(",")
                val vocabCursor = seedDb.rawQuery(
                    "SELECT id, word, readingKana, readingRomaji, meaningId, meaningEn, jlptLevel, kanjiComponents FROM vocabulary WHERE id IN ($idInClause)",
                    null
                )
                vocabCursor.use { cursor ->
                    while (cursor.moveToNext()) {
                        vocabFixList.add(
                            VocabEntity(
                                id = cursor.getInt(0),
                                word = cursor.getString(1) ?: "",
                                readingKana = cursor.getString(2) ?: "",
                                readingRomaji = cursor.getString(3) ?: "",
                                meaningId = cursor.getString(4) ?: "",
                                meaningEn = cursor.getString(5) ?: "",
                                jlptLevel = cursor.getInt(6),
                                kanjiComponents = cursor.getString(7) ?: ""
                            )
                        )
                    }
                }
                if (vocabFixList.isNotEmpty()) {
                    vocabDao().insertVocabList(vocabFixList)
                }

                // 4. Sync Quiz Questions Bank (536 soal: Grammar, Particles, Vocabulary)
                val quizQuestionList = mutableListOf<QuizQuestionEntity>()
                val quizCursor = seedDb.rawQuery(
                    "SELECT id, module, targetItemId, category, jlptLevel, questionJa, questionKana, translationId, correctAnswer, options, explanation FROM quiz_questions",
                    null
                )
                quizCursor.use { cursor ->
                    while (cursor.moveToNext()) {
                        quizQuestionList.add(
                            QuizQuestionEntity(
                                id = cursor.getString(0) ?: "",
                                module = cursor.getString(1) ?: "",
                                targetItemId = cursor.getString(2) ?: "",
                                category = cursor.getString(3) ?: "",
                                jlptLevel = cursor.getInt(4),
                                questionJa = cursor.getString(5) ?: "",
                                questionKana = cursor.getString(6) ?: "",
                                translationId = cursor.getString(7) ?: "",
                                correctAnswer = cursor.getString(8) ?: "",
                                options = cursor.getString(9) ?: "",
                                explanation = cursor.getString(10) ?: ""
                            )
                        )
                    }
                }
                if (quizQuestionList.isNotEmpty()) {
                    quizQuestionDao().insertQuestions(quizQuestionList)
                }

                // 5. Sync Vocab Sentences (3474 contoh kalimat kontekstual)
                val sentenceList = mutableListOf<VocabSentenceEntity>()
                val sentenceCursor = seedDb.rawQuery(
                    "SELECT id, vocabId, word, situation, sentenceJa, sentenceKana, sentenceRomaji, translationId, orderIndex FROM vocab_sentences",
                    null
                )
                sentenceCursor.use { cursor ->
                    while (cursor.moveToNext()) {
                        sentenceList.add(
                            VocabSentenceEntity(
                                id = cursor.getInt(0),
                                vocabId = cursor.getInt(1),
                                word = cursor.getString(2) ?: "",
                                situation = cursor.getString(3) ?: "",
                                sentenceJa = cursor.getString(4) ?: "",
                                sentenceKana = cursor.getString(5) ?: "",
                                sentenceRomaji = cursor.getString(6) ?: "",
                                translationId = cursor.getString(7) ?: "",
                                orderIndex = cursor.getInt(8)
                            )
                        )
                    }
                }
                if (sentenceList.isNotEmpty()) {
                    vocabSentenceDao().insertSentences(sentenceList)
                }

                // 6. Sync updated N5 & N4 vocabulary meanings
                val n5n4VocabList = mutableListOf<VocabEntity>()
                val n5n4Cursor = seedDb.rawQuery(
                    "SELECT id, word, readingKana, readingRomaji, meaningId, meaningEn, jlptLevel, kanjiComponents FROM vocabulary WHERE jlptLevel >= 4",
                    null
                )
                n5n4Cursor.use { cursor ->
                    while (cursor.moveToNext()) {
                        n5n4VocabList.add(
                            VocabEntity(
                                id = cursor.getInt(0),
                                word = cursor.getString(1) ?: "",
                                readingKana = cursor.getString(2) ?: "",
                                readingRomaji = cursor.getString(3) ?: "",
                                meaningId = cursor.getString(4) ?: "",
                                meaningEn = cursor.getString(5) ?: "",
                                jlptLevel = cursor.getInt(6),
                                kanjiComponents = cursor.getString(7) ?: ""
                            )
                        )
                    }
                }
                if (n5n4VocabList.isNotEmpty()) {
                    vocabDao().insertVocabList(n5n4VocabList)
                }

                Log.d("ObenkyouPro", "Catalog sync success: ${particleList.size} particles, ${grammarList.size} grammar, ${sentenceList.size} sentences, ${n5n4VocabList.size} vocab updated into Room")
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
