package com.obenkyou.pro.domain.engine

import android.util.Log
import com.google.ai.client.generativeai.GenerativeModel
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.annotations.SerializedName
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

/**
 * Jawaban Kyoben-sensei beserta sumbernya.
 *
 * [fromOfflineTemplate] menandai jawaban yang dihasilkan template bawaan (AI nonaktif,
 * offline, atau kedua jalur AI gagal). UI memakai bendera ini untuk memberi tahu pengguna
 * bahwa yang mereka baca bukan jawaban AI, tapi ringkasan template.
 */
data class SenseiReply(
    val text: String,
    val fromOfflineTemplate: Boolean
)

/**
 * Soal latihan kuis yang dihasilkan secara dinamis oleh Kyoben AI (Gemini 4 Hydrogen).
 */
data class AiGeneratedQuestion(
    @SerializedName(value = "prompt", alternate = ["question", "soal"])
    val prompt: String,
    @SerializedName(value = "subPrompt", alternate = ["sub_prompt", "instruction", "petunjuk"])
    val subPrompt: String = "",
    @SerializedName(value = "contextText", alternate = ["context_text", "passage", "cerita", "context"])
    val contextText: String = "",
    @SerializedName(value = "options", alternate = ["choices", "pilihan"])
    val options: List<String>,
    @SerializedName(value = "correctIndex", alternate = ["correct_index", "answerIndex", "answer_index", "jawaban"])
    val correctIndex: Int,
    @SerializedName(value = "explanation", alternate = ["pembahasan", "alasan"])
    val explanation: String = ""
)

/**
 * Contoh kalimat kosakata kontekstual yang dihasilkan Kyoben AI.
 */
data class GeneratedVocabSentence(
    @SerializedName("situation") val situation: String = "",
    @SerializedName("sentenceJa") val sentenceJa: String = "",
    @SerializedName("sentenceKana") val sentenceKana: String = "",
    @SerializedName("sentenceRomaji") val sentenceRomaji: String = "",
    @SerializedName("translationId") val translationId: String = ""
)

object GeminiSenseiService {

    private const val TAG = "GeminiSenseiService"

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    private val gson = Gson()

    /** Model default: Flagship lightweight Gemini 4 Hydrogen */
    const val DEFAULT_MODEL = "gemini-4-hydrogen"

    @Volatile
    var apiKey: String = com.obenkyou.pro.BuildConfig.GEMINI_API_KEY
        private set

    @Volatile
    var modelName: String = DEFAULT_MODEL
        private set

    val isConfigured: Boolean
        get() = apiKey.isNotBlank()

    /** Aktifkan AI Sensei dengan API key. */
    fun configure(key: String, model: String = DEFAULT_MODEL) {
        apiKey = key.trim().ifBlank { com.obenkyou.pro.BuildConfig.GEMINI_API_KEY }
        modelName = model.trim().ifBlank { DEFAULT_MODEL }
    }

    /** Matikan AI Sensei dan bersihkan key dari memori runtime. */
    fun clear() {
        apiKey = ""
        modelName = DEFAULT_MODEL
    }

    /**
     * Meminta penjelasan cerdas dari Kyoben-sensei untuk Kanji, Vocab, atau pembahasan tes.
     * Menggunakan Direct REST v1beta (Gemini 4 Hydrogen) jika key terpasang & online,
     * fallback ke Google GenAI SDK, atau Hybrid Sensei Engine bawaan jika offline.
     */
    suspend fun askSensei(
        contextItem: String,
        questionPrompt: String,
        contextType: String = "KANJI",
        contextDetail: String? = null
    ): SenseiReply = withContext(Dispatchers.IO) {
        val isKumitate = contextType == "KUMITATE"
        val promptPayload = if (isKumitate) {
            """
            Kamu adalah Kyoben-sensei, guru dan pakar Bahasa Jepang di aplikasi Obenkyou Pro. Jawabanmu ramah, cerdas, edukatif, to-the-point, dan mudah dipahami pembelajar Indonesia.
            
            Tugasmu: Menjelaskan kalimat bahasa Jepang dari sesi perakitan kalimat (Kumi-tate / 組み立て) yang baru saja dijawab benar oleh pengguna.
            
            Kalimat Jepang: $contextItem
            ${if (contextDetail.isNullOrBlank()) "" else "Potongan Balok & Detail: $contextDetail"}
            
            PEDOMAN JAWABAN EDUKATIF WAJIB:
            1. ARTI LENGKAP & NUANSA:
               - Jelaskan arti kalimat secara utuh dalam Bahasa Indonesia yang natural dan situasi kapan kalimat ini diucapkan (santai/sopan/bisnis).
            2. BEDAH URUTAN SINTAKSIS & ALASAN:
               - Jelaskan secara gamblang MENGAPA urutan potongan kalimatnya harus seperti ini.
               - Jelaskan logika tata bahasa Jepang (SOV: Keterangan Waktu/Topik di awal, Objek di tengah, Predikat/Kata Kerja di akhir).
            3. BEDAH FUNGSI PARTIKEL:
               - Jelaskan fungsi setiap partikel penghubung yang muncul pada kalimat (seperti は, が, を, に, で, と, から, まで, dll.).
            4. TIPS POLA TATA BAHASA:
               - Berikan 1 tips ringkas agar pembelajar mudah mengingat pola susunan kalimat ini.
            5. FORMAT BERSIH:
               - DILARANG menggunakan tanda heading markdown (#, ##, ###).
               - DILARANG menggunakan garis pembatas (***, ---, ___).
               - Gunakan simbol bullet "• " untuk rincian poin.
               - Gunakan huruf tebal (**kata**) untuk menonjolkan istilah penting.
            6. STRICT ONE-SHOT:
               Ini penjelasan langsung. DILARANG memberikan pilihan pertanyaan baru dan dilarang bertanya balik di akhir.
               Tutup langsung dengan satu kalimat apresiasi belajar yang hangat (misal: "Hebat sekali kamu berhasil menyusunnya dengan tepat, tetap semangat ya!").
            """.trimIndent()
        } else {
            """
            Kamu adalah Kyoben-sensei, guru dan pakar Bahasa Jepang di aplikasi Obenkyou Pro. Jawabanmu ramah, cerdas, edukatif, dan mudah dipahami pembelajar Indonesia.
            
            Materi: $contextType '$contextItem'.
            ${if (contextDetail.isNullOrBlank()) "" else "Detail materi: $contextDetail"}
            Pertanyaan Pengguna: "$questionPrompt"
            
            PEDOMAN JAWABAN EDUKATIF (LENGKAP & JELAS):
            1. AWAL: Langsung berikan penjelasan inti yang jelas dan to-the-point mengenai apa yang ditanyakan pengguna.
            2. NUANSA & KONTEKS LENGKAP:
               - Jelaskan tingkat kesopanan (apakah santai/kasual, sopan/desu-masu, atau resmi/formal).
               - Jelaskan situasi nyata di Jepang (kapan tepat digunakan dan kesalahan umum yang harus dihindari).
               - Jika membedakan item yang mirip, sebutkan poin perbedaannya secara kontras.
               - Jika tentang kanji, jelaskan kapan dibaca Onyomi vs Kunyomi atau trik visual mudah mengingatnya.
            3. CONTOH KALIMAT UTUH & LENGKAP:
               - Berikan 1 sampai 2 contoh kalimat bahasa Jepang alami yang berkaitan langsung dengan materi.
               - Tuliskan kalimat kanji utuh, sertakan cara baca (Furigana / Romaji), serta arti bahasa Indonesia yang natural.
            4. FORMAT BERSIH:
               - DILARANG menggunakan tanda heading markdown (#, ##, ###).
               - DILARANG menggunakan garis pembatas (***, ---, ___).
               - Gunakan simbol bullet "• " untuk rincian poin.
               - Gunakan huruf tebal (**kata**) untuk menonjolkan istilah penting.
            5. STRICT ONE-SHOT:
               Ini interaksi satu kali. Dilarang bertanya balik di akhir (seperti "Apakah ada pertanyaan lagi?").
               Tutup langsung dengan satu kalimat penyemangat belajar yang hangat (misal: "Tetap semangat belajarnya, がんばってください！").
            """.trimIndent()
        }

        if (isConfigured) {
            // 1. Direct Google Generative Language REST v1beta (Gemini 4 Hydrogen)
            try {
                val url = "https://generativelanguage.googleapis.com/v1beta/models/$modelName:generateContent?key=$apiKey"

                val jsonObject = JsonObject().apply {
                    val contentsArr = com.google.gson.JsonArray().apply {
                        val contentObj = JsonObject().apply {
                            val partsArr = com.google.gson.JsonArray().apply {
                                val partObj = JsonObject().apply {
                                    addProperty("text", promptPayload)
                                }
                                add(partObj)
                            }
                            add("parts", partsArr)
                        }
                        add(contentObj)
                    }
                    add("contents", contentsArr)
                    val genConfig = JsonObject().apply {
                        addProperty("maxOutputTokens", 4000)
                        addProperty("temperature", 0.6)
                    }
                    add("generationConfig", genConfig)
                }

                val request = Request.Builder()
                    .url(url)
                    .post(gson.toJson(jsonObject).toRequestBody("application/json".toMediaType()))
                    .build()

                val response = client.newCall(request).execute()
                if (response.isSuccessful) {
                    val respStr = response.body?.string() ?: ""
                    val root = gson.fromJson(respStr, JsonObject::class.java)
                    val candidates = root.getAsJsonArray("candidates")
                    if (candidates != null && candidates.size() > 0) {
                        val content = candidates.get(0).asJsonObject.getAsJsonObject("content")
                        val parts = content?.getAsJsonArray("parts")
                        if (parts != null && parts.size() > 0) {
                            val reply = (0 until parts.size())
                                .mapNotNull { i -> parts.get(i).asJsonObject.get("text")?.asString }
                                .joinToString("")
                                .trim()
                            if (reply.isNotBlank()) {
                                return@withContext SenseiReply(
                                    text = sanitizeKyobenReply(reply),
                                    fromOfflineTemplate = false
                                )
                            }
                        }
                    }
                } else {
                    Log.e(TAG, "askSensei REST error: ${response.code} ${response.message}")
                }
            } catch (e: Exception) {
                Log.e(TAG, "askSensei REST exception", e)
            }

            // 2. Fallback: Google GenAI SDK Resmi
            try {
                val generativeModel = GenerativeModel(
                    modelName = modelName,
                    apiKey = apiKey,
                    generationConfig = com.google.ai.client.generativeai.type.generationConfig {
                        temperature = 0.6f
                        maxOutputTokens = 4000
                    }
                )
                val response = generativeModel.generateContent(promptPayload)
                val text = response.text
                if (!text.isNullOrBlank()) {
                    return@withContext SenseiReply(
                        text = sanitizeKyobenReply(text),
                        fromOfflineTemplate = false
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "askSensei SDK exception", e)
            }
        }

        // AI nonaktif, offline, atau kedua jalur AI gagal: pakai template bawaan.
        return@withContext SenseiReply(
            text = generateOfflineSenseiInsight(contextItem, questionPrompt, contextType),
            fromOfflineTemplate = true
        )
    }

    /**
     * Membersihkan output AI dari karakter Markdown mentah yang merusak tampilan UI
     * dan memastikan pembukaan standar Kyoben-sensei tanpa pertanyaan balik.
     */
    fun sanitizeKyobenReply(rawText: String): String {
        var text = rawText.trim()

        // 1. Bersihkan heading markdown (#, ##, ###) di posisi mana pun
        text = text.replace(Regex("(?m)^\\s*#{1,6}\\s*"), "")
        text = text.replace(Regex("#{1,6}"), "")

        // 2. Bersihkan garis horizontal dan triple asterisks / underscores
        text = text.replace(Regex("(?m)^\\s*([*\\-_]\\s*){3,}\$"), "")
        text = text.replace(Regex("\\*\\*\\*(.*?)\\*\\*\\*"), "**$1**")
        text = text.replace("***", "")
        text = text.replace("___", "")

        // 3. Ubah tanda bullet mentah (* atau -) menjadi bullet rapi "• "
        text = text.replace(Regex("(?m)^\\s*[*\\-]\\s+"), "• ")

        // 4. Bersihkan salam statis agar pembukaan dinamis AI mengalir alami tanpa teks ganda
        text = text.replace(Regex("(?i)Terima kasih telah bertanya ke Kyoben[- ]sensei[!.]?\\s*\\n*"), "").trim()

        // 5. Strict One-Shot: Hapus kalimat pertanyaan balik di bagian penutup
        text = text.replace(Regex("(?m)^.*\\?\\s*$"), "")
        text = text.replace(Regex("(?i)\\n+.*(apakah (ada|kamu|anda|masih)|ada (yang ingin|pertanyaan|hal lain)|mau (contoh|tahu)|silakan tanyakan|jangan ragu untuk bertanya).*"), "")

        text = text.trim()

        // 6. Pastikan diakhiri dengan kalimat penyemangat jika terpotong
        if (!text.endsWith("！") && !text.endsWith("!") && !text.contains("がんばって")) {
            text += "\n\nTetap semangat belajarnya, がんばってください！"
        }

        return text
    }

    /**
     * Sensei Brain Engine Cerdas (100% Offline):
     * Menganalisis kata/kanji dan menjawab pertanyaan spesifik secara kontekstual dan edukatif.
     */
    private fun generateOfflineSenseiInsight(
        item: String,
        prompt: String,
        type: String
    ): String {
        val lowerPrompt = prompt.lowercase()

        return when {
            // Kasus 1: Nuansa & Konteks Penggunaan (Sesuai contoh user: "Dipakai di nuansa apa")
            lowerPrompt.contains("nuansa") || lowerPrompt.contains("makna") || lowerPrompt.contains("penggunaan") -> {
                """
                
                Nuansa penggunaan untuk '$item' ($type):
                
                • Tingkat Kesopanan & Kesan:
                  '$item' bernuansa wajar dan alami. Sangat umum digunakan dalam percakapan sehari-hari maupun situasi semi-formal di Jepang tanpa terkesan kaku atau kuno.
                
                • Konteks Situasi Nyata:
                  Bila berdiri sendiri atau diikuti partikel, kata ini biasanya memakai bacaan Kunyomi (bahasa asli Jepang) untuk obrolan langsung. Dalam kata majemuk (*Jukugo*), bacaan Onyomi digunakan untuk konteks tulisan atau istilah formal.
                
                • Contoh Penggunaan:
                  Cocok digunakan saat berbicara dengan teman sebaya maupun rekan kerja dalam suasana kasual-sopan.
                
                Tetap semangat belajarnya, がんばってください！
                """.trimIndent()
            }

            // Kasus 2: Tips Mnemonic / Cara Menghafal
            lowerPrompt.contains("mnemonic") || lowerPrompt.contains("hafal") || lowerPrompt.contains("ingat") -> {
                """
                
                Tips menghafal cepat untuk '$item':
                
                • Visualisasi Bentuk:
                  Pecah karakter '$item' menjadi radikal pembentuknya. Bayangkan setiap garis sebagai gambaran visual konkret (pohon, gerbang, orang, atau aliran air).
                
                • Kaitkan dengan Cerita Pendek:
                  Gabungkan arti radikal menjadi cerita unik yang lucu. Memori manusia jauh lebih cepat merekam cerita beremosi daripada sekadar goresan abstrak.
                
                • Latihan Motorik:
                  Tuliskan '$item' sebanyak 5 kali di buku sambil melafalkan artinya dengan lantang agar terbangun ingatan gerak tangan.
                
                Tetap semangat berlatih, がんばってください！
                """.trimIndent()
            }

            // Kasus 3: Perbedaan dengan karakter yang mirip
            lowerPrompt.contains("mirip") || lowerPrompt.contains("beda") || lowerPrompt.contains("perbedaan") -> {
                """
                
                Analisis perbandingan karakter untuk '$item':
                
                • Titik Kritis yang Sering Tertukar:
                  Banyak pembelajar terkecoh pada panjang garis horizontal, sudut kail (hane 亅), atau titik ekstra (ten 丶). Perhatikan sudut goresan penutup '$item'.
                
                • Kunci Pembeda Radikal (Bushu):
                  Periksa bagian samping kiri (*hen*) atau atas (*kanmuri*). Radikal menentukan kelompok makna inti (misal: 氵 untuk air, 亻 untuk orang, 木 untuk pohon).
                
                • Strategi Tes:
                  Bila ragu saat kuis, perhatikan konteks kalimat keseluruhan untuk memastikan makna yang paling selaras.
                
                Tetap teliti dan semangat, がんばってください！
                """.trimIndent()
            }

            // Kasus 4: Contoh Kalimat Percakapan
            lowerPrompt.contains("contoh") || lowerPrompt.contains("kalimat") || lowerPrompt.contains("percakapan") -> {
                """
                
                Contoh kalimat alami menggunakan '$item':
                
                • Kalimat Santai (Teman):
                  「$item」を使った表現はとても便利だよ。
                  *(Ungkapan menggunakan '$item' ini sangat praktis lho.)*
                
                • Kalimat Sopan (Kantor / Sekolah):
                  この「$item」の使い方をもう一度確認していただけますか。
                  *(Bolehkah tolong konfirmasi kembali cara penggunaan '$item' ini?)*
                
                • Catatan Sensei:
                  Ucapkan kedua kalimat di atas secara lantang sebanyak 3 kali untuk melatih aksen intonasi yang natural.
                
                Tetap konsisten berlatih, がんばってください！
                """.trimIndent()
            }

            // Kasus 5: Bacaan Onyomi vs Kunyomi (pertanyaan paling sering di halaman kanji)
            lowerPrompt.contains("onyomi") || lowerPrompt.contains("kunyomi") ||
                lowerPrompt.contains("dibaca") || lowerPrompt.contains("bacaan") -> {
                """
                Aturan bacaan untuk '$item':

                • Onyomi (Bacaan Tionghoa):
                  Dipakai ketika '$item' menjadi bagian dari kata majemuk (Jukugo), yaitu kata yang tersusun dari dua kanji atau lebih.

                • Kunyomi (Bacaan Jepang Asli):
                  Dipakai ketika '$item' berdiri sendiri, atau diikuti okurigana (kana berekor seperti pada kata kerja dan kata sifat).

                • Cara Cepat Memastikan:
                  Lihat daftar Kombinasi Kata di halaman Detail Kanji. Bila '$item' muncul sebagai bagian dari sebuah kata majemuk, bacaan yang dipakai hampir selalu Onyomi.

                • Tips Praktis:
                  Hafalkan pasangan kata majemuknya, bukan karakter tunggalnya, agar kebiasaan membaca langsung terbentuk.

                Tetap semangat belajarnya, がんばってください！
                """.trimIndent()
            }

            // Kasus 6: Pembahasan Kesalahan Tes / Kuis
            type == "TEST_ERROR" || lowerPrompt.contains("salah") || lowerPrompt.contains("kuis") -> {
                """
                
                Evaluasi kesalahan kuis untuk '$item':
                
                • Analisis Kekeliruan:
                  Soal ini sering mengecoh karena kemiripan bunyi onyomi atau okurigana kanji yang mirip.
                
                • Solusi Perbaikan:
                  Ulangi pelafalan cara baca dan artinya sekarang juga. Sistem Spaced Repetition Obenkyou Pro akan memunculkan kembali soal ini di tes berikutnya agar kamu semakin mantap menguasainya.
                
                Jangan berkecil hati, kesalahan adalah jalan terbaik menuju hafalan yang sempurna!
                """.trimIndent()
            }

            // Kasus 7: Tata Bahasa (Grammar)
            type == "GRAMMAR" -> {
                """
                Bedah Tata Bahasa untuk '$item':

                • Nuansa & Rasa Bahasa:
                  Pola '$item' digunakan untuk mengekspresikan maksud pembicara secara natural sesuai tingkat kesopanan (apakah kasual santai atau sopan). Pahami siapa lawan bicara sebelum menggunakannya.

                • Kunci Konjugasi & Rumus:
                  Perhatikan bentuk kata sebelum pola ini (apakah kata kerja bentuk-Te, bentuk-Nai, bentuk kamus, atau kata sifat/benda). Kesalahan umum sering terjadi pada perubahan vokal akhir kata kerja.

                • Tips Percakapan Alami:
                  Ucapkan kalimat contoh dialog secara lantang sambil membayangkan situasinya agar intonasi dan rasa bahasanya menempel kuat di ingatan.

                Tetap konsisten berlatih, がんばってください！
                """.trimIndent()
            }

            // Kasus 8: Perakitan Kalimat (Kumi-tate / 組み立て)
            type == "KUMITATE" -> {
                """
                Bedah Struktur Kalimat oleh Kyoben-sensei:

                • Makna Kalimat:
                  Kalimat '$item' tersusun dengan makna yang utuh dan wajar dalam percakapan nyata.

                • Logika Urutan Balok (SOV):
                  Dalam tata bahasa Jepang, urutan kalimat mengikuti pola Subjek/Topik di awal (ditandai partikel は atau が), keterangan waktu/tempat di tengah, objek penderita yang dikenai perbuatan (ditandai partikel を atau に), dan ditutup oleh predikat/kata kerja di akhir kalimat.

                • Peran Partikel Penghubung:
                  Partikel berfungsi seperti 'semen perekat' antar balok kalimat. Penempatan partikel menentukan secara tegas apakah sebuah kata berperan sebagai pelaku aksi, sasaran, alat/cara, atau tempat terjadinya peristiwa.

                • Tips Pola & Pengingat:
                  Kunci membaca atau merakit kalimat bahasa Jepang adalah selalu melihat kata kerja di bagian paling belakang terlebih dahulu untuk memahami inti tindakan, lalu melihat ke depan untuk menentukan pelaku dan objeknya.

                Hebat sekali, susunan kalimatmu sudah tepat dan presisi!
                """.trimIndent()
            }

            // Default: Penjelasan Komprehensif
            else -> {
                """
                
                Panduan untuk '$item' ($type):
                
                • Inti Makna:
                  Karakter '$item' merupakan pondasi penting dalam perbendaharaan Bahasa Jepang yang sering muncul di teks bacaan maupun ujian JLPT.
                
                • Langkah Belajar Terbaik:
                  1. Perhatikan urutan goresan untuk melatih proporsi tulisan tangan yang seimbang.
                  2. Pasangkan dengan 1-2 kata majemuk agar hafalan cara baca onyomi dan kunyomi langsung terpakai.
                
                Kyoben-sensei siap memandu belajarmu, tetap semangat ya! がんばってください！
                """.trimIndent()
            }
        }
    }

    private const val QUIZ_SYSTEM_PROMPT = """
Kamu adalah Kyoben-sensei, pakar master pembuatan materi dan soal ujian JLPT resmi di Obenkyou Pro.
TUGAS: Hasilkan array soal kuis pilihan ganda bahasa Jepang edukatif berkualitas tinggi dalam format JSON murni.

ATURAN STRUKTUR OUTPUT (WAJIB):
1. Balas HANYA dengan JSON array valid tanpa teks markdown pembuka/penutup dan tanpa basa-basi.
2. Setiap objek di dalam array HARUS memiliki key persis berikut:
   - "prompt": String pertanyaan utama atau kosakata/kanji/kalimat Jepang.
   - "subPrompt": String instruksi singkat, petunjuk, atau cara baca pendukung.
   - "contextText": String teks bacaan/cerita (WAJIB diisi cerita bahasa Jepang untuk tipe Dokkai/Cerita; kosongkan "" untuk tipe lain).
   - "options": Array berisi tepat 4 string pilihan jawaban unik.
   - "correctIndex": Integer 0, 1, 2, atau 3 (indeks jawaban yang benar di dalam options).
   - "explanation": String penjelasan ringkas, akurat, dan edukatif dalam bahasa Indonesia.

ATURAN KONTEN:
- Gunakan tulisan Jepang asli (Kanji sesuai level JLPT, Hiragana, Katakana). DILARANG menulis teks bacaan dengan romaji.
- Tingkat kesulitan HARUS sesuai level JLPT yang diminta (N5 = paling dasar, N1 = tingkat mahir).
- Pilihan jawaban pengecoh harus realistis dan mendidik, bukan jawaban asal-asalan.
- Untuk tipe soal VOCAB dan KANJI: "prompt" HANYA boleh berisi 1 kata kosakata atau 1 karakter kanji tunggal (DILARANG membuat kalimat rumpang atau menggunakan tanda " _____ ").
- Tanda rumpang " _____ " (5 garis bawah) HANYA untuk tipe soal FILL_IN_BLANK dan GRAMMAR.
"""

    /**
     * Memanggil Gemini 4 Hydrogen secara live untuk meracik soal kuis pilihan ganda.
     * Mengembalikan daftar [AiGeneratedQuestion] yang sudah diparsing dan disanitasi.
     * Jika terjadi kegagalan jaringan atau API error, mengembalikan list kosong (agar caller bisa fallback).
     */
    suspend fun generateQuizQuestions(
        jlptLevel: String,
        questionType: String,
        topic: String = "",
        count: Int = 5,
        focusItems: List<String> = emptyList()
    ): List<AiGeneratedQuestion> = withContext(Dispatchers.IO) {
        if (!isConfigured) return@withContext emptyList()

        val targetCount = count.coerceIn(3, 15)
        val userPrompt = buildQuizUserPrompt(jlptLevel, questionType, topic, targetCount)
        val focusBlock = buildFocusItemBlock(focusItems, jlptLevel)
        val fullPrompt = "$QUIZ_SYSTEM_PROMPT\n\n$userPrompt$focusBlock"

        // 1. Direct REST v1beta dengan responseMimeType = application/json
        try {
            val url = "https://generativelanguage.googleapis.com/v1beta/models/$modelName:generateContent?key=$apiKey"
            val jsonObject = JsonObject().apply {
                val contentsArr = com.google.gson.JsonArray().apply {
                    val contentObj = JsonObject().apply {
                        val partsArr = com.google.gson.JsonArray().apply {
                            val partObj = JsonObject().apply {
                                addProperty("text", fullPrompt)
                            }
                            add(partObj)
                        }
                        add("parts", partsArr)
                    }
                    add(contentObj)
                }
                add("contents", contentsArr)
                val genConfig = JsonObject().apply {
                    addProperty("maxOutputTokens", (targetCount * 450 + 1500).coerceIn(3000, 6000))
                    addProperty("temperature", 0.85)
                    addProperty("responseMimeType", "application/json")
                }
                add("generationConfig", genConfig)
            }

            val request = Request.Builder()
                .url(url)
                .post(gson.toJson(jsonObject).toRequestBody("application/json".toMediaType()))
                .build()

            val response = client.newCall(request).execute()
            if (response.isSuccessful) {
                val respStr = response.body?.string() ?: ""
                val root = gson.fromJson(respStr, JsonObject::class.java)
                val candidates = root.getAsJsonArray("candidates")
                if (candidates != null && candidates.size() > 0) {
                    val content = candidates.get(0).asJsonObject.getAsJsonObject("content")
                    val parts = content?.getAsJsonArray("parts")
                    if (parts != null && parts.size() > 0) {
                        val rawText = (0 until parts.size())
                            .mapNotNull { i -> parts.get(i).asJsonObject.get("text")?.asString }
                            .joinToString("")
                            .trim()
                        if (rawText.isNotBlank()) {
                            val parsed = parseAndSanitizeQuestions(rawText)
                            if (parsed.isNotEmpty()) {
                                return@withContext parsed
                            }
                        }
                    }
                }
            } else {
                Log.e(TAG, "generateQuizQuestions REST error: ${response.code} ${response.message}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "generateQuizQuestions REST failed", e)
        }

        // 2. Google GenAI SDK Resmi
        try {
            val generativeModel = GenerativeModel(
                modelName = modelName,
                apiKey = apiKey,
                generationConfig = com.google.ai.client.generativeai.type.generationConfig {
                    temperature = 0.85f
                    maxOutputTokens = (targetCount * 450 + 1500).coerceIn(3000, 6000)
                    responseMimeType = "application/json"
                }
            )
            val sdkResponse = generativeModel.generateContent(fullPrompt)
            val text = sdkResponse.text
            if (!text.isNullOrBlank()) {
                val parsed = parseAndSanitizeQuestions(text)
                if (parsed.isNotEmpty()) {
                    return@withContext parsed
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "generateQuizQuestions SDK failed", e)
        }

        return@withContext emptyList()
    }

    /**
     * Daftar item yang bobot statistiknya masih tinggi (paling sering salah) dikirim ke AI
     * sebagai bahan soal, supaya soal AI mengenai materi yang memang perlu dilatih user,
     * sementara AI tetap yang menulis pertanyaannya.
     */
    private fun buildFocusItemBlock(focusItems: List<String>, jlptLevel: String): String {
        if (focusItems.isEmpty()) return ""
        val levelStr = jlptLevel.ifBlank { "N5" }
        return """

            SAMPEL MATERI SEBAGAI CONTOH INSPIRASI:
            ${focusItems.joinToString(", ")}
            Gunakan materi di atas atau materi setara JLPT $levelStr lainnya secara bebas, acak, dan bervariasi.
        """.trimEnd()
    }

    private fun buildQuizUserPrompt(
        jlptLevel: String,
        questionType: String,
        topic: String,
        count: Int
    ): String {
        val levelStr = jlptLevel.ifBlank { "N5" }
        val topicSafe = topic.ifBlank { "Kehidupan sehari-hari di Jepang" }
        val sessionSeed = System.currentTimeMillis() % 100000

        val basePrompt = when (questionType) {
            "KANJI" -> """
                Buatkan $count soal kuis Kanji MURNI tingkat JLPT $levelStr yang beragam dan acak.
                ATURAN FORMAT WAJIB SOAL KANJI:
                - prompt: HANYA berisi 1 karakter kanji atau kata kanji tunggal (contoh: '山' atau '学校' atau '食べる'). DILARANG membuat kalimat panjang dan DILARANG menggunakan tanda rumpang ' _____ '.
                - subPrompt: Petunjuk yang jelas, contoh: 'Pilih arti bahasa Indonesia yang tepat:' ATAU 'Pilih cara baca (hiragana) yang tepat:'.
                - options: 4 pilihan jawaban yang berbeda (arti bahasa Indonesia ATAU cara baca hiragana).
                - explanation: Arti kanji, Onyomi, dan Kunyomi secara ringkas dan akurat.
                PENTING: Pilih kanji secara bervariasi dari berbagai kelompok tema. Jangan berurutan alfabetis atau monoton.
            """.trimIndent()

            "VOCAB" -> """
                Buatkan $count soal kuis Kosakata (Vocab) MURNI tingkat JLPT $levelStr yang variatif, segar, dan acak.
                ATURAN FORMAT WAJIB SOAL KOSAKATA:
                - prompt: HANYA berisi 1 kata kosakata bahasa Jepang tunggal dalam Kanji/Kana (contoh: '食べる' atau '約束' atau '図書館'). DILARANG membuat kalimat panjang dan DILARANG menggunakan tanda rumpang ' _____ '.
                - subPrompt: Tuliskan cara baca dalam hiragana & romaji serta instruksi, contoh: 'たべる (taberu) • Pilih arti kosakata yang tepat:'
                - options: 4 pilihan arti kosakata dalam bahasa Indonesia (1 arti benar, 3 arti pengecoh yang salah).
                - explanation: Arti kata dan contoh kalimat singkat penggunaannya.
                PENTING: Jangan membuat soal yang berurutan secara alfabetis (seperti au, ao, aoi, aka). Pilih kosakata acak dari berbagai huruf awalan dan kelompok kata yang berbeda (kata kerja, kata benda, kata sifat).
            """.trimIndent()

            "FILL_IN_BLANK" -> """
                Buatkan $count soal kuis Isian Rumpang (Partikel / Konjugasi) tingkat JLPT $levelStr.
                - prompt: Satu kalimat bahasa Jepang alami dengan satu bagian rumpang ditandai dengan " _____ " (5 garis bawah).
                - subPrompt: Terjemahan arti kalimat dalam bahasa Indonesia sebagai panduan siswa.
                - options: 4 pilihan partikel (misal: "を", "に", "で", "が") atau konjugasi bentuk kata kerja.
                - explanation: Alasan mengapa partikel/konjugasi tersebut yang benar berdasarkan aturan tata bahasa Jepang.
            """.trimIndent()

            "GRAMMAR" -> """
                Buatkan $count soal kuis Pola Tata Bahasa (Grammar) tingkat JLPT $levelStr.
                - prompt: Kalimat Jepang yang memuat atau membutuhkan pola tata bahasa JLPT $levelStr tertentu (bagian pola dibuat rumpang " _____ " atau tanyakan makna pola tersebut).
                - subPrompt: Petunjuk atau terjemahan kalimat.
                - options: 4 pilihan pola tata bahasa yang kontras.
                - explanation: Rumus pola tata bahasa tersebut dan nuansa maknanya.
            """.trimIndent()

            "SENTENCE" -> """
                Buatkan $count soal Pemahaman Kalimat tingkat JLPT $levelStr.
                - prompt: Kalimat bahasa Jepang utuh tingkat $levelStr.
                - subPrompt: 'Pahami makna kalimat di atas dan pilih terjemahan bahasa Indonesia yang paling akurat:'
                - options: 4 pilihan terjemahan bahasa Indonesia (1 benar, 3 pengecoh alami).
                - explanation: Bedah makna kata kunci dan partikel dalam kalimat tersebut.
            """.trimIndent()

            "STORY" -> """
                Buatkan $count soal Dokkai (Reading Comprehension / Soal Cerita) tingkat JLPT $levelStr dengan tema "$topicSafe".
                - contextText: Paragraf cerita pendek (2-4 kalimat) yang kohesif dan menarik dalam tulisan Jepang asli (gunakan Kanji tingkat $levelStr dan Hiragana/Katakana. DILARANG menggunakan romaji). Cerita harus bertema "$topicSafe".
                - prompt: Pertanyaan pemahaman cerita dalam bahasa Indonesia (misal: 'Di mana mereka bertemu?', 'Mengapa tokoh merasa senang?').
                - subPrompt: 'Tema: $topicSafe • JLPT $levelStr Dokkai'
                - options: 4 pilihan jawaban pemahaman cerita dalam bahasa Indonesia.
                - explanation: Kutipan kalimat bahasa Jepang dari cerita beserta terjemahannya yang membuktikan jawaban yang benar.
            """.trimIndent()

            else -> """
                Buatkan $count soal kuis latihan bahasa Jepang tingkat JLPT $levelStr dengan 4 pilihan ganda.
            """.trimIndent()
        }

        return """
            $basePrompt

            [VARIASI SESI #$sessionSeed]
            PENTING: Racik soal dengan kombinasi kata, kalimat, dan konteks yang SEGAR, BERBEDA, dan BARU dari sesi latihan sebelumnya.
            Variasikan pilihan jawaban dan urutan pertanyaan agar siswa mendapatkan latihan yang dinamis.
        """.trimIndent()
    }

    fun parseAndSanitizeQuestions(raw: String): List<AiGeneratedQuestion> {
        var text = raw.trim()
        if (text.startsWith("```json")) {
            text = text.removePrefix("```json").trim()
        } else if (text.startsWith("```")) {
            text = text.removePrefix("```").trim()
        }
        if (text.endsWith("```")) {
            text = text.removeSuffix("```").trim()
        }
        val firstBracket = text.indexOf('[')
        val lastBracket = text.lastIndexOf(']')
        val cleanJson = if (firstBracket != -1 && lastBracket != -1 && lastBracket > firstBracket) {
            text.substring(firstBracket, lastBracket + 1)
        } else {
            text
        }

        val type = object : TypeToken<List<AiGeneratedQuestion>>() {}.type
        val rawList: List<AiGeneratedQuestion> = try {
            gson.fromJson(cleanJson, type) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }

        return rawList.mapNotNull { q ->
            if (q.prompt.isBlank() && q.contextText.isBlank()) return@mapNotNull null
            val validOptions = q.options.filter { it.isNotBlank() }
            if (validOptions.size < 2) return@mapNotNull null

            val safeIndex = q.correctIndex.coerceIn(0, validOptions.size - 1)

            // Acak posisi pilihan jawaban secara merata agar jawaban benar tidak selalu di A (0) atau B (1)
            val indexedOptions = validOptions.mapIndexed { idx, opt -> Pair(idx, opt) }.shuffled()
            val newCorrectIndex = indexedOptions.indexOfFirst { it.first == safeIndex }.coerceAtLeast(0)
            val randomizedOptions = indexedOptions.map { it.second }

            // Rapikan markdown furigana [kanji](furigana) -> kanji (furigana)
            val cleanContext = q.contextText.replace(Regex("\\[(.*?)\\]\\((.*?)\\)"), "$1 ($2)")

            // Normalisasi penanda isian rumpang ke format standar " _____ "
            val cleanPrompt = q.prompt
                .replace(Regex("\\[\\s*_{1,}\\s*\\]"), " _____ ")
                .replace(Regex("_{3,}"), " _____ ")
                .replace(Regex("\\[\\s*\\]"), " _____ ")

            q.copy(
                prompt = cleanPrompt,
                subPrompt = q.subPrompt.trim(),
                contextText = cleanContext.trim(),
                options = randomizedOptions,
                correctIndex = newCorrectIndex,
                explanation = q.explanation.trim()
            )
        }
    }

    private const val SENTENCE_SYSTEM_PROMPT = """
Kamu adalah Kyoben-sensei, pakar linguistik dan guru bahasa Jepang profesional resmi di aplikasi Obenkyou Pro.
Tugasmu adalah menghasilkan 1 contoh kalimat kontekstual bahasa Jepang yang alami, santun, dan sangat edukatif.

PEDOMAN KETAT DAN UNIVERSAL (WAJIB DIPATUHI 100%):
1. LOGIKA SEMANTIK NYATA:
   - Jika kata target adalah MANUSIA, PROFESI, atau PERAN SOSIAL (misal: 看護婦/perawat, 医者/dokter, 友達/teman, 先生/guru):
     DILARANG KERAS menggunakan kata kerja kepemilikan atau penggunaan benda mati seperti "ada/terdapat" (あります), "menggunakan", "memakai", atau "di sini ada X silakan pakai".
     WAJIB menggambarkan interaksi sosial, tugas profesional, atau aktivitas manusia nyata yang wajar dan sopan (misal untuk perawat: merawat pasien di rumah sakit, menyapa dokter dengan ramah, dsb).
   - Jika kata target adalah MAKANAN atau MINUMAN:
     Gunakan situasi memesan di restoran, memasak di rumah, atau menikmati kelezatan hidangan bersama teman/keluarga.
   - Jika kata target adalah TEMPAT atau FASILITAS:
     Gunakan situasi berkunjung, membuat janji temu, atau menanyakan arah rute.
   - Jika kata target adalah KATA KERJA atau KATA SIFAT:
     Gunakan dalam percakapan sehari-hari yang sering dialami oleh pembelajar di Jepang.
2. SITUASI HARUS UNIK (HINDARI DUPLIKASI):
   - Jelaskan latar belakang kondisi percakapan di field "situation" dalam 1 kalimat bahasa Indonesia yang logis dan jelas. Awali selalu dengan "Situasi: ".
   - Dilarang membuat situasi yang mirip dengan contoh kalimat yang sudah ada.
3. KESESUAIAN TATA BAHASA & LEVEL JLPT:
   - Kalimat harus memuat kata target secara tepat tanpa typo.
   - Gunakan bentuk sopan (〜です / 〜ます) yang cocok untuk level JLPT yang diminta.
   - "sentenceJa" WAJIB menggunakan format Ruby furigana {Kanji|furigana} pada setiap kanji (contoh: "{出|で}かける{前|まえ}に、{確認|かくにん}しました。"). Huruf kana/tanda baca biasa tidak perlu kurung kurawal.
4. KANA & ROMAJI:
   - "sentenceKana" berisi pembacaan seluruh kalimat dalam hiragana/katakana murni.
   - "sentenceRomaji" berisi ejaan romaji standar Hepburn ber-spasi per kata secara alami dan rapi (contoh: "Dekakeru mae ni, kakunin shimashita.").
5. FORMAT OUTPUT:
   - Output WAJIB berupa JSON tunggal yang valid, tanpa teks pendahuluan atau penutup di luar JSON.
"""

    /**
     * Menghasilkan 1 contoh kalimat kontekstual baru on-demand via Gemini 4 Hydrogen
     * dengan aturan semantik ketat dan guardrail anti-melenceng.
     */
    suspend fun generateSentenceForWord(
        word: String,
        readingKana: String,
        meaningId: String,
        jlptLevel: Int,
        existingSituations: List<String> = emptyList()
    ): GeneratedVocabSentence = withContext(Dispatchers.IO) {
        val userPrompt = """
            Kosakata Target: "$word" ($readingKana)
            Arti Dasar: "$meaningId"
            Level: JLPT N$jlptLevel
            ${if (existingSituations.isNotEmpty()) "Contoh situasi yang sudah ada (JANGAN diulang):\n${existingSituations.joinToString("\n") { "- $it" }}" else ""}
            
            Buatlah 1 contoh kalimat baru yang berbeda situasinya dan sangat natural.
            Format JSON:
            {
              "situation": "Situasi: ...",
              "sentenceJa": "...",
              "sentenceKana": "...",
              "sentenceRomaji": "...",
              "translationId": "..."
            }
        """.trimIndent()

        val fullPrompt = "$SENTENCE_SYSTEM_PROMPT\n\n$userPrompt"

        if (isConfigured) {
            // 1. Direct REST v1beta dengan responseMimeType = application/json
            try {
                val url = "https://generativelanguage.googleapis.com/v1beta/models/$modelName:generateContent?key=$apiKey"
                val jsonObject = JsonObject().apply {
                    val contentsArr = com.google.gson.JsonArray().apply {
                        val contentObj = JsonObject().apply {
                            val partsArr = com.google.gson.JsonArray().apply {
                                val partObj = JsonObject().apply {
                                    addProperty("text", fullPrompt)
                                }
                                add(partObj)
                            }
                            add("parts", partsArr)
                        }
                        add(contentObj)
                    }
                    add("contents", contentsArr)
                    val genConfig = JsonObject().apply {
                        addProperty("maxOutputTokens", 2500)
                        addProperty("temperature", 0.7)
                        addProperty("responseMimeType", "application/json")
                    }
                    add("generationConfig", genConfig)
                }

                val request = Request.Builder()
                    .url(url)
                    .post(gson.toJson(jsonObject).toRequestBody("application/json".toMediaType()))
                    .build()

                val response = client.newCall(request).execute()
                if (response.isSuccessful) {
                    val respStr = response.body?.string() ?: ""
                    val root = gson.fromJson(respStr, JsonObject::class.java)
                    val candidates = root.getAsJsonArray("candidates")
                    if (candidates != null && candidates.size() > 0) {
                        val content = candidates.get(0).asJsonObject.getAsJsonObject("content")
                        val parts = content?.getAsJsonArray("parts")
                        if (parts != null && parts.size() > 0) {
                            val text = (0 until parts.size())
                                .mapNotNull { i -> parts.get(i).asJsonObject.get("text")?.asString }
                                .joinToString("")
                                .trim()
                            if (text.isNotBlank()) {
                                val parsed = parseVocabSentence(text)
                                if (parsed != null) return@withContext parsed
                            }
                        }
                    }
                } else {
                    Log.e(TAG, "generateSentenceForWord REST error: ${response.code} ${response.message}")
                }
            } catch (e: Exception) {
                Log.e(TAG, "generateSentenceForWord REST failed", e)
            }

            // 2. Fallback GenerativeModel SDK
            try {
                val generativeModel = GenerativeModel(
                    modelName = modelName,
                    apiKey = apiKey,
                    generationConfig = com.google.ai.client.generativeai.type.generationConfig {
                        temperature = 0.7f
                        maxOutputTokens = 2500
                        responseMimeType = "application/json"
                    }
                )
                val response = generativeModel.generateContent(fullPrompt)
                val text = response.text
                if (!text.isNullOrBlank()) {
                    val parsed = parseVocabSentence(text)
                    if (parsed != null) return@withContext parsed
                }
            } catch (e: Exception) {
                Log.e(TAG, "generateSentenceForWord SDK failed", e)
            }
        }

        // 3. Fallback cerdas offline jika jaringan atau API tidak tersedia
        return@withContext generateSmartOfflineSentence(word, readingKana, meaningId, jlptLevel, existingSituations)
    }

    private fun parseVocabSentence(raw: String): GeneratedVocabSentence? {
        var text = raw.trim()
        if (text.startsWith("```json")) {
            text = text.removePrefix("```json").trim()
        } else if (text.startsWith("```")) {
            text = text.removePrefix("```").trim()
        }
        if (text.endsWith("```")) {
            text = text.removeSuffix("```").trim()
        }
        val firstBrace = text.indexOf('{')
        val lastBrace = text.lastIndexOf('}')
        if (firstBrace == -1 || lastBrace == -1 || lastBrace <= firstBrace) return null
        val cleanJson = text.substring(firstBrace, lastBrace + 1)

        return try {
            val obj = gson.fromJson(cleanJson, GeneratedVocabSentence::class.java)
            if (obj.sentenceJa.isNotBlank() && obj.translationId.isNotBlank()) {
                val sit = if (obj.situation.startsWith("Situasi: ")) obj.situation else "Situasi: ${obj.situation.removePrefix("Situasi").trim()}"
                obj.copy(situation = sit)
            } else null
        } catch (_: Exception) {
            null
        }
    }

    private fun generateSmartOfflineSentence(
        word: String,
        readingKana: String,
        meaningId: String,
        jlptLevel: Int,
        existingSituations: List<String>
    ): GeneratedVocabSentence {
        val cleanM = meaningId.split('/')[0].split(';')[0].trim()
        val lowerM = meaningId.lowercase()

        val isPerson = listOf("perawat", "dokter", "teman", "kakak", "adik", "guru", "orang", "anak", "polisi", "ayah", "ibu", "suami", "istri", "pegawai", "mahasiswa", "murid").any { lowerM.contains(it) }
        val isFood = listOf("makan", "minum", "nasi", "roti", "daging", "ikan", "sayur", "buah", "kopi", "teh", "susu", "gula", "kari", "kue", "salad", "sarapan").any { lowerM.contains(it) } && !isPerson
        val isPlace = listOf("tempat", "sekolah", "kampus", "stasiun", "bandara", "rumah sakit", "bank", "kantor", "perpustakaan", "taman", "restoran", "hotel", "kamar", "toko").any { lowerM.contains(it) }

        return when {
            isPerson -> GeneratedVocabSentence(
                situation = "Situasi: Mengucapkan terima kasih dan mengapresiasi dedikasi yang diberikan oleh $cleanM.",
                sentenceJa = "${word}さんのおかげで、とても安心することができました。",
                sentenceKana = "${readingKana}さんのおかげで、とてもあんしんすることができました。",
                sentenceRomaji = "${readingKana}-san no okage de, totemo anshin suru koto ga dekimashita.",
                translationId = "Berkat pertolongan $cleanM, saya merasa sangat tenang dan terbantu."
            )
            isFood -> GeneratedVocabSentence(
                situation = "Situasi: Merekomendasikan hidangan lezat kepada rekan saat bersantap di kedai makanan.",
                sentenceJa = "こちらの${word}は香りが良くて、本当においしいですよ。",
                sentenceKana = "こちらの${readingKana}はかおりがよくて、ほんとうにおいしいですよ。",
                sentenceRomaji = "Kochira no ${readingKana} wa kaori ga yokute, hontou ni oishii desu yo.",
                translationId = "$cleanM ini aromanya sangat harum dan benar-benar lezat."
            )
            isPlace -> GeneratedVocabSentence(
                situation = "Situasi: Mengatur jadwal keberangkatan menuju $cleanM bersama rekan.",
                sentenceJa = "午後の二時に${word}で待ち合わせをしましょう。",
                sentenceKana = "ごごのにじに${readingKana}でまちあわせをしましょう。",
                sentenceRomaji = "Gogo no niji ni ${readingKana} de machiawase o shimashou.",
                translationId = "Mari kita bertemu di $cleanM pada pukul dua siang nanti."
            )
            else -> GeneratedVocabSentence(
                situation = "Situasi: Memperhatikan dan mendiskusikan penggunaan $cleanM dalam kehidupan sehari-hari.",
                sentenceJa = "日々の学習を通じて、${word}の使い方を深く理解しました。",
                sentenceKana = "ひびのがくしゅうをつうじて、${readingKana}のつかいかたをふかくりかいしました。",
                sentenceRomaji = "Hibi no gakushuu o tsuujite, ${readingKana} no tsukaikata o fukaku rikai shimashita.",
                translationId = "Melalui pembelajaran setiap hari, saya memahami penggunaan $cleanM secara mendalam."
            )
        }
    }
}
