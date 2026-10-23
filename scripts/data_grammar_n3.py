# -*- coding: utf-8 -*-
"""
Bank Soal Tata Bahasa JLPT N3 (84 Soal: 28 Pola x 3 Variasi Kontekstual)
Mencakup keharusan moral (beki), kepastian (chigainai/wake ga nai), sopan santun bisnis (kenjou/sonkei), keterlanjuran, dan perbandingan.
"""

GRAMMAR_N3_QUESTIONS = [
    # g_n3_01: 〜ことになっている (~koto ni natte iru)
    {
        "id": "q_g_n3_01_1", "module": "GRAMMAR", "targetItemId": "g_n3_01",
        "category": "Aturan & Kebiasaan", "jlptLevel": 3,
        "questionJa": "会社の規則で、私服で出社してはいけない [ _____ ] になっています。",
        "questionKana": "かいしゃのきそくで、しふくでしゅっしゃしてはいけない [ _____ ] になっています。",
        "translationId": "Berdasarkan peraturan kantor, telah ditetapkan karyawan tidak boleh masuk kerja berpakaian kasual.",
        "correctAnswer": "こと", "options": "こと, もの, わけ, はず",
        "explanation": "Menyatakan aturan atau regulasi yang sudah ditetapkan institusi memakai 〜ことになっている."
    },
    {
        "id": "q_g_n3_01_2", "module": "GRAMMAR", "targetItemId": "g_n3_01",
        "category": "Aturan & Kebiasaan", "jlptLevel": 3,
        "questionJa": "日本では車は左側を走る [ _____ ] になっている。",
        "questionKana": "にほんではくるまはひだりがわをはしる [ _____ ] になっている。",
        "translationId": "Di Jepang aturan hukumnya mobil berjalan di lajur kiri.",
        "correctAnswer": "こと", "options": "こと, もの, わけ, はず",
        "explanation": "Aturan lalu lintas umum (走ることになっている)."
    },
    {
        "id": "q_g_n3_01_3", "module": "GRAMMAR", "targetItemId": "g_n3_01",
        "category": "Aturan & Kebiasaan", "jlptLevel": 3,
        "questionJa": "今度の週末は友達と海へ行く [ _____ ] になっている。",
        "questionKana": "こんどのしゅうまつはともだちとうみへいく [ _____ ] になっている。",
        "translationId": "Akhir pekan ini sudah disepakati agenda pergi ke pantai bersama teman.",
        "correctAnswer": "こと", "options": "こと, もの, わけ, はず",
        "explanation": "Kesepakatan jadwal bersama (行くことになっている)."
    },

    # g_n3_02: 〜せいで (~sei de)
    {
        "id": "q_g_n3_02_1", "module": "GRAMMAR", "targetItemId": "g_n3_02",
        "category": "Gara-Gara & Berkat (Sebab Akibat)", "jlptLevel": 3,
        "questionJa": "朝寝坊した [ _____ ] 、飛行機に乗り遅れてしまいました。",
        "questionKana": "あさねぼうした [ _____ ] 、ひこうきにのりおくれてしまいました。",
        "translationId": "Gara-gara bangun kesiangan, saya akhirnya ketinggalan jadwal pesawat.",
        "correctAnswer": "せいで", "options": "せいで, おかげで, ために, ので",
        "explanation": "Menyatakan penyebab yang menghasilkan dampak negatif / penyesalan memakai せいで."
    },
    {
        "id": "q_g_n3_02_2", "module": "GRAMMAR", "targetItemId": "g_n3_02",
        "category": "Gara-Gara & Berkat (Sebab Akibat)", "jlptLevel": 3,
        "questionJa": "台風の [ _____ ] で、電車が全線ストップしました。",
        "questionKana": "たいふうの [ _____ ] で、でんしゃがぜんせんストップしました。",
        "translationId": "Gara-gara angin taifun, semua jalur kereta api terhenti total.",
        "correctAnswer": "せい", "options": "せい, おかげ, ため, わけ",
        "explanation": "Penyebab bencana alam yang membawa kerugian (台風のせいで)."
    },
    {
        "id": "q_g_n3_02_3", "module": "GRAMMAR", "targetItemId": "g_n3_02",
        "category": "Gara-Gara & Berkat (Sebab Akibat)", "jlptLevel": 3,
        "questionJa": "昨晩コーヒーを飲みすぎた [ _____ ] 、全然眠れなかった。",
        "questionKana": "さくばんコーヒーをのみすぎた [ _____ ] 、ぜんぜんねむれなかった。",
        "translationId": "Gara-gara terlalu banyak minum kopi tadi malam, saya sama sekali tidak bisa tidur.",
        "correctAnswer": "せいで", "options": "せいで, おかげで, ために, から",
        "explanation": "Dampak insomnia negatif akibat kopi (飲みすぎたせいで)."
    },

    # g_n3_03: 〜おかげで (~okage de)
    {
        "id": "q_g_n3_03_1", "module": "GRAMMAR", "targetItemId": "g_n3_03",
        "category": "Gara-Gara & Berkat (Sebab Akibat)", "jlptLevel": 3,
        "questionJa": "薬を毎日飲んだ [ _____ ] 、すっかり元気になりました。",
        "questionKana": "くすりをまいにちのんだ [ _____ ] 、すっかりげんきになりました。",
        "translationId": "Berkat minum obat secara teratur, badan saya sudah sembuh total.",
        "correctAnswer": "おかげで", "options": "おかげで, せいで, ために, ので",
        "explanation": "Menyatakan rasa syukur / terima kasih atas hasil yang positif memakai おかげで."
    },
    {
        "id": "q_g_n3_03_2", "module": "GRAMMAR", "targetItemId": "g_n3_03",
        "category": "Gara-Gara & Berkat (Sebab Akibat)", "jlptLevel": 3,
        "questionJa": "先生の熱心なご指導の [ _____ ] で、N3に合格できました。",
        "questionKana": "せんせいのねっしんなごしどうの [ _____ ] で、N3にごうかくできました。",
        "translationId": "Berkat bimbingan penuh dedikasi dari guru, saya bisa lulus N3.",
        "correctAnswer": "おかげ", "options": "おかげ, せい, ため, わけ",
        "explanation": "Bimbingan guru yang berbuah kelulusan ujian (ご指導のおかげで)."
    },
    {
        "id": "q_g_n3_03_3", "module": "GRAMMAR", "targetItemId": "g_n3_03",
        "category": "Gara-Gara & Berkat (Sebab Akibat)", "jlptLevel": 3,
        "questionJa": "友達が手伝ってくれた [ _____ ] 、早く仕事が終わりました。",
        "questionKana": "ともだちがてつだってくれた [ _____ ] 、はやくしごとがおわりました。",
        "translationId": "Berkat teman mau membantu, pekerjaan saya bisa cepat selesai.",
        "correctAnswer": "おかげで", "options": "おかげで, せいで, ために, ので",
        "explanation": "Rasa syukur atas bantuan teman (手伝ってくれたおかげで)."
    },

    # g_n3_04: 〜ようだ (~you da)
    {
        "id": "q_g_n3_04_1", "module": "GRAMMAR", "targetItemId": "g_n3_04",
        "category": "Dugaan, Tebakan & Katanya", "jlptLevel": 3,
        "questionJa": "道に迷って困っている [ _____ ] ですね。",
        "questionKana": "みちにまよってこまっている [ _____ ] ですね。",
        "translationId": "Tampaknya dia sedang tersesat dan kebingungan mencari jalan.",
        "correctAnswer": "よう", "options": "よう, そう, らしい, みたい",
        "explanation": "Dugaan subyektif berdasarkan observasi situasi memakai 〜ようだ / ようです."
    },
    {
        "id": "q_g_n3_04_2", "module": "GRAMMAR", "targetItemId": "g_n3_04",
        "category": "Dugaan, Tebakan & Katanya", "jlptLevel": 3,
        "questionJa": "外は雨が降っている [ _____ ] だ。みんな傘をさしている。",
        "questionKana": "そとはあめがふっている [ _____ ] だ。みんなかさをさしている。",
        "translationId": "Tampaknya di luar sedang hujan. Semua orang membuka payung.",
        "correctAnswer": "よう", "options": "よう, そう, らしい, みたい",
        "explanation": "Dugaan berdasarkan bukti visual orang membawa payung (降っているようだ)."
    },
    {
        "id": "q_g_n3_04_3", "module": "GRAMMAR", "targetItemId": "g_n3_04",
        "category": "Dugaan, Tebakan & Katanya", "jlptLevel": 3,
        "questionJa": "彼女はまるで人形の [ _____ ] に可愛い。",
        "questionKana": "かのじょはまるで人形の [ _____ ] にかわいい。",
        "translationId": "Dia cantik manis persis seperti sebuah boneka.",
        "correctAnswer": "よう", "options": "よう, そう, らしい, みたい",
        "explanation": "Perumpamaan majas seperti boneka (まるで人形のように)."
    },

    # g_n3_05: 〜に違いない (~ni chigainai)
    {
        "id": "q_g_n3_05_1", "module": "GRAMMAR", "targetItemId": "g_n3_05",
        "category": "Dugaan, Tebakan & Katanya", "jlptLevel": 3,
        "questionJa": "十年も日本に住んでいるから、日本語がとても上手に [ _____ ] 。",
        "questionKana": "じゅうねんもにほんにすんでいるから、にほんごがとてもじょうずに [ _____ ] 。",
        "translationId": "Karena sudah sepuluh tahun tinggal di Jepang, bahasa Jepangnya pasti sangat mahir.",
        "correctAnswer": "違いない", "options": "違いない, はずがない, わけがない, べきだ",
        "explanation": "Menyatakan keyakinan kuat tanpa keraguan memakai 〜に違いない."
    },
    {
        "id": "q_g_n3_05_2", "module": "GRAMMAR", "targetItemId": "g_n3_05",
        "category": "Dugaan, Tebakan & Katanya", "jlptLevel": 3,
        "questionJa": "犯人はあの男に [ _____ ] 。証拠が揃っている。",
        "questionKana": "はんにんはあのおとこに [ _____ ] 。しょうこがそろっている。",
        "translationId": "Pelakunya sudah pasti pria itu. Semua bukti sudah lengkap.",
        "correctAnswer": "違いない", "options": "違いない, はずがない, わけがない, べきだ",
        "explanation": "Kepastian pelaku kejahatan (あの男に違いない)."
    },
    {
        "id": "q_g_n3_05_3", "module": "GRAMMAR", "targetItemId": "g_n3_05",
        "category": "Dugaan, Tebakan & Katanya", "jlptLevel": 3,
        "questionJa": "あんなに一生懸命練習したのだから、必ず合格するに [ _____ ] 。",
        "questionKana": "あんなにいっしょうけんめいれんしゅうしたのだから、かならずごうかくするに [ _____ ] 。",
        "translationId": "Karena sudah berlatih sekeras itu, pasti dia akan lulus.",
        "correctAnswer": "違いない", "options": "違いない, はずがない, わけがない, べきだ",
        "explanation": "Kepastian kelulusan ujian (合格するに違いない)."
    },

    # g_n3_06: 〜はずがない (~hazu ga nai)
    {
        "id": "q_g_n3_06_1", "module": "GRAMMAR", "targetItemId": "g_n3_06",
        "category": "Dugaan, Tebakan & Katanya", "jlptLevel": 3,
        "questionJa": "あんなに真面目な先輩が約束を忘れる [ _____ ] がありません。",
        "questionKana": "あんなにまじめなせんぱいがやくそくをわすれる [ _____ ] がありません。",
        "translationId": "Tidak mungkin senior yang begitu teliti dan disiplin melupakan janjinya.",
        "correctAnswer": "はず", "options": "はず, わけ, こと, もの",
        "explanation": "Menyatakan ketidakmungkinan logis 'mustahil / tidak mungkin' memakai 〜はずがない."
    },
    {
        "id": "q_g_n3_06_2", "module": "GRAMMAR", "targetItemId": "g_n3_06",
        "category": "Dugaan, Tebakan & Katanya", "jlptLevel": 3,
        "questionJa": "彼がそんな嘘をつく [ _____ ] がない。信用できる人だ。",
        "questionKana": "かれがそんなうそをつく [ _____ ] がない。しんようできるひとだ。",
        "translationId": "Mustahil dia berbohong seperti itu. Dia orang yang sangat bisa dipercaya.",
        "correctAnswer": "はず", "options": "はず, わけ, こと, もの",
        "explanation": "Mustahil berbohong (嘘をつくはずがない)."
    },
    {
        "id": "q_g_n3_06_3", "module": "GRAMMAR", "targetItemId": "g_n3_06",
        "category": "Dugaan, Tebakan & Katanya", "jlptLevel": 3,
        "questionJa": "こんな簡単な問題、子供でも解ける [ _____ ] だ。",
        "questionKana": "こんなかんたんなもんだい、こどもでもとける [ _____ ] だ。",
        "translationId": "Soal semudah ini seharusnya anak kecil pun bisa memecahkannya.",
        "correctAnswer": "はず", "options": "はず, わけ, こと, もの",
        "explanation": "Kepastian yang seharusnya wajar terjadi (はずだ)."
    },

    # g_n3_07: 〜わけがない (~wake ga nai)
    {
        "id": "q_g_n3_07_1", "module": "GRAMMAR", "targetItemId": "g_n3_07",
        "category": "Dugaan, Tebakan & Katanya", "jlptLevel": 3,
        "questionJa": "今から走ったって、次の電車に間に合う [ _____ ] がありません。",
        "questionKana": "いまからはしったって、つぎのでんしゃにまにあう [ _____ ] がありません。",
        "translationId": "Sekalipun kita mulai berlari sekarang, mustahil keburu mengejar kereta berikutnya.",
        "correctAnswer": "わけ", "options": "わけ, はず, こと, もの",
        "explanation": "Penolakan keras berdasarkan penalaran akal sehat 'mana mungkin / mustahil' memakai 〜わけがない."
    },
    {
        "id": "q_g_n3_07_2", "module": "GRAMMAR", "targetItemId": "g_n3_07",
        "category": "Dugaan, Tebakan & Katanya", "jlptLevel": 3,
        "questionJa": "一日でこの分厚い本を全部読める [ _____ ] がない。",
        "questionKana": "いちにちでこのぶあついほんをぜんぶよめる [ _____ ] がない。",
        "translationId": "Mana mungkin dalam satu hari bisa membaca habis buku setebal ini.",
        "correctAnswer": "わけ", "options": "わけ, はず, こと, もの",
        "explanation": "Mustahil membaca habis buku tebal dalam sehari (読めるわけがない)."
    },
    {
        "id": "q_g_n3_07_3", "module": "GRAMMAR", "targetItemId": "g_n3_07",
        "category": "Dugaan, Tebakan & Katanya", "jlptLevel": 3,
        "questionJa": "あの二人が結婚するなんて、嘘に決まっている。本当の [ _____ ] がない。",
        "questionKana": "あのふたりがけっこんするなんて、うそにきまっている。ほんとうの [ _____ ] がない。",
        "translationId": "Kabar dua orang itu menikah pasti bohong. Mana mungkin benar.",
        "correctAnswer": "わけ", "options": "わけ, はず, こと, もの",
        "explanation": "Mustahil kabar itu benar (本当のわけがない)."
    },

    # g_n3_08: 〜わけにはいかない (~wake ni wa ikanai)
    {
        "id": "q_g_n3_08_1", "module": "GRAMMAR", "targetItemId": "g_n3_08",
        "category": "Harus & Nggak Harus (Kewajiban)", "jlptLevel": 3,
        "questionJa": "理由はどうあれ、暴力を使う [ _____ ] にはいきません。",
        "questionKana": "りゆうはどうあれ、ぼうりょくをつかう [ _____ ] にはいきません。",
        "translationId": "Apa pun alasannya, sama sekali tidak dibenarkan menggunakan tindakan kekerasan.",
        "correctAnswer": "わけ", "options": "わけ, はず, こと, もの",
        "explanation": "Berdasarkan norma moral dan sosial tidak boleh dilakukan memakai 〜わけにはいかない."
    },
    {
        "id": "q_g_n3_08_2", "module": "GRAMMAR", "targetItemId": "g_n3_08",
        "category": "Harus & Nggak Harus (Kewajiban)", "jlptLevel": 3,
        "questionJa": "明日は大事な会議があるから、休む [ _____ ] にはいかない。",
        "questionKana": "あしたはだいじなかいぎがあるから、やすむ [ _____ ] にはいかない。",
        "translationId": "Karena besok ada rapat penting, saya tidak mungkin bisa izin bolos begitu saja.",
        "correctAnswer": "わけ", "options": "わけ, はず, こと, もの",
        "explanation": "Alasan tanggung jawab profesional kerja (休むわけにはいかない)."
    },
    {
        "id": "q_g_n3_08_3", "module": "GRAMMAR", "targetItemId": "g_n3_08",
        "category": "Harus & Nggak Harus (Kewajiban)", "jlptLevel": 3,
        "questionJa": "親友が困っているのだから、助けない [ _____ ] にはいかない。",
        "questionKana": "しんゆうがこまっているのだから、たすけない [ _____ ] にはいかない。",
        "translationId": "Karena sahabat sedang kesulitan, mau tidak mau secara moral saya wajib menolongnya.",
        "correctAnswer": "わけ", "options": "わけ, はず, こと, もの",
        "explanation": "Bentuk negatif -Nai + わけにはいかない bermakna 'secara moral harus melakukan' (助けないわけにはいかない)."
    },

    # g_n3_09: 〜べきだ (~beki da)
    {
        "id": "q_g_n3_09_1", "module": "GRAMMAR", "targetItemId": "g_n3_09",
        "category": "Saran & Anjuran", "jlptLevel": 3,
        "questionJa": "学生は勉強を本分として優先す [ _____ ] だ。",
        "questionKana": "がくせいはべんきょうをほんぶんとしてゆうせんす [ _____ ] だ。",
        "translationId": "Sebagai pelajar, semestinya memprioritaskan belajar sebagai kewajiban utama.",
        "correctAnswer": "べき", "options": "べき, はず, わけ, こと",
        "explanation": "Kewajiban moral yang semestinya / seyogianya dilakukan memakai 〜べきだ (する -> すべき)."
    },
    {
        "id": "q_g_n3_09_2", "module": "GRAMMAR", "targetItemId": "g_n3_09",
        "category": "Saran & Anjuran", "jlptLevel": 3,
        "questionJa": "悪いことをしたら、すぐに謝る [ _____ ] だ。",
        "questionKana": "わるいことをしたら、すぐにあやまる [ _____ ] だ。",
        "translationId": "Kalau berbuat salah, semestinya langsung meminta maaf.",
        "correctAnswer": "べき", "options": "べき, はず, わけ, こと",
        "explanation": "Kewajiban moral meminta maaf (謝るべきだ)."
    },
    {
        "id": "q_g_n3_09_3", "module": "GRAMMAR", "targetItemId": "g_n3_09",
        "category": "Saran & Anjuran", "jlptLevel": 3,
        "questionJa": "若いうちに色々な経験をす [ _____ ] だ。",
        "questionKana": "わかいうちにいろいろなけいけんをす [ _____ ] だ。",
        "translationId": "Selagi masih muda, semestinya mencoba berbagai macam pengalaman hidup.",
        "correctAnswer": "べき", "options": "べき, はず, わけ, こと",
        "explanation": "Anjuran moral memperkaya pengalaman hidup (経験すべきだ)."
    },

    # g_n3_10: 〜ざるを得ない (~zaru o enai)
    {
        "id": "q_g_n3_10_1", "module": "GRAMMAR", "targetItemId": "g_n3_10",
        "category": "Harus & Nggak Harus (Kewajiban)", "jlptLevel": 3,
        "questionJa": "赤字が続けば、店を閉店せ [ _____ ] を得ません。",
        "questionKana": "あかじがつづけば、みせをへいてんせ [ _____ ] をえません。",
        "translationId": "Kalau defisit keuangan terus berlanjut, mau tidak mau toko harus ditutup.",
        "correctAnswer": "ざる", "options": "ざる, ない, なけれ, ずに",
        "explanation": "Keadaan terpaksa tanpa pilihan lain memakai -Nai (buang nai) + ざるを得ない (する -> せざるを得ない)."
    },
    {
        "id": "q_g_n3_10_2", "module": "GRAMMAR", "targetItemId": "g_n3_10",
        "category": "Harus & Nggak Harus (Kewajiban)", "jlptLevel": 3,
        "questionJa": "これだけ証拠があれば、事実を認め [ _____ ] を得ない。",
        "questionKana": "これだけしょうこがあれば、じじつをみとめ [ _____ ] をえない。",
        "translationId": "Dengan bukti sebanyak ini, mau tidak mau saya harus mengakui kebenarannya.",
        "correctAnswer": "ざる", "options": "ざる, ない, なけれ, ずに",
        "explanation": "Terpaksa mengakui fakta (認めざるを得ない)."
    },
    {
        "id": "q_g_n3_10_3", "module": "GRAMMAR", "targetItemId": "g_n3_10",
        "category": "Harus & Nggak Harus (Kewajiban)", "jlptLevel": 3,
        "questionJa": "台風が近づいているので、イベントは中止とせ [ _____ ] を得ない。",
        "questionKana": "たいふうがちかづいているので、イベントはちゅうしとせ [ _____ ] をえない。",
        "translationId": "Karena taifun mendekat, terpaksa acara dibatalkan demi keselamatan.",
        "correctAnswer": "ざる", "options": "ざる, ない, なけれ, ずに",
        "explanation": "Terpaksa membatalkan acara (中止せざるを得ない)."
    },

    # g_n3_11: 〜しかない (~shika nai)
    {
        "id": "q_g_n3_11_1", "module": "GRAMMAR", "targetItemId": "g_n3_11",
        "category": "Harus & Nggak Harus (Kewajiban)", "jlptLevel": 3,
        "questionJa": "親友が頼んできたのだから、助ける [ _____ ] ない。",
        "questionKana": "しんゆうがたのんできたのだから、たすける [ _____ ] ない。",
        "translationId": "Karena sahabat karib sendiri yang memohon, mau tidak mau saya harus membantunya.",
        "correctAnswer": "しか", "options": "しか, だけ, ほど, ばかり",
        "explanation": "Tidak ada jalan atau opsi lain selain melakukan hal tersebut (助けるしかない)."
    },
    {
        "id": "q_g_n3_11_2", "module": "GRAMMAR", "targetItemId": "g_n3_11",
        "category": "Harus & Nggak Harus (Kewajiban)", "jlptLevel": 3,
        "questionJa": "バスも電車も終わってしまった。歩いて帰る [ _____ ] ない。",
        "questionKana": "バスもでんしゃもおわってしまった。あるいてかえる [ _____ ] ない。",
        "translationId": "Bus dan kereta sudah habis. Tidak ada pilihan selain jalan kaki pulang.",
        "correctAnswer": "しか", "options": "しか, だけ, ほど, ばかり",
        "explanation": "Hanya tersisa pilihan jalan kaki (歩いて帰るしかない)."
    },
    {
        "id": "q_g_n3_11_3", "module": "GRAMMAR", "targetItemId": "g_n3_11",
        "category": "Harus & Nggak Harus (Kewajiban)", "jlptLevel": 3,
        "questionJa": "ここまで来たら、最後までやり抜く [ _____ ] ない。",
        "questionKana": "ここまできたら、さいごまでやりぬく [ _____ ] ない。",
        "translationId": "Kalau sudah sampai di tahap ini, tidak ada pilihan selain menuntaskannya sampai akhir.",
        "correctAnswer": "しか", "options": "しか, だけ, ほど, ばかり",
        "explanation": "Tekad menuntaskan perjuangan (やり抜くしかない)."
    },

    # g_n3_12: 〜お/ご〜する (Kenjougo - Merendah)
    {
        "id": "q_g_n3_12_1", "module": "GRAMMAR", "targetItemId": "g_n3_12",
        "category": "Sopan Santun & Kehormatan (Keigo)", "jlptLevel": 3,
        "questionJa": "社長の重い荷物を、私が [ _____ ] します。",
        "questionKana": "しゃちょうのおもいにもつを、わたしが [ _____ ] します。",
        "translationId": "Saya dengan penuh hormat membantu membawakan barang berat milik presiden direktur.",
        "correctAnswer": "お持ち", "options": "お持ち, お持ちに, ご持ち, ご持参",
        "explanation": "Bentuk merendah (Kenjougo) untuk kata kerja Grup 1/2: お + Stem + する (お持ちします)."
    },
    {
        "id": "q_g_n3_12_2", "module": "GRAMMAR", "targetItemId": "g_n3_12",
        "category": "Sopan Santun & Kehormatan (Keigo)", "jlptLevel": 3,
        "questionJa": "駅まで車で [ _____ ] いたします。",
        "questionKana": "えきまでくるまで [ _____ ] いたします。",
        "translationId": "Saya akan mengantarkan Anda sampai stasiun dengan mobil.",
        "correctAnswer": "お送り", "options": "お送り, お送りに, ご送り, 送られ",
        "explanation": "Bentuk merendah mengantarkan tamu (お送りいたします)."
    },
    {
        "id": "q_g_n3_12_3", "module": "GRAMMAR", "targetItemId": "g_n3_12",
        "category": "Sopan Santun & Kehormatan (Keigo)", "jlptLevel": 3,
        "questionJa": "明日のスケジュールについて [ _____ ] いたします。",
        "questionKana": "あしたのスケジュールについて [ _____ ] いたします。",
        "translationId": "Saya akan memberikan penjelasan mengenai jadwal besok.",
        "correctAnswer": "ご説明", "options": "ご説明, お説明, 説明に, 説明され",
        "explanation": "Kata benda Suru bahasa Mandarin (Kango) memakai ご + Noun + いたす (ご説明いたします)."
    },

    # g_n3_13: 〜お/ご〜になる (Sonkeigo - Menghormati)
    {
        "id": "q_g_n3_13_1", "module": "GRAMMAR", "targetItemId": "g_n3_13",
        "category": "Sopan Santun & Kehormatan (Keigo)", "jlptLevel": 3,
        "questionJa": "社長はすでに資料を [ _____ ] になりました。",
        "questionKana": "しゃちょうはすでにしりょうを [ _____ ] になりました。",
        "translationId": "Presiden direktur secara langsung berkenan telah membaca dokumen tersebut.",
        "correctAnswer": "お読みに", "options": "お読みに, お読み, ご読みに, 読まれ",
        "explanation": "Bentuk penghormatan (Sonkeigo) tindakan atasan: お + Stem + になる (お読みになりました)."
    },
    {
        "id": "q_g_n3_13_2", "module": "GRAMMAR", "targetItemId": "g_n3_13",
        "category": "Sopan Santun & Kehormatan (Keigo)", "jlptLevel": 3,
        "questionJa": "先生はもう [ _____ ] になりましたか。",
        "questionKana": "せんせいはもう [ _____ ] になりましたか。",
        "translationId": "Apakah guru sudah berkenan pulang ke rumah?",
        "correctAnswer": "お帰りに", "options": "お帰りに, お帰り, ご帰りに, 帰られ",
        "explanation": "Menanyakan kepulangan guru secara hormat (お帰りになりましたか)."
    },
    {
        "id": "q_g_n3_13_3", "module": "GRAMMAR", "targetItemId": "g_n3_13",
        "category": "Sopan Santun & Kehormatan (Keigo)", "jlptLevel": 3,
        "questionJa": "こちらのパンフレットをどうぞ [ _____ ] ください。",
        "questionKana": "こちらのパンフレットをどうぞ [ _____ ] ください。",
        "translationId": "Silakan Anda berkenan mengambil dan membaca brosur ini.",
        "correctAnswer": "ご覧", "options": "ご覧, お見, ご見, 見られ",
        "explanation": "Bentuk Sonkeigo khusus melihat: ご覧ください."
    },

    # g_n3_14: 〜ていただく (~te itadaku)
    {
        "id": "q_g_n3_14_1", "module": "GRAMMAR", "targetItemId": "g_n3_14",
        "category": "Kasih & Terima Kebaikan (Jujuhougen)", "jlptLevel": 3,
        "questionJa": "専門家の詳しい解説を聞かせて [ _____ ] ました。",
        "questionKana": "せんもんかのくわしいかいせつをきかせて [ _____ ] ました。",
        "translationId": "Saya merasa sangat terhormat berkesempatan mendengarkan pemaparan rinci dari pakar ahli.",
        "correctAnswer": "いただき", "options": "いただき, くださり, もらい, あげ",
        "explanation": "Bentuk merendah menerima kebaikan berharga dari pihak yang dihormati (聞かせていただきました)."
    },
    {
        "id": "q_g_n3_14_2", "module": "GRAMMAR", "targetItemId": "g_n3_14",
        "category": "Kasih & Terima Kebaikan (Jujuhougen)", "jlptLevel": 3,
        "questionJa": "社長に推薦状を書いて [ _____ ] ました。",
        "questionKana": "しゃちょうにすいせんじょうをかいて [ _____ ] ました。",
        "translationId": "Saya telah berkenan dibuatkan surat rekomendasi oleh presiden direktur.",
        "correctAnswer": "いただき", "options": "いただき, くださり, もらい, あげ",
        "explanation": "Menerima surat rekomendasi dari atasan (書いていただきました)."
    },
    {
        "id": "q_g_n3_14_3", "module": "GRAMMAR", "targetItemId": "g_n3_14",
        "category": "Kasih & Terima Kebaikan (Jujuhougen)", "jlptLevel": 3,
        "questionJa": "本日は遠方よりお越し [ _____ ] 、誠にありがとうございます。",
        "questionKana": "ほんじつはえんぽうよりおこし [ _____ ] 、まことにありがとうございます。",
        "translationId": "Terima kasih banyak atas kesediaan Anda berkenan hadir dari tempat yang jauh hari ini.",
        "correctAnswer": "いただき", "options": "いただき, くださり, もらい, あげ",
        "explanation": "Ungkapan terima kasih bisnis (お越しいただき)."
    },

    # g_n3_15: 〜っぱなし (~ppanashi)
    {
        "id": "q_g_n3_15_1", "module": "GRAMMAR", "targetItemId": "g_n3_15",
        "category": "Kondisi Berlanjut", "jlptLevel": 3,
        "questionJa": "一日中立ち [ _____ ] だったので、足がむくんでしまいました。",
        "questionKana": "いちにちじゅうたち [ _____ ] だったので、あしがむくんでしまいました。",
        "translationId": "Karena seharian penuh berdiri terus tanpa duduk, kaki saya terasa bengkak.",
        "correctAnswer": "っぱなし", "options": "っぱなし, がち, ぎみ, だらけ",
        "explanation": "Membiarkan kondisi aksi terus berlanjut tanpa penanganan semestinya memakai Stem + っぱなし (立ちっぱなし)."
    },
    {
        "id": "q_g_n3_15_2", "module": "GRAMMAR", "targetItemId": "g_n3_15",
        "category": "Kondisi Berlanjut", "jlptLevel": 3,
        "questionJa": "部屋の電気をつけ [ _____ ] で寝てしまった。",
        "questionKana": "へやのでんきをつけ [ _____ ] でねてしまった。",
        "translationId": "Saya tertidur dengan lampu kamar dibiarkan terus menyala.",
        "correctAnswer": "っぱなし", "options": "っぱなし, がち, ぎみ, だらけ",
        "explanation": "Lampu dibiarkan menyala semalaman (つけっぱなし)."
    },
    {
        "id": "q_g_n3_15_3", "module": "GRAMMAR", "targetItemId": "g_n3_15",
        "category": "Kondisi Berlanjut", "jlptLevel": 3,
        "questionJa": "窓を開け [ _____ ] にして出かけると泥棒が入りますよ。",
        "questionKana": "まどをあけ [ _____ ] にしてでかけるとどろぼうがはいりますよ。",
        "translationId": "Kalau bepergian dengan jendela dibiarkan terbuka terus, maling bisa masuk lho.",
        "correctAnswer": "っぱなし", "options": "っぱなし, がち, ぎみ, だらけ",
        "explanation": "Jendela dibiarkan terbuka terus (開けっぱなし)."
    },

    # g_n3_16: 〜て以来 (~te irai)
    {
        "id": "q_g_n3_16_1", "module": "GRAMMAR", "targetItemId": "g_n3_16",
        "category": "Saat & Waktu", "jlptLevel": 3,
        "questionJa": "初めて日本へ行っ [ _____ ] 、日本の文化が大好きになりました。",
        "questionKana": "はじめてにほんへいっ [ _____ ] 、にほんのぶんかがだいすきになりました。",
        "translationId": "Sejak pertama kali pergi ke Jepang, saya langsung jatuh cinta pada kebudayaannya.",
        "correctAnswer": "て以来", "options": "て以来, てから, たあと, たとき",
        "explanation": "Sejak peristiwa masa lalu terjadi hingga saat ini terus berlanjut memakai bentuk -Te + 以来 (行って以来)."
    },
    {
        "id": "q_g_n3_16_2", "module": "GRAMMAR", "targetItemId": "g_n3_16",
        "category": "Saat & Waktu", "jlptLevel": 3,
        "questionJa": "大学を卒業し [ _____ ] 、彼とは一度も会っていません。",
        "questionKana": "だいがくをそつぎょうし [ _____ ] 、かれとはいちどもあっていません。",
        "translationId": "Sejak lulus kuliah, saya belum pernah sekali pun bertemu dengannya.",
        "correctAnswer": "て以来", "options": "て以来, てから, たあと, たとき",
        "explanation": "Sejak peristiwa kelulusan berlangsung (卒業して以来)."
    },
    {
        "id": "q_g_n3_16_3", "module": "GRAMMAR", "targetItemId": "g_n3_16",
        "category": "Saat & Waktu", "jlptLevel": 3,
        "questionJa": "病気が治っ [ _____ ] 、健康管理に気をつけるようになった。",
        "questionKana": "びょうきがなおっ [ _____ ] 、けんこうかんりにきをつけるようになった。",
        "translationId": "Semenjak sembuh dari sakit, saya selalu menjaga pola hidup sehat.",
        "correctAnswer": "て以来", "options": "て以来, てから, たあと, たとき",
        "explanation": "Semenjak sembuh dari sakit (治って以来)."
    },

    # g_n3_17: 〜として (~toshite)
    {
        "id": "q_g_n3_17_1", "module": "GRAMMAR", "targetItemId": "g_n3_17",
        "category": "Peran & Posisi", "jlptLevel": 3,
        "questionJa": "親 [ _____ ] 、子供が元気に育つことを願っています。",
        "questionKana": "おや [ _____ ] 、こどもがげんきにそだつことをねがっています。",
        "translationId": "Sebagai orang tua, tentu sangat mengharapkan anak-anaknya tumbuh sehat.",
        "correctAnswer": "として", "options": "として, にして, とともに, にとって",
        "explanation": "Menyatakan status, peran, atau kapasitas seseorang memakai Kata Benda + として (親として)."
    },
    {
        "id": "q_g_n3_17_2", "module": "GRAMMAR", "targetItemId": "g_n3_17",
        "category": "Peran & Posisi", "jlptLevel": 3,
        "questionJa": "彼は留学生 [ _____ ] 日本に滞在しています。",
        "questionKana": "かれはりゅうがくせい [ _____ ] にほんにたいざいしています。",
        "translationId": "Dia tinggal di Jepang dengan kapasitas sebagai mahasiswa asing.",
        "correctAnswer": "として", "options": "として, にして, とともに, にとって",
        "explanation": "Status sebagai mahasiswa asing (留学生として)."
    },
    {
        "id": "q_g_n3_17_3", "module": "GRAMMAR", "targetItemId": "g_n3_17",
        "category": "Peran & Posisi", "jlptLevel": 3,
        "questionJa": "富士山は日本を代表する名山 [ _____ ] 世界に知られている。",
        "questionKana": "ふじさんはにほんをだいひょうするめいざん [ _____ ] せかいにしられている。",
        "translationId": "Gunung Fuji dikenal dunia sebagai gunung tersohor perwakilan Jepang.",
        "correctAnswer": "として", "options": "として, にして, とともに, にとって",
        "explanation": "Predikat sebagai gunung termasyhur (名山として)."
    },

    # g_n3_18: 〜たとたん (~ta totan)
    {
        "id": "q_g_n3_18_1", "module": "GRAMMAR", "targetItemId": "g_n3_18",
        "category": "Saat & Waktu", "jlptLevel": 3,
        "questionJa": "電車に乗り込ん [ _____ ] 、ドアが目の前で閉まりました。",
        "questionKana": "でんしゃにのりこん [ _____ ] 、ドアがめのまえでしまりました。",
        "translationId": "Tepat saat saya hendak melangkah masuk kereta, pintunya langsung tertutup di depan mata.",
        "correctAnswer": "だとたん", "options": "だとたん, だから, だあと, だとき",
        "explanation": "Peristiwa mengejutkan yang terjadi tepat seketika itu juga memakai bentuk -Ta + とたん (乗り込んだとたん)."
    },
    {
        "id": "q_g_n3_18_2", "module": "GRAMMAR", "targetItemId": "g_n3_18",
        "category": "Saat & Waktu", "jlptLevel": 3,
        "questionJa": "窓を開け [ _____ ] 、冷たい風が吹き込んできた。",
        "questionKana": "まどをあけ [ _____ ] 、つめたいかぜがふきこんできた。",
        "translationId": "Tepat begitu membuka jendela, angin dingin seketika berhembus masuk.",
        "correctAnswer": "たとたん", "options": "たとたん, たから, たあと, たとき",
        "explanation": "Seketika jendela terbuka (開けたとたん)."
    },
    {
        "id": "q_g_n3_18_3", "module": "GRAMMAR", "targetItemId": "g_n3_18",
        "category": "Saat & Waktu", "jlptLevel": 3,
        "questionJa": "疲れてベッドに横になっ [ _____ ] 、ぐっすり眠ってしまった。",
        "questionKana": "つかれてベッドによこになっ [ _____ ] 、ぐっすりねむってしまった。",
        "translationId": "Begitu merebahkan badan di kasur karena lelah, saya langsung tertidur pulas.",
        "correctAnswer": "たとたん", "options": "たとたん, たから, たあと, たとき",
        "explanation": "Seketika merebahkan diri langsung tertidur (横になったとたん)."
    },

    # g_n3_19: 〜ようにしている (~you ni shite iru)
    {
        "id": "q_g_n3_19_1", "module": "GRAMMAR", "targetItemId": "g_n3_19",
        "category": "Aturan & Kebiasaan", "jlptLevel": 3,
        "questionJa": "毎朝起きたら、コップ一杯の水を [ _____ ] ようにしています。",
        "questionKana": "まいあさおきたら、コップいっぱりのみずを [ _____ ] ようにしています。",
        "translationId": "Setiap pagi setelah bangun tidur, saya membiasakan diri meminum segelas air putih.",
        "correctAnswer": "飲む", "options": "飲む, 飲んで, 飲んだ, 飲まない",
        "explanation": "Membiasakan diri berikhtiar terus-menerus memakai kata kerja Kamus + ようにしている (飲むようにしている)."
    },
    {
        "id": "q_g_n3_19_2", "module": "GRAMMAR", "targetItemId": "g_n3_19",
        "category": "Aturan & Kebiasaan", "jlptLevel": 3,
        "questionJa": "夜遅くには甘いものを食べ [ _____ ] ようにしています。",
        "questionKana": "よるおそくにはあまいものをたべ [ _____ ] ようにしています。",
        "translationId": "Saya mengusahakan diri agar tidak makan makanan manis larut malam.",
        "correctAnswer": "ない", "options": "ない, た, て, る",
        "explanation": "Ikhtiar kebiasaan bentuk negatif (食べないようにしている)."
    },
    {
        "id": "q_g_n3_19_3", "module": "GRAMMAR", "targetItemId": "g_n3_19",
        "category": "Aturan & Kebiasaan", "jlptLevel": 3,
        "questionJa": "健康のために、エレベーターを使わず階段を [ _____ ] ようにしている。",
        "questionKana": "けんこうのために、エレベーターをつかわずかいだんを [ _____ ] ようにしている。",
        "translationId": "Demi kesehatan, saya membiasakan diri naik tangga tanpa menggunakan lift.",
        "correctAnswer": "使う", "options": "使う, 使って, 使った, 使わない",
        "explanation": "Membiasakan menggunakan tangga (使うようにしている)."
    },

    # g_n3_20: 〜に比べて (~ni kurabete)
    {
        "id": "q_g_n3_20_1", "module": "GRAMMAR", "targetItemId": "g_n3_20",
        "category": "Banding-Bandingan (Komparasi)", "jlptLevel": 3,
        "questionJa": "大都市 [ _____ ] 、地方の家賃はずっと安いです。",
        "questionKana": "だいとし [ _____ ] 、ちほうのやちんはぜんぜんやすいです。",
        "translationId": "Dibandingkan kota metropolitan, sewa tempat tinggal di daerah jauh lebih murah.",
        "correctAnswer": "に比べて", "options": "に比べて, につれて, にしたがって, に応じて",
        "explanation": "Perbandingan formal analitis memakai Kata Benda + に比べて (大都市に比べて)."
    },
    {
        "id": "q_g_n3_20_2", "module": "GRAMMAR", "targetItemId": "g_n3_20",
        "category": "Banding-Bandingan (Komparasi)", "jlptLevel": 3,
        "questionJa": "去年に [ _____ ] 、今年の夏は猛暑日が続いている。",
        "questionKana": "きょねんに [ _____ ] 、ことしのなつはもうしょびがつづいている。",
        "translationId": "Dibandingkan tahun lalu, musim panas tahun ini diselimuti cuaca terik terus-menerus.",
        "correctAnswer": "比べて", "options": "比べて, つれて, したがって, 応じて",
        "explanation": "Perbandingan dengan tahun lalu (去年に比べて)."
    },
    {
        "id": "q_g_n3_20_3", "module": "GRAMMAR", "targetItemId": "g_n3_20",
        "category": "Banding-Bandingan (Komparasi)", "jlptLevel": 3,
        "questionJa": "男性に [ _____ ] 女性のほうが平均寿命が長い傾向にある。",
        "questionKana": "だんせいに [ _____ ] じょせいのほうがへいきんじゅみょうがながいけいこうにある。",
        "translationId": "Dibandingkan pria, wanita cenderung memiliki angka harapan hidup lebih tinggi.",
        "correctAnswer": "比べて", "options": "比べて, 対して, 関して, ついて",
        "explanation": "Data perbandingan statistik demografi (男性に比べて)."
    },

    # g_n3_21: 〜たとえ〜ても (~tatoe ~te mo)
    {
        "id": "q_g_n3_21_1", "module": "GRAMMAR", "targetItemId": "g_n3_21",
        "category": "Kalau-Kalau & Andaikan (Kondisional)", "jlptLevel": 3,
        "questionJa": "たとえ彼がどんなに謝っ [ _____ ] 、今回の裏切りは許せません。",
        "questionKana": "たとえかれがどんなにあやまっ [ _____ ] 、こんかいのうらぎりはゆるせません。",
        "translationId": "Meskipun dia memohon maaf seperti apa pun, pengkhianatan kali ini tidak bisa dimaafkan.",
        "correctAnswer": "ても", "options": "ても, たら, ば, なら",
        "explanation": "Pengandaian kontras mutlak memakai たとえ〜ても (たとえ謝っても)."
    },
    {
        "id": "q_g_n3_21_2", "module": "GRAMMAR", "targetItemId": "g_n3_21",
        "category": "Kalau-Kalau & Andaikan (Kondisional)", "jlptLevel": 3,
        "questionJa": "たとえ両親に反対され [ _____ ] 、夢を諦めません。",
        "questionKana": "たとえりょうしんにはんたいされ [ _____ ] 、ゆめをあきらめません。",
        "translationId": "Walaupun ditentang oleh kedua orang tua sekalipun, saya tidak akan menyerah pada impian.",
        "correctAnswer": "ても", "options": "ても, たら, ば, なら",
        "explanation": "Tekad mempertahankan impian (たとえ反対されても)."
    },
    {
        "id": "q_g_n3_21_3", "module": "GRAMMAR", "targetItemId": "g_n3_21",
        "category": "Kalau-Kalau & Andaikan (Kondisional)", "jlptLevel": 3,
        "questionJa": "たとえ失敗し [ _____ ] 、挑戦することに意味がある。",
        "questionKana": "たとえしっぱいし [ _____ ] 、ちょうせんすることにいみがある。",
        "translationId": "Sekalipun gagal, berani mencoba itu sendiri sudah sangat bermakna.",
        "correctAnswer": "ても", "options": "ても, たら, ば, なら",
        "explanation": "Keberanian mencoba terlepas dari hasil kegagalan (たとえ失敗しても)."
    },

    # g_n3_22: 〜さえ〜ば (~sae ~ba)
    {
        "id": "q_g_n3_22_1", "module": "GRAMMAR", "targetItemId": "g_n3_22",
        "category": "Kalau-Kalau & Andaikan (Kondisional)", "jlptLevel": 3,
        "questionJa": "あなたが無事で [ _____ ] いれば、車が壊れても構いません。",
        "questionKana": "あなたがぶじで [ _____ ] いれば、くるまがこわれてもかまいません。",
        "translationId": "Asalkan kamu selamat tanpa luka, mobil rusak parah pun tidak menjadi masalah.",
        "correctAnswer": "さえ", "options": "さえ, だけ, しか, こそ",
        "explanation": "Menyatakan satu-satunya syarat mutlak yang mencukupi memakai 〜さえ〜ば (無事でさえいれば)."
    },
    {
        "id": "q_g_n3_22_2", "module": "GRAMMAR", "targetItemId": "g_n3_22",
        "category": "Kalau-Kalau & Andaikan (Kondisional)", "jlptLevel": 3,
        "questionJa": "薬を飲み [ _____ ] すれば、すぐに治りますよ。",
        "questionKana": "くすりをのみ [ _____ ] すれば、すぐに治りますよ。",
        "translationId": "Asalkan kamu mau minum obat, penyakitmu bakal lekas sembuh.",
        "correctAnswer": "さえ", "options": "さえ, だけ, しか, こそ",
        "explanation": "Syarat minum obat (飲みさえすれば)."
    },
    {
        "id": "q_g_n3_22_3", "module": "GRAMMAR", "targetItemId": "g_n3_22",
        "category": "Kalau-Kalau & Andaikan (Kondisional)", "jlptLevel": 3,
        "questionJa": "お金 [ _____ ] あれば何でも買えると思ったら大間違いだ。",
        "questionKana": "おかね [ _____ ] あればなんでもかえるとおもったらおおまちがいだ。",
        "translationId": "Mengira asalkan punya uang bisa membeli segalanya adalah kesalahan besar.",
        "correctAnswer": "さえ", "options": "さえ, だけ, しか, こそ",
        "explanation": "Syarat memiliki uang (お金さえあれば)."
    },

    # g_n3_23: 〜によって (~ni yotte)
    {
        "id": "q_g_n3_23_1", "module": "GRAMMAR", "targetItemId": "g_n3_23",
        "category": "Peran & Posisi", "jlptLevel": 3,
        "questionJa": "この小説は世界的に有名な作家 [ _____ ] 書かれました。",
        "questionKana": "このしょうせつはせかいてきにゆうめいなさっか [ _____ ] かかれました。",
        "translationId": "Novel ini ditulis langsung oleh pengarang yang reputasinya mendunia.",
        "correctAnswer": "によって", "options": "によって, について, に対し, にとって",
        "explanation": "Menandai agen pencipta karya pasif atau penyebab fenomena memakai 〜によって."
    },
    {
        "id": "q_g_n3_23_2", "module": "GRAMMAR", "targetItemId": "g_n3_23",
        "category": "Peran & Posisi", "jlptLevel": 3,
        "questionJa": "人 [ _____ ] 考え方は様々です。",
        "questionKana": "ひと [ _____ ] かんがえかたはさまざまです。",
        "translationId": "Tergantung masing-masing orangnya, sudut pandang pemikiran berbeda-beda.",
        "correctAnswer": "によって", "options": "によって, について, に対し, にとって",
        "explanation": "Bermakna 'tergantung pada' (人によって)."
    },
    {
        "id": "q_g_n3_23_3", "module": "GRAMMAR", "targetItemId": "g_n3_23",
        "category": "Peran & Posisi", "jlptLevel": 3,
        "questionJa": "インターネットの普及 [ _____ ] 、生活が劇的に便利になった。",
        "questionKana": "インターネットのふきゅう [ _____ ] 、せいかつがげきてきにべんりになった。",
        "translationId": "Melalui sarana meluasnya internet, kehidupan kita menjadi luar biasa praktis.",
        "correctAnswer": "によって", "options": "によって, について, に対し, にとって",
        "explanation": "Menandai sarana/metode perantara (普及によって)."
    },

    # g_n3_24: 〜ばかりに (~bakari ni)
    {
        "id": "q_g_n3_24_1", "module": "GRAMMAR", "targetItemId": "g_n3_24",
        "category": "Gara-Gara & Berkat (Sebab Akibat)", "jlptLevel": 3,
        "questionJa": "家の鍵を掛け忘れた [ _____ ] 、泥棒に入られてしまった。",
        "questionKana": "いえのかぎをかけわすれた [ _____ ] 、どろぼうにはいられてしまった。",
        "translationId": "Hanya gara-gara lupa mengunci pintu, rumah saya kemasukan pencuri.",
        "correctAnswer": "ばかりに", "options": "ばかりに, おかげで, せいで, ために",
        "explanation": "Menyatakan satu penyebab sepele yang memicu musibah bencana fatal memakai 〜ばかりに."
    },
    {
        "id": "q_g_n3_24_2", "module": "GRAMMAR", "targetItemId": "g_n3_24",
        "category": "Gara-Gara & Berkat (Sebab Akibat)", "jlptLevel": 3,
        "questionJa": "一言余計なことを言った [ _____ ] 、彼女をひどく怒らせてしまった。",
        "questionKana": "ひとことよけいなことをいった [ _____ ] 、かのじょをひどくおこらせてしまった。",
        "translationId": "Hanya gara-gara keceplosan sepatah kata, saya membuat pacar marah besar.",
        "correctAnswer": "ばかりに", "options": "ばかりに, おかげで, せいで, ために",
        "explanation": "Penyebab fatal sepatah kata (言ったばかりに)."
    },
    {
        "id": "q_g_n3_24_3", "module": "GRAMMAR", "targetItemId": "g_n3_24",
        "category": "Gara-Gara & Berkat (Sebab Akibat)", "jlptLevel": 3,
        "questionJa": "お金がなかった [ _____ ] 、進学を諦めなければならなかった。",
        "questionKana": "おかねがなかった [ _____ ] 、しんがくをあきらめなければならなかった。",
        "translationId": "Hanya gara-gara tidak punya biaya, saya terpaksa merelakan impian kuliah.",
        "correctAnswer": "ばかりに", "options": "ばかりに, おかげで, せいで, ために",
        "explanation": "Penyesalan atas kendala finansial (なかったばかりに)."
    },

    # g_n3_25: 〜に違いない (Kepastian - Situasi Darurat)
    {
        "id": "q_g_n3_25_1", "module": "GRAMMAR", "targetItemId": "g_n3_25",
        "category": "Dugaan, Tebakan & Katanya", "jlptLevel": 3,
        "questionJa": "夜中にインターホンが鳴るなんて、緊急事態に [ _____ ] 。",
        "questionKana": "よなかにインターホンがなるなんて、きんきゅうじたいに [ _____ ] 。",
        "translationId": "Interkom pintu berbunyi di tengah larut malam begini, pasti sedang terjadi situasi darurat.",
        "correctAnswer": "違いない", "options": "違いない, はずがない, わけがない, べきだ",
        "explanation": "Dugaan dengan tingkat kepastian 99% berdasarkan situasi janggal memakai 〜に違いない."
    },
    {
        "id": "q_g_n3_25_2", "module": "GRAMMAR", "targetItemId": "g_n3_25",
        "category": "Dugaan, Tebakan & Katanya", "jlptLevel": 3,
        "questionJa": "明かりがついているから、彼はまだオフィスにいるに [ _____ ] 。",
        "questionKana": "あかりがついているから、かれはまだオフィスにいるに [ _____ ] 。",
        "translationId": "Karena lampu masih menyala, dia pasti masih berada di kantor.",
        "correctAnswer": "違いない", "options": "違いない, はずがない, わけがない, べきだ",
        "explanation": "Kepastian keberadaan berdasarkan lampu menyala (オフィスにいるに違いない)."
    },
    {
        "id": "q_g_n3_25_3", "module": "GRAMMAR", "targetItemId": "g_n3_25",
        "category": "Dugaan, Tebakan & Katanya", "jlptLevel": 3,
        "questionJa": "あの泣き声は私の子供に [ _____ ] 。すぐに駆けつけよう。",
        "questionKana": "あのなきごえはわたしのこどもに [ _____ ] 。すぐにかえつけよう。",
        "translationId": "Suara tangisan itu pasti anak saya. Lekas hampiri ke sana.",
        "correctAnswer": "違いない", "options": "違いない, はずがない, わけがない, べきだ",
        "explanation": "Kepastian suara tangis anak sendiri (子供に違いない)."
    },

    # g_n3_26: 〜うちに (~uchini - Mumpung)
    {
        "id": "q_g_n3_26_1", "module": "GRAMMAR", "targetItemId": "g_n3_26",
        "category": "Saat & Waktu", "jlptLevel": 3,
        "questionJa": "記憶が新鮮な [ _____ ] 、大事なポイントをノートにメモしておこう。",
        "questionKana": "きおくがしんせんな [ _____ ] 、だいじなポイントをノートにメモしておこう。",
        "translationId": "Mumpung ingatan masih segar, mari catat poin penting ini di buku catatan.",
        "correctAnswer": "うちに", "options": "うちに, あいだに, までに, ときに",
        "explanation": "Memanfaatkan rentang waktu kondisi sebelum berubah memakai Kata Sifat-Na + な + うちに."
    },
    {
        "id": "q_g_n3_26_2", "module": "GRAMMAR", "targetItemId": "g_n3_26",
        "category": "Saat & Waktu", "jlptLevel": 3,
        "questionJa": "忘れない [ _____ ] 、約束の時間を手帳に書き留めておきます。",
        "questionKana": "わすれない [ _____ ] 、やくそくのじかんをてちょうにかきとめておきます。",
        "translationId": "Sebelum kelupaan, saya catat jam janjinya di buku agenda.",
        "correctAnswer": "うちに", "options": "うちに, あいだに, までに, ときに",
        "explanation": "Bentuk -Nai + うちに bermakna 'sebelum terjadi hal yang tidak diinginkan' (忘れないうちに)."
    },
    {
        "id": "q_g_n3_26_3", "module": "GRAMMAR", "targetItemId": "g_n3_26",
        "category": "Saat & Waktu", "jlptLevel": 3,
        "questionJa": "熱い [ _____ ] ピザを召し上がってください。",
        "questionKana": "あつい [ _____ ] ピザをめしあがってください。",
        "translationId": "Mumpung pizzanya masih panas, silakan dimakan ya.",
        "correctAnswer": "うちに", "options": "うちに, あいだに, までに, ときに",
        "explanation": "Mumpung masih panas (熱いうちに)."
    },

    # g_n3_27: 〜たびに (~tabi ni)
    {
        "id": "q_g_n3_27_1", "module": "GRAMMAR", "targetItemId": "g_n3_27",
        "category": "Saat & Waktu", "jlptLevel": 3,
        "questionJa": "故郷の歌を聴く [ _____ ] 、家族の顔を思い出します。",
        "questionKana": "こきょうのうたをきく [ _____ ] 、かぞくのかおをおもいだします。",
        "translationId": "Setiap kali mendengarkan alunan lagu kampung halaman, saya langsung rindu wajah keluarga.",
        "correctAnswer": "たびに", "options": "たびに, ときに, あいだに, ついでに",
        "explanation": "Setiap kali suatu aksi terjadi maka peristiwa emosional yang sama selalu terulang memakai 〜たびに."
    },
    {
        "id": "q_g_n3_27_2", "module": "GRAMMAR", "targetItemId": "g_n3_27",
        "category": "Saat & Waktu", "jlptLevel": 3,
        "questionJa": "旅行の [ _____ ] に、その土地のマグネットを集めています。",
        "questionKana": "りょこうの [ _____ ] に、そのとちのマグネットをあつめています。",
        "translationId": "Setiap kali bepergian, saya selalu mengoleksi magnet khas daerah tersebut.",
        "correctAnswer": "たび", "options": "たび, とき, あいだ, ついで",
        "explanation": "Kata Benda + のたびに (旅行のたびに)."
    },
    {
        "id": "q_g_n3_27_3", "module": "GRAMMAR", "targetItemId": "g_n3_27",
        "category": "Saat & Waktu", "jlptLevel": 3,
        "questionJa": "会う [ _____ ] に、彼は新しいビジネスのアイデアを熱く語る。",
        "questionKana": "あう [ _____ ] に、かれはあたらしいビジネスのアイデアをあつくかたる。",
        "translationId": "Tiap kali bertemu, dia selalu membicarakan ide bisnis barunya dengan penuh semangat.",
        "correctAnswer": "たび", "options": "たび, とき, あいだ, ついで",
        "explanation": "Setiap kali bertemu teman (会うたびに)."
    },

    # g_n3_28: 〜ところだ (~tokoro da)
    {
        "id": "q_g_n3_28_1", "module": "GRAMMAR", "targetItemId": "g_n3_28",
        "category": "Saat & Waktu", "jlptLevel": 3,
        "questionJa": "今から説明を始める [ _____ ] ですから、静かにしてください。",
        "questionKana": "いまからせつめいをはじめる [ _____ ] ですから、しずかにしてください。",
        "translationId": "Karena kami tepat akan memulai penjelasan saat ini, mohon semuanya tenang.",
        "correctAnswer": "ところ", "options": "ところ, わけ, はず, もの",
        "explanation": "Tepat pada momen sesaat sebelum aksi dimulai memakai Kamus + ところだ (始める所)."
    },
    {
        "id": "q_g_n3_28_2", "module": "GRAMMAR", "targetItemId": "g_n3_28",
        "category": "Saat & Waktu", "jlptLevel": 3,
        "questionJa": "今、ちょうど昼ご飯を食べている [ _____ ] です。",
        "questionKana": "いま、ちょうどひるごはんをたべている [ _____ ] です。",
        "translationId": "Sekarang saya tepat sedang makan siang.",
        "correctAnswer": "ところ", "options": "ところ, わけ, はず, もの",
        "explanation": "Tepat sedang berlangsung di tengah-tengah aksi memakai -Te iru + ところだ."
    },
    {
        "id": "q_g_n3_28_3", "module": "GRAMMAR", "targetItemId": "g_n3_28",
        "category": "Saat & Waktu", "jlptLevel": 3,
        "questionJa": "今、駅に着いた [ _____ ] です。迎えに来てくれますか。",
        "questionKana": "いま、えきについた [ _____ ] です。むかえにきてくれますか。",
        "translationId": "Saya baru saja tepat tiba di stasiun. Bisakah tolong jemput saya?",
        "correctAnswer": "ところ", "options": "ところ, わけ, はず, もの",
        "explanation": "Tepat sesaat setelah aksi tuntas memakai bentuk -Ta + ところだ (着いたところ)."
    }
]
