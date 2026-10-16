package com.obenkyou.pro.domain.engine

import com.google.ai.client.generativeai.GenerativeModel
import com.google.gson.Gson
import com.google.gson.JsonObject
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
        contextType: String = "KANJI"
    ): SenseiReply = withContext(Dispatchers.IO) {
        val promptPayload = """
            Kamu adalah Kyoben-sensei (nama dari kata 'benkyo' yang dibalik), guru Bahasa Jepang resmi yang cerdas, ramah, dan to the point di aplikasi Obenkyou Pro.
            
            Topik Pembelajaran: $contextType '$contextItem'.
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
}
