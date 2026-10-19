package com.obenkyou.pro.domain.engine

/**
 * Pemetaan terjemahan bahasa Indonesia yang 100% akurat dan kontekstual
 * untuk kalimat pertanyaan kuis rumpang (testQuestionJa) pada modul Tata Bahasa (文法).
 */
object GrammarTestQuestions {

    private val TRANSLATIONS: Map<String, String> = mapOf(
        // JLPT N5
        "g_n5_01" to "Untuk makan siang, saya ingin makan sushi.",
        "g_n5_02" to "Karena mengantuk, sekarang saya tidak ingin makan apa-apa.",
        "g_n5_03" to "Untuk kado ulang tahun, saya ingin jam tangan baru.",
        "g_n5_04" to "Permisi, tolong bicara perlahan sekali lagi ya.",
        "g_n5_05" to "Di dalam museum seni, tolong jangan mengambil foto.",
        "g_n5_06" to "Apakah kamu bisa mengendarai mobil?",
        "g_n5_07" to "Kalau sudah kenyang, boleh disisakan kok.",
        "g_n5_08" to "Selama ujian berlangsung, tidak boleh melihat smartphone.",
        "g_n5_09" to "Karena tidak ada waktu, ayo kita pergi naik taksi.",
        "g_n5_10" to "Karena hari ini tenang, saya bisa sangat berkonsentrasi.",
        "g_n5_11" to "Dibandingkan pesawat, Shinkansen lebih murah.",
        "g_n5_12" to "Di antara berbagai jenis olahraga, sepak bola yang paling populer.",
        "g_n5_13" to "Saat kamu merasa kesulitan, konsultasikan kapan saja ke saya ya.",

        // JLPT N4
        "g_n4_01" to "Saya ingin sensei memeriksa karangan ini untuk saya.",
        "g_n4_02" to "Apakah kamu bisa makan sashimi?",
        "g_n4_03" to "Dari sini pemandangan laut yang indah kelihatan lho.",
        "g_n4_04" to "Karena PR-mu belum selesai, tidak boleh bermain ya.",
        "g_n4_05" to "Karena badan saya demam, saya harus pergi ke rumah sakit.",
        "g_n4_06" to "Karena tidak perlu terburu-buru, tidak lari pun tidak apa-apa.",
        "g_n4_07" to "Karena besok ada ujian, saya wajib belajar!",
        "g_n4_08" to "Tahun ini saya berniat untuk lulus ujian JLPT N4.",
        "g_n4_09" to "Saya berencana berhenti kerja dan mendirikan perusahaan sendiri.",
        "g_n4_10" to "Hari Senin minggu depan dijadwalkan untuk dinas luar kota.",
        "g_n4_11" to "Saya memutuskan untuk tidak begadang larut malam setiap hari.",
        "g_n4_12" to "Padahal sudah berlatih sekeras itu, tapi tetap saja kalah bertanding.",
        "g_n4_13" to "Demi masa depan keluarga, saya bekerja sekuat tenaga.",
        "g_n4_14" to "Kalau sudah sampai di stasiun, tolong kabari lewat telepon ya.",
        "g_n4_15" to "Kalau kamu meminum obat ini, demamnya pasti akan turun.",
        "g_n4_16" to "Kalau mau membeli komputer, pergi ke Akihabara adalah pilihan terbaik.",
        "g_n4_17" to "Ketika musim semi tiba, bunga-bunga sakura bermekaran.",
        "g_n4_18" to "Berapa kali pun gagal, saya sama sekali tidak akan menyerah.",
        "g_n4_19" to "Saya pernah menonton anime Jepang langsung di bioskop.",
        "g_n4_20" to "Saat akhir pekan saya pergi berbelanja, bermain dengan teman, dan sebagainya.",
        "g_n4_21" to "Kemeja ini rasanya terlalu besar untuk ukuran tubuh saya.",
        "g_n4_22" to "Saya dengan senang hati membantu adik perempuan mengerjakan PR-nya.",
        "g_n4_23" to "Di hari ulang tahun saya, ibu membelikan jam tangan untuk saya.",
        "g_n4_24" to "Saya diajari cara membaca kanji oleh teman orang Jepang.",
        "g_n4_25" to "Bisakah Anda tolong memeriksa email bahasa Jepang ini untuk saya?",
        "g_n4_26" to "Karena barang bawaannya berat, kantong belanjaannya kelihatan mau sobek.",
        "g_n4_27" to "Menurut berita di televisi, katanya bunga sakura di Jepang sudah mekar.",
        "g_n4_28" to "Menurut cerita dari sensei, katanya ujian tahun ini cukup mudah.",
        "g_n4_29" to "Mengenai janji besok, mungkin saja saya bisa sedikit terlambat.",
        "g_n4_30" to "Saya sudah menyelesaikan seluruh PR sampai tuntas tanpa sisa.",
        "g_n4_31" to "Duh maaf banget, saya benar-benar kelupaan janji penting kita!",
        "g_n4_32" to "Demi persiapan kelas besok, saya membaca buku pelajaran terlebih dahulu.",
        "g_n4_33" to "Karena dia jago memasak, dia akan menghidangkan masakannya di pesta nanti.",
        "g_n4_34" to "Laporan yang dikumpulkan boleh ditulis tangan maupun diketik di laptop.",
        "g_n4_35" to "Kalau demammu belum juga turun, kamu harus memeriksakan diri ke dokter.",
        "g_n4_36" to "Pendingin ruangan di kamar sengaja dinyalakan untuk kenyamanan para tamu.",
        "g_n4_37" to "Karena fokus fotonya kurang pas, bisakah kamu tolong memotretnya sekali lagi?",
        "g_n4_38" to "Gunung seindah Gunung Fuji rasanya tidak ada tandingannya di seluruh dunia.",
        "g_n4_39" to "Tanaka-san sepertinya sangat suka makanan manis ya, dia makan 3 kue sekaligus.",
        "g_n4_40" to "Sambil minum teh bersama sahabat lama, kami saling bertukar cerita kenangan.",
        "g_n4_41" to "Selagi berada di Jepang sebagai pelajar asing, saya ingin lulus JLPT N2.",

        // JLPT N3
        "g_n3_01" to "Berdasarkan peraturan kantor, telah diputuskan karyawan tidak boleh masuk kerja berpakaian kasual.",
        "g_n3_02" to "Gara-gara bangun kesiangan, saya akhirnya ketinggalan jadwal pesawat.",
        "g_n3_03" to "Berkat meminum obat secara teratur, badan saya sudah sembuh total.",
        "g_n3_04" to "Tampaknya dia sedang tersesat dan bingung mencari jalan.",
        "g_n3_05" to "Karena dia sudah tinggal 10 tahun di Jepang, kemampuan bahasa Jepangnya pasti sangat mahir.",
        "g_n3_06" to "Tidak mungkin senior yang begitu teliti dan disiplin melupakan janjinya.",
        "g_n3_07" to "Sekalipun kita mulai berlari sekarang, mustahil keburu mengejar kereta berikutnya.",
        "g_n3_08" to "Apa pun alasannya, sama sekali tidak dibenarkan menggunakan tindakan kekerasan.",
        "g_n3_09" to "Sebagai pelajar, semestinya memprioritaskan belajar sebagai tugas dan kewajiban utama.",
        "g_n3_10" to "Kalau defisit keuangan terus berlanjut sebesar ini, mau tidak mau toko harus ditutup.",
        "g_n3_11" to "Karena sahabat karib sendiri yang memohon, mau tidak mau saya harus membantunya.",
        "g_n3_12" to "Saya dengan penuh hormat membantu presiden direktur yang sedang membawa barang berat.",
        "g_n3_13" to "Presiden direktur secara langsung berkenan memberikan dukungan penuh bagi proyek kami.",
        "g_n3_14" to "Saya merasa sangat terhormat berkesempatan mendengarkan pemaparan rinci dari pakar ahli.",
        "g_n3_15" to "Karena seharian penuh berdiri terus tanpa duduk, kaki saya terasa pegal dan bengkak.",
        "g_n3_16" to "Sejak pertama kali pergi ke Jepang, saya langsung jatuh cinta pada kebudayaannya.",
        "g_n3_17" to "Sebagai orang tua, tentu sangat mengharapkan anak-anaknya tumbuh dengan sehat.",
        "g_n3_18" to "Tepat saat saya hendak melangkah masuk kereta, pintunya langsung tertutup di depan mata.",
        "g_n3_19" to "Setiap pagi setelah bangun tidur, saya selalu membiasakan diri meminum segelas air putih.",
        "g_n3_20" to "Dibandingkan dengan kota metropolitan, biaya sewa tempat tinggal di daerah jauh lebih murah.",
        "g_n3_21" to "Meskipun dia memohon maaf seperti apa pun, pengkhianatan kali ini tidak bisa dimaafkan.",
        "g_n3_22" to "Asalkan kamu selamat tanpa luka, mobil rusak parah pun tidak menjadi masalah.",
        "g_n3_23" to "Karya novel ini ditulis langsung oleh pengarang yang reputasinya mendunia.",
        "g_n3_24" to "Hanya gara-gara lupa mengunci pintu rumah, rumah saya kemasukan pencuri.",
        "g_n3_25" to "Interkom pintu berbunyi di tengah larut malam begini, pasti sedang terjadi situasi darurat.",
        "g_n3_26" to "Mumpung masih teringat jelas dan belum lupa, mari catat poin penting ini di buku catatan.",
        "g_n3_27" to "Setiap kali mendengarkan alunan lagu kampung halaman, saya langsung rindu wajah keluarga.",
        "g_n3_28" to "Karena kami tepat akan memulai penjelasan materinya saat ini, mohon semuanya harap tenang."
    )

    /**
     * Mengembalikan terjemahan bahasa Indonesia yang akurat untuk kalimat kuis [grammarId].
     * Jika id tidak ditemukan dalam peta, otomatis mengembalikan [fallback].
     */
    fun getTranslation(grammarId: String, fallback: String = ""): String {
        return TRANSLATIONS[grammarId] ?: fallback
    }
}
