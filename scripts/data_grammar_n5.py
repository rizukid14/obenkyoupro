# -*- coding: utf-8 -*-
"""
Bank Soal Tata Bahasa JLPT N5 (39 Soal: 13 Pola x 3 Variasi Kontekstual)
Mencakup keinginan, permintaan, izin, larangan, kemampuan, dan perbandingan.
"""

GRAMMAR_N5_QUESTIONS = [
    # g_n5_01: 〜たいです (~tai desu)
    {
        "id": "q_g_n5_01_1",
        "module": "GRAMMAR",
        "targetItemId": "g_n5_01",
        "category": "Lagi Pengen & Mau Minta Tolong",
        "jlptLevel": 5,
        "questionJa": "昼ごはんに寿司を [ _____ ] です。",
        "questionKana": "ひるごはんにすしを [ _____ ] です。",
        "translationId": "Untuk makan siang, saya ingin makan sushi.",
        "correctAnswer": "食べたい",
        "options": "食べたい, 食べたくない, 食べる, 食べた",
        "explanation": "Bentuk keinginan pribadi positif menggunakan Masu-cut + たいです (食べたいです)."
    },
    {
        "id": "q_g_n5_01_2",
        "module": "GRAMMAR",
        "targetItemId": "g_n5_01",
        "category": "Lagi Pengen & Mau Minta Tolong",
        "jlptLevel": 5,
        "questionJa": "夏休みに家族と日本へ [ _____ ] です。",
        "questionKana": "なつやすみにかぞくとにほんへ [ _____ ] です。",
        "translationId": "Pada liburan musim panas, saya ingin pergi ke Jepang bersama keluarga.",
        "correctAnswer": "行きたい",
        "options": "行きたい, 行きたくない, 行く, 行った",
        "explanation": "Menyatakan keinginan pergi (行く -> 行きたいです)."
    },
    {
        "id": "q_g_n5_01_3",
        "module": "GRAMMAR",
        "targetItemId": "g_n5_01",
        "category": "Lagi Pengen & Mau Minta Tolong",
        "jlptLevel": 5,
        "questionJa": "喉が渇いたので、冷たい水を [ _____ ] です。",
        "questionKana": "のどがかわいたので、つめたいみずを [ _____ ] です。",
        "translationId": "Karena haus, saya ingin minum air dingin.",
        "correctAnswer": "飲みたい",
        "options": "飲みたい, 飲みたくない, 飲む, 飲んだ",
        "explanation": "Keinginan minum air (飲む -> 飲みたいです)."
    },

    # g_n5_02: 〜たくないです (~takunai desu)
    {
        "id": "q_g_n5_02_1",
        "module": "GRAMMAR",
        "targetItemId": "g_n5_02",
        "category": "Lagi Pengen & Mau Minta Tolong",
        "jlptLevel": 5,
        "questionJa": "眠いので、今は何も [ _____ ] です。",
        "questionKana": "ねむいので、いまはなにも [ _____ ] です。",
        "translationId": "Karena mengantuk, sekarang saya tidak ingin makan apa-apa.",
        "correctAnswer": "食べたくない",
        "options": "食べたくない, 食べたい, 食べない, 食べた",
        "explanation": "Bentuk penolakan keinginan pribadi memakai Masu-cut + たくないです (食べたくないです)."
    },
    {
        "id": "q_g_n5_02_2",
        "module": "GRAMMAR",
        "targetItemId": "g_n5_02",
        "category": "Lagi Pengen & Mau Minta Tolong",
        "jlptLevel": 5,
        "questionJa": "雨が降っているので、外へ [ _____ ] です。",
        "questionKana": "あめがふっているので、そとへ [ _____ ] です。",
        "translationId": "Karena sedang hujan, saya tidak ingin pergi keluar.",
        "correctAnswer": "出かけたくない",
        "options": "出かけたくない, 出かけたい, 出かけない, 出かけた",
        "explanation": "Menolak keinginan bepergian keluar rumah (出かけたくないです)."
    },
    {
        "id": "q_g_n5_02_3",
        "module": "GRAMMAR",
        "targetItemId": "g_n5_02",
        "category": "Lagi Pengen & Mau Minta Tolong",
        "jlptLevel": 5,
        "questionJa": "今日はとても疲れたので、誰とも [ _____ ] です。",
        "questionKana": "きょうはとてもつかれたので、だれとも [ _____ ] です。",
        "translationId": "Karena hari ini sangat lelah, saya tidak ingin berbicara dengan siapa pun.",
        "correctAnswer": "話したくない",
        "options": "話したくない, 話したい, 話さない, 話した",
        "explanation": "Keinginan untuk tidak berbicara (話したくないです)."
    },

    # g_n5_03: 〜ほしいです (~hoshii desu)
    {
        "id": "q_g_n5_03_1",
        "module": "GRAMMAR",
        "targetItemId": "g_n5_03",
        "category": "Lagi Pengen & Mau Minta Tolong",
        "jlptLevel": 5,
        "questionJa": "誕生日プレゼントに新しい時計 [ _____ ] です。",
        "questionKana": "たんじょうびプレゼントにあたらしいとけい [ _____ ] です。",
        "translationId": "Untuk kado ulang tahun, saya ingin memiliki jam tangan baru.",
        "correctAnswer": "がほしい",
        "options": "がほしい, をほしい, にほしい, でほしい",
        "explanation": "Menginginkan kepemilikan benda menggunakan partikel が + ほしいです."
    },
    {
        "id": "q_g_n5_03_2",
        "module": "GRAMMAR",
        "targetItemId": "g_n5_03",
        "category": "Lagi Pengen & Mau Minta Tolong",
        "jlptLevel": 5,
        "questionJa": "仕事が忙しいので、もっと自由な時間 [ _____ ] です。",
        "questionKana": "しごとがいそがしいので、もっとじゆうなじかん [ _____ ] です。",
        "translationId": "Karena pekerjaan sangat sibuk, saya ingin punya lebih banyak waktu luang.",
        "correctAnswer": "がほしい",
        "options": "がほしい, をほしい, にほしい, はほしい",
        "explanation": "Menginginkan waktu luang (自由な時間がほしいです)."
    },
    {
        "id": "q_g_n5_03_3",
        "module": "GRAMMAR",
        "targetItemId": "g_n5_03",
        "category": "Lagi Pengen & Mau Minta Tolong",
        "jlptLevel": 5,
        "questionJa": "日本語の勉強のために、いい辞書 [ _____ ] です。",
        "questionKana": "にほんごのべんきょうのために、いいじしょ [ _____ ] です。",
        "translationId": "Demi belajar bahasa Jepang, saya ingin punya kamus yang bagus.",
        "correctAnswer": "がほしい",
        "options": "がほしい, をほしい, でほしい, からほしい",
        "explanation": "Menginginkan kepemilikan kamus (辞書がほしいです)."
    },

    # g_n5_04: 〜てください (~te kudasai)
    {
        "id": "q_g_n5_04_1",
        "module": "GRAMMAR",
        "targetItemId": "g_n5_04",
        "category": "Lagi Pengen & Mau Minta Tolong",
        "jlptLevel": 5,
        "questionJa": "すみませんが、もう一度ゆっくり [ _____ ] ください。",
        "questionKana": "すみませんが、もういちどゆっくり [ _____ ] ください。",
        "translationId": "Permisi, tolong bicara perlahan sekali lagi ya.",
        "correctAnswer": "話して",
        "options": "話して, 話す, 話した, 話さない",
        "explanation": "Permintaan sopan menggunakan kata kerja bentuk -Te + ください (話してください)."
    },
    {
        "id": "q_g_n5_04_2",
        "module": "GRAMMAR",
        "targetItemId": "g_n5_04",
        "category": "Lagi Pengen & Mau Minta Tolong",
        "jlptLevel": 5,
        "questionJa": "ここに名前と住所を [ _____ ] ください。",
        "questionKana": "ここになまえとじゅうしょを [ _____ ] ください。",
        "translationId": "Tolong tulis nama dan alamat di sini.",
        "correctAnswer": "書いて",
        "options": "書いて, 書く, 書いた, 書かない",
        "explanation": "Permintaan menulis (書く -> 書いてください)."
    },
    {
        "id": "q_g_n5_04_3",
        "module": "GRAMMAR",
        "targetItemId": "g_n5_04",
        "category": "Lagi Pengen & Mau Minta Tolong",
        "jlptLevel": 5,
        "questionJa": "寒いですから、窓を [ _____ ] ください。",
        "questionKana": "さむいですから、まどを [ _____ ] ください。",
        "translationId": "Karena dingin, tolong tutup jendelanya.",
        "correctAnswer": "閉めて",
        "options": "閉めて, 閉める, 閉めた, 閉めない",
        "explanation": "Permintaan menutup jendela (閉める -> 閉めてください)."
    },

    # g_n5_05: 〜ないでください (~naide kudasai)
    {
        "id": "q_g_n5_05_1",
        "module": "GRAMMAR",
        "targetItemId": "g_n5_05",
        "category": "Lagi Pengen & Mau Minta Tolong",
        "jlptLevel": 5,
        "questionJa": "美術館の中で写真を [ _____ ] ください。",
        "questionKana": "びじゅつかんのなかでしゃしんを [ _____ ] ください。",
        "translationId": "Di dalam museum seni, tolong jangan mengambil foto.",
        "correctAnswer": "撮らないで",
        "options": "撮らないで, 撮らない, 撮って, 撮る",
        "explanation": "Larangan sopan menggunakan kata kerja bentuk -Nai + でください (撮らないでください)."
    },
    {
        "id": "q_g_n5_05_2",
        "module": "GRAMMAR",
        "targetItemId": "g_n5_05",
        "category": "Lagi Pengen & Mau Minta Tolong",
        "jlptLevel": 5,
        "questionJa": "図書館では大きな声で [ _____ ] ください。",
        "questionKana": "としょかんではおおきなこえで [ _____ ] ください。",
        "translationId": "Di perpustakaan, tolong jangan berbicara dengan suara keras.",
        "correctAnswer": "話さないで",
        "options": "話さないで, 話さない, 話して, 話す",
        "explanation": "Larangan berbicara keras (話す -> 話さないでください)."
    },
    {
        "id": "q_g_n5_05_3",
        "module": "GRAMMAR",
        "targetItemId": "g_n5_05",
        "category": "Lagi Pengen & Mau Minta Tolong",
        "jlptLevel": 5,
        "questionJa": "明日は大切な試験ですから、遅刻 [ _____ ] ください。",
        "questionKana": "あしたはたいせつなしけんですから、ちこく [ _____ ] ください。",
        "translationId": "Karena besok ujian penting, tolong jangan sampai terlambat.",
        "correctAnswer": "しないで",
        "options": "しないで, しない, して, する",
        "explanation": "Larangan terlambat (遅刻する -> 遅刻しないでください)."
    },

    # g_n5_06: 〜ことができます (~koto ga dekimasu)
    {
        "id": "q_g_n5_06_1",
        "module": "GRAMMAR",
        "targetItemId": "g_n5_06",
        "category": "Bisa Apa Aja Nih? (Kemampuan)",
        "jlptLevel": 5,
        "questionJa": "あなたは車を [ _____ ] ことができますか。",
        "questionKana": "あなたはくるまを [ _____ ] ことができますか。",
        "translationId": "Apakah kamu bisa mengendarai mobil?",
        "correctAnswer": "運転する",
        "options": "運転する, 運転して, 運転した, 運転しない",
        "explanation": "Pola kemampuan umum menggunakan kata kerja bentuk Kamus + ことができます (運転することができます)."
    },
    {
        "id": "q_g_n5_06_2",
        "module": "GRAMMAR",
        "targetItemId": "g_n5_06",
        "category": "Bisa Apa Aja Nih? (Kemampuan)",
        "jlptLevel": 5,
        "questionJa": "私は漢字を五百字 [ _____ ] ことができます。",
        "questionKana": "わたしはかんじをごひゃくじ [ _____ ] ことができます。",
        "translationId": "Saya bisa membaca lima ratus huruf kanji.",
        "correctAnswer": "読む",
        "options": "読む, 読んで, 読んだ, 読め",
        "explanation": "Menyatakan kapasitas membaca kanji (読むことができます)."
    },
    {
        "id": "q_g_n5_06_3",
        "module": "GRAMMAR",
        "targetItemId": "g_n5_06",
        "category": "Bisa Apa Aja Nih? (Kemampuan)",
        "jlptLevel": 5,
        "questionJa": "このホテルではクレジットカードを [ _____ ] ことができます。",
        "questionKana": "このホテルではクレジットカードを [ _____ ] ことができます。",
        "translationId": "Di hotel ini kita bisa menggunakan kartu kredit.",
        "correctAnswer": "使う",
        "options": "使う, 使って, 使った, 使わない",
        "explanation": "Kemampuan fasilitas yang dimungkinkan (使うことができます)."
    },

    # g_n5_07: 〜てもいいです (~te mo ii desu)
    {
        "id": "q_g_n5_07_1",
        "module": "GRAMMAR",
        "targetItemId": "g_n5_07",
        "category": "Boleh Nggak Ya? (Izin & Larangan)",
        "jlptLevel": 5,
        "questionJa": "お腹がいっぱいなら、残し [ _____ ] いいですよ。",
        "questionKana": "おなかがいっぱいなら、のこし [ _____ ] いいですよ。",
        "translationId": "Kalau sudah kenyang, boleh disisakan kok.",
        "correctAnswer": "ても",
        "options": "ても, ては, たら, から",
        "explanation": "Pemberian izin menggunakan kata kerja bentuk -Te + もいいです (残してもいい)."
    },
    {
        "id": "q_g_n5_07_2",
        "module": "GRAMMAR",
        "targetItemId": "g_n5_07",
        "category": "Boleh Nggak Ya? (Izin & Larangan)",
        "jlptLevel": 5,
        "questionJa": "この部屋に入っ [ _____ ] いいですか。",
        "questionKana": "このへやにはいっ [ _____ ] いいですか。",
        "translationId": "Bolehkah saya masuk ke dalam ruangan ini?",
        "correctAnswer": "ても",
        "options": "ても, ては, たら, でも",
        "explanation": "Meminta izin masuk (入ってもいいですか)."
    },
    {
        "id": "q_g_n5_07_3",
        "module": "GRAMMAR",
        "targetItemId": "g_n5_07",
        "category": "Boleh Nggak Ya? (Izin & Larangan)",
        "jlptLevel": 5,
        "questionJa": "ここで写真を撮っ [ _____ ] いいですか。",
        "questionKana": "ここでしゃしんをとっ [ _____ ] いいですか。",
        "translationId": "Bolehkah saya mengambil foto di sini?",
        "correctAnswer": "ても",
        "options": "ても, ては, たら, から",
        "explanation": "Meminta izin mengambil foto (撮ってもいいですか)."
    },

    # g_n5_08: 〜てはいけません (~te wa ikemasen)
    {
        "id": "q_g_n5_08_1",
        "module": "GRAMMAR",
        "targetItemId": "g_n5_08",
        "category": "Boleh Nggak Ya? (Izin & Larangan)",
        "jlptLevel": 5,
        "questionJa": "テストの間、スマホを見 [ _____ ] いけません。",
        "questionKana": "テストのあいだ、スマホをみ [ _____ ] いけません。",
        "translationId": "Selama ujian berlangsung, tidak boleh melihat smartphone.",
        "correctAnswer": "ては",
        "options": "ては, ても, たら, から",
        "explanation": "Larangan tegas menggunakan kata kerja bentuk -Te + はいけません (見てはいけません)."
    },
    {
        "id": "q_g_n5_08_2",
        "module": "GRAMMAR",
        "targetItemId": "g_n5_08",
        "category": "Boleh Nggak Ya? (Izin & Larangan)",
        "jlptLevel": 5,
        "questionJa": "ここでタバコを吸っ [ _____ ] いけません。",
        "questionKana": "ここでタバコをすっ [ _____ ] いけません。",
        "translationId": "Di sini tidak boleh merokok.",
        "correctAnswer": "ては",
        "options": "ては, ても, たら, から",
        "explanation": "Larangan merokok di area umum (吸ってはいけません)."
    },
    {
        "id": "q_g_n5_08_3",
        "module": "GRAMMAR",
        "targetItemId": "g_n5_08",
        "category": "Boleh Nggak Ya? (Izin & Larangan)",
        "jlptLevel": 5,
        "questionJa": "授業中に居眠りをして [ _____ ] いけません。",
        "questionKana": "じゅぎょうちゅうにいねむりをして [ _____ ] いけません。",
        "translationId": "Tidak boleh tertidur saat kegiatan belajar mengajar.",
        "correctAnswer": "は",
        "options": "は, も, が, を",
        "explanation": "Bentuk larangan kata kerja -Te + は + いけません."
    },

    # g_n5_09: 〜ましょう / ましょうか (~mashou / mashou ka)
    {
        "id": "q_g_n5_09_1",
        "module": "GRAMMAR",
        "targetItemId": "g_n5_09",
        "category": "Yuk Barengan! (Ajakan & Rencana)",
        "jlptLevel": 5,
        "questionJa": "時間がありませんから、タクシーで行き [ _____ ]",
        "questionKana": "じかんがありませんから、タクシーでいき [ _____ ]",
        "translationId": "Karena tidak ada waktu, ayo kita pergi naik taksi.",
        "correctAnswer": "ましょう",
        "options": "ましょう, ませんか, ます, ました",
        "explanation": "Ajakan positif antusias bersama-sama menggunakan bentuk Stem + ましょう (行きましょう)."
    },
    {
        "id": "q_g_n5_09_2",
        "module": "GRAMMAR",
        "targetItemId": "g_n5_09",
        "category": "Yuk Barengan! (Ajakan & Rencana)",
        "jlptLevel": 5,
        "questionJa": "荷物を持ち [ _____ ] か。重そうですね。",
        "questionKana": "にもつをもち [ _____ ] か。おもそうですね。",
        "translationId": "Bolehkah saya bawakan barangnya? Kelihatannya berat ya.",
        "correctAnswer": "ましょう",
        "options": "ましょう, ません, ます, ました",
        "explanation": "Menawarkan bantuan secara ramah menggunakan bentuk Stem + ましょうか (持ちましょうか)."
    },
    {
        "id": "q_g_n5_09_3",
        "module": "GRAMMAR",
        "targetItemId": "g_n5_09",
        "category": "Yuk Barengan! (Ajakan & Rencana)",
        "jlptLevel": 5,
        "questionJa": "少し疲れましたね。ベンチで休み [ _____ ]",
        "questionKana": "すこしつかれましたね。ベンチでやすみ [ _____ ]",
        "translationId": "Agak capek ya. Mari kita istirahat di bangku.",
        "correctAnswer": "ましょう",
        "options": "ましょう, ませんか, ます, ました",
        "explanation": "Ajakan beristirahat sejenak (休みましょう)."
    },

    # g_n5_10: 〜から / ので (kara / node)
    {
        "id": "q_g_n5_10_1",
        "module": "GRAMMAR",
        "targetItemId": "g_n5_10",
        "category": "Gara-Gara & Berkat (Sebab Akibat)",
        "jlptLevel": 5,
        "questionJa": "今日はとても静かだっ [ _____ ] 、とても集中できました。",
        "questionKana": "きょうはとてもしずかだっ [ _____ ] 、とてもしゅうちゅうできました。",
        "translationId": "Karena hari ini tenang, saya bisa sangat berkonsentrasi.",
        "correctAnswer": "たので",
        "options": "たので, たから, ても, たら",
        "explanation": "Menyatakan alasan obyektif dari kata sifat-Na lampau (静かだった + ので)."
    },
    {
        "id": "q_g_n5_10_2",
        "module": "GRAMMAR",
        "targetItemId": "g_n5_10",
        "category": "Gara-Gara & Berkat (Sebab Akibat)",
        "jlptLevel": 5,
        "questionJa": "明日は休みです [ _____ ] 、夜更かししても大丈夫です。",
        "questionKana": "あしたはやすみです [ _____ ] 、よふかししてもだいじょうぶです。",
        "translationId": "Karena besok libur, begadang pun tidak apa-apa.",
        "correctAnswer": "から",
        "options": "から, ので, けど, でも",
        "explanation": "Menyatakan alasan subyektif pembicara setelah bentuk formal ですから."
    },
    {
        "id": "q_g_n5_10_3",
        "module": "GRAMMAR",
        "targetItemId": "g_n5_10",
        "category": "Gara-Gara & Berkat (Sebab Akibat)",
        "jlptLevel": 5,
        "questionJa": "危ないです [ _____ ] 、電車から離れてください。",
        "questionKana": "あぶないです [ _____ ] 、でんしゃからはなれてください。",
        "translationId": "Karena berbahaya, tolong menjauh dari kereta.",
        "correctAnswer": "から",
        "options": "から, ので, のに, でも",
        "explanation": "Alasan peringatan mendesak memakai ですから."
    },

    # g_n5_11: 〜より (~yori)
    {
        "id": "q_g_n5_11_1",
        "module": "GRAMMAR",
        "targetItemId": "g_n5_11",
        "category": "Banding-Bandingan (Komparasi)",
        "jlptLevel": 5,
        "questionJa": "飛行機 [ _____ ] 新幹線のほうが安いです。",
        "questionKana": "ひこうき [ _____ ] しんかんせんのほうがやすいです。",
        "translationId": "Dibandingkan pesawat, Shinkansen lebih murah.",
        "correctAnswer": "より",
        "options": "より, ほど, から, まで",
        "explanation": "Partikel より menandai objek yang dijadikan pembanding ('daripada pesawat')."
    },
    {
        "id": "q_g_n5_11_2",
        "module": "GRAMMAR",
        "targetItemId": "g_n5_11",
        "category": "Banding-Bandingan (Komparasi)",
        "jlptLevel": 5,
        "questionJa": "バス [ _____ ] 電車のほうが早いです。",
        "questionKana": "バス [ _____ ] でんしゃのほうがはやいです。",
        "translationId": "Dibandingkan bus, kereta lebih cepat sampai.",
        "correctAnswer": "より",
        "options": "より, ほど, から, に",
        "explanation": "Perbandingan kecepatan antara bus dan kereta (バスより)."
    },
    {
        "id": "q_g_n5_11_3",
        "module": "GRAMMAR",
        "targetItemId": "g_n5_11",
        "category": "Banding-Bandingan (Komparasi)",
        "jlptLevel": 5,
        "questionJa": "日本語は英語 [ _____ ] 難しいですか。",
        "questionKana": "にほんごはえいご [ _____ ] むずかしいですか。",
        "translationId": "Apakah bahasa Jepang lebih sulit daripada bahasa Inggris?",
        "correctAnswer": "より",
        "options": "より, ほど, から, まで",
        "explanation": "Menanyakan perbandingan kesulitan dengan bahasa Inggris (英語より)."
    },

    # g_n5_12: 〜の中で一番 (~no naka de ichiban)
    {
        "id": "q_g_n5_12_1",
        "module": "GRAMMAR",
        "targetItemId": "g_n5_12",
        "category": "Banding-Bandingan (Komparasi)",
        "jlptLevel": 5,
        "questionJa": "スポーツの [ _____ ] 一番サッカーが好きです。",
        "questionKana": "スポーツの [ _____ ] いちばんサッカーがすきです。",
        "translationId": "Di antara berbagai olahraga, saya paling suka sepak bola.",
        "correctAnswer": "中で",
        "options": "中で, から, より, まで",
        "explanation": "Pola perbandingan superlatif (paling) dalam suatu kelompok memakai 〜の中で一番."
    },
    {
        "id": "q_g_n5_12_2",
        "module": "GRAMMAR",
        "targetItemId": "g_n5_12",
        "category": "Banding-Bandingan (Komparasi)",
        "jlptLevel": 5,
        "questionJa": "一年 [ _____ ] 一番寒い月はいつですか。",
        "questionKana": "いちねん [ _____ ] いちばんさむいつきはいつですか。",
        "translationId": "Dalam rentang satu tahun, bulan apa yang paling dingin?",
        "correctAnswer": "の中で",
        "options": "の中で, より, から, まで",
        "explanation": "Superlatif dalam cakupan kurun waktu satu tahun (一年のなかで)."
    },
    {
        "id": "q_g_n5_12_3",
        "module": "GRAMMAR",
        "targetItemId": "g_n5_12",
        "category": "Banding-Bandingan (Komparasi)",
        "jlptLevel": 5,
        "questionJa": "果物の中で何が [ _____ ] 好きですか。— リンゴです。",
        "questionKana": "くだもののなかでなにが [ _____ ] すきですか。— リンゴです。",
        "translationId": "Di antara buah-buahan, apa yang paling kamu sukai? — Apel.",
        "correctAnswer": "一番",
        "options": "一番, より, ほど, くらい",
        "explanation": "Menanyakan urutan teratas (paling favorit) menggunakan 一番 (ichiban)."
    },

    # g_n5_13: 〜とき (~toki)
    {
        "id": "q_g_n5_13_1",
        "module": "GRAMMAR",
        "targetItemId": "g_n5_13",
        "category": "Saat & Waktu",
        "jlptLevel": 5,
        "questionJa": "困った [ _____ ] 、いつでも私に相談してくださいね。",
        "questionKana": "こまった [ _____ ] 、いつでもわたしにそうだんしてくださいね。",
        "translationId": "Saat kamu merasa kesulitan, konsultasikan kapan saja ke saya ya.",
        "correctAnswer": "とき",
        "options": "とき, あいだ, まで, から",
        "explanation": "Menyatakan momen atau waktu ketika suatu kondisi terjadi menggunakan とき (toki)."
    },
    {
        "id": "q_g_n5_13_2",
        "module": "GRAMMAR",
        "targetItemId": "g_n5_13",
        "category": "Saat & Waktu",
        "jlptLevel": 5,
        "questionJa": "道を渡る [ _____ ] 、車によく気をつけてください。",
        "questionKana": "みちをわたる [ _____ ] 、くるまによくきをつけてください。",
        "translationId": "Ketika menyeberang jalan, berhati-hatilah terhadap kendaraan.",
        "correctAnswer": "とき",
        "options": "とき, あいだ, まで, から",
        "explanation": "Kata kerja bentuk kamus + とき menandai momen aksi menyeberang jalan."
    },
    {
        "id": "q_g_n5_13_3",
        "module": "GRAMMAR",
        "targetItemId": "g_n5_13",
        "category": "Saat & Waktu",
        "jlptLevel": 5,
        "questionJa": "子供の [ _____ ] 、よくこの川で泳ぎました。",
        "questionKana": "こどもの [ _____ ] 、よくこのかわでおよぎました。",
        "translationId": "Saat masa kanak-kanak, saya sering berenang di sungai ini.",
        "correctAnswer": "とき",
        "options": "とき, あいだ, から, まで",
        "explanation": "Kata benda + のとき menyatakan waktu pada masa lampau (子供のとき)."
    }
]
