# -*- coding: utf-8 -*-
"""
Bank Soal Tata Bahasa JLPT N4 (123 Soal: 41 Pola x 3 Variasi Kontekstual)
Mencakup bentuk potensial, permohonan, kewajiban, maksud, pengandaian, perlakuan (agete/kurete/morau), dugaan, dan persiapan.
"""

GRAMMAR_N4_QUESTIONS = [
    # g_n4_01: 〜てほしい (~te hoshii)
    {
        "id": "q_g_n4_01_1", "module": "GRAMMAR", "targetItemId": "g_n4_01",
        "category": "Lagi Pengen & Mau Minta Tolong", "jlptLevel": 4,
        "questionJa": "先生にこの作文を [ _____ ] ほしいです。",
        "questionKana": "せんせいにこのさくぶんを [ _____ ] ほしいです。",
        "translationId": "Saya ingin guru memeriksa karangan ini untuk saya.",
        "correctAnswer": "直して", "options": "直して, 直す, 直した, 直さない",
        "explanation": "Pola mengharapkan aksi orang lain memakai bentuk -Te + ほしい (直してほしい)."
    },
    {
        "id": "q_g_n4_01_2", "module": "GRAMMAR", "targetItemId": "g_n4_01",
        "category": "Lagi Pengen & Mau Minta Tolong", "jlptLevel": 4,
        "questionJa": "もっと早く [ _____ ] ほしかった。",
        "questionKana": "もっとはやく [ _____ ] ほしかった。",
        "translationId": "Saya tadinya ingin kamu datang lebih cepat.",
        "correctAnswer": "来て", "options": "来て, 来る, 来た, こない",
        "explanation": "Bentuk harapan lampau kepada orang lain (来てほしかった)."
    },
    {
        "id": "q_g_n4_01_3", "module": "GRAMMAR", "targetItemId": "g_n4_01",
        "category": "Lagi Pengen & Mau Minta Tolong", "jlptLevel": 4,
        "questionJa": "あなたに本当のことを [ _____ ] ほしい。",
        "questionKana": "あなたにほんとうのことを [ _____ ] ほしい。",
        "translationId": "Saya ingin kamu menceritakan hal yang sebenarnya.",
        "correctAnswer": "話して", "options": "話して, 話す, 話した, 話さない",
        "explanation": "Harapan agar lawan bicara berbicara jujur (話してほしい)."
    },

    # g_n4_02: 〜可能形 (Bentuk Potensial)
    {
        "id": "q_g_n4_02_1", "module": "GRAMMAR", "targetItemId": "g_n4_02",
        "category": "Bisa Apa Aja Nih? (Kemampuan)", "jlptLevel": 4,
        "questionJa": "あなたは刺身が [ _____ ] か。",
        "questionKana": "あなたはさしみが [ _____ ] か。",
        "translationId": "Apakah kamu bisa makan sashimi?",
        "correctAnswer": "食べられます", "options": "食べられます, 食べます, 食べたいです, 食べました",
        "explanation": "Kata kerja Grup 2 (食べる) bentuk potensialnya adalah 食べられる (食べられます)."
    },
    {
        "id": "q_g_n4_02_2", "module": "GRAMMAR", "targetItemId": "g_n4_02",
        "category": "Bisa Apa Aja Nih? (Kemampuan)", "jlptLevel": 4,
        "questionJa": "漢字がたくさん [ _____ ] ようになりたいです。",
        "questionKana": "かんじがたくさん [ _____ ] ようになりたいです。",
        "translationId": "Saya ingin bisa membaca banyak kanji.",
        "correctAnswer": "読める", "options": "読める, 読む, 読んだ, 読めない",
        "explanation": "Kata kerja Grup 1 (読む) bentuk potensialnya adalah 読める."
    },
    {
        "id": "q_g_n4_02_3", "module": "GRAMMAR", "targetItemId": "g_n4_02",
        "category": "Bisa Apa Aja Nih? (Kemampuan)", "jlptLevel": 4,
        "questionJa": "一人で病院へ [ _____ ] か。",
        "questionKana": "ひとりでびょういんへ [ _____ ] か。",
        "translationId": "Apakah kamu bisa pergi ke rumah sakit sendirian?",
        "correctAnswer": "行けます", "options": "行けます, 行きます, 行きたいです, 行きました",
        "explanation": "Bentuk potensial dari 行く adalah 行ける (行けます)."
    },

    # g_n4_03: 〜が見える / 聞こえる
    {
        "id": "q_g_n4_03_1", "module": "GRAMMAR", "targetItemId": "g_n4_03",
        "category": "Bisa Apa Aja Nih? (Kemampuan)", "jlptLevel": 4,
        "questionJa": "部屋の窓から富士山が [ _____ ] ます。",
        "questionKana": "へやのまどからふじさんが [ _____ ] ます。",
        "translationId": "Dari jendela kamar Gunung Fuji kelihatan secara alami.",
        "correctAnswer": "見え", "options": "見え, 見られ, 見, 見せ",
        "explanation": "Kelihatan spontan tanpa usaha sadar memakai が見える (見えます)."
    },
    {
        "id": "q_g_n4_03_2", "module": "GRAMMAR", "targetItemId": "g_n4_03",
        "category": "Bisa Apa Aja Nih? (Kemampuan)", "jlptLevel": 4,
        "questionJa": "隣の部屋からピアノの音が [ _____ ] ます。",
        "questionKana": "となりのへやからピアノのおとが [ _____ ] ます。",
        "translationId": "Dari kamar sebelah terdengar suara alunan piano.",
        "correctAnswer": "聞こえ", "options": "聞こえ, 聞け, 聞き, 聞かせ",
        "explanation": "Terdengar spontan masuk ke telinga memakai が聞こえる (聞こえます)."
    },
    {
        "id": "q_g_n4_03_3", "module": "GRAMMAR", "targetItemId": "g_n4_03",
        "category": "Bisa Apa Aja Nih? (Kemampuan)", "jlptLevel": 4,
        "questionJa": "遠くで花火の音が [ _____ ] ますね。",
        "questionKana": "とおくではなびのおとが [ _____ ] ますね。",
        "translationId": "Di kejauhan terdengar suara kembang api ya.",
        "correctAnswer": "聞こえ", "options": "聞こえ, 聞け, 聞き, 見え",
        "explanation": "Suara kembang api terdengar spontan (聞こえます)."
    },

    # g_n4_04: 〜てはいけない (~te wa ikenai)
    {
        "id": "q_g_n4_04_1", "module": "GRAMMAR", "targetItemId": "g_n4_04",
        "category": "Boleh Nggak Ya? (Izin & Larangan)", "jlptLevel": 4,
        "questionJa": "宿題が終わっていないから、遊ん [ _____ ] いけないよ。",
        "questionKana": "しゅくだいがおわっていないから、あそん [ _____ ] いけないよ。",
        "translationId": "Karena PR-mu belum selesai, tidak boleh bermain ya.",
        "correctAnswer": "では", "options": "では, でも, だら, から",
        "explanation": "Bentuk larangan kasual dari kata kerja berakhiran -De (遊ぶ -> 遊んで + は -> 遊んでは)."
    },
    {
        "id": "q_g_n4_04_2", "module": "GRAMMAR", "targetItemId": "g_n4_04",
        "category": "Boleh Nggak Ya? (Izin & Larangan)", "jlptLevel": 4,
        "questionJa": "秘密を誰にも言っ [ _____ ] いけない。",
        "questionKana": "ひみつをだれにもいっ [ _____ ] いけない。",
        "translationId": "Tidak boleh membocorkan rahasia ini kepada siapa pun.",
        "correctAnswer": "ては", "options": "ては, ても, たら, から",
        "explanation": "Larangan membocorkan rahasia (言ってはいけない)."
    },
    {
        "id": "q_g_n4_04_3", "module": "GRAMMAR", "targetItemId": "g_n4_04",
        "category": "Boleh Nggak Ya? (Izin & Larangan)", "jlptLevel": 4,
        "questionJa": "赤信号を渡っ [ _____ ] いけません。",
        "questionKana": "あかしんごうをわたっ [ _____ ] いけません。",
        "translationId": "Tidak boleh menyeberang saat lampu merah.",
        "correctAnswer": "ては", "options": "ては, ても, たら, から",
        "explanation": "Larangan melanggar rambu lalu lintas (渡ってはいけません)."
    },

    # g_n4_05: 〜なければならない (~nakereba naranai)
    {
        "id": "q_g_n4_05_1", "module": "GRAMMAR", "targetItemId": "g_n4_05",
        "category": "Harus & Nggak Harus (Kewajiban)", "jlptLevel": 4,
        "questionJa": "熱がありますから、病院へ [ _____ ] なりません。",
        "questionKana": "ねつがありますから、びょういんへ [ _____ ] なりません。",
        "translationId": "Karena demam, saya harus pergi ke rumah sakit.",
        "correctAnswer": "行かなければ", "options": "行かなければ, 行っても, 行かないで, 行ったら",
        "explanation": "Kewajiban formal menggunakan bentuk -Nai (hilangkan i) + ければならない (行かなければならない)."
    },
    {
        "id": "q_g_n4_05_2", "module": "GRAMMAR", "targetItemId": "g_n4_05",
        "category": "Harus & Nggak Harus (Kewajiban)", "jlptLevel": 4,
        "questionJa": "明日までにレポートを [ _____ ] なりません。",
        "questionKana": "あしたまでにレポートを [ _____ ] なりません。",
        "translationId": "Saya harus mengumpulkan laporan paling lambat besok.",
        "correctAnswer": "出さなければ", "options": "出さなければ, 出しても, 出さないで, 出したら",
        "explanation": "Kewajiban mengumpulkan tugas (出さなければなりません)."
    },
    {
        "id": "q_g_n4_05_3", "module": "GRAMMAR", "targetItemId": "g_n4_05",
        "category": "Harus & Nggak Harus (Kewajiban)", "jlptLevel": 4,
        "questionJa": "毎日薬を [ _____ ] なりません。",
        "questionKana": "まいにちくすりを [ _____ ] なりません。",
        "translationId": "Setiap hari saya harus meminum obat.",
        "correctAnswer": "飲まなければ", "options": "飲まなければ, 飲んでも, 飲まないで, 飲んだら",
        "explanation": "Kewajiban meminum obat secara teratur (飲まなければなりません)."
    },

    # g_n4_06: 〜なくてもいい (~nakute mo ii)
    {
        "id": "q_g_n4_06_1", "module": "GRAMMAR", "targetItemId": "g_n4_06",
        "category": "Harus & Nggak Harus (Kewajiban)", "jlptLevel": 4,
        "questionJa": "急ぐ必要はありませんから、走ら [ _____ ] いいですよ。",
        "questionKana": "いそぐひつようはありませんから、はしら [ _____ ] いいですよ。",
        "translationId": "Karena tidak perlu terburu-buru, tidak lari pun tidak apa-apa.",
        "correctAnswer": "なくても", "options": "なくても, なければ, ないで, なくては",
        "explanation": "Menyatakan hal yang tidak wajib dilakukan memakai -Nai + くてもいい (走らなくてもいい)."
    },
    {
        "id": "q_g_n4_06_2", "module": "GRAMMAR", "targetItemId": "g_n4_06",
        "category": "Harus & Nggak Harus (Kewajiban)", "jlptLevel": 4,
        "questionJa": "明日は日曜日だから、早く [ _____ ] いい。",
        "questionKana": "あしたはにちようびだから、はやく [ _____ ] いい。",
        "translationId": "Karena besok hari Minggu, tidak bangun pagi-pagi pun tidak apa-apa.",
        "correctAnswer": "起きなくても", "options": "起きなくても, 起きなければ, 起きないで, 起きなくては",
        "explanation": "Tidak perlu bangun pagi (起きなくてもいい)."
    },
    {
        "id": "q_g_n4_06_3", "module": "GRAMMAR", "targetItemId": "g_n4_06",
        "category": "Harus & Nggak Harus (Kewajiban)", "jlptLevel": 4,
        "questionJa": "靴を [ _____ ] いいですよ。そのままでどうぞ。",
        "questionKana": "くつを [ _____ ] いいですよ。そのままでどうぞ。",
        "translationId": "Tidak perlu melepas sepatu kok. Silakan masuk begitu saja.",
        "correctAnswer": "脱がなくても", "options": "脱がなくても, 脱がなければ, 脱がないで, 脱がなくては",
        "explanation": "Tidak wajib melepas alas kaki (脱がなくてもいい)."
    },

    # g_n4_07: 〜なくちゃ / なきゃ (~nakucha / ~nakya)
    {
        "id": "q_g_n4_07_1", "module": "GRAMMAR", "targetItemId": "g_n4_07",
        "category": "Harus & Nggak Harus (Kewajiban)", "jlptLevel": 4,
        "questionJa": "明日テストがあるから、勉強 [ _____ ] ！",
        "questionKana": "あしたテストがあるから、べんきょう [ _____ ] ！",
        "translationId": "Karena besok ada ujian, wajib belajar nih!",
        "correctAnswer": "しなくちゃ", "options": "しなくちゃ, しても, しないで, したら",
        "explanation": "Bentuk percakapan kasual keharusan mendesak (しなくちゃ / しなきゃ)."
    },
    {
        "id": "q_g_n4_07_2", "module": "GRAMMAR", "targetItemId": "g_n4_07",
        "category": "Harus & Nggak Harus (Kewajiban)", "jlptLevel": 4,
        "questionJa": "もう終電の時間だ。早く [ _____ ] ！",
        "questionKana": "もうしゅうでんのじかんだ。はやく [ _____ ] ！",
        "translationId": "Sudah waktu kereta terakhir nih. Harus lekas balik!",
        "correctAnswer": "帰らなきゃ", "options": "帰らなきゃ, 帰っても, 帰らないで, 帰ったら",
        "explanation": "Bentuk kasual harus pulang (帰らなきゃ)."
    },
    {
        "id": "q_g_n4_07_3", "module": "GRAMMAR", "targetItemId": "g_n4_07",
        "category": "Harus & Nggak Harus (Kewajiban)", "jlptLevel": 4,
        "questionJa": "そろそろ行 [ _____ ] ならない時間だ。",
        "questionKana": "そろそろい [ _____ ] ならないじかんだ。",
        "translationId": "Sudah waktunya saya wajib berangkat nih.",
        "correctAnswer": "かなきゃ", "options": "かなきゃ, っても, かないで, ったら",
        "explanation": "Bentuk keharusan kasual (行かなきゃ)."
    },

    # g_n4_08: 〜つもり (~tsumori)
    {
        "id": "q_g_n4_08_1", "module": "GRAMMAR", "targetItemId": "g_n4_08",
        "category": "Yuk Barengan! (Ajakan & Rencana)", "jlptLevel": 4,
        "questionJa": "今年JLPT N4に [ _____ ] つもりです。",
        "questionKana": "ことしJLPT N4に [ _____ ] つもりです。",
        "translationId": "Tahun ini saya berniat untuk lulus JLPT N4.",
        "correctAnswer": "合格する", "options": "合格する, 合格して, 合格した, 合格しない",
        "explanation": "Menyatakan niat pribadi memakai kata kerja bentuk Kamus + つもりです (合格するつもり)."
    },
    {
        "id": "q_g_n4_08_2", "module": "GRAMMAR", "targetItemId": "g_n4_08",
        "category": "Yuk Barengan! (Ajakan & Rencana)", "jlptLevel": 4,
        "questionJa": "週末はどこにも [ _____ ] つもりです。",
        "questionKana": "しゅうまつはどこにも [ _____ ] つもりです。",
        "translationId": "Akhir pekan ini saya berniat tidak pergi ke mana-mana.",
        "correctAnswer": "行かない", "options": "行かない, 行く, 行った, 行って",
        "explanation": "Niat untuk tidak melakukan sesuatu memakai bentuk -Nai + つもりです (行かないつもり)."
    },
    {
        "id": "q_g_n4_08_3", "module": "GRAMMAR", "targetItemId": "g_n4_08",
        "category": "Yuk Barengan! (Ajakan & Rencana)", "jlptLevel": 4,
        "questionJa": "大学を卒業したら、日本で [ _____ ] つもりです。",
        "questionKana": "だいがくをそつぎょうしたら、にほんで [ _____ ] つもりです。",
        "translationId": "Setelah lulus kuliah, saya berniat bekerja di Jepang.",
        "correctAnswer": "働く", "options": "働く, 働いて, 働いた, 働かない",
        "explanation": "Niat bekerja di Jepang (働くつもりです)."
    },

    # g_n4_09: 〜予定 (~yotei)
    {
        "id": "q_g_n4_09_1", "module": "GRAMMAR", "targetItemId": "g_n4_09",
        "category": "Yuk Barengan! (Ajakan & Rencana)", "jlptLevel": 4,
        "questionJa": "来月新しい会社を [ _____ ] 予定です。",
        "questionKana": "らいげつあたらしいかいしゃを [ _____ ] よていです。",
        "translationId": "Bulan depan saya berencana mendirikan perusahaan baru.",
        "correctAnswer": "作る", "options": "作る, 作って, 作った, 作らない",
        "explanation": "Menyatakan agenda atau rencana terjadwal memakai Kamus + 予定です (作る予定)."
    },
    {
        "id": "q_g_n4_09_2", "module": "GRAMMAR", "targetItemId": "g_n4_09",
        "category": "Yuk Barengan! (Ajakan & Rencana)", "jlptLevel": 4,
        "questionJa": "飛行機は午後三時に [ _____ ] 予定です。",
        "questionKana": "ひこうきはごごさんじに [ _____ ] よていです。",
        "translationId": "Pesawat dijadwalkan tiba pada pukul tiga sore.",
        "correctAnswer": "到着する", "options": "到着する, 到着して, 到着した, 到着しない",
        "explanation": "Jadwal kedatangan pesawat terjadwal resmi (到着する予定)."
    },
    {
        "id": "q_g_n4_09_3", "module": "GRAMMAR", "targetItemId": "g_n4_09",
        "category": "Yuk Barengan! (Ajakan & Rencana)", "jlptLevel": 4,
        "questionJa": "明日は会議の [ _____ ] です。",
        "questionKana": "あしたはかいぎの [ _____ ] です。",
        "translationId": "Besok agendanya adalah rapat.",
        "correctAnswer": "予定", "options": "予定, つもり, はず, わけ",
        "explanation": "Kata benda + の予定 menyatakan jadwal acara resmi."
    },

    # g_n4_10: 〜ことになる (~koto ni naru)
    {
        "id": "q_g_n4_10_1", "module": "GRAMMAR", "targetItemId": "g_n4_10",
        "category": "Yuk Barengan! (Ajakan & Rencana)", "jlptLevel": 4,
        "questionJa": "来週の月曜日に出張 [ _____ ] になりました。",
        "questionKana": "らいしゅうのげつようびにしゅっちょう [ _____ ] になりました。",
        "translationId": "Telah diputuskan bahwa hari Senin depan saya dinas luar kota.",
        "correctAnswer": "する事", "options": "する事, して, した, しない",
        "explanation": "Keputusan pihak luar atau kesepakatan organisasi memakai Kamus + ことになる."
    },
    {
        "id": "q_g_n4_10_2", "module": "GRAMMAR", "targetItemId": "g_n4_10",
        "category": "Yuk Barengan! (Ajakan & Rencana)", "jlptLevel": 4,
        "questionJa": "来月から大阪支社へ転勤する [ _____ ] になりました。",
        "questionKana": "らいげつからおおさかししゃへてんきんする [ _____ ] になりました。",
        "translationId": "Diputuskan mulai bulan depan saya dipindahtugaskan ke kantor cabang Osaka.",
        "correctAnswer": "こと", "options": "こと, もの, わけ, はず",
        "explanation": "Keputusan mutasi kantor memakai ことになる."
    },
    {
        "id": "q_g_n4_10_3", "module": "GRAMMAR", "targetItemId": "g_n4_10",
        "category": "Yuk Barengan! (Ajakan & Rencana)", "jlptLevel": 4,
        "questionJa": "法律で、二十歳未満はお酒を飲んではいけない [ _____ ] になっています。",
        "questionKana": "ほうりつで、はたちみまんはおさけをのんではいけない [ _____ ] になっています。",
        "translationId": "Berdasarkan hukum, telah ditetapkan aturan bahwa usia di bawah 20 tahun tidak boleh minum alkohol.",
        "correctAnswer": "こと", "options": "こと, もの, わけ, はず",
        "explanation": "Peraturan atau ketetapan umum yang berlaku memakai ことになっている."
    },

    # g_n4_11: 〜ことにする (~koto ni suru)
    {
        "id": "q_g_n4_11_1", "module": "GRAMMAR", "targetItemId": "g_n4_11",
        "category": "Yuk Barengan! (Ajakan & Rencana)", "jlptLevel": 4,
        "questionJa": "毎晩遅くまで夜更かし [ _____ ] ことにしました。",
        "questionKana": "まいばんおそくまでよふかし [ _____ ] ことにしました。",
        "translationId": "Saya memutuskan untuk tidak begadang larut malam setiap hari.",
        "correctAnswer": "しない", "options": "しない, する, して, した",
        "explanation": "Keputusan pribadi untuk tidak melakukan sesuatu memakai bentuk -Nai + ことにする."
    },
    {
        "id": "q_g_n4_11_2", "module": "GRAMMAR", "targetItemId": "g_n4_11",
        "category": "Yuk Barengan! (Ajakan & Rencana)", "jlptLevel": 4,
        "questionJa": "健康のために、毎日野菜をたくさん食べる [ _____ ] にしました。",
        "questionKana": "けんこうのために、まいにちやさいをたくさんたべる [ _____ ] にしました。",
        "translationId": "Demi kesehatan, saya memutuskan untuk makan banyak sayur setiap hari.",
        "correctAnswer": "こと", "options": "こと, もの, わけ, はず",
        "explanation": "Keputusan tekad pribadi sadar memakai ことにする."
    },
    {
        "id": "q_g_n4_11_3", "module": "GRAMMAR", "targetItemId": "g_n4_11",
        "category": "Yuk Barengan! (Ajakan & Rencana)", "jlptLevel": 4,
        "questionJa": "夏休みはどこにも行かずに家で休む [ _____ ] にします。",
        "questionKana": "なつやすみはどこにもいかずにいえでやすむ [ _____ ] にします。",
        "translationId": "Liburan musim panas saya putuskan beristirahat di rumah saja tanpa pergi ke mana-mana.",
        "correctAnswer": "こと", "options": "こと, もの, わけ, はず",
        "explanation": "Keputusan beristirahat di rumah (休むことにする)."
    },

    # g_n4_12: 〜のに (~noni)
    {
        "id": "q_g_n4_12_1", "module": "GRAMMAR", "targetItemId": "g_n4_12",
        "category": "Gara-Gara & Berkat (Sebab Akibat)", "jlptLevel": 4,
        "questionJa": "あんなに練習した [ _____ ] 、試合に負けてしまいました。",
        "questionKana": "あんなにれんしゅうした [ _____ ] 、しあいにまけてしまいました。",
        "translationId": "Padahal sudah berlatih sekeras itu, tapi tetap saja kalah bertanding.",
        "correctAnswer": "のに", "options": "のに, ので, から, たら",
        "explanation": "Menyatakan kekecewaan/kontras berlawanan dengan ekspektasi memakai のに."
    },
    {
        "id": "q_g_n4_12_2", "module": "GRAMMAR", "targetItemId": "g_n4_12",
        "category": "Gara-Gara & Berkat (Sebab Akibat)", "jlptLevel": 4,
        "questionJa": "薬を飲んだ [ _____ ] 、頭痛が治りません。",
        "questionKana": "くすりをのんだ [ _____ ] 、ずつうがなおりません。",
        "translationId": "Padahal sudah minum obat, sakit kepala saya belum sembuh.",
        "correctAnswer": "のに", "options": "のに, ので, から, なら",
        "explanation": "Pertentangan kenyataan dengan harapan obat (飲んだのに)."
    },
    {
        "id": "q_g_n4_12_3", "module": "GRAMMAR", "targetItemId": "g_n4_12",
        "category": "Gara-Gara & Berkat (Sebab Akibat)", "jlptLevel": 4,
        "questionJa": "天気がいい [ _____ ] 、彼は外に出ようとしません。",
        "questionKana": "てんきがいい [ _____ ] 、かれはそとにでようとしません。",
        "translationId": "Padahal cuacanya bagus, dia tidak mau keluar rumah.",
        "correctAnswer": "のに", "options": "のに, ので, から, けど",
        "explanation": "Keheranan terhadap sikap orang lain yang berlawanan situasi (いいのに)."
    },

    # g_n4_13: 〜ために (~tameni)
    {
        "id": "q_g_n4_13_1", "module": "GRAMMAR", "targetItemId": "g_n4_13",
        "category": "Gara-Gara & Berkat (Sebab Akibat)", "jlptLevel": 4,
        "questionJa": "家族の将来の [ _____ ] 、一生懸命働いています。",
        "questionKana": "かぞくのしょうらいの [ _____ ] 、いっしょうけんめいはたらいています。",
        "translationId": "Demi masa depan keluarga, saya bekerja sekuat tenaga.",
        "correctAnswer": "ため", "options": "ため, わけ, はず, こと",
        "explanation": "Kata benda + のために menyatakan tujuan atau demi kemaslahatan (将来のために)."
    },
    {
        "id": "q_g_n4_13_2", "module": "GRAMMAR", "targetItemId": "g_n4_13",
        "category": "Gara-Gara & Berkat (Sebab Akibat)", "jlptLevel": 4,
        "questionJa": "家を [ _____ ] ために、毎月貯金をしています。",
        "questionKana": "いえを [ _____ ] ために、まいつきちょきんをしています。",
        "translationId": "Demi membeli rumah, saya menabung setiap bulan.",
        "correctAnswer": "買う", "options": "買う, 買って, 買った, 買わない",
        "explanation": "Tujuan aksi sadar memakai kata kerja bentuk Kamus + ために (買うために)."
    },
    {
        "id": "q_g_n4_13_3", "module": "GRAMMAR", "targetItemId": "g_n4_13",
        "category": "Gara-Gara & Berkat (Sebab Akibat)", "jlptLevel": 4,
        "questionJa": "大雨の [ _____ ] に、電車が遅れました。",
        "questionKana": "おおあめの [ _____ ] に、でんしゃがおくれました。",
        "translationId": "Gara-gara hujan lebat, kereta mengalami keterlambatan.",
        "correctAnswer": "ため", "options": "ため, わけ, はず, こと",
        "explanation": "Menyatakan sebab fenomena alam objektif (大雨のために)."
    },

    # g_n4_14: 〜たら (~tara)
    {
        "id": "q_g_n4_14_1", "module": "GRAMMAR", "targetItemId": "g_n4_14",
        "category": "Kalau-Kalau & Andaikan (Kondisional)", "jlptLevel": 4,
        "questionJa": "駅に着い [ _____ ] 、電話で知らせてくださいね。",
        "questionKana": "えきにつき [ _____ ] 、でんわでしらせてくださいね。",
        "translationId": "Kalau sudah sampai di stasiun, tolong kabari lewat telepon ya.",
        "correctAnswer": "たら", "options": "たら, ても, なら, から",
        "explanation": "Pengandaian urutan waktu 'setelah... baru...' memakai bentuk -Ta + ら (着いたら)."
    },
    {
        "id": "q_g_n4_14_2", "module": "GRAMMAR", "targetItemId": "g_n4_14",
        "category": "Kalau-Kalau & Andaikan (Kondisional)", "jlptLevel": 4,
        "questionJa": "明日雨が降っ [ _____ ] 、ピクニックは中止です。",
        "questionKana": "あしたあめがふっ [ _____ ] 、ピクニックはちゅうしです。",
        "translationId": "Kalau besok turun hujan, piknik dibatalkan.",
        "correctAnswer": "たら", "options": "たら, ても, なら, から",
        "explanation": "Pengandaian kondisi masa depan (降ったら)."
    },
    {
        "id": "q_g_n4_14_3", "module": "GRAMMAR", "targetItemId": "g_n4_14",
        "category": "Kalau-Kalau & Andaikan (Kondisional)", "jlptLevel": 4,
        "questionJa": "日本へ行っ [ _____ ] 、温泉に入りたいです。",
        "questionKana": "にほんへいっ [ _____ ] 、おんせんにはいりたいです。",
        "translationId": "Kalau pergi ke Jepang, saya ingin berendam di onsen.",
        "correctAnswer": "たら", "options": "たら, ても, なら, から",
        "explanation": "Kondisi temporal setelah sampai di Jepang (行ったら)."
    },

    # g_n4_15: 〜ば (~ba)
    {
        "id": "q_g_n4_15_1", "module": "GRAMMAR", "targetItemId": "g_n4_15",
        "category": "Kalau-Kalau & Andaikan (Kondisional)", "jlptLevel": 4,
        "questionJa": "この薬を飲め [ _____ ] 、熱は必ず下がります。",
        "questionKana": "このくすりをのめ [ _____ ] 、ねつはかならずさがります。",
        "translationId": "Kalau kamu meminum obat ini, demamnya pasti akan turun.",
        "correctAnswer": "ば", "options": "ば, たら, なら, と",
        "explanation": "Kondisional logis kata kerja bentuk e-column + ば (飲めば)."
    },
    {
        "id": "q_g_n4_15_2", "module": "GRAMMAR", "targetItemId": "g_n4_15",
        "category": "Kalau-Kalau & Andaikan (Kondisional)", "jlptLevel": 4,
        "questionJa": "安けれ [ _____ ] 、たくさん買いたいです。",
        "questionKana": "やすけれ [ _____ ] 、たくさんかいたいです。",
        "translationId": "Kalau harganya murah, saya ingin beli banyak.",
        "correctAnswer": "ば", "options": "ば, たら, なら, と",
        "explanation": "Kondisional kata sifat-I: buang i + ければ (安ければ)."
    },
    {
        "id": "q_g_n4_15_3", "module": "GRAMMAR", "targetItemId": "g_n4_15",
        "category": "Kalau-Kalau & Andaikan (Kondisional)", "jlptLevel": 4,
        "questionJa": "天気がよけれ [ _____ ] 、富士山が見えます。",
        "questionKana": "てんきがよけれ [ _____ ] 、ふじさんがみえます。",
        "translationId": "Kalau cuacanya cerah bagus, Gunung Fuji akan kelihatan.",
        "correctAnswer": "ば", "options": "ば, たら, なら, と",
        "explanation": "Kata sifat いい menjadi よければ."
    },

    # g_n4_16: 〜なら (~nara)
    {
        "id": "q_g_n4_16_1", "module": "GRAMMAR", "targetItemId": "g_n4_16",
        "category": "Kalau-Kalau & Andaikan (Kondisional)", "jlptLevel": 4,
        "questionJa": "パソコンを買う [ _____ ] 、秋葉原へ行くのが一番です。",
        "questionKana": "パソコンをかう [ _____ ] 、あきはばらへいくのがいちばんです。",
        "translationId": "Kalau mau membeli komputer, pergi ke Akihabara adalah pilihan terbaik.",
        "correctAnswer": "なら", "options": "なら, たら, ば, と",
        "explanation": "Memberikan saran kontekstual berdasarkan topik yang diangkat pembicara memakai なら."
    },
    {
        "id": "q_g_n4_16_2", "module": "GRAMMAR", "targetItemId": "g_n4_16",
        "category": "Kalau-Kalau & Andaikan (Kondisional)", "jlptLevel": 4,
        "questionJa": "日本料理 [ _____ ] 、寿司が一番好きです。",
        "questionKana": "にほんりょうり [ _____ ] 、すしがいちばんすきです。",
        "translationId": "Kalau soal masakan Jepang, saya paling suka sushi.",
        "correctAnswer": "なら", "options": "なら, たら, ば, と",
        "explanation": "Mengangkat topik pembicaraan spesifik memakai kata benda + なら."
    },
    {
        "id": "q_g_n4_16_3", "module": "GRAMMAR", "targetItemId": "g_n4_16",
        "category": "Kalau-Kalau & Andaikan (Kondisional)", "jlptLevel": 4,
        "questionJa": "明日暇 [ _____ ] 、映画を見に行きませんか。",
        "questionKana": "あしたひま [ _____ ] 、えいがをみにいきませんか。",
        "translationId": "Kalau besok kamu ada waktu luang, maukah pergi nonton film?",
        "correctAnswer": "なら", "options": "なら, たら, ば, と",
        "explanation": "Kata sifat-Na + なら untuk mengajukan ajakan kondisional."
    },

    # g_n4_17: 〜と (~to - Kondisional)
    {
        "id": "q_g_n4_17_1", "module": "GRAMMAR", "targetItemId": "g_n4_17",
        "category": "Kalau-Kalau & Andaikan (Kondisional)", "jlptLevel": 4,
        "questionJa": "春が来る [ _____ ] 、桜の花が咲きます。",
        "questionKana": "はるがくる [ _____ ] 、さくらのはながさきます。",
        "translationId": "Ketika musim semi tiba, bunga-bunga sakura bermekaran.",
        "correctAnswer": "と", "options": "と, たら, ば, なら",
        "explanation": "Kondisional pasti alami / keniscayaan memakai kata kerja bentuk Kamus + と."
    },
    {
        "id": "q_g_n4_17_2", "module": "GRAMMAR", "targetItemId": "g_n4_17",
        "category": "Kalau-Kalau & Andaikan (Kondisional)", "jlptLevel": 4,
        "questionJa": "このボタンを押す [ _____ ] 、お釣りが出ます。",
        "questionKana": "このボタンをおす [ _____ ] 、おつりがでます。",
        "translationId": "Begitu tombol ini ditekan, uang kembalian akan keluar otomatis.",
        "correctAnswer": "と", "options": "と, たら, ば, なら",
        "explanation": "Hubungan sebab akibat mekanis otomatis pada mesin memakai と."
    },
    {
        "id": "q_g_n4_17_3", "module": "GRAMMAR", "targetItemId": "g_n4_17",
        "category": "Kalau-Kalau & Andaikan (Kondisional)", "jlptLevel": 4,
        "questionJa": "まっすぐ行く [ _____ ] 、右側に銀行があります。",
        "questionKana": "まっすぐいく [ _____ ] 、みぎがわにぎんこうがあります。",
        "translationId": "Begitu jalan lurus terus, di sebelah kanan ada bank.",
        "correctAnswer": "と", "options": "と, たら, ば, なら",
        "explanation": "Petunjuk arah jalan yang pasti terlihat memakai と."
    },

    # g_n4_18: 〜ても (~te mo)
    {
        "id": "q_g_n4_18_1", "module": "GRAMMAR", "targetItemId": "g_n4_18",
        "category": "Kalau-Kalau & Andaikan (Kondisional)", "jlptLevel": 4,
        "questionJa": "何回失敗し [ _____ ] 、絶対に諦めません。",
        "questionKana": "なんかいしっぱいし [ _____ ] 、ぜったいにあきらめません。",
        "translationId": "Berapa kali pun gagal, saya sama sekali tidak akan menyerah.",
        "correctAnswer": "ても", "options": "ても, たら, ば, なら",
        "explanation": "Pengandaian pertentangan 'meskipun / berapa kali pun' memakai bentuk -Te + も (失敗しても)."
    },
    {
        "id": "q_g_n4_18_2", "module": "GRAMMAR", "targetItemId": "g_n4_18",
        "category": "Kalau-Kalau & Andaikan (Kondisional)", "jlptLevel": 4,
        "questionJa": "雨が降っ [ _____ ] 、試合は行われます。",
        "questionKana": "あめがふっ [ _____ ] 、しあいはつづけられます。",
        "translationId": "Meskipun hujan turun, pertandingan tetap dilangsungkan.",
        "correctAnswer": "ても", "options": "ても, たら, ば, なら",
        "explanation": "Meskipun hujan (降っても)."
    },
    {
        "id": "q_g_n4_18_3", "module": "GRAMMAR", "targetItemId": "g_n4_18",
        "category": "Kalau-Kalau & Andaikan (Kondisional)", "jlptLevel": 4,
        "questionJa": "高く [ _____ ] 、必要なものは買います。",
        "questionKana": "たかく [ _____ ] 、ひつようなものはかいます。",
        "translationId": "Meskipun mahal, barang yang penting tetap saya beli.",
        "correctAnswer": "ても", "options": "ても, たら, ば, なら",
        "explanation": "Kata sifat-I bentuk pertentangan: 高くても (meskipun mahal)."
    },

    # g_n4_19: 〜たことがある (~ta koto ga aru)
    {
        "id": "q_g_n4_19_1", "module": "GRAMMAR", "targetItemId": "g_n4_19",
        "category": "Sudah Pernah Belum? (Pengalaman)", "jlptLevel": 4,
        "questionJa": "日本のアニメを映画館で見 [ _____ ] ことがあります。",
        "questionKana": "にほんのアニメをえいがかんでみ [ _____ ] ことがあります。",
        "translationId": "Saya pernah menonton anime Jepang langsung di bioskop.",
        "correctAnswer": "た", "options": "た, る, て, ない",
        "explanation": "Menyatakan pengalaman lampau memakai kata kerja bentuk -Ta + ことがある (見たことがある)."
    },
    {
        "id": "q_g_n4_19_2", "module": "GRAMMAR", "targetItemId": "g_n4_19",
        "category": "Sudah Pernah Belum? (Pengalaman)", "jlptLevel": 4,
        "questionJa": "富士山に登っ [ _____ ] ことがありますか。",
        "questionKana": "ふじさんにのぼっ [ _____ ] ことがありますか。",
        "translationId": "Apakah kamu pernah mendaki Gunung Fuji?",
        "correctAnswer": "た", "options": "た, る, て, ない",
        "explanation": "Menanyakan pengalaman mendaki (登ったことがありますか)."
    },
    {
        "id": "q_g_n4_19_3", "module": "GRAMMAR", "targetItemId": "g_n4_19",
        "category": "Sudah Pernah Belum? (Pengalaman)", "jlptLevel": 4,
        "questionJa": "一度も寿司を食べ [ _____ ] ことがありません。",
        "questionKana": "いちどもすしをたべ [ _____ ] ことがありません。",
        "translationId": "Sekali pun saya belum pernah makan sushi.",
        "correctAnswer": "た", "options": "た, る, て, ない",
        "explanation": "Menyatakan belum pernah makan (食べたことがない)."
    },

    # g_n4_20: 〜たり〜たりする (~tari ~tari suru)
    {
        "id": "q_g_n4_20_1", "module": "GRAMMAR", "targetItemId": "g_n4_20",
        "category": "Sudah Pernah Belum? (Pengalaman)", "jlptLevel": 4,
        "questionJa": "週末は買い物をし [ _____ ] 友達と遊んだりしました。",
        "questionKana": "しゅうまつはかいものをし [ _____ ] ともだちとあそんだりしました。",
        "translationId": "Saat akhir pekan saya berbelanja, bermain dengan teman, dan sebagainya.",
        "correctAnswer": "たり", "options": "たり, て, たら, ながら",
        "explanation": "Menyebutkan contoh aktivitas perwakilan acak memakai bentuk -Tari (買い物をしたり)."
    },
    {
        "id": "q_g_n4_20_2", "module": "GRAMMAR", "targetItemId": "g_n4_20",
        "category": "Sudah Pernah Belum? (Pengalaman)", "jlptLevel": 4,
        "questionJa": "休みの日は本を読ん [ _____ ] 映画を見たりして過ごします。",
        "questionKana": "やすみのひはほんをよん [ _____ ] えいがをみたりしてすごします。",
        "translationId": "Pada hari libur saya menghabiskan waktu dengan membaca buku, menonton film, dan semacamnya.",
        "correctAnswer": "だり", "options": "だり, で, だら, ながら",
        "explanation": "Bentuk -Dari untuk kata kerja berakhiran -Nde (読んだり)."
    },
    {
        "id": "q_g_n4_20_3", "module": "GRAMMAR", "targetItemId": "g_n4_20",
        "category": "Sudah Pernah Belum? (Pengalaman)", "jlptLevel": 4,
        "questionJa": "雨が降ったり止ん [ _____ ] しています。",
        "questionKana": "あめがふったりやん [ _____ ] しています。",
        "translationId": "Hujannya kadang turun kadang reda bergantian.",
        "correctAnswer": "だり", "options": "だり, で, だら, ながら",
        "explanation": "Menyatakan dua kondisi yang terjadi berulang bergantian (降ったり止んだり)."
    },

    # g_n4_21: 〜すぎる (~sugiru)
    {
        "id": "q_g_n4_21_1", "module": "GRAMMAR", "targetItemId": "g_n4_21",
        "category": "Banding-Bandingan (Komparasi)", "jlptLevel": 4,
        "questionJa": "このシャツは私には大き [ _____ ] ます。",
        "questionKana": "このシャツはわたしにはおおき [ _____ ] ます。",
        "translationId": "Kemeja ini rasanya terlalu besar untuk ukuran saya.",
        "correctAnswer": "すぎ", "options": "すぎ, そう, やすい, にくい",
        "explanation": "Menyatakan kondisi berlebihan memakai kata sifat buang i + すぎる (大きすぎる -> 大きすぎます)."
    },
    {
        "id": "q_g_n4_21_2", "module": "GRAMMAR", "targetItemId": "g_n4_21",
        "category": "Banding-Bandingan (Komparasi)", "jlptLevel": 4,
        "questionJa": "昨晩はお酒を飲み [ _____ ] て頭が痛いです。",
        "questionKana": "さくばんはなさけをのみ [ _____ ] てあたまがいたいです。",
        "translationId": "Tadi malam saya terlalu banyak minum alkohol sampai kepala pusing.",
        "correctAnswer": "すぎ", "options": "すぎ, そう, やすい, にくい",
        "explanation": "Aksi yang dilakukan berlebihan (飲みすぎて)."
    },
    {
        "id": "q_g_n4_21_3", "module": "GRAMMAR", "targetItemId": "g_n4_21",
        "category": "Banding-Bandingan (Komparasi)", "jlptLevel": 4,
        "questionJa": "この問題は複雑 [ _____ ] て分かりません。",
        "questionKana": "このもんだいはふくざつ [ _____ ] てわかりません。",
        "translationId": "Soal ini terlalu rumit sampai saya tidak paham.",
        "correctAnswer": "すぎ", "options": "すぎ, そう, やすい, にくい",
        "explanation": "Kata sifat-Na buang na + すぎて (複雑すぎて)."
    },

    # g_n4_22: 〜てあげる (~te ageru)
    {
        "id": "q_g_n4_22_1", "module": "GRAMMAR", "targetItemId": "g_n4_22",
        "category": "Kasih & Terima Kebaikan (Jujuhougen)", "jlptLevel": 4,
        "questionJa": "妹の宿題を手伝っ [ _____ ] ました。",
        "questionKana": "いもうとのしゅくだいをてつだっ [ _____ ] ました。",
        "translationId": "Saya dengan senang hati membantu adik mengerjakan PR-nya.",
        "correctAnswer": "てあげ", "options": "てあげ, てくれ, てもらい, ていただき",
        "explanation": "Melakukan kebaikan untuk orang lain/adik memakai bentuk -Te + あげる (手伝ってあげました)."
    },
    {
        "id": "q_g_n4_22_2", "module": "GRAMMAR", "targetItemId": "g_n4_22",
        "category": "Kasih & Terima Kebaikan (Jujuhougen)", "jlptLevel": 4,
        "questionJa": "道に迷っている外国人を案内し [ _____ ] ました。",
        "questionKana": "みちにまよっているがいこくじんをあんないし [ _____ ] ました。",
        "translationId": "Saya memandu orang asing yang tersesat jalan.",
        "correctAnswer": "てあげ", "options": "てあげ, てくれ, てもらい, ていただき",
        "explanation": "Memberikan kebaikan kepada orang lain (案内してあげました)."
    },
    {
        "id": "q_g_n4_22_3", "module": "GRAMMAR", "targetItemId": "g_n4_22",
        "category": "Kasih & Terima Kebaikan (Jujuhougen)", "jlptLevel": 4,
        "questionJa": "友達に傘を貸し [ _____ ] ました。",
        "questionKana": "ともだちにかさをかし [ _____ ] ました。",
        "translationId": "Saya meminjamkan payung untuk teman saya.",
        "correctAnswer": "てあげ", "options": "てあげ, てくれ, てもらい, てもらった",
        "explanation": "Meminjamkan payung kepada teman (貸してあげました)."
    },

    # g_n4_23: 〜てくれる (~te kureru)
    {
        "id": "q_g_n4_23_1", "module": "GRAMMAR", "targetItemId": "g_n4_23",
        "category": "Kasih & Terima Kebaikan (Jujuhougen)", "jlptLevel": 4,
        "questionJa": "誕生日に母が時計を買っ [ _____ ] ました。",
        "questionKana": "たんじょうびにははがとけいをかっ [ _____ ] ました。",
        "translationId": "Di hari ulang tahun saya, ibu membelikan jam tangan untuk saya.",
        "correctAnswer": "てくれ", "options": "てくれ, てあげ, てもらい, ていただき",
        "explanation": "Orang lain melakukan kebaikan yang ditujukan untuk pembicara memakai -Te + くれる (買ってくれました)."
    },
    {
        "id": "q_g_n4_23_2", "module": "GRAMMAR", "targetItemId": "g_n4_23",
        "category": "Kasih & Terima Kebaikan (Jujuhougen)", "jlptLevel": 4,
        "questionJa": "友達が駅まで車で送っ [ _____ ] ました。",
        "questionKana": "ともだちがえきまでくるまでおくっ [ _____ ] ました。",
        "translationId": "Teman mengantarkan saya sampai ke stasiun naik mobil.",
        "correctAnswer": "てくれ", "options": "てくれ, てあげ, てもらい, てもらった",
        "explanation": "Teman melakukan kebaikan mengantar kita (送ってくれました)."
    },
    {
        "id": "q_g_n4_23_3", "module": "GRAMMAR", "targetItemId": "g_n4_23",
        "category": "Kasih & Terima Kebaikan (Jujuhougen)", "jlptLevel": 4,
        "questionJa": "親切な人が荷物を持っ [ _____ ] ました。",
        "questionKana": "しんせつなひとがにもつをもっ [ _____ ] ました。",
        "translationId": "Orang yang ramah membawakan barang bawaan untuk saya.",
        "correctAnswer": "てくれ", "options": "てくれ, てあげ, てもらい, ていただき",
        "explanation": "Kebaikan orang ramah membawakan barang (持ってくれました)."
    },

    # g_n4_24: 〜てもらう (~te morau)
    {
        "id": "q_g_n4_24_1", "module": "GRAMMAR", "targetItemId": "g_n4_24",
        "category": "Kasih & Terima Kebaikan (Jujuhougen)", "jlptLevel": 4,
        "questionJa": "日本人の友達に漢字の読み方を教え [ _____ ] ました。",
        "questionKana": "にほんじんのともだちにかんじのよみかたをおしえ [ _____ ] ました。",
        "translationId": "Saya diajari cara membaca kanji oleh teman orang Jepang.",
        "correctAnswer": "てもらい", "options": "てもらい, てあげ, てくれ, ていただき",
        "explanation": "Menerima tindakan kebaikan dari orang lain (Partikel に + てもらう -> 教えてもらいました)."
    },
    {
        "id": "q_g_n4_24_2", "module": "GRAMMAR", "targetItemId": "g_n4_24",
        "category": "Kasih & Terima Kebaikan (Jujuhougen)", "jlptLevel": 4,
        "questionJa": "田中さんに写真を撮っ [ _____ ] ました。",
        "questionKana": "たなかさんにしゃしんをとっ [ _____ ] ました。",
        "translationId": "Saya difotokan oleh Tanaka-san (menerima bantuan pemotretan).",
        "correctAnswer": "てもらい", "options": "てもらい, てあげ, てくれ, ていただき",
        "explanation": "Difotokan oleh orang lain (撮ってもらいました)."
    },
    {
        "id": "q_g_n4_24_3", "module": "GRAMMAR", "targetItemId": "g_n4_24",
        "category": "Kasih & Terima Kebaikan (Jujuhougen)", "jlptLevel": 4,
        "questionJa": "先生に作文を直して [ _____ ] ました。",
        "questionKana": "せんせいにさくぶんをなおして [ _____ ] ました。",
        "translationId": "Saya dibantu koreksi karangan oleh guru.",
        "correctAnswer": "もらい", "options": "もらい, あげ, くれ, やり",
        "explanation": "Menerima koreksi karangan (直してもらいました)."
    },

    # g_n4_25: 〜ていただけませんか (~te itadakemasen ka)
    {
        "id": "q_g_n4_25_1", "module": "GRAMMAR", "targetItemId": "g_n4_25",
        "category": "Kasih & Terima Kebaikan (Jujuhougen)", "jlptLevel": 4,
        "questionJa": "この日本語のメールを確認し [ _____ ] ませんか。",
        "questionKana": "このにほんごのメールをかくにんし [ _____ ] ませんか。",
        "translationId": "Bisakah Anda tolong memeriksa email bahasa Jepang ini untuk saya?",
        "correctAnswer": "ていただけ", "options": "ていただけ, てくれ, てあげ, てもらい",
        "explanation": "Permohonan sangat sopan kepada atasan/senior memakai -Te + いただけませんか."
    },
    {
        "id": "q_g_n4_25_2", "module": "GRAMMAR", "targetItemId": "g_n4_25",
        "category": "Kasih & Terima Kebaikan (Jujuhougen)", "jlptLevel": 4,
        "questionJa": "駅への道を教え [ _____ ] ませんか。",
        "questionKana": "えきへのみちをおしえ [ _____ ] ませんか。",
        "translationId": "Sudikah Anda memberitahukan jalan menuju stasiun?",
        "correctAnswer": "ていただけ", "options": "ていただけ, てくれ, てあげ, てもらい",
        "explanation": "Menanyakan arah jalan secara hormat (教えていただけませんか)."
    },
    {
        "id": "q_g_n4_25_3", "module": "GRAMMAR", "targetItemId": "g_n4_25",
        "category": "Kasih & Terima Kebaikan (Jujuhougen)", "jlptLevel": 4,
        "questionJa": "もう一度説明し [ _____ ] ませんか。",
        "questionKana": "もういちどせつめいし [ _____ ] ませんか。",
        "translationId": "Bisakah Anda berkenan menjelaskan sekali lagi?",
        "correctAnswer": "ていただけ", "options": "ていただけ, てくれ, てあげ, てもらい",
        "explanation": "Meminta penjelasan ulang secara santun (説明していただけませんか)."
    },

    # g_n4_26: 〜そうだ (Tampaknya / Kelihatannya)
    {
        "id": "q_g_n4_26_1", "module": "GRAMMAR", "targetItemId": "g_n4_26",
        "category": "Dugaan, Tebakan & Katanya", "jlptLevel": 4,
        "questionJa": "荷物が重くて、袋が [ _____ ] そうです。",
        "questionKana": "にもつがおもくて、ふくろが [ _____ ] そうです。",
        "translationId": "Karena barang bawaannya berat, kantong belanjaannya kelihatan mau sobek.",
        "correctAnswer": "破れ", "options": "破れ, 破れる, 破れた, 破れない",
        "explanation": "Dugaan visual sesaat sebelum terjadi memakai Stem Masu-cut + そうだ (破れそうだ)."
    },
    {
        "id": "q_g_n4_26_2", "module": "GRAMMAR", "targetItemId": "g_n4_26",
        "category": "Dugaan, Tebakan & Katanya", "jlptLevel": 4,
        "questionJa": "このケーキはとても [ _____ ] そうですね。",
        "questionKana": "このケーキはとても [ _____ ] そうですね。",
        "translationId": "Kue ini kelihatannya sangat lezat ya.",
        "correctAnswer": "美味し", "options": "美味し, 美味しい, 美味しく, 美味しかった",
        "explanation": "Kata sifat-I buang i + そうだ (美味しそうだ)."
    },
    {
        "id": "q_g_n4_26_3", "module": "GRAMMAR", "targetItemId": "g_n4_26",
        "category": "Dugaan, Tebakan & Katanya", "jlptLevel": 4,
        "questionJa": "今にも雨が [ _____ ] そうな空ですね。",
        "questionKana": "いまにもあめが [ _____ ] そうなそらですね。",
        "translationId": "Langitnya kelihatan mendung seperti mau turun hujan setiap saat ya.",
        "correctAnswer": "降り", "options": "降り, 降る, 降った, 降らない",
        "explanation": "Kelihatan akan turun hujan (降りそう)."
    },

    # g_n4_27: 〜そうだ (Katanya / Kabarnya)
    {
        "id": "q_g_n4_27_1", "module": "GRAMMAR", "targetItemId": "g_n4_27",
        "category": "Dugaan, Tebakan & Katanya", "jlptLevel": 4,
        "questionJa": "テレビのニュースによると、桜がもう [ _____ ] そうです。",
        "questionKana": "テレビのニュースによると、さくらがもう [ _____ ] そうです。",
        "translationId": "Menurut berita di televisi, katanya bunga sakura sudah mekar.",
        "correctAnswer": "咲いた", "options": "咲いた, 咲き, 咲く, 咲いて",
        "explanation": "Kabar burung / kabar berita memakai bentuk biasa lampau + そうだ (咲いたそうだ)."
    },
    {
        "id": "q_g_n4_27_2", "module": "GRAMMAR", "targetItemId": "g_n4_27",
        "category": "Dugaan, Tebakan & Katanya", "jlptLevel": 4,
        "questionJa": "天気予報によると、明日は [ _____ ] そうです。",
        "questionKana": "てんきよほうによると、あしたは [ _____ ] そうです。",
        "translationId": "Menurut ramalan cuaca, kabarnya besok akan cerah.",
        "correctAnswer": "晴れる", "options": "晴れる, 晴れ, 晴れて, 晴れた",
        "explanation": "Kabar ramalan cuaca memakai bentuk kamus biasa + そうだ (晴れるそうだ)."
    },
    {
        "id": "q_g_n4_27_3", "module": "GRAMMAR", "targetItemId": "g_n4_27",
        "category": "Dugaan, Tebakan & Katanya", "jlptLevel": 4,
        "questionJa": "田中さんは来月結婚する [ _____ ] です。",
        "questionKana": "たなかさんはらいげつけっこんする [ _____ ] です。",
        "translationId": "Katanya Tanaka-san akan menikah bulan depan lho.",
        "correctAnswer": "そう", "options": "そう, よう, らしい, みたい",
        "explanation": "Menyampaikan desas-desus yang didengar memakai そうです."
    },

    # g_n4_28: 〜らしい (~rashii)
    {
        "id": "q_g_n4_28_1", "module": "GRAMMAR", "targetItemId": "g_n4_28",
        "category": "Dugaan, Tebakan & Katanya", "jlptLevel": 4,
        "questionJa": "先生の話によると、今年の試験はかなり簡単 [ _____ ] です。",
        "questionKana": "せんせいのはなしによると、ことしのしけんはかなりかんたん [ _____ ] です。",
        "translationId": "Menurut cerita dari guru, katanya ujian tahun ini cukup mudah.",
        "correctAnswer": "らしい", "options": "らしい, そう, よう, みたい",
        "explanation": "Kabar yang didengar dari sumber terpercaya memakai bentuk biasa + らしい."
    },
    {
        "id": "q_g_n4_28_2", "module": "GRAMMAR", "targetItemId": "g_n4_28",
        "category": "Dugaan, Tebakan & Katanya", "jlptLevel": 4,
        "questionJa": "あの二人は付き合っている [ _____ ] ですよ。",
        "questionKana": "あのふたりはつきあっている [ _____ ] ですよ。",
        "translationId": "Kelihatannya dua orang itu sedang berpacaran lho.",
        "correctAnswer": "らしい", "options": "らしい, そう, よう, みたい",
        "explanation": "Dugaan berdasarkan desas-desus perilaku (付き合っているらしい)."
    },
    {
        "id": "q_g_n4_28_3", "module": "GRAMMAR", "targetItemId": "g_n4_28",
        "category": "Dugaan, Tebakan & Katanya", "jlptLevel": 4,
        "questionJa": "彼は男 [ _____ ] 堂々としています。",
        "questionKana": "かれはおとこ [ _____ ] どうどうとしています。",
        "translationId": "Dia bersikap gagah jantan khas seorang lelaki sejati.",
        "correctAnswer": "らしく", "options": "らしく, そうに, ように, みたいに",
        "explanation": "Menunjukkan sifat tipikal yang semestinya (男らしく)."
    },

    # g_n4_29: 〜かもしれない (~kamoshirenai)
    {
        "id": "q_g_n4_29_1", "module": "GRAMMAR", "targetItemId": "g_n4_29",
        "category": "Dugaan, Tebakan & Katanya", "jlptLevel": 4,
        "questionJa": "明日の約束に、少し [ _____ ] かもしれません。",
        "questionKana": "あしたのやくそくに、すこし [ _____ ] かもしれません。",
        "translationId": "Mengenai janji besok, mungkin saja saya bisa sedikit terlambat.",
        "correctAnswer": "遅れる", "options": "遅れる, 遅れて, 遅れた, 遅れない",
        "explanation": "Dugaan kemungkinan probabilitas 50% memakai bentuk biasa + かもしれない (遅れるかもしれない)."
    },
    {
        "id": "q_g_n4_29_2", "module": "GRAMMAR", "targetItemId": "g_n4_29",
        "category": "Dugaan, Tebakan & Katanya", "jlptLevel": 4,
        "questionJa": "午後から雨が降る [ _____ ] から、傘を持っていこう。",
        "questionKana": "ごごからあめがふる [ _____ ] から、かさをもっていこう。",
        "translationId": "Karena mungkin nanti siang bakal hujan, ayo bawa payung.",
        "correctAnswer": "かもしれない", "options": "かもしれない, そうだ, らしい, はずだ",
        "explanation": "Dugaan kemungkinan hujan (降るかもしれない)."
    },
    {
        "id": "q_g_n4_29_3", "module": "GRAMMAR", "targetItemId": "g_n4_29",
        "category": "Dugaan, Tebakan & Katanya", "jlptLevel": 4,
        "questionJa": "彼は病気 [ _____ ] 。今日はずっと休んでいる。",
        "questionKana": "かれはびょうき [ _____ ] 。きょうはずっとやすんでいる。",
        "translationId": "Mungkin dia sedang sakit. Hari ini seharian izin tidak masuk.",
        "correctAnswer": "かもしれない", "options": "かもしれない, そうだ, らしい, はずだ",
        "explanation": "Dugaan kemungkinan pada kata benda (病気かもしれない)."
    },

    # g_n4_30: 〜てしまう (Tuntas)
    {
        "id": "q_g_n4_30_1", "module": "GRAMMAR", "targetItemId": "g_n4_30",
        "category": "Selesai Tuntas & Nyesel", "jlptLevel": 4,
        "questionJa": "宿題を全部やって [ _____ ] ました。",
        "questionKana": "しゅくだいをぜんぶやって [ _____ ] ました。",
        "translationId": "Saya sudah menyelesaikan seluruh PR sampai tuntas tanpa sisa.",
        "correctAnswer": "しまい", "options": "しまい, おき, あり, み",
        "explanation": "Menyelesaikan aksi secara tuntas memakai bentuk -Te + しまう (やってしまいました)."
    },
    {
        "id": "q_g_n4_30_2", "module": "GRAMMAR", "targetItemId": "g_n4_30",
        "category": "Selesai Tuntas & Nyesel", "jlptLevel": 4,
        "questionJa": "面白い本だったので、一日で全部 [ _____ ] しまいました。",
        "questionKana": "おもしろいほんだったので、いちにちでぜんぶ [ _____ ] しまいました。",
        "translationId": "Karena bukunya seru, dalam sehari saya baca habis sampai tuntas.",
        "correctAnswer": "読んで", "options": "読んで, 読む, 読んだ, 読まない",
        "explanation": "Membaca tuntas dalam satu hari (読んでしまいました)."
    },
    {
        "id": "q_g_n4_30_3", "module": "GRAMMAR", "targetItemId": "g_n4_30",
        "category": "Selesai Tuntas & Nyesel", "jlptLevel": 4,
        "questionJa": "お腹が空いていたので、大盛りラーメンを全部食べ [ _____ ] た。",
        "questionKana": "おなかがすいていたので、おおもりラーメンをぜんぶたべ [ _____ ] た。",
        "translationId": "Karena lapar, semangkuk ramen porsi besar saya habiskan tuntas.",
        "correctAnswer": "ちゃっ", "options": "ちゃっ, ておき, てあり, てみ",
        "explanation": "Bentuk kasual dari てしまいました adalah ちゃいました / ちゃった."
    },

    # g_n4_31: 〜てしまう (Penyesalan)
    {
        "id": "q_g_n4_31_1", "module": "GRAMMAR", "targetItemId": "g_n4_31",
        "category": "Selesai Tuntas & Nyesel", "jlptLevel": 4,
        "questionJa": "大切な約束をうっかり忘れて [ _____ ] ました。",
        "questionKana": "たいせつなやくそくをうっかりわすれて [ _____ ] ました。",
        "translationId": "Duh maaf banget, saya benar-benar kelupaan janji penting kita!",
        "correctAnswer": "しまい", "options": "しまい, おき, あり, み",
        "explanation": "Menyatakan rasa penyesalan mendalam memakai -Te + しまいました (忘れてしまいました)."
    },
    {
        "id": "q_g_n4_31_2", "module": "GRAMMAR", "targetItemId": "g_n4_31",
        "category": "Selesai Tuntas & Nyesel", "jlptLevel": 4,
        "questionJa": "電車の中に傘を忘れて [ _____ ] た。",
        "questionKana": "でんしゃのなかにかさをわすれて [ _____ ] た。",
        "translationId": "Duh payung saya ketinggalan di dalam kereta.",
        "correctAnswer": "きまっ", "options": "きまっ, おき, あり, み",
        "explanation": "Bentuk penyesalan kasual (忘れてしまった)."
    },
    {
        "id": "q_g_n4_31_3", "module": "GRAMMAR", "targetItemId": "g_n4_31",
        "category": "Selesai Tuntas & Nyesel", "jlptLevel": 4,
        "questionJa": "お気に入りのコップを割っ [ _____ ] ました。",
        "questionKana": "おきにいりのコップをわっ [ _____ ] ました。",
        "translationId": "Saya tidak sengaja memecahkan gelas favorit saya.",
        "correctAnswer": "てしまい", "options": "てしまい, ておき, てあり, てみ",
        "explanation": "Penyesalan atas barang pecah (割ってしまいました)."
    },

    # g_n4_32: 〜ておく (~te oku)
    {
        "id": "q_g_n4_32_1", "module": "GRAMMAR", "targetItemId": "g_n4_32",
        "category": "Beres-Beres & Persiapan", "jlptLevel": 4,
        "questionJa": "明日の予習のために、教科書を [ _____ ] おきます。",
        "questionKana": "あしたのよしゅうのために、きょうかしょを [ _____ ] おきます。",
        "translationId": "Demi persiapan kelas besok, saya membaca buku pelajaran terlebih dahulu.",
        "correctAnswer": "読んで", "options": "読んで, 読む, 読んだ, 読まない",
        "explanation": "Melakukan persiapan awal demi tujuan di masa depan memakai -Te + おく (読んでおきます)."
    },
    {
        "id": "q_g_n4_32_2", "module": "GRAMMAR", "targetItemId": "g_n4_32",
        "category": "Beres-Beres & Persiapan", "jlptLevel": 4,
        "questionJa": "旅行の前に、ホテルの予約を [ _____ ] おきました。",
        "questionKana": "りょこうのまえに、ホテルのよやくを [ _____ ] おきました。",
        "translationId": "Sebelum bepergian, saya sudah memesan kamar hotel terlebih dahulu.",
        "correctAnswer": "して", "options": "して, する, した, しない",
        "explanation": "Persiapan reservasi sebelum bepergian (予約をしておきました)."
    },
    {
        "id": "q_g_n4_32_3", "module": "GRAMMAR", "targetItemId": "g_n4_32",
        "category": "Beres-Beres & Persiapan", "jlptLevel": 4,
        "questionJa": "パーティーの後で、部屋を片付け [ _____ ] ましょう。",
        "questionKana": "パーティーのあとで、へやをかたづけ [ _____ ] ましょう。",
        "translationId": "Setelah pesta, mari kita bereskan ruangan untuk persiapan berikutnya.",
        "correctAnswer": "ておき", "options": "ておき, てしまい, てあり, てみ",
        "explanation": "Merapikan ruangan (片付けておきましょう)."
    },

    # g_n4_33: 〜てある (~te aru)
    {
        "id": "q_g_n4_33_1", "module": "GRAMMAR", "targetItemId": "g_n4_33",
        "category": "Beres-Beres & Persiapan", "jlptLevel": 4,
        "questionJa": "壁に綺麗なカレンダーが [ _____ ] あります。",
        "questionKana": "かべにきれいなカレンダーが [ _____ ] あります。",
        "translationId": "Di dinding sengaja dipasang kalender yang indah.",
        "correctAnswer": "掛けて", "options": "掛けて, 掛ける, 掛けた, 掛けない",
        "explanation": "Kondisi hasil tindakan sengaja yang masih berlangsung memakai transitif bentuk -Te + ある (掛けてあります)."
    },
    {
        "id": "q_g_n4_33_2", "module": "GRAMMAR", "targetItemId": "g_n4_33",
        "category": "Beres-Beres & Persiapan", "jlptLevel": 4,
        "questionJa": "黒板に今日の予定が [ _____ ] あります。",
        "questionKana": "こくばんにきょうのよていが [ _____ ] あります。",
        "translationId": "Di papan tulis sudah tertulis jadwal hari ini.",
        "correctAnswer": "書いて", "options": "書いて, 書く, 書いた, 書かない",
        "explanation": "Kondisi tulisan di papan tulis yang sengaja disiapkan (書いてあります)."
    },
    {
        "id": "q_g_n4_33_3", "module": "GRAMMAR", "targetItemId": "g_n4_33",
        "category": "Beres-Beres & Persiapan", "jlptLevel": 4,
        "questionJa": "テーブルの上に料理が並べ [ _____ ] あります。",
        "questionKana": "テーブルのうえにりょうりがならべ [ _____ ] あります。",
        "translationId": "Di atas meja sudah terhidang masakan yang sengaja disiapkan.",
        "correctAnswer": "て", "options": "て, で, た, る",
        "explanation": "Kondisi sajian terhidang (並べてあります)."
    },

    # g_n4_34: 〜ても〜なくても (~te mo ~nakute mo)
    {
        "id": "q_g_n4_34_1", "module": "GRAMMAR", "targetItemId": "g_n4_34",
        "category": "Boleh Nggak Ya? (Izin & Larangan)", "jlptLevel": 4,
        "questionJa": "レポートは手書きでもパソコンで書い [ _____ ] どちらでもいいです。",
        "questionKana": "レポートはてがきでもパソコンでかい [ _____ ] どちらでもいいです。",
        "translationId": "Laporan boleh ditulis tangan maupun diketik di laptop.",
        "correctAnswer": "ても", "options": "ても, たら, ば, なら",
        "explanation": "Pilihan bebas 'mau ... maupun ... boleh dua-duanya' memakai 〜ても〜ても (書いても)."
    },
    {
        "id": "q_g_n4_34_2", "module": "GRAMMAR", "targetItemId": "g_n4_34",
        "category": "Boleh Nggak Ya? (Izin & Larangan)", "jlptLevel": 4,
        "questionJa": "参加して [ _____ ] 参加しなくても、連絡してください。",
        "questionKana": "さんかして [ _____ ] さんかしなくても、れんらくしてください。",
        "translationId": "Mau ikut maupun tidak ikut, tolong beri kabar ya.",
        "correctAnswer": "も", "options": "も, は, が, で",
        "explanation": "Bentuk 〜ても〜なくても (ikut maupun tidak ikut)."
    },
    {
        "id": "q_g_n4_34_3", "module": "GRAMMAR", "targetItemId": "g_n4_34",
        "category": "Boleh Nggak Ya? (Izin & Larangan)", "jlptLevel": 4,
        "questionJa": "高くても安く [ _____ ] 、気に入ったものを買います。",
        "questionKana": "たかくてもやすく [ _____ ] 、きにいりったものをかいます。",
        "translationId": "Mau mahal maupun murah, saya beli barang yang saya sukai.",
        "correctAnswer": "ても", "options": "ても, たら, ば, なら",
        "explanation": "Bentuk kata sifat-I: 高くても安くても."
    },

    # g_n4_35: 〜たほうがいい (~ta hou ga ii)
    {
        "id": "q_g_n4_35_1", "module": "GRAMMAR", "targetItemId": "g_n4_35",
        "category": "Saran & Anjuran", "jlptLevel": 4,
        "questionJa": "熱が下がらないなら、病院へ [ _____ ] ほうがいいですよ。",
        "questionKana": "ねつがさがらないなら、びょういんへ [ _____ ] ほうがいいですよ。",
        "translationId": "Kalau demam belum juga turun, kamu sebaiknya periksa ke dokter.",
        "correctAnswer": "行った", "options": "行った, 行く, 行って, 行かない",
        "explanation": "Memberikan anjuran/saran kuat memakai kata kerja bentuk -Ta + ほうがいい (行ったほうがいい)."
    },
    {
        "id": "q_g_n4_35_2", "module": "GRAMMAR", "targetItemId": "g_n4_35",
        "category": "Saran & Anjuran", "jlptLevel": 4,
        "questionJa": "夜遅くにあまり甘いものを食べ [ _____ ] ほうがいいです。",
        "questionKana": "よるおそくにあまりあまいものをたべ [ _____ ] ほうがいいです。",
        "translationId": "Sebaiknya jangan makan makanan manis larut malam.",
        "correctAnswer": "ない", "options": "ない, た, て, る",
        "explanation": "Saran negatif memakai bentuk -Nai + ほうがいい (食べないほうがいい)."
    },
    {
        "id": "q_g_n4_35_3", "module": "GRAMMAR", "targetItemId": "g_n4_35",
        "category": "Saran & Anjuran", "jlptLevel": 4,
        "questionJa": "大切なことはメモを [ _____ ] ほうがいいですよ。",
        "questionKana": "たいせつなことはメモを [ _____ ] ほうがいいですよ。",
        "translationId": "Hal-hal penting sebaiknya kamu catat di memo ya.",
        "correctAnswer": "取った", "options": "取った, 取る, 取って, 取らない",
        "explanation": "Saran mencatat memo (取ったほうがいい)."
    },

    # g_n4_36: 〜ている (Keadaan / State)
    {
        "id": "q_g_n4_36_1", "module": "GRAMMAR", "targetItemId": "g_n4_36",
        "category": "Sedang Berlangsung & Kebiasaan", "jlptLevel": 4,
        "questionJa": "部屋のエアコンが [ _____ ] います。",
        "questionKana": "へやのエアコンが [ _____ ] います。",
        "translationId": "Pendingin ruangan di kamar sedang dalam keadaan menyala.",
        "correctAnswer": "ついて", "options": "ついて, つく, ついた, つかない",
        "explanation": "Intransitif bentuk -Te + いる menandai keadaan yang sedang berlangsung (ついています)."
    },
    {
        "id": "q_g_n4_36_2", "module": "GRAMMAR", "targetItemId": "g_n4_36",
        "category": "Sedang Berlangsung & Kebiasaan", "jlptLevel": 4,
        "questionJa": "窓が [ _____ ] いますね。寒いです。",
        "questionKana": "まどが [ _____ ] いますね。さむいです。",
        "translationId": "Jendelanya sedang dalam keadaan terbuka ya. Dingin.",
        "correctAnswer": "開いて", "options": "開いて, 開く, 開いた, 開かない",
        "explanation": "Keadaan jendela terbuka intransitif (開いています)."
    },
    {
        "id": "q_g_n4_36_3", "module": "GRAMMAR", "targetItemId": "g_n4_36",
        "category": "Sedang Berlangsung & Kebiasaan", "jlptLevel": 4,
        "questionJa": "彼は黒いスーツを [ _____ ] います。",
        "questionKana": "かれはくろいスーツを [ _____ ] います。",
        "translationId": "Dia sedang mengenakan setelan jas hitam.",
        "correctAnswer": "着て", "options": "着て, 着る, 着た, 着ない",
        "explanation": "Kondisi mengenakan pakaian (着ています)."
    },

    # g_n4_37: 〜てくれる？ (~te kureru? - Kasual)
    {
        "id": "q_g_n4_37_1", "module": "GRAMMAR", "targetItemId": "g_n4_37",
        "category": "Lagi Pengen & Mau Minta Tolong", "jlptLevel": 4,
        "questionJa": "ピントが合っていないから、もう一度写真を撮っ [ _____ ] ？",
        "questionKana": "ピントがあっていないから、もういちどしゃしんをとっ [ _____ ] ？",
        "translationId": "Karena fokusnya kurang pas, maukah kamu memotret sekali lagi?",
        "correctAnswer": "てくれる", "options": "てくれる, てあげる, てもらう, てくださる",
        "explanation": "Permintaan tolong santai kepada teman akrab memakai -Te + くれる？ (撮ってくれる？)."
    },
    {
        "id": "q_g_n4_37_2", "module": "GRAMMAR", "targetItemId": "g_n4_37",
        "category": "Lagi Pengen & Mau Minta Tolong", "jlptLevel": 4,
        "questionJa": "ちょっとこれを持っ [ _____ ] ？重いんだ。",
        "questionKana": "ちょっとこれをもっ [ _____ ] ？おもいんだ。",
        "translationId": "Bisa tolong pegangin ini sebentar? Berat nih.",
        "correctAnswer": "てくれる", "options": "てくれる, てあげる, てもらう, てくださる",
        "explanation": "Minta tolong pegang barang (持ってくれる？)."
    },
    {
        "id": "q_g_n4_37_3", "module": "GRAMMAR", "targetItemId": "g_n4_37",
        "category": "Lagi Pengen & Mau Minta Tolong", "jlptLevel": 4,
        "questionJa": "駅まで車で迎えに来 [ _____ ] ？",
        "questionKana": "えきまでくるまでむかえにき [ _____ ] ？",
        "translationId": "Bisa tolong jemput aku di stasiun naik mobil?",
        "correctAnswer": "てくれる", "options": "てくれる, てあげる, てもらう, てくださる",
        "explanation": "Minta tolong jemput teman kasual (来てくれる？)."
    },

    # g_n4_38: 〜ほど〜ない (~hodo ~nai)
    {
        "id": "q_g_n4_38_1", "module": "GRAMMAR", "targetItemId": "g_n4_38",
        "category": "Banding-Bandingan (Komparasi)", "jlptLevel": 4,
        "questionJa": "富士山 [ _____ ] 美しい山は世界にありません。",
        "questionKana": "ふじさん [ _____ ] うつくしいやまはせかいにありません。",
        "translationId": "Gunung seindah Gunung Fuji rasanya tidak ada tandingannya di seluruh dunia.",
        "correctAnswer": "ほど", "options": "ほど, より, くらい, だけ",
        "explanation": "Perbandingan derajat negatif ekstrem memakai 〜ほど〜ない (富士山ほど...ない)."
    },
    {
        "id": "q_g_n4_38_2", "module": "GRAMMAR", "targetItemId": "g_n4_38",
        "category": "Banding-Bandingan (Komparasi)", "jlptLevel": 4,
        "questionJa": "今年は去年 [ _____ ] 暑くありません。",
        "questionKana": "ことしはきょねん [ _____ ] あつくありません。",
        "translationId": "Tahun ini tidak sepanas tahun lalu.",
        "correctAnswer": "ほど", "options": "ほど, より, くらい, だけ",
        "explanation": "Menyatakan kondisi tidak sebanding dengan tahun lalu (去年ほど)."
    },
    {
        "id": "q_g_n4_38_3", "module": "GRAMMAR", "targetItemId": "g_n4_38",
        "category": "Banding-Bandingan (Komparasi)", "jlptLevel": 4,
        "questionJa": "彼 [ _____ ] 歌が上手な人はいません。",
        "questionKana": "かれ [ _____ ] うたがじょうずなひとはいません。",
        "translationId": "Tidak ada orang yang menyanyinya sehebat dia.",
        "correctAnswer": "ほど", "options": "ほど, より, くらい, だけ",
        "explanation": "Perbandingan derajat kepiawaian menyanyi (彼ほど)."
    },

    # g_n4_39: 〜がる (~garu)
    {
        "id": "q_g_n4_39_1", "module": "GRAMMAR", "targetItemId": "g_n4_39",
        "category": "Lagi Pengen & Mau Minta Tolong", "jlptLevel": 4,
        "questionJa": "田中さんは甘いものを [ _____ ] 、ケーキを三つも食べました。",
        "questionKana": "たなかさんはあまいものを [ _____ ] 、ケーキをみっつもたべました。",
        "translationId": "Tanaka-san sepertinya sangat doyan manis ya, dia makan tiga kue sekaligus.",
        "correctAnswer": "欲しがって", "options": "欲しがって, 欲しくて, 欲しがらないで, 欲しい",
        "explanation": "Menjelaskan emosi/keinginan pihak ketiga memakai kata sifat buang i + がる (欲しがって)."
    },
    {
        "id": "q_g_n4_39_2", "module": "GRAMMAR", "targetItemId": "g_n4_39",
        "category": "Lagi Pengen & Mau Minta Tolong", "jlptLevel": 4,
        "questionJa": "子供が怖 [ _____ ] いるので、抱っこしてあげました。",
        "questionKana": "こどもがこわ [ _____ ] いるので、だっこしてあげました。",
        "translationId": "Karena anak itu kelihatan merasa takut, saya menggendongnya.",
        "correctAnswer": "がって", "options": "がって, くて, がらないで, しい",
        "explanation": "Perasaan takut yang ditunjukkan anak pihak ketiga (怖がっている)."
    },
    {
        "id": "q_g_n4_39_3", "module": "GRAMMAR", "targetItemId": "g_n4_39",
        "category": "Lagi Pengen & Mau Minta Tolong", "jlptLevel": 4,
        "questionJa": "弟は新しいおもちゃを [ _____ ] います。",
        "questionKana": "おとうとはあたらしいおもちゃを [ _____ ] います。",
        "translationId": "Adik laki-laki saya tampaknya sangat menginginkan mainan baru.",
        "correctAnswer": "欲しがって", "options": "欲しがって, 欲しくて, 欲しい, 欲しがる",
        "explanation": "Keinginan adik laki-laki akan mainan baru (欲しがっている)."
    },

    # g_n4_40: 〜ながら (~nagara)
    {
        "id": "q_g_n4_40_1", "module": "GRAMMAR", "targetItemId": "g_n4_40",
        "category": "Sedang Berlangsung & Kebiasaan", "jlptLevel": 4,
        "questionJa": "お茶を [ _____ ] 、昔の思い出を語り合いました。",
        "questionKana": "おちゃを [ _____ ] 、むかしのおもいでをかたりあいました。",
        "translationId": "Sambil minum teh bersama sahabat lama, kami saling bertukar cerita kenangan.",
        "correctAnswer": "飲みながら", "options": "飲みながら, 飲んで, 飲むと, 飲んだら",
        "explanation": "Dua aktivitas dilakukan simultan memakai Stem Masu-cut + ながら (飲みながら)."
    },
    {
        "id": "q_g_n4_40_2", "module": "GRAMMAR", "targetItemId": "g_n4_40",
        "category": "Sedang Berlangsung & Kebiasaan", "jlptLevel": 4,
        "questionJa": "働き [ _____ ] 大学に通っています。",
        "questionKana": "はたらき [ _____ ] だいがくにかよっています。",
        "translationId": "Saya kuliah sambil bekerja.",
        "correctAnswer": "ながら", "options": "ながら, つつ, あいだ, とき",
        "explanation": "Kuliah sambil bekerja (働きながら)."
    },
    {
        "id": "q_g_n4_40_3", "module": "GRAMMAR", "targetItemId": "g_n4_40",
        "category": "Sedang Berlangsung & Kebiasaan", "jlptLevel": 4,
        "questionJa": "音楽を聴き [ _____ ] 散歩するのが好きです。",
        "questionKana": "おんがくをきき [ _____ ] さんぽするのがすきです。",
        "translationId": "Saya suka jalan santai sambil mendengarkan musik.",
        "correctAnswer": "ながら", "options": "ながら, つつ, あいだ, とき",
        "explanation": "Jalan-jalan sambil mendengarkan musik (聴きながら)."
    },

    # g_n4_41: 〜うちに (~uchini)
    {
        "id": "q_g_n4_41_1", "module": "GRAMMAR", "targetItemId": "g_n4_41",
        "category": "Saat & Waktu", "jlptLevel": 4,
        "questionJa": "留学生として日本にいる [ _____ ] 、JLPT N2に合格したいです。",
        "questionKana": "りゅうがくせいとしてにほんにいる [ _____ ] 、JLPT N2にごうかくしたいです。",
        "translationId": "Selagi berada di Jepang sebagai pelajar asing, saya ingin lulus JLPT N2.",
        "correctAnswer": "うちに", "options": "うちに, あいだに, までに, ときに",
        "explanation": "Melakukan suatu aksi mumpung situasi belum berubah memakai 〜うちに (いるうちに)."
    },
    {
        "id": "q_g_n4_41_2", "module": "GRAMMAR", "targetItemId": "g_n4_41",
        "category": "Saat & Waktu", "jlptLevel": 4,
        "questionJa": "スープが温かい [ _____ ] 、召し上がってください。",
        "questionKana": "スープがあたたかい [ _____ ] 、めしあがってください。",
        "translationId": "Selagi supnya masih hangat, silakan dinikmati ya.",
        "correctAnswer": "うちに", "options": "うちに, あいだに, までに, ときに",
        "explanation": "Mumpung supnya masih hangat (温かいうちに)."
    },
    {
        "id": "q_g_n4_41_3", "module": "GRAMMAR", "targetItemId": "g_n4_41",
        "category": "Saat & Waktu", "jlptLevel": 4,
        "questionJa": "明るい [ _____ ] 家に帰りましょう。",
        "questionKana": "あかるい [ _____ ] いえにかえりましょう。",
        "translationId": "Selagi hari masih terang, ayo kita pulang ke rumah.",
        "correctAnswer": "うちに", "options": "うちに, あいだに, までに, ときに",
        "explanation": "Mumpung kondisi di luar masih terang siang hari (明るいうちに)."
    }
]
