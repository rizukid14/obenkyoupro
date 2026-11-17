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
import com.obenkyou.pro.data.dao.KumitateSentenceDao
import com.obenkyou.pro.data.dao.VocabSentenceDao
import com.obenkyou.pro.data.entity.CompoundEntity
import com.obenkyou.pro.data.entity.GrammarEntity
import com.obenkyou.pro.data.entity.KanaEntity
import com.obenkyou.pro.data.entity.KanjiEntity
import com.obenkyou.pro.data.entity.KumitateSentenceEntity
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
        VocabSentenceEntity::class,
        KumitateSentenceEntity::class
    ],
    version = 8,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun kanjiDao(): KanjiDao
    abstract fun vocabDao(): VocabDao
    abstract fun vocabSentenceDao(): VocabSentenceDao
    abstract fun kumitateSentenceDao(): KumitateSentenceDao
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
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8)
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

        /**
         * v6 → v7: Menghapus strict foreign key cascade dari `vocab_sentences` agar Room
         * dan SQLite dapat melakukan sinkronisasi batch independen secara optimal tanpa cascade deletion.
         * Seluruh progres pengguna (user_stats) tetap utuh 100%.
         */
        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("DROP TABLE IF EXISTS `vocab_sentences`")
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
                        `orderIndex` INTEGER NOT NULL
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_vocab_sentences_vocabId` ON `vocab_sentences` (`vocabId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_vocab_sentences_word` ON `vocab_sentences` (`word`)")
            }
        }

        /**
         * v7 → v8: Menambahkan tabel `kumitate_sentences` untuk mode latihan susun kalimat
         * cerdas Kumi-tate dengan balok deterministik terverifikasi per pola tata bahasa.
         */
        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE IF NOT EXISTS `kumitate_sentences` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `grammarId` TEXT NOT NULL,
                        `jlptLevel` INTEGER NOT NULL,
                        `patternTitle` TEXT NOT NULL,
                        `patternFormula` TEXT NOT NULL,
                        `sentenceJa` TEXT NOT NULL,
                        `sentenceKana` TEXT NOT NULL,
                        `sentenceRomaji` TEXT NOT NULL,
                        `translationId` TEXT NOT NULL,
                        `situation` TEXT NOT NULL,
                        `chunksJson` TEXT NOT NULL,
                        `orderIndex` INTEGER NOT NULL
                    )
                """.trimIndent())
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_kumitate_sentences_grammarId` ON `kumitate_sentences` (`grammarId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_kumitate_sentences_jlptLevel` ON `kumitate_sentences` (`jlptLevel`)")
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
     * Sinkronisasi katalog data master (Partikel, Grammar, Kosakata, Bank Soal & Contoh Kalimat)
     * langsung dari asset `databases/obenkyou_pro.db` ke database Room lokal pengguna secara chunked.
     * Aman, konsisten, dan 100% mempertahankan seluruh riwayat statistik belajar pengguna (user_stats).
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
                val pCursor = seedDb.rawQuery("SELECT particle, functionSummary, explanationId, exampleJa, exampleKana, exampleRomaji, exampleId, testOptions, jlptLevel FROM particles", null)
                pCursor.use { cursor ->
                    while (cursor.moveToNext()) {
                        particleList.add(ParticleEntity(cursor.getString(0) ?: "", cursor.getString(1) ?: "", cursor.getString(2) ?: "", cursor.getString(3) ?: "", cursor.getString(4) ?: "", cursor.getString(5) ?: "", cursor.getString(6) ?: "", cursor.getString(7) ?: "", cursor.getInt(8)))
                    }
                }
                if (particleList.isNotEmpty()) particleDao().insertParticles(particleList)

                // 2. Sync Grammar (82 item)
                val grammarList = mutableListOf<GrammarEntity>()
                val gCursor = seedDb.rawQuery("SELECT id, title, formula, meaningId, jlptLevel, explanationId, exampleJa, exampleKana, exampleId, category, dialogueJa, dialogueKana, dialogueId, testQuestionJa, testOptions, testExplanation FROM grammar", null)
                gCursor.use { cursor ->
                    while (cursor.moveToNext()) {
                        grammarList.add(GrammarEntity(cursor.getString(0) ?: "", cursor.getString(1) ?: "", cursor.getString(2) ?: "", cursor.getString(3) ?: "", cursor.getInt(4), cursor.getString(5) ?: "", cursor.getString(6) ?: "", cursor.getString(7) ?: "", cursor.getString(8) ?: "", cursor.getString(9) ?: "Lainnya", cursor.getString(10) ?: "", cursor.getString(11) ?: "", cursor.getString(12) ?: "", cursor.getString(13) ?: "", cursor.getString(14) ?: "", cursor.getString(15) ?: ""))
                    }
                }
                if (grammarList.isNotEmpty()) grammarDao().insertGrammar(grammarList)

                // 3. Sync Vocabulary (8138 item) - SYNCED BEFORE SENTENCES!
                val vocabList = mutableListOf<VocabEntity>()
                val vCursor = seedDb.rawQuery("SELECT id, word, readingKana, readingRomaji, meaningId, meaningEn, jlptLevel, kanjiComponents FROM vocabulary", null)
                vCursor.use { cursor ->
                    while (cursor.moveToNext()) {
                        vocabList.add(VocabEntity(cursor.getInt(0), cursor.getString(1) ?: "", cursor.getString(2) ?: "", cursor.getString(3) ?: "", cursor.getString(4) ?: "", cursor.getString(5) ?: "", cursor.getInt(6), cursor.getString(7) ?: ""))
                    }
                }
                if (vocabList.isNotEmpty()) {
                    vocabList.chunked(200).forEach { chunk ->
                        vocabDao().insertVocabList(chunk)
                    }
                }

                // 4. Sync Quiz Questions Bank (536 item)
                val quizList = mutableListOf<QuizQuestionEntity>()
                val qCursor = seedDb.rawQuery("SELECT id, module, targetItemId, category, jlptLevel, questionJa, questionKana, translationId, correctAnswer, options, explanation FROM quiz_questions", null)
                qCursor.use { cursor ->
                    while (cursor.moveToNext()) {
                        quizList.add(QuizQuestionEntity(cursor.getString(0) ?: "", cursor.getString(1) ?: "", cursor.getString(2) ?: "", cursor.getString(3) ?: "", cursor.getInt(4), cursor.getString(5) ?: "", cursor.getString(6) ?: "", cursor.getString(7) ?: "", cursor.getString(8) ?: "", cursor.getString(9) ?: "", cursor.getString(10) ?: ""))
                    }
                }
                if (quizList.isNotEmpty()) {
                    quizList.chunked(200).forEach { chunk ->
                        quizQuestionDao().insertQuestions(chunk)
                    }
                }

                // 5. Sync Vocab Sentences (16276 contoh kalimat kontekstual) - SYNCED AFTER VOCABULARY!
                val sentenceList = mutableListOf<VocabSentenceEntity>()
                val sCursor = seedDb.rawQuery("SELECT id, vocabId, word, situation, sentenceJa, sentenceKana, sentenceRomaji, translationId, orderIndex FROM vocab_sentences", null)
                sCursor.use { cursor ->
                    while (cursor.moveToNext()) {
                        sentenceList.add(VocabSentenceEntity(cursor.getInt(0), cursor.getInt(1), cursor.getString(2) ?: "", cursor.getString(3) ?: "", cursor.getString(4) ?: "", cursor.getString(5) ?: "", cursor.getString(6) ?: "", cursor.getString(7) ?: "", cursor.getInt(8)))
                    }
                }
                if (sentenceList.isNotEmpty()) {
                    sentenceList.chunked(200).forEach { chunk ->
                        vocabSentenceDao().insertSentences(chunk)
                    }
                }

                // 6. Sync Kumitate Sentences (192+ kalimat terstruktur Kumi-tate N5-N3, DAILY & BIZ)
                val kumitateList = mutableListOf<KumitateSentenceEntity>()
                val kCursor = runCatching {
                    seedDb.rawQuery("SELECT id, grammarId, jlptLevel, patternTitle, patternFormula, sentenceJa, sentenceKana, sentenceRomaji, translationId, situation, chunksJson, orderIndex FROM kumitate_sentences", null)
                }.getOrNull()
                kCursor?.use { cursor ->
                    while (cursor.moveToNext()) {
                        kumitateList.add(
                            KumitateSentenceEntity(
                                id = cursor.getInt(0),
                                grammarId = cursor.getString(1) ?: "",
                                jlptLevel = cursor.getInt(2),
                                patternTitle = cursor.getString(3) ?: "",
                                patternFormula = cursor.getString(4) ?: "",
                                sentenceJa = cursor.getString(5) ?: "",
                                sentenceKana = cursor.getString(6) ?: "",
                                sentenceRomaji = cursor.getString(7) ?: "",
                                translationId = cursor.getString(8) ?: "",
                                situation = cursor.getString(9) ?: "",
                                chunksJson = cursor.getString(10) ?: "[]",
                                orderIndex = cursor.getInt(11)
                            )
                        )
                    }
                }
                if (kumitateList.isNotEmpty()) {
                    kumitateList.chunked(100).forEach { chunk ->
                        kumitateSentenceDao().insertSentences(chunk)
                    }
                }

                Log.d("ObenkyouPro", "Catalog sync success: ${particleList.size} particles, ${grammarList.size} grammar, ${vocabList.size} vocab, ${quizList.size} quiz, ${sentenceList.size} sentences, ${kumitateList.size} kumitate updated into Room")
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
