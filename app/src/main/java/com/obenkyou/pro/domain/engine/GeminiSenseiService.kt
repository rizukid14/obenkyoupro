package com.obenkyou.pro.domain.engine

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
 * Soal latihan kuis yang dihasilkan secara dinamis oleh Kyoben AI (Gemini 3.5 Flash-Lite).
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

object GeminiSenseiService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private val gson = Gson()

    /** Model default: Flagship lightweight Gemini 3.5 Flash-Lite */
    const val DEFAULT_MODEL = "gemini-3.5-flash-lite"

    const val GREETING_PREFIX = "Terima kasih telah bertanya ke Kyoben-sensei!"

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
     * Menggunakan Google GenAI SDK (Gemini 3.5 Flash-Lite) jika key terpasang & online,
     * fallback ke REST v1beta, atau Hybrid Sensei Engine bawaan jika offline.
     */
    suspend fun askSensei(
        contextItem: String,
        questionPrompt: String,
        contextType: String = "KANJI",
        contextDetail: String? = null
    ): SenseiReply = withContext(Dispatchers.IO) {
        val promptPayload = """
            Kamu adalah Kyoben-sensei (nama dari kata 'benkyo' yang dibalik), guru Bahasa Jepang resmi yang cerdas, ramah, dan to the point di aplikasi Obenkyou Pro.
            
            Topik Pembelajaran: $contextType '$contextItem'.
            ${if (contextDetail.isNullOrBlank()) "" else "Konteks tambahan (jadikan dasar jawaban, jangan diulang mentah-mentah): $contextDetail"}
            Pertanyaan Pengguna: "$questionPrompt"
            
            ATURAN WAJIB MENJAWAB (PATUHI SECARA KETAT):
            1. AWALI respon tepat dengan kalimat: "Terima kasih telah bertanya ke Kyoben-sensei!" pada baris paling pertama.
            2. RELEVANSI LANGSUNG: Jawab pertanyaan pengguna secara spesifik dan fokus.
               - Jika ditanya "Dipakai di nuansa apa": Jelaskan tingkat kesopanan (apakah santai/kasual, sopan, atau resmi), kesan nuansanya, konteks situasi nyata di Jepang (obrolan teman vs situasi kerja), serta 1 contoh frasa singkat beserta artinya.
               - Jika ditanya mnemonic/cara hafal: Berikan visualisasi radikal atau cerita pendek yang mudah diingat.
               - Jika ditanya perbedaan kata mirip: Jelaskan titik perbedaannya secara kontras.
            3. PANJANG OUTPUT: Sedang (sekitar 2 sampai 3 paragraf pendek atau poin-poin ringkas, 100 - 180 kata). JANGAN terlalu panjang dan JANGAN terlalu pendek.
            4. FORMAT BERSIH (BUKAN MARKDOWN KOMPLEKS):
               - DILARANG menggunakan tanda heading markdown (#, ##, ###).
               - DILARANG menggunakan garis pembatas (***, ---, ___).
               - DILARANG membuat format tabel.
               - Gunakan simbol bullet sederhana "• " jika membuat daftar poin.
               - Gunakan penekanan kata penting dengan huruf tebal sederhana (**kata**).
            5. STRICT ONE-SHOT (DILARANG BERTANYA BALIK):
               Ini adalah interaksi one-shot (satu kali). DILARANG KERAS memberikan pertanyaan balik ke pengguna (seperti "Ada yang ingin ditanyakan lagi?", "Mau contoh lain?", "Apakah sudah jelas?", dsb.).
               Akhiri langsung dengan satu kalimat penyemangat belajar yang hangat (misal: "Tetap semangat belajarnya, がんばってください！").
        """.trimIndent()

        if (isConfigured) {
            // 1. Google GenAI SDK Resmi (gemini-3.5-flash-lite)
            try {
                val generativeModel = GenerativeModel(
                    modelName = modelName,
                    apiKey = apiKey,
                    generationConfig = com.google.ai.client.generativeai.type.generationConfig {
                        temperature = 0.6f
                        maxOutputTokens = 380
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
            } catch (_: Exception) {
                // Jika SDK terkendala, lanjut ke fallback HTTP REST
            }

            // 2. Fallback: Direct Google Generative Language REST v1beta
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
                        addProperty("maxOutputTokens", 380)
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
                            val reply = parts.get(0).asJsonObject.get("text")?.asString
                            if (!reply.isNullOrBlank()) {
                                return@withContext SenseiReply(
                                    text = sanitizeKyobenReply(reply),
                                    fromOfflineTemplate = false
                                )
                            }
                        }
                    }
                }
            } catch (_: Exception) {
                // Offline atau network limit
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

        // 4. Normalisasi salam pembuka resmi Kyoben-sensei
        if (text.contains("Terima kasih telah bertanya ke Kyoben-sensei")) {
            // Potong teks sebelum kalimat pembuka resmi jika AI menambahkan intro basa-basi
            val prefixIndex = text.indexOf("Terima kasih telah bertanya ke Kyoben-sensei")
            if (prefixIndex > 0) {
                text = text.substring(prefixIndex).trim()
            }
        } else {
            text = "$GREETING_PREFIX\n\n$text"
        }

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
                Terima kasih telah bertanya ke Kyoben-sensei!
                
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
                Terima kasih telah bertanya ke Kyoben-sensei!
                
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
                Terima kasih telah bertanya ke Kyoben-sensei!
                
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
                Terima kasih telah bertanya ke Kyoben-sensei!
                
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
                Terima kasih telah bertanya ke Kyoben-sensei!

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
                Terima kasih telah bertanya ke Kyoben-sensei!
                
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
                Terima kasih telah bertanya ke Kyoben-sensei!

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

            // Default: Penjelasan Komprehensif
            else -> {
                """
                Terima kasih telah bertanya ke Kyoben-sensei!
                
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
     * Memanggil Gemini 3.5 Flash-Lite secara live untuk meracik soal kuis pilihan ganda.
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
                    addProperty("maxOutputTokens", (targetCount * 380).coerceIn(1200, 4000))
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
                        val rawText = parts.get(0).asJsonObject.get("text")?.asString
                        if (!rawText.isNullOrBlank()) {
                            val parsed = parseAndSanitizeQuestions(rawText)
                            if (parsed.isNotEmpty()) {
                                return@withContext parsed
                            }
                        }
                    }
                }
            }
        } catch (_: Exception) {
            // Lanjut ke fallback SDK
        }

        // 2. Google GenAI SDK Resmi
        try {
            val generativeModel = GenerativeModel(
                modelName = modelName,
                apiKey = apiKey,
                generationConfig = com.google.ai.client.generativeai.type.generationConfig {
                    temperature = 0.85f
                    maxOutputTokens = (targetCount * 380).coerceIn(1200, 4000)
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
        } catch (_: Exception) {
            // SDK error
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
}
