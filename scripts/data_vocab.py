# -*- coding: utf-8 -*-
"""
Bank Soal Kosakata Kontekstual JLPT (150 Soal: 50 N5 + 50 N4 + 50 N3)
Menguji pemahaman penggunaan kata dalam kalimat nyata (Kalimat Rumpang / 文脈規定).
"""

VOCAB_QUESTIONS = [
    # ==========================
    # JLPT N5 (50 Soal)
    # ==========================
    {
        "id": "q_voc_n5_01", "module": "VOCAB", "targetItemId": "傘", "category": "Benda Sehari-hari", "jlptLevel": 5,
        "questionJa": "雨が降ってきたので、[ _____ ] をさしました。",
        "questionKana": "あめがふってきたので、[ _____ ] をさしました。",
        "translationId": "Karena hujan mulai turun, saya membuka payung.",
        "correctAnswer": "傘", "options": "傘, 靴, 帽子, 鞄",
        "explanation": "Kata kerja さす (membuka payung) berpasangan dengan kata benda 傘 (kasa - payung)."
    },
    {
        "id": "q_voc_n5_02", "module": "VOCAB", "targetItemId": "辞書", "category": "Sekolah & Belajar", "jlptLevel": 5,
        "questionJa": "分からない単語があったので、[ _____ ] を引きました。",
        "questionKana": "わからないたんごがあったので、[ _____ ] をひきました。",
        "translationId": "Karena ada kosakata yang tidak saya pahami, saya mencari di kamus.",
        "correctAnswer": "辞書", "options": "辞書, 新聞, 雑誌, 手紙",
        "explanation": "Pola 辞書を引く (mencari di kamus) menggunakan kata 辞書 (jisho)."
    },
    {
        "id": "q_voc_n5_03", "module": "VOCAB", "targetItemId": "朝ご飯", "category": "Makanan & Minuman", "jlptLevel": 5,
        "questionJa": "毎朝七時にパンと卵の [ _____ ] を食べます。",
        "questionKana": "まいあさしちじにパンとたまごの [ _____ ] をたべます。",
        "translationId": "Setiap pagi jam tujuh saya menyantap sarapan roti dan telur.",
        "correctAnswer": "朝ご飯", "options": "朝ご飯, 晩ご飯, 昼ご飯, 夜食",
        "explanation": "Makan pagi jam tujuh disebut 朝ご飯 (asagohan)."
    },
    {
        "id": "q_voc_n5_04", "module": "VOCAB", "targetItemId": "切符", "category": "Transportasi", "jlptLevel": 5,
        "questionJa": "電車に乗る前に、券売機で [ _____ ] を買いました。",
        "questionKana": "でんしゃにのるまえに、けんばいきで [ _____ ] をかいました。",
        "translationId": "Sebelum naik kereta, saya membeli tiket di mesin tiket.",
        "correctAnswer": "切符", "options": "切符, 切手, 封筒, 地図",
        "explanation": "Tiket naik kereta api disebut 切符 (kippu)."
    },
    {
        "id": "q_voc_n5_05", "module": "VOCAB", "targetItemId": "財布", "category": "Benda Pribadi", "jlptLevel": 5,
        "questionJa": "お金を払おうとしましたが、[ _____ ] を家に忘れてきました。",
        "questionKana": "おかねをはらおうとしましたが、[ _____ ] をいえにわすれてきました。",
        "translationId": "Saya hendak membayar, tetapi dompet saya ketinggalan di rumah.",
        "correctAnswer": "財布", "options": "財布, 時計, 鍵, 手帳",
        "explanation": "Tempat menyimpan uang adalah 財布 (saifu - dompet)."
    },
    {
        "id": "q_voc_n5_06", "module": "VOCAB", "targetItemId": "病院", "category": "Tempat Umum", "jlptLevel": 5,
        "questionJa": "熱が高くて頭が痛いので、[ _____ ] へ行って診察を受けます。",
        "questionKana": "ねつがたかくてあたまがいたいので、[ _____ ] へいってしんさつをうけます。",
        "translationId": "Karena demam tinggi dan kepala sakit, saya pergi ke rumah sakit untuk periksa.",
        "correctAnswer": "病院", "options": "病院, 美容院, 銀行, 郵便局",
        "explanation": "Tempat periksa kesehatan saat sakit adalah 病院 (byouin - rumah sakit)."
    },
    {
        "id": "q_voc_n5_07", "module": "VOCAB", "targetItemId": "眼鏡", "category": "Benda Pribadi", "jlptLevel": 5,
        "questionJa": "字が小さくて見えにくいので、[ _____ ] をかけました。",
        "questionKana": "じがちいさくてみえにくいので、[ _____ ] をかけました。",
        "translationId": "Karena tulisannya kecil dan sulit dibaca, saya memakai kacamata.",
        "correctAnswer": "眼鏡", "options": "眼鏡, 帽子, 靴下, 手袋",
        "explanation": "Pola 眼鏡をかける (memakai kacamata) memakai kata 眼鏡 (megane)."
    },
    {
        "id": "q_voc_n5_08", "module": "VOCAB", "targetItemId": "時計", "category": "Waktu & Ukuran", "jlptLevel": 5,
        "questionJa": "今何時か知りたいので、腕の [ _____ ] を見ました。",
        "questionKana": "いまなんじかしりたいので、うでの [ _____ ] をみました。",
        "translationId": "Karena ingin tahu sekarang jam berapa, saya melihat jam tangan di pergelangan tangan.",
        "correctAnswer": "時計", "options": "時計, 写真, 鏡, 電話",
        "explanation": "Alat penunjuk waktu adalah 時計 (tokei)."
    },
    {
        "id": "q_voc_n5_09", "module": "VOCAB", "targetItemId": "図書館", "category": "Tempat Umum", "jlptLevel": 5,
        "questionJa": "静かな [ _____ ] で本を読んだり勉強したりします。",
        "questionKana": "しずかな [ _____ ] でほんをよんだりべんきょうしたりします。",
        "translationId": "Di perpustakaan yang tenang saya membaca buku dan belajar.",
        "correctAnswer": "図書館", "options": "図書館, 映画館, 水族館, 体育館",
        "explanation": "Tempat membaca buku dan belajar yang hening adalah 図書館 (toshokan)."
    },
    {
        "id": "q_voc_n5_10", "module": "VOCAB", "targetItemId": "交番", "category": "Tempat Umum", "jlptLevel": 5,
        "questionJa": "財布を落としたので、近くの [ _____ ] に届出に行きました。",
        "questionKana": "さいふをおとしたので、ちかくの [ _____ ] にとどけでにいきました。",
        "translationId": "Karena dompet saya terjatuh hilang, saya melapor ke pos polisi terdekat.",
        "correctAnswer": "交番", "options": "交番, 駅, 店, 銀行",
        "explanation": "Pos polisi kecil di Jepang untuk lapor kehilangan adalah 交番 (kouban)."
    },
    {
        "id": "q_voc_n5_11", "module": "VOCAB", "targetItemId": "手紙", "category": "Komunikasi", "jlptLevel": 5,
        "questionJa": "国にいる両親に感謝の [ _____ ] を書きました。",
        "questionKana": "くににいるりょうしんにかんしゃの [ _____ ] をかきました。",
        "translationId": "Saya menulis surat ungkapan terima kasih kepada orang tua di kampung halaman.",
        "correctAnswer": "手紙", "options": "手紙, 切手, 封筒, 新聞",
        "explanation": "Pola 手紙を書く (menulis surat) menggunakan 手紙 (tegami)."
    },
    {
        "id": "q_voc_n5_12", "module": "VOCAB", "targetItemId": "家族", "category": "Keluarga & Relasi", "jlptLevel": 5,
        "questionJa": "私の [ _____ ] は父、母、兄、そして私の四人です。",
        "questionKana": "わたしの [ _____ ] はちち、はは、あに、そしてわたしのよにんです。",
        "translationId": "Keluarga saya terdiri dari 4 orang: ayah, ibu, kakak laki-laki, dan saya.",
        "correctAnswer": "家族", "options": "家族, 友達, 先生, 生徒",
        "explanation": "Ayah, ibu, kakak adalah anggota 家族 (kazoku - keluarga)."
    },
    {
        "id": "q_voc_n5_13", "module": "VOCAB", "targetItemId": "教室", "category": "Sekolah & Belajar", "jlptLevel": 5,
        "questionJa": "ベルが鳴ったので、生徒たちは [ _____ ] に入りました。",
        "questionKana": "ベルがなったので、せいとたちは [ _____ ] にはいりました。",
        "translationId": "Karena bel sudah berbunyi, para murid masuk ke dalam ruang kelas.",
        "correctAnswer": "教室", "options": "教室, 食堂, 階段, 玄関",
        "explanation": "Ruang belajar di sekolah adalah 教室 (kyoushitsu - ruang kelas)."
    },
    {
        "id": "q_voc_n5_14", "module": "VOCAB", "targetItemId": "料理", "category": "Makanan & Minuman", "jlptLevel": 5,
        "questionJa": "母が作った日本の家庭 [ _____ ] はとても美味しいです。",
        "questionKana": "ははがつくりったにほんのかてい [ _____ ] はとてもおいしいです。",
        "translationId": "Masakan rumahan Jepang yang dibuat oleh ibu sangat lezat.",
        "correctAnswer": "料理", "options": "料理, 道具, 掃除, 洗濯",
        "explanation": "Hidangan makanan yang dibuat disebut 料理 (ryouri)."
    },
    {
        "id": "q_voc_n5_15", "module": "VOCAB", "targetItemId": "写真", "category": "Benda & Hobi", "jlptLevel": 5,
        "questionJa": "旅の思い出に、みんなで記念 [ _____ ] を撮りました。",
        "questionKana": "たびのおもいでに、みんなできねん [ _____ ] をとりました。",
        "translationId": "Sebagai kenang-kenangan perjalanan, kami berfoto bersama.",
        "correctAnswer": "写真", "options": "写真, 絵, 切手, 映画",
        "explanation": "Pola 写真を撮る (mengambil foto) memakai kata 写真 (shashin)."
    },
    {
        "id": "q_voc_n5_16", "module": "VOCAB", "targetItemId": "公園", "category": "Tempat Umum", "jlptLevel": 5,
        "questionJa": "天気がいいので、緑豊かな [ _____ ] で散歩を楽しみました。",
        "questionKana": "てんきがいいので、みどりゆたかな [ _____ ] でさんぽをたのしみました。",
        "translationId": "Karena cuaca bagus, saya menikmati jalan santai di taman yang hijau asri.",
        "correctAnswer": "公園", "options": "公園, 病院, 銀行, 空港",
        "explanation": "Tempat umum untuk jalan santai di alam terbuka adalah 公園 (kouen - taman)."
    },
    {
        "id": "q_voc_n5_17", "module": "VOCAB", "targetItemId": "空港", "category": "Transportasi", "jlptLevel": 5,
        "questionJa": "海外へ出発するために、朝早く成田 [ _____ ] へ行きました。",
        "questionKana": "かいがいへしゅっぱつするために、あさはやくなりた [ _____ ] へいきました。",
        "translationId": "Untuk berangkat ke luar negeri, pagi-pagi saya pergi ke Bandara Narita.",
        "correctAnswer": "空港", "options": "空港, 港, 駅, バス停",
        "explanation": "Bandar udara tempat penerbangan pesawat adalah 空港 (kuukou)."
    },
    {
        "id": "q_voc_n5_18", "module": "VOCAB", "targetItemId": "質問", "category": "Komunikasi", "jlptLevel": 5,
        "questionJa": "分からない問題について、先生に [ _____ ] をしました。",
        "questionKana": "わからないもんだいについて、せんせいに [ _____ ] をしました。",
        "translationId": "Mengenai soal yang tidak saya mengerti, saya mengajukan pertanyaan ke guru.",
        "correctAnswer": "質問", "options": "質問, 返事, 宿題, 相談",
        "explanation": "Pola 質問をする bermakna 'mengajukan pertanyaan'."
    },
    {
        "id": "q_voc_n5_19", "module": "VOCAB", "targetItemId": "宿題", "category": "Sekolah & Belajar", "jlptLevel": 5,
        "questionJa": "明日の授業までに、漢字の [ _____ ] を終わらせなければなりません。",
        "questionKana": "あしたのじゅぎょうまでに、かんじの [ _____ ] をおわらせなければなりません。",
        "translationId": "Sebelum kelas besok, saya harus menyelesaikan PR kanji.",
        "correctAnswer": "宿題", "options": "宿題, 試験, 授業, 練習",
        "explanation": "Tugas pekerjaan rumah dari guru adalah 宿題 (shukudai - PR)."
    },
    {
        "id": "q_voc_n5_20", "module": "VOCAB", "targetItemId": "階段", "category": "Tempat & Arah", "jlptLevel": 5,
        "questionJa": "エレベーターが混んでいたので、[ _____ ] を使って三階まで上がりました。",
        "questionKana": "エレベーターがこんでいたので、[ _____ ] をつかってさんがいまであがりました。",
        "translationId": "Karena lift penuh sesak, saya naik tangga menuju lantai tiga.",
        "correctAnswer": "階段", "options": "階段, 廊下, 玄関, 部屋",
        "explanation": "Sarana naik turun lantai secara fisik adalah 階段 (kaidan - tangga)."
    },
    {
        "id": "q_voc_n5_21", "module": "VOCAB", "targetItemId": "誕生日", "category": "Waktu & Perayaan", "jlptLevel": 5,
        "questionJa": "今日は友達の [ _____ ] なので、ケーキを買ってお祝いします。",
        "questionKana": "きょうはともだちの [ _____ ] なので、ケーキをかっておいわいします。",
        "translationId": "Karena hari ini ulang tahun teman, saya membeli kue untuk merayakannya.",
        "correctAnswer": "誕生日", "options": "誕生日, 休日, 平日, 毎日",
        "explanation": "Hari kelahiran seseorang adalah 誕生日 (tanjoubi)."
    },
    {
        "id": "q_voc_n5_22", "module": "VOCAB", "targetItemId": "音楽", "category": "Hobi & Hiburan", "jlptLevel": 5,
        "questionJa": "部屋でリラックスしながらクラシック [ _____ ] を聴きます。",
        "questionKana": "へやでリラックスしながらクラシック [ _____ ] をききます。",
        "translationId": "Sambil bersantai di kamar, saya mendengarkan musik klasik.",
        "correctAnswer": "音楽", "options": "音楽, 映画, 写真, 漫画",
        "explanation": "Hal yang didengarkan adalah 音楽 (ongaku - musik)."
    },
    {
        "id": "q_voc_n5_23", "module": "VOCAB", "targetItemId": "旅行", "category": "Hobi & Hiburan", "jlptLevel": 5,
        "questionJa": "来週の連休に、京都へ二泊三日の [ _____ ] に行きます。",
        "questionKana": "らいしゅうのれんきゅうに、きょうとへにはくみっかの [ _____ ] にいきます。",
        "translationId": "Pada liburan panjang minggu depan, saya pergi tamasya ke Kyoto selama 3 hari 2 malam.",
        "correctAnswer": "旅行", "options": "旅行, 散歩, 出張, 運動",
        "explanation": "Pola 旅行に行く (pergi liburan/tamasya) memakai 旅行 (ryokou)."
    },
    {
        "id": "q_voc_n5_24", "module": "VOCAB", "targetItemId": "散歩", "category": "Aktivitas", "jlptLevel": 5,
        "questionJa": "毎朝、犬と一緒に近くの川沿いを [ _____ ] します。",
        "questionKana": "まいあさ、いぬといっしょにちかくのかわぞいを [ _____ ] します。",
        "translationId": "Setiap pagi saya jalan-jalan santai bersama anjing di tepi sungai dekat rumah.",
        "correctAnswer": "散歩", "options": "散歩, 掃除, 洗濯, 料理",
        "explanation": "Jalan-jalan santai santai disebut 散歩 (sanpo)."
    },
    {
        "id": "q_voc_n5_25", "module": "VOCAB", "targetItemId": "掃除", "category": "Kegiatan Rumah", "jlptLevel": 5,
        "questionJa": "部屋がホコリだらけなので、掃除機で [ _____ ] をしました。",
        "questionKana": "へやがホコリだらけなので、そうじきで [ _____ ] をしました。",
        "translationId": "Karena kamar berdebu, saya membersihkannya dengan penyedot debu.",
        "correctAnswer": "掃除", "options": "掃除, 洗濯, 料理, 買い物",
        "explanation": "Membersihkan ruangan berdebu disebut 掃除 (souji)."
    },
    {
        "id": "q_voc_n5_26", "module": "VOCAB", "targetItemId": "洗濯", "category": "Kegiatan Rumah", "jlptLevel": 5,
        "questionJa": "汚れた服を洗濯機に入れて [ _____ ] をしました。",
        "questionKana": "よごれたふくをせんたくきにいれて [ _____ ] をしました。",
        "translationId": "Saya memasukkan pakaian kotor ke mesin cuci untuk mencuci baju.",
        "correctAnswer": "洗濯", "options": "洗濯, 掃除, 料理, 買い物",
        "explanation": "Mencuci pakaian kotor disebut 洗濯 (sentaku)."
    },
    {
        "id": "q_voc_n5_27", "module": "VOCAB", "targetItemId": "買い物", "category": "Aktivitas", "jlptLevel": 5,
        "questionJa": "週末はデパートへ行って、新しい服の [ _____ ] をしました。",
        "questionKana": "しゅうまつはデパートへいって、あたらしいふくの [ _____ ] をしました。",
        "translationId": "Akhir pekan saya pergi ke department store untuk berbelanja pakaian baru.",
        "correctAnswer": "買い物", "options": "買い物, 散歩, 掃除, 洗濯",
        "explanation": "Berbelanja barang di toko disebut 買い物 (kaimono)."
    },
    {
        "id": "q_voc_n5_28", "module": "VOCAB", "targetItemId": "天気", "category": "Alam & Cuaca", "jlptLevel": 5,
        "questionJa": "今日は雲ひとつない素晴らしい [ _____ ] ですね。",
        "questionKana": "きょうはくもひとつないすばらしい [ _____ ] ですね。",
        "translationId": "Hari ini cuacanya sangat bagus tanpa ada awan sedikit pun ya.",
        "correctAnswer": "天気", "options": "天気, 気温, 季節, 空気",
        "explanation": "Kondisi langit cerah/hujan disebut 天気 (tenki - cuaca)."
    },
    {
        "id": "q_voc_n5_29", "module": "VOCAB", "targetItemId": "季節", "category": "Alam & Cuaca", "jlptLevel": 5,
        "questionJa": "日本には春、夏、秋、冬の四つの [ _____ ] があります。",
        "questionKana": "にほんにははる、なつ、あき、ふゆのよっつの [ _____ ] があります。",
        "translationId": "Di Jepang ada empat musim: musim semi, musim panas, musim gugur, dan musim dingin.",
        "correctAnswer": "季節", "options": "季節, 天気, 気温, 時代",
        "explanation": "Musim dalam satu tahun disebut 季節 (kisetsu)."
    },
    {
        "id": "q_voc_n5_30", "module": "VOCAB", "targetItemId": "外国", "category": "Negara & Dunia", "jlptLevel": 5,
        "questionJa": "将来は [ _____ ] へ行って、英語を使って働きたいです。",
        "questionKana": "しょうらいは [ _____ ] へいって、えいごをつかってはたらきたいです。",
        "translationId": "Di masa depan saya ingin pergi ke luar negeri dan bekerja menggunakan bahasa Inggris.",
        "correctAnswer": "外国", "options": "外国, 田舎, 近所, 国内",
        "explanation": "Negara luar selain negeri sendiri disebut 外国 (gaikoku - luar negeri)."
    },
    {
        "id": "q_voc_n5_31", "module": "VOCAB", "targetItemId": "会社員", "category": "Profesi", "jlptLevel": 5,
        "questionJa": "父は大手自動車メーカーに勤める [ _____ ] です。",
        "questionKana": "ちちはおおてじどうしゃメーカーにつとめる [ _____ ] です。",
        "translationId": "Ayah saya adalah seorang pegawai kantor yang bekerja di pabrik mobil ternama.",
        "correctAnswer": "会社員", "options": "会社員, 医者, 店員, 学生",
        "explanation": "Pekerja di kantor/perusahaan disebut 会社員 (kaishain)."
    },
    {
        "id": "q_voc_n5_32", "module": "VOCAB", "targetItemId": "医者", "category": "Profesi", "jlptLevel": 5,
        "questionJa": "病気の人を治すために、立派な [ _____ ] になりたいです。",
        "questionKana": "びょうきのひとをなおすために、りっぱな [ _____ ] になりたいです。",
        "translationId": "Untuk menyembuhkan orang sakit, saya ingin menjadi seorang dokter yang hebat.",
        "correctAnswer": "医者", "options": "医者, 会社員, 歌手, 警察",
        "explanation": "Profesi medis penyembuh orang sakit adalah 医者 (isha - dokter)."
    },
    {
        "id": "q_voc_n5_33", "module": "VOCAB", "targetItemId": "警察", "category": "Profesi", "jlptLevel": 5,
        "questionJa": "泥棒を見かけたら、すぐに [ _____ ] に通報してください。",
        "questionKana": "どろぼうをみかけたら、すぐに [ _____ ] につうほうしてください。",
        "translationId": "Kalau melihat pencuri, segera laporkan ke pihak kepolisian.",
        "correctAnswer": "警察", "options": "警察, 病院, 銀行, 学校",
        "explanation": "Aparat penegak hukum yang menangani pencurian adalah 警察 (keisatsu - polisi)."
    },
    {
        "id": "q_voc_n5_34", "module": "VOCAB", "targetItemId": "銀行", "category": "Tempat Umum", "jlptLevel": 5,
        "questionJa": "口座を開設してお金を預けるために、[ _____ ] へ行きました。",
        "questionKana": "こうざをかいせつしておかねをあずけるために、[ _____ ] へいきました。",
        "translationId": "Untuk membuka rekening dan menabung uang, saya pergi ke bank.",
        "correctAnswer": "銀行", "options": "銀行, 郵便局, 交番, 駅",
        "explanation": "Tempat mengelola uang tabungan dan rekening adalah 銀行 (ginkou - bank)."
    },
    {
        "id": "q_voc_n5_35", "module": "VOCAB", "targetItemId": "郵便局", "category": "Tempat Umum", "jlptLevel": 5,
        "questionJa": "小包と手紙を海外へ送るために、[ _____ ] へ行きました。",
        "questionKana": "こづつみとてがみをかいがいへおくるために、[ _____ ] へいきました。",
        "translationId": "Untuk mengirim paket dan surat ke luar negeri, saya pergi ke kantor pos.",
        "correctAnswer": "郵便局", "options": "郵便局, 銀行, 市役所, 警察",
        "explanation": "Tempat mengirim paket pos dan surat adalah 郵便局 (yuubinkyoku)."
    },
    {
        "id": "q_voc_n5_36", "module": "VOCAB", "targetItemId": "新聞", "category": "Media & Informasi", "jlptLevel": 5,
        "questionJa": "父は毎朝コーヒーを飲みながら [ _____ ] を読んでいます。",
        "questionKana": "ちちはまいあさコーヒーをのみながら [ _____ ] をよんでいます。",
        "translationId": "Ayah membaca koran setiap pagi sambil meminum kopi.",
        "correctAnswer": "新聞", "options": "新聞, 辞書, 手紙, 雑誌",
        "explanation": "Media cetak berita harian adalah 新聞 (shinbun - surat kabar / koran)."
    },
    {
        "id": "q_voc_n5_37", "module": "VOCAB", "targetItemId": "電話", "category": "Komunikasi", "jlptLevel": 5,
        "questionJa": "急用ができたので、友達に [ _____ ] をかけました。",
        "questionKana": "きゅうようができたので、ともだちに [ _____ ] をかけました。",
        "translationId": "Karena ada urusan mendesak, saya menelepon teman.",
        "correctAnswer": "電話", "options": "電話, 手紙, 写真, 時計",
        "explanation": "Pola 電話をかける bermakna 'menelepon'."
    },
    {
        "id": "q_voc_n5_38", "module": "VOCAB", "targetItemId": "映画", "category": "Hobi & Hiburan", "jlptLevel": 5,
        "questionJa": "今週末、映画館へ行って話題のアクション [ _____ ] を見ます。",
        "questionKana": "こんしゅうまつ、えいがかんへいってわだいのアクション [ _____ ] をみます。",
        "translationId": "Akhir pekan ini saya pergi ke bioskop untuk menonton film laga yang sedang tren.",
        "correctAnswer": "映画", "options": "映画, 音楽, 写真, 雑誌",
        "explanation": "Karya tayangan di bioskop disebut 映画 (eiga - film / bioskop)."
    },
    {
        "id": "q_voc_n5_39", "module": "VOCAB", "targetItemId": "自転車", "category": "Transportasi", "jlptLevel": 5,
        "questionJa": "駅まで歩くと二十分かかりますが、[ _____ ] なら五分です。",
        "questionKana": "えきまであるくとにじっぷんかかりますが、[ _____ ] ならごふんです。",
        "translationId": "Jalan kaki ke stasiun butuh 20 menit, tetapi kalau naik sepeda hanya butuh 5 menit.",
        "correctAnswer": "自転車", "options": "自転車, 自動車, 電車, 飛行機",
        "explanation": "Kendaraan roda dua yang dikayuh adalah 自転車 (jitensha - sepeda)."
    },
    {
        "id": "q_voc_n5_40", "module": "VOCAB", "targetItemId": "自動車", "category": "Transportasi", "jlptLevel": 5,
        "questionJa": "運転免許を取ったので、自分の [ _____ ] を運転してドライブしました。",
        "questionKana": "うんてんめんきょをとったので、じぶんの [ _____ ] をうんてんしてドライブしました。",
        "translationId": "Karena sudah dapat SIM, saya menyetir mobil pribadi saya untuk jalan-jalan berkendara.",
        "correctAnswer": "自動車", "options": "自動車, 自転車, 電車, 新幹線",
        "explanation": "Kendaraan roda empat bermotor adalah 自動車 (jidousha - mobil)."
    },
    {
        "id": "q_voc_n5_41", "module": "VOCAB", "targetItemId": "お風呂", "category": "Kehidupan Sehari-hari", "jlptLevel": 5,
        "questionJa": "一日の疲れをとるために、ゆっくり温かい [ _____ ] に入りました。",
        "questionKana": "いちにちのつかれをとるために、ゆっくりあたたかい [ _____ ] にはいりました。",
        "translationId": "Untuk melepas penat seharian, saya berendam santai di bak mandi air hangat.",
        "correctAnswer": "お風呂", "options": "お風呂, 台所, 食堂, 玄関",
        "explanation": "Pola お風呂に入る bermakna 'mandi berendam di ofuro'."
    },
    {
        "id": "q_voc_n5_42", "module": "VOCAB", "targetItemId": "台所", "category": "Bagian Rumah", "jlptLevel": 5,
        "questionJa": "母は美味しい夕ご飯を作るために、[ _____ ] で料理しています。",
        "questionKana": "はははおいしいゆうごはんをつくるために、[ _____ ] でりょうりしています。",
        "translationId": "Ibu sedang memasak di dapur untuk menyiapkan makan malam yang lezat.",
        "correctAnswer": "台所", "options": "台所, お風呂, 寝室, 玄関",
        "explanation": "Tempat memasak makanan di rumah adalah 台所 (daidokoro - dapur)."
    },
    {
        "id": "q_voc_n5_43", "module": "VOCAB", "targetItemId": "玄関", "category": "Bagian Rumah", "jlptLevel": 5,
        "questionJa": "日本の家に入るときは、[ _____ ] で靴を脱ぎます。",
        "questionKana": "にほんのいえにはいるときは、[ _____ ] でくつをぬぎます。",
        "translationId": "Saat memasuki rumah Jepang, kita melepas sepatu di area pintu masuk depan.",
        "correctAnswer": "玄関", "options": "玄関, 台所, 階段, 廊下",
        "explanation": "Area pintu masuk tempat melepas sepatu khas Jepang adalah 玄関 (genkan)."
    },
    {
        "id": "q_voc_n5_44", "module": "VOCAB", "targetItemId": "部屋", "category": "Bagian Rumah", "jlptLevel": 5,
        "questionJa": "私の [ _____ ] には机とベッドと本棚があります。",
        "questionKana": "わたしの [ _____ ] にはつくえとベッドとほんだながあります。",
        "translationId": "Di dalam kamar saya terdapat meja, tempat tidur, dan rak buku.",
        "correctAnswer": "部屋", "options": "部屋, 廊下, 玄関, 階段",
        "explanation": "Ruangan pribadi tidur dan belajar adalah 部屋 (heya - kamar)."
    },
    {
        "id": "q_voc_n5_45", "module": "VOCAB", "targetItemId": "窓", "category": "Benda Rumah", "jlptLevel": 5,
        "questionJa": "部屋の空気を入れ替えるために、[ _____ ] を大きく開けました。",
        "questionKana": "へやのくうきをいれかえるために、[ _____ ] をおおきくあけました。",
        "translationId": "Untuk mengganti sirkulasi udara kamar, saya membuka jendela lebar-lebar.",
        "correctAnswer": "窓", "options": "窓, ドア, 鏡, 壁",
        "explanation": "Bukaan sirkulasi udara dan cahaya pada dinding adalah 窓 (mado - jendela)."
    },
    {
        "id": "q_voc_n5_46", "module": "VOCAB", "targetItemId": "冷蔵庫", "category": "Elektronik Rumah", "jlptLevel": 5,
        "questionJa": "冷たいジュースを飲むために、[ _____ ] を開けました。",
        "questionKana": "つめたいジュースをのむために、[ _____ ] をあけました。",
        "translationId": "Untuk mengambil jus dingin, saya membuka kulkas.",
        "correctAnswer": "冷蔵庫", "options": "冷蔵庫, 洗濯機, 掃除機, テレビ",
        "explanation": "Penyimpan makanan dan minuman dingin adalah 冷蔵庫 (reizouko - kulkas)."
    },
    {
        "id": "q_voc_n5_47", "module": "VOCAB", "targetItemId": "洗濯機", "category": "Elektronik Rumah", "jlptLevel": 5,
        "questionJa": "ボタンを押すだけで自動で服を洗ってくれる [ _____ ] はとても便利です。",
        "questionKana": "ボタンをおすだけでじどうでふくをあらってくれる [ _____ ] はとてもべんりです。",
        "translationId": "Mesin cuci yang secara otomatis mencuci baju hanya dengan menekan tombol sangatlah praktis.",
        "correctAnswer": "洗濯機", "options": "洗濯機, 冷蔵庫, 掃除機, 扇風機",
        "explanation": "Alat pencuci baju otomatis adalah 洗濯機 (sentakuki - mesin cuci)."
    },
    {
        "id": "q_voc_n5_48", "module": "VOCAB", "targetItemId": "友達", "category": "Keluarga & Relasi", "jlptLevel": 5,
        "questionJa": "大学で知り合った親しい [ _____ ] と一緒にカフェでおしゃべりしました。",
        "questionKana": "だいがくでしりあったしたしい [ _____ ] といっしょにカフェでおしゃべりしました。",
        "translationId": "Saya mengobrol bersama kawan karib yang saya kenal di kampus di kafe.",
        "correctAnswer": "友達", "options": "友達, 先生, 医者, 店員",
        "explanation": "Rekan sebaya hubungan akrab adalah 友達 (tomodachi - kawan / teman)."
    },
    {
        "id": "q_voc_n5_49", "module": "VOCAB", "targetItemId": "名前", "category": "Identitas", "jlptLevel": 5,
        "questionJa": "初対面の人に会ったときは、まず自分の [ _____ ] を名乗ります。",
        "questionKana": "しょたいめんのひとにあったときは、まずじぶんの [ _____ ] をなのります。",
        "translationId": "Ketika pertama kali bertemu orang baru, pertama-tama kita memperkenalkan nama diri sendiri.",
        "correctAnswer": "名前", "options": "名前, 住所, 電話, 趣味",
        "explanation": "Identitas sebutan diri adalah 名前 (namae - nama)."
    },
    {
        "id": "q_voc_n5_50", "module": "VOCAB", "targetItemId": "手帳", "category": "Benda Pribadi", "jlptLevel": 5,
        "questionJa": "大切な予定を忘れないように、ポケットサイズの [ _____ ] にメモしました。",
        "questionKana": "たいせつなよていをわすれないように、ポケットサイズの [ _____ ] にメモしました。",
        "translationId": "Agar tidak lupa jadwal penting, saya mencatat di buku agenda saku.",
        "correctAnswer": "手帳", "options": "手帳, 新聞, 辞書, 雑誌",
        "explanation": "Buku catatan agenda saku pribadi disebut 手帳 (techou)."
    },

    # ==========================
    # JLPT N4 (50 Soal)
    # ==========================
    {
        "id": "q_voc_n4_01", "module": "VOCAB", "targetItemId": "約束", "category": "Hubungan Sosial", "jlptLevel": 4,
        "questionJa": "友達と映画を見る [ _____ ] をしたので、絶対に遅刻できません。",
        "questionKana": "ともだちとえいがをみる [ _____ ] をしたので、ぜったいにちこくできません。",
        "translationId": "Karena sudah membuat janji menonton film bersama teman, saya tidak boleh terlambat.",
        "correctAnswer": "約束", "options": "約束, 計画, 相談, 連絡",
        "explanation": "Pola 約束をする bermakna 'membuat janji temu'."
    },
    {
        "id": "q_voc_n4_02", "module": "VOCAB", "targetItemId": "準備", "category": "Aktivitas & Kerja", "jlptLevel": 4,
        "questionJa": "明日のプレゼンテーションの [ _____ ] が全て完了しました。",
        "questionKana": "あしたのプレゼンテーションの [ _____ ] がすべてかんりょうしました。",
        "translationId": "Segala persiapan untuk presentasi besok telah selesai tuntas.",
        "correctAnswer": "準備", "options": "準備, 復習, 予習, 連絡",
        "explanation": "Persiapan menjelang suatu acara disebut 準備 (junbi)."
    },
    {
        "id": "q_voc_n4_03", "module": "VOCAB", "targetItemId": "案内", "category": "Pelayanan", "jlptLevel": 4,
        "questionJa": "東京を訪れた観光客に、観光名所を [ _____ ] しました。",
        "questionKana": "とうきょうをおとずれたかんこうきゃくに、かんこうめいしょを [ _____ ] しました。",
        "translationId": "Saya memandu tempat-tempat wisata terkenal kepada turis yang berkunjung ke Tokyo.",
        "correctAnswer": "案内", "options": "案内, 連絡, 説明, 相談",
        "explanation": "Pola 案内する bermakna 'memandu / menunjukkan jalan / memberi informasi panduan'."
    },
    {
        "id": "q_voc_n4_04", "module": "VOCAB", "targetItemId": "連絡", "category": "Komunikasi", "jlptLevel": 4,
        "questionJa": "予定に変更があれば、すぐにメールで [ _____ ] してください。",
        "questionKana": "よていにへんこうがあれば、すぐにメールで [ _____ ] してください。",
        "translationId": "Jika ada perubahan jadwal, harap segera kabari lewat email.",
        "correctAnswer": "連絡", "options": "連絡, 相談, 説明, 案内",
        "explanation": "Pola 連絡する bermakna 'memberi kabar / menghubungi'."
    },
    {
        "id": "q_voc_n4_05", "module": "VOCAB", "targetItemId": "相談", "category": "Komunikasi", "jlptLevel": 4,
        "questionJa": "将来の進路について、担任の先生に [ _____ ] しました。",
        "questionKana": "しょうらいのしんろについて、たんにんのせんせいに [ _____ ] しました。",
        "translationId": "Mengenai arah masa depan, saya berkonsultasi dengan wali kelas.",
        "correctAnswer": "相談", "options": "相談, 連絡, 説明, 質問",
        "explanation": "Pola 相談する bermakna 'berkonsultasi / berembuk dua arah'."
    },
    {
        "id": "q_voc_n4_06", "module": "VOCAB", "targetItemId": "遠慮", "category": "Etika & Sikap", "jlptLevel": 4,
        "questionJa": "どうぞ [ _____ ] せずに、好きなだけお菓子を召し上がってください。",
        "questionKana": "どうぞ [ _____ ] せずに、すきなだけおかしをめしあがってください。",
        "translationId": "Jangan sungkan-sungkan, silakan nikmati kuenya sepuas Anda.",
        "correctAnswer": "遠慮", "options": "遠慮, 我慢, 心配, 緊張",
        "explanation": "Pola 遠慮しないで bermakna 'jangan sungkan / jangan malu-malu'."
    },
    {
        "id": "q_voc_n4_07", "module": "VOCAB", "targetItemId": "我慢", "category": "Sikap & Emosi", "jlptLevel": 4,
        "questionJa": "どんなに辛くても、目標のために最後まで [ _____ ] しました。",
        "questionKana": "どんなにつらくても、もくひょうのためにさいごまで [ _____ ] しました。",
        "translationId": "Sebesar apa pun rasa sakitnya, demi tujuan saya bertahan sabar sampai akhir.",
        "correctAnswer": "我慢", "options": "我慢, 遠慮, 緊張, 心配",
        "explanation": "Pola 我慢する bermakna 'bersabar / menahan rasa sakit atau kesulitan'."
    },
    {
        "id": "q_voc_n4_08", "module": "VOCAB", "targetItemId": "経験", "category": "Pengalaman", "jlptLevel": 4,
        "questionJa": "学生時代にアルバイトをしたことは、社会人にとって貴重な [ _____ ] です。",
        "questionKana": "がくせいじだいにアルバイトをしたことは、しゃかいじんにとってきちょうな [ _____ ] です。",
        "translationId": "Bekerja paruh waktu saat masa kuliah merupakan pengalaman berharga bagi pekerja kantoran.",
        "correctAnswer": "経験", "options": "経験, 実験, 習慣, 記憶",
        "explanation": "Hal yang pernah dijalani dalam hidup disebut 経験 (keiken - pengalaman)."
    },
    {
        "id": "q_voc_n4_09", "module": "VOCAB", "targetItemId": "習慣", "category": "Kebiasaan", "jlptLevel": 4,
        "questionJa": "毎朝三十分ジョギングするのが、私の毎日の [ _____ ] です。",
        "questionKana": "まいあささんじゅっぷんジョギングするのが、わたしのまいにちの [ _____ ] です。",
        "translationId": "Joging 30 menit setiap pagi adalah kebiasaan rutin harian saya.",
        "correctAnswer": "習慣", "options": "習慣, 経験, 趣味, 予定",
        "explanation": "Pola perilaku yang rutin dilakukan terus-menerus disebut 習慣 (shuukan - kebiasaan)."
    },
    {
        "id": "q_voc_n4_10", "module": "VOCAB", "targetItemId": "複雑", "category": "Kondisi & Sifat", "jlptLevel": 4,
        "questionJa": "この機械の使い方はとても [ _____ ] で、素人には分かりません。",
        "questionKana": "このきかいのつかいかたはとても [ _____ ] で、しろうとにはわかりません。",
        "translationId": "Cara pengoperasian mesin ini sangat rumit, orang awam tidak paham.",
        "correctAnswer": "複雑", "options": "複雑, 簡単, 単純, 丁寧",
        "explanation": "Kondisi yang berbelit-belit dan sulit dipahami adalah 複雑 (fukuzatsu - rumit/kompleks)."
    },
    {
        "id": "q_voc_n4_11", "module": "VOCAB", "targetItemId": "簡単", "category": "Kondisi & Sifat", "jlptLevel": 4,
        "questionJa": "この料理は誰でも作れるほど [ _____ ] です。",
        "questionKana": "このりょうりはだれでもつくれるほど [ _____ ] です。",
        "translationId": "Masakan ini sangat sederhana sampai siapa pun bisa membuatnya.",
        "correctAnswer": "簡単", "options": "簡単, 複雑, 大変, 不便",
        "explanation": "Sesuatu yang mudah dan tidak sulit adalah 簡単 (kantan - gampang/mudah)."
    },
    {
        "id": "q_voc_n4_12", "module": "VOCAB", "targetItemId": "丁寧", "category": "Etika & Sikap", "jlptLevel": 4,
        "questionJa": "お客様に対して、いつも [ _____ ] な言葉遣いで対応します。",
        "questionKana": "おきゃくさまにたいして、いつも [ _____ ] なことばづかいでたいおうします。",
        "translationId": "Kepada pelanggan, kami selalu melayani dengan tutur kata yang sangat sopan dan ramah.",
        "correctAnswer": "丁寧", "options": "丁寧, 乱暴, 親切, 自由",
        "explanation": "Tutur kata yang sopan, santun, dan teliti disebut 丁寧 (teinei)."
    },
    {
        "id": "q_voc_n4_13", "module": "VOCAB", "targetItemId": "親切", "category": "Sifat Manusia", "jlptLevel": 4,
        "questionJa": "道に迷っていたら、通りがかりの人が [ _____ ] に教えてくれました。",
        "questionKana": "みちにまよっていたら、とおりがかりのひとが [ _____ ] におしえてくれました。",
        "translationId": "Saat tersesat, orang yang melintas dengan ramah dan baik hati memberitahukan jalannya.",
        "correctAnswer": "親切", "options": "親切, 丁寧, 意地悪, 心配",
        "explanation": "Sifat suka menolong dan ramah hati disebut 親切 (shinsetsu)."
    },
    {
        "id": "q_voc_n4_14", "module": "VOCAB", "targetItemId": "故障", "category": "Masalah Mesin", "jlptLevel": 4,
        "questionJa": "車がエンジンの [ _____ ] で動かなくなってしまいました。",
        "questionKana": "くるまがエンジンの [ _____ ] でうごかなくなってしまいました。",
        "translationId": "Mobil tidak bisa bergerak akibat kerusakan pada mesin.",
        "correctAnswer": "故障", "options": "故障, 事故, 邪魔, 失敗",
        "explanation": "Kerusakan alat mekanik/mesin disebut 故障 (koshou - rusak/mogok)."
    },
    {
        "id": "q_voc_n4_15", "module": "VOCAB", "targetItemId": "事故", "category": "Kejadian", "jlptLevel": 4,
        "questionJa": "交差点で車とバイクの交通事故が [ _____ ] 発生しました。",
        "questionKana": "こうさてんでくるまとバイクのこうつうじこが [ _____ ] はっせいしました。",
        "translationId": "Di persimpangan terjadi insiden kecelakaan lalu lintas antara mobil dan sepeda motor.",
        "correctAnswer": "事故", "options": "事故, 事件, 故障, 怪我",
        "explanation": "Kecelakaan transportasi disebut 交通事故 (koutsuu jiko)."
    },
    {
        "id": "q_voc_n4_16", "module": "VOCAB", "targetItemId": "怪我", "category": "Kondisi Fisik", "jlptLevel": 4,
        "questionJa": "階段で転んで足に大きな [ _____ ] をしてしまいました。",
        "questionKana": "かいだんでころんであしにおおきな [ _____ ] をしてしまいました。",
        "translationId": "Terjatuh di tangga dan mengalami luka parah pada kaki.",
        "correctAnswer": "怪我", "options": "怪我, 病気, 痛恨, 失敗",
        "explanation": "Pola 怪我をする bermakna 'mengalami luka fisik / cedera'."
    },
    {
        "id": "q_voc_n4_17", "module": "VOCAB", "targetItemId": "注意", "category": "Peringatan", "jlptLevel": 4,
        "questionJa": "足元が滑りやすいので、歩くときは十分に [ _____ ] してください。",
        "questionKana": "あしもとがすべりやすいので、あるくときはじゅうぶんに [ _____ ] してください。",
        "translationId": "Karena pijakan licin, tolong perhatikan dan berhati-hatilah saat melangkah.",
        "correctAnswer": "注意", "options": "注意, 注目, 心配, 遠慮",
        "explanation": "Pola 注意する bermakna 'berhati-hati / menaruh perhatian waspada'."
    },
    {
        "id": "q_voc_n4_18", "module": "VOCAB", "targetItemId": "心配", "category": "Emosi & Perasaan", "jlptLevel": 4,
        "questionJa": "子供が夜遅くになっても帰ってこないので、とても [ _____ ] しました。",
        "questionKana": "こどもがよるおそくになってもかえってこないので、とても [ _____ ] しました。",
        "translationId": "Karena anak belum pulang meski sudah larut malam, saya sangat cemas.",
        "correctAnswer": "心配", "options": "心配, 安心, 緊張, 遠慮",
        "explanation": "Perasaan cemas atau khawatir disebut 心配 (shinpai)."
    },
    {
        "id": "q_voc_n4_19", "module": "VOCAB", "targetItemId": "安心", "category": "Emosi & Perasaan", "jlptLevel": 4,
        "questionJa": "無事に試験に合格したという知らせを聞いて、心から [ _____ ] しました。",
        "questionKana": "ぶじにしけんにごうかくしたというしらせをきいて、こころから [ _____ ] しました。",
        "translationId": "Mendengar kabar berhasil lulus ujian, saya merasa sangat lega dari lubuk hati.",
        "correctAnswer": "安心", "options": "安心, 心配, 緊張, 満足",
        "explanation": "Pola 安心する bermakna 'merasa lega / tenang bebas dari cemas'."
    },
    {
        "id": "q_voc_n4_20", "module": "VOCAB", "targetItemId": "緊張", "category": "Emosi & Perasaan", "jlptLevel": 4,
        "questionJa": "大勢の人の前でスピーチをするので、心臓がドキドキして [ _____ ] しました。",
        "questionKana": "おおぜいのひとのまえでスピーチをするので、しんぞうがドキドキして [ _____ ] しました。",
        "translationId": "Karena berpidato di hadapan orang banyak, jantung berdebar kencang dan tegang.",
        "correctAnswer": "緊張", "options": "緊張, 安心, 心配, 遠慮",
        "explanation": "Kondisi gugup atau tegang mental disebut 緊張 (kinchou)."
    },
    {
        "id": "q_voc_n4_21", "module": "VOCAB", "targetItemId": "興味", "category": "Minat & Ketertarikan", "jlptLevel": 4,
        "questionJa": "私は子供の頃から日本の歴史に深い [ _____ ] があります。",
        "questionKana": "わたしはこどものころからにほんのれきしにふかい [ _____ ] があります。",
        "translationId": "Sejak kecil saya memiliki ketertarikan mendalam terhadap sejarah Jepang.",
        "correctAnswer": "興味", "options": "興味, 趣味, 意味, 理由",
        "explanation": "Pola 興味がある bermakna 'memiliki minat / ketertarikan'."
    },
    {
        "id": "q_voc_n4_22", "module": "VOCAB", "targetItemId": "趣味", "category": "Minat & Ketertarikan", "jlptLevel": 4,
        "questionJa": "私の休日の [ _____ ] は、カメラで風景の写真を撮ることです。",
        "questionKana": "わたしのきゅうじつの [ _____ ] は、カメラでふうけいのしゃしんをとることです。",
        "translationId": "Hobi liburan saya adalah memotret pemandangan alam dengan kamera.",
        "correctAnswer": "趣味", "options": "趣味, 興味, 習慣, 経験",
        "explanation": "Kegemaran waktu senggang disebut 趣味 (shumi - hobi)."
    },
    {
        "id": "q_voc_n4_23", "module": "VOCAB", "targetItemId": "理由", "category": "Logika & Alasan", "jlptLevel": 4,
        "questionJa": "遅刻した正当な [ _____ ] を先生に詳しく説明しました。",
        "questionKana": "ちこくしたせいとうな [ _____ ] をせんせいにくわしくせつめいしました。",
        "translationId": "Saya menjelaskan alasan sah keterlambatan saya secara rinci kepada guru.",
        "correctAnswer": "理由", "options": "理由, 原因, 目的, 結果",
        "explanation": "Keterangan latar belakang kenapa sesuatu terjadi disebut 理由 (riyuu - alasan)."
    },
    {
        "id": "q_voc_n4_24", "module": "VOCAB", "targetItemId": "原因", "category": "Logika & Alasan", "jlptLevel": 4,
        "questionJa": "火災が発生した [ _____ ] は、タバコの不始末でした。",
        "questionKana": "かさいがはっせいした [ _____ ] は、タバコのふしまつでした。",
        "translationId": "Penyebab timbulnya kebakaran adalah puntung rokok yang tidak dimatikan tuntas.",
        "correctAnswer": "原因", "options": "原因, 理由, 目的, 結果",
        "explanation": "Pemicu langsung munculnya masalah/bencana disebut 原因 (gen'in - penyebab)."
    },
    {
        "id": "q_voc_n4_25", "module": "VOCAB", "targetItemId": "結果", "category": "Logika & Alasan", "jlptLevel": 4,
        "questionJa": "努力を重ねた [ _____ ] 、見事にコンクールで優勝することができました。",
        "questionKana": "どりょくをかさねた [ _____ ] 、みごとにコンクールでゆうしょうすることができました。",
        "translationId": "Hasil dari jerih payah kerja keras, saya sukses menjadi juara pertama dalam kompetisi.",
        "correctAnswer": "結果", "options": "結果, 原因, 理由, 目的",
        "explanation": "Buah dari suatu proses perjuangan disebut 結果 (kekka - hasil)."
    },
    {
        "id": "q_voc_n4_26", "module": "VOCAB", "targetItemId": "意見", "category": "Pendapat & Pikiran", "jlptLevel": 4,
        "questionJa": "会議で新しい企画について、メンバーそれぞれが自分の [ _____ ] を述べました。",
        "questionKana": "かいぎであたらしいきかくについて、メンバーそれぞれがじぶんの [ _____ ] をのべました。",
        "translationId": "Dalam rapat proyek baru, masing-masing anggota menyampaikan opininya.",
        "correctAnswer": "意見", "options": "意見, 意味, 理由, 相談",
        "explanation": "Pola 意見を述べる (mengutarakan pendapat) memakai 意見 (iken - pendapat)."
    },
    {
        "id": "q_voc_n4_27", "module": "VOCAB", "targetItemId": "予定", "category": "Waktu & Jadwal", "jlptLevel": 4,
        "questionJa": "来週の出張 [ _____ ] は、すでにカレンダーに入力してあります。",
        "questionKana": "らいしゅうのしゅっちょう [ _____ ] は、すでにカレンダーににゅうりょくしてあります。",
        "translationId": "Jadwal dinas luar kota minggu depan sudah diinput di kalender.",
        "correctAnswer": "予定", "options": "予定, 計画, 約束, 予想",
        "explanation": "Jadwal agenda kegiatan resmi disebut 予定 (yotei)."
    },
    {
        "id": "q_voc_n4_28", "module": "VOCAB", "targetItemId": "計画", "category": "Waktu & Jadwal", "jlptLevel": 4,
        "questionJa": "新しいビジネスの事業 [ _____ ] を立てて、銀行に融資を申し込みました。",
        "questionKana": "あたらしいビジネスのじぎょう [ _____ ] をたてて、ぎんこうにゆうしをもうしこみました。",
        "translationId": "Menyusun rencana bisnis usaha baru lalu mengajukan pinjaman modal ke bank.",
        "correctAnswer": "計画", "options": "計画, 予定, 予想, 約束",
        "explanation": "Rancangan langkah terstruktur untuk masa depan adalah 計画 (keikaku - rencana)."
    },
    {
        "id": "q_voc_n4_29", "module": "VOCAB", "targetItemId": "給料", "category": "Ekonomi & Kerja", "jlptLevel": 4,
        "questionJa": "毎月二十五日は、会社から [ _____ ] が振り込まれる嬉しい日です。",
        "questionKana": "まいつきにじゅうごにちは、かいしゃから [ _____ ] がふりこまれるうれしいひです。",
        "translationId": "Tanggal 25 setiap bulan adalah hari bahagia saat gaji ditransfer oleh kantor.",
        "correctAnswer": "給料", "options": "給料, お金, 小遣い, 料金",
        "explanation": "Upah bulanan atas jerih payah bekerja di kantor disebut 給料 (kyuuryou - gaji)."
    },
    {
        "id": "q_voc_n4_30", "module": "VOCAB", "targetItemId": "料金", "category": "Ekonomi & Kerja", "jlptLevel": 4,
        "questionJa": "電気代や水道代の公共 [ _____ ] をコンビニで支払いました。",
        "questionKana": "でんきだいやすいどうだいのこうきょう [ _____ ] をコンビニでしはらいました。",
        "translationId": "Saya membayar tagihan tarif fasilitas umum seperti listrik dan air di minimarket.",
        "correctAnswer": "料金", "options": "料金, 給料, 代金, 値段",
        "explanation": "Biaya tarif penggunaan jasa fasilitas umum disebut 料金 (ryoukin - tarif/biaya)."
    },
    {
        "id": "q_voc_n4_31", "module": "VOCAB", "targetItemId": "普通", "category": "Kondisi & Sifat", "jlptLevel": 4,
        "questionJa": "この電車は各駅に止まる [ _____ ] 電車です。",
        "questionKana": "このでんしゃはかくえきにとまる [ _____ ] でんしゃです。",
        "translationId": "Kereta ini adalah kereta biasa (lokal) yang berhenti di setiap stasiun.",
        "correctAnswer": "普通", "options": "普通, 急行, 特急, 快速",
        "explanation": "Kereta lokal reguler yang berhenti di setiap stasiun disebut 普通電車 (futsuu densha)."
    },
    {
        "id": "q_voc_n4_32", "module": "VOCAB", "targetItemId": "特別", "category": "Kondisi & Sifat", "jlptLevel": 4,
        "questionJa": "今日は彼女の誕生日なので、高級レストランで [ _____ ] なディナーを楽しみました。",
        "questionKana": "きょうはかのじょのたんじょうびなので、こうきゅうレストランで [ _____ ] なディナーをたのしみました。",
        "translationId": "Karena hari ini ulang tahun pacar, kami menikmati makan malam istimewa di restoran mewah.",
        "correctAnswer": "特別", "options": "特別, 普通, 普段, 一般",
        "explanation": "Hal yang istimewa dan berbeda dari hari biasa disebut 特別 (tokubetsu - spesial/istimewa)."
    },
    {
        "id": "q_voc_n4_33", "module": "VOCAB", "targetItemId": "都合", "category": "Kondisi & Waktu", "jlptLevel": 4,
        "questionJa": "明日の午後は [ _____ ] が悪いので、明後日に変更していただけませんか。",
        "questionKana": "あしたのごごは [ _____ ] がわるいので、あさってにへんこうしていただけませんか。",
        "translationId": "Karena besok siang situasi jadwal saya kurang pas, bisakah diundur lusa?",
        "correctAnswer": "都合", "options": "都合, 気分, 調子, 具合",
        "explanation": "Kecocokan jadwal waktu pribadi disebut 都合 (tsugou). Pola 都合が悪い (jadwal berhalangan)."
    },
    {
        "id": "q_voc_n4_34", "module": "VOCAB", "targetItemId": "調子", "category": "Kondisi & Kesehatan", "jlptLevel": 4,
        "questionJa": "最近パソコンの [ _____ ] が悪くて、すぐにフリーズしてしまいます。",
        "questionKana": "さいきんパソコンの [ _____ ] がわるくて、すぐにフリーズしてしまいます。",
        "translationId": "Akhir-akhir ini kondisi performa laptop saya kurang beres, sering langsung macet.",
        "correctAnswer": "調子", "options": "調子, 都合, 具合, 気分",
        "explanation": "Kondisi kinerja mesin atau tubuh secara umum disebut 調子 (choushi). 調子が悪い (kurang beres)."
    },
    {
        "id": "q_voc_n4_35", "module": "VOCAB", "targetItemId": "気分", "category": "Emosi & Fisik", "jlptLevel": 4,
        "questionJa": "満員電車に長く揺られて、少し [ _____ ] が悪くなって吐き気がします。",
        "questionKana": "まんいんでんしゃにながくゆられて、すこし [ _____ ] がわるくなってはきけがします。",
        "translationId": "Terguncang lama di kereta yang penuh sesak, badan saya agak tidak enak dan mual.",
        "correctAnswer": "気分", "options": "気分, 都合, 調子, 気持ち",
        "explanation": "Rasa enak tidaknya kondisi fisik internal tubuh saat itu disebut 気分 (kibun)."
    },
    {
        "id": "q_voc_n4_36", "module": "VOCAB", "targetItemId": "気持ち", "category": "Emosi & Perasaan", "jlptLevel": 4,
        "questionJa": "天気が晴れて朝の風が涼しく、とても爽やかでいい [ _____ ] です。",
        "questionKana": "てんきがはれてあさのかぜがすずしく、とてもさわやかでいい [ _____ ] です。",
        "translationId": "Cuaca cerah dan angin pagi sejuk, rasanya sangat segar dan menyenangkan.",
        "correctAnswer": "気持ち", "options": "気持ち, 気分, 調子, 都合",
        "explanation": "Sensasi rasa nyaman psikologis atau sentuhan disebut いい気持ち (ii kimochi)."
    },
    {
        "id": "q_voc_n4_37", "module": "VOCAB", "targetItemId": "習慣", "category": "Budaya & Tradisi", "jlptLevel": 4,
        "questionJa": "お辞儀をするのは、日本の伝統的な礼儀の [ _____ ] です。",
        "questionKana": "おじぎをするのは、にほんのでんとうてきなれいぎの [ _____ ] です。",
        "translationId": "Membungkukkan badan adalah adat kebiasaan sopan santun tradisional Jepang.",
        "correctAnswer": "習慣", "options": "習慣, 経験, 法律, 規則",
        "explanation": "Kebiasaan sosial budaya masyarakat disebut 習慣 (shuukan - adat istiadat/tradisi)."
    },
    {
        "id": "q_voc_n4_38", "module": "VOCAB", "targetItemId": "法律", "category": "Hukum & Aturan", "jlptLevel": 4,
        "questionJa": "国の安全と秩序を守るために、国民は [ _____ ] を遵守しなければなりません。",
        "questionKana": "くにのあんぜんとちつじょをまもるために、こくみんは [ _____ ] をじゅんしゅしなければなりません。",
        "translationId": "Demi menjaga keamanan dan ketertiban negara, warga negara wajib mematuhi hukum.",
        "correctAnswer": "法律", "options": "法律, 習慣, 規則, 条約",
        "explanation": "Undang-undang resmi negara disebut 法律 (houritsu - hukum)."
    },
    {
        "id": "q_voc_n4_39", "module": "VOCAB", "targetItemId": "規則", "category": "Hukum & Aturan", "jlptLevel": 4,
        "questionJa": "学校の [ _____ ] を破って授業をサボってはいけません。",
        "questionKana": "がっこうの [ _____ ] をやぶってじゅぎょうをサボってはいけません。",
        "translationId": "Tidak boleh melanggar tata tertib sekolah dan membolos kelas.",
        "correctAnswer": "規則", "options": "規則, 法律, 習慣, 計画",
        "explanation": "Tata tertib internal sekolah atau kantor disebut 規則 (kisoku - peraturan)."
    },
    {
        "id": "q_voc_n4_40", "module": "VOCAB", "targetItemId": "将来", "category": "Waktu & Harapan", "jlptLevel": 4,
        "questionJa": "子供たちの明るい [ _____ ] のために、教育環境を整える必要があります。",
        "questionKana": "こどもたちのあかるい [ _____ ] のために、きょういくかんきょうをととのえるひつようがあります。",
        "translationId": "Demi masa depan anak-anak yang cerah, kita perlu membenahi lingkungan pendidikan.",
        "correctAnswer": "将来", "options": "将来, 過去, 現在, 今後",
        "explanation": "Masa depan kehidupan seseorang disebut 将来 (shourai - masa depan)."
    },
    {
        "id": "q_voc_n4_41", "module": "VOCAB", "targetItemId": "経験", "category": "Pekerjaan", "jlptLevel": 4,
        "questionJa": "この仕事は未経験者でも歓迎ですが、販売の [ _____ ] があれば優遇されます。",
        "questionKana": "このしごとはみけいけんしゃでもかんげいですが、はんばいの [ _____ ] があればゆうぐうされます。",
        "translationId": "Pekerjaan ini menerima pemula, namun pelamar dengan pengalaman jualan akan diprioritaskan.",
        "correctAnswer": "経験", "options": "経験, 実験, 習慣, 資格",
        "explanation": "Pengalaman rekam jejak kerja disebut 経験 (keiken)."
    },
    {
        "id": "q_voc_n4_42", "module": "VOCAB", "targetItemId": "資格", "category": "Keahlian & Karir", "jlptLevel": 4,
        "questionJa": "就職活動を有利に進めるために、パソコンの [ _____ ] を取得しました。",
        "questionKana": "しゅうしょくかつどうをゆうりにすすめるために、パソコンの [ _____ ] をしゅとくしました。",
        "translationId": "Agar proses mencari kerja lancar, saya mengambil sertifikasi kualifikasi komputer.",
        "correctAnswer": "資格", "options": "資格, 経験, 習慣, 規則",
        "explanation": "Sertifikat lisensi kompetensi resmi disebut 資格 (shikaku - kualifikasi/sertifikasi)."
    },
    {
        "id": "q_voc_n4_43", "module": "VOCAB", "targetItemId": "目的", "category": "Tujuan", "jlptLevel": 4,
        "questionJa": "今回の日本旅行の主な [ _____ ] は、桜の名所巡りと富士山登山です。",
        "questionKana": "こんかいのにほんりょこうのおもな [ _____ ] は、さくらのめいしょめぐりとふじさんとざんです。",
        "translationId": "Tujuan utama perjalanan ke Jepang kali ini adalah menikmati sakura dan mendaki Gunung Fuji.",
        "correctAnswer": "目的", "options": "目的, 理由, 原因, 結果",
        "explanation": "Target tujuan yang hendak dicapai disebut 目的 (mokuteki - tujuan/maksud)."
    },
    {
        "id": "q_voc_n4_44", "module": "VOCAB", "targetItemId": "環境", "category": "Masyarakat & Alam", "jlptLevel": 4,
        "questionJa": "地球温暖化を防ぐために、自然 [ _____ ] を守る活動に参加しています。",
        "questionKana": "ちきゅうおんだんかをふせぐために、しぜん [ _____ ] をまもるかつどうにさんかしています。",
        "translationId": "Untuk mencegah pemanasan global, saya berpartisipasi dalam aksi menjaga lingkungan alam.",
        "correctAnswer": "環境", "options": "環境, 状況, 状態, 景色",
        "explanation": "Ekosistem alam sekeliling hidup kita adalah 環境 (kankyou - lingkungan)."
    },
    {
        "id": "q_voc_n4_45", "module": "VOCAB", "targetItemId": "景色", "category": "Pemandangan", "jlptLevel": 4,
        "questionJa": "山頂から見下ろす街の夜景の [ _____ ] は息をのむほど美しかった。",
        "questionKana": "さんちょうからみおろすまちのやけいの [ _____ ] はいきをのむほどうつくしかった。",
        "translationId": "Pemandangan gemerlap lampu malam kota dari puncak gunung sangat menakjubkan.",
        "correctAnswer": "景色", "options": "景色, 環境, 場面, 風景",
        "explanation": "Panorama alam visual yang tampak indah disebut 景色 (keshiki - pemandangan)."
    },
    {
        "id": "q_voc_n4_46", "module": "VOCAB", "targetItemId": "案内", "category": "Informasi", "jlptLevel": 4,
        "questionJa": "新入社員のために、社内施設の [ _____ ] ツアーが行われました。",
        "questionKana": "しんにゅうしゃいんのために、しゃないしせつの [ _____ ] ツアーがおこなわれました。",
        "translationId": "Bagi karyawan baru, diadakan tur pengenalan dan pemanduan fasilitas gedung kantor.",
        "correctAnswer": "案内", "options": "案内, 連絡, 相談, 質問",
        "explanation": "Pemanduan orientasi keliling fasilitas adalah 案内 (annai)."
    },
    {
        "id": "q_voc_n4_47", "module": "VOCAB", "targetItemId": "都合", "category": "Waktu", "jlptLevel": 4,
        "questionJa": "来週の火曜日はご [ _____ ] いかがでしょうか。",
        "questionKana": "らいしゅうのかようびはご [ _____ ] いかがでしょうか。",
        "translationId": "Bagaimanakah kecocokan jadwal Anda pada hari Selasa minggu depan?",
        "correctAnswer": "都合", "options": "都合, 気分, 調子, 具合",
        "explanation": "Bentuk sopan menanyakan jadwal orang lain: ご都合はいかがでしょうか."
    },
    {
        "id": "q_voc_n4_48", "module": "VOCAB", "targetItemId": "世話", "category": "Hubungan Manusia", "jlptLevel": 4,
        "questionJa": "日本滞在中は、ホストファミリーに大変お [ _____ ] になりました。",
        "questionKana": "にほんたいざいちゅうは、ホストファミリーにたいへんお [ _____ ] になりました。",
        "translationId": "Selama tinggal di Jepang, saya telah sangat dibantu dan dirawat oleh keluarga asuh.",
        "correctAnswer": "世話", "options": "世話, 迷惑, 手伝い, 遠慮",
        "explanation": "Ungkapan terima kasih atas bantuan perawatan: お世話になりました."
    },
    {
        "id": "q_voc_n4_49", "module": "VOCAB", "targetItemId": "迷惑", "category": "Etika Sosial", "jlptLevel": 4,
        "questionJa": "公共の場所で大声を出すのは、周囲の人に [ _____ ] をかける行為です。",
        "questionKana": "こうきょうのばしょでおおおえをだすのは、しゅういのひとに [ _____ ] をかけるこういです。",
        "translationId": "Berteriak di tempat umum adalah perbuatan yang merepotkan dan mengganggu orang di sekitar.",
        "correctAnswer": "迷惑", "options": "迷惑, 世話, 心配, 邪魔",
        "explanation": "Pola 迷惑をかける bermakna 'mengganggu / merepotkan orang lain'."
    },
    {
        "id": "q_voc_n4_50", "module": "VOCAB", "targetItemId": "遠慮", "category": "Etika", "jlptLevel": 4,
        "questionJa": "車内での通話は他のお客様のご迷惑となりますので、ご [ _____ ] ください。",
        "questionKana": "しゃないでのつうわはほかのおきゃくさまのごめいわくとなりますので、ご [ _____ ] ください。",
        "translationId": "Karena menelepon di dalam kereta mengganggu penumpang lain, harap menahan diri.",
        "correctAnswer": "遠慮", "options": "遠慮, 我慢, 心配, 緊張",
        "explanation": "Ungkapan sopan meminta menahan diri dari tindakan tertentu: ご遠慮ください."
    },

    # ==========================
    # JLPT N3 (50 Soal)
    # ==========================
    {
        "id": "q_voc_n3_01", "module": "VOCAB", "targetItemId": "影響", "category": "Masyarakat & Analisis", "jlptLevel": 3,
        "questionJa": "スマートフォンの普及は、現代社会に大きな [ _____ ] を与えています。",
        "questionKana": "スマートフォンのふきゅうは、げんだいしゃかいにおおきな [ _____ ] をあたえています。",
        "translationId": "Meluasnya smartphone memberikan dampak pengaruh yang sangat besar pada masyarakat modern.",
        "correctAnswer": "影響", "options": "影響, 効果, 印象, 結果",
        "explanation": "Pola 影響を与える bermakna 'memberikan pengaruh / dampak'."
    },
    {
        "id": "q_voc_n3_02", "module": "VOCAB", "targetItemId": "効果", "category": "Hasil & Kinerja", "jlptLevel": 3,
        "questionJa": "この新しい薬を服用したら、すぐに痛みを抑える [ _____ ] が現れました。",
        "questionKana": "このあたらしいくすりをふくようしたら、すぐにいたみをおさえる [ _____ ] があらわれました。",
        "translationId": "Setelah mengonsumsi obat baru ini, khasiat pereda nyerinya langsung terasa nyata.",
        "correctAnswer": "効果", "options": "効果, 影響, 結果, 印象",
        "explanation": "Khasiat atau efektivitas manjur obat disebut 効果 (kouka)."
    },
    {
        "id": "q_voc_n3_03", "module": "VOCAB", "targetItemId": "印象", "category": "Interaksi & Kesan", "jlptLevel": 3,
        "questionJa": "面接では明るい笑顔とハキハキした挨拶が、相手に良い [ _____ ] を与えます。",
        "questionKana": "めんせつではあかるいえがおとハキハキしたあいさつが、あいてによい [ _____ ] をあたえます。",
        "translationId": "Saat wawancara, senyuman cerah dan salam tegas memberikan kesan yang positif.",
        "correctAnswer": "印象", "options": "印象, 影響, 感覚, 表情",
        "explanation": "Pola 良い印象を与える bermakna 'memberikan impresi / kesan yang baik'."
    },
    {
        "id": "q_voc_n3_04", "module": "VOCAB", "targetItemId": "感覚", "category": "Indera & Tubuh", "jlptLevel": 3,
        "questionJa": "寒さのあまり手足がかじかんで、指先の [ _____ ] がなくなってしまった。",
        "questionKana": "さむさのあまりてあしがかじかんで、ゆびさきの [ _____ ] がなくなってしまった。",
        "translationId": "Saking dinginnya tangan membeku sampai sensasi perasa ujung jari mati rasa.",
        "correctAnswer": "感覚", "options": "感覚, 感情, 感動, 感心",
        "explanation": "Kemampuan sensorik indera peraba disebut 感覚 (kankaku - indera perasa/sensasi)."
    },
    {
        "id": "q_voc_n3_05", "module": "VOCAB", "targetItemId": "感情", "category": "Psikologi & Hati", "jlptLevel": 3,
        "questionJa": "仕事中は私的な [ _____ ] を挟まず、常に冷静に判断するべきです。",
        "questionKana": "しごとちゅうはしてきな [ _____ ] をはさまず、つねにれいせいはんだんするべきです。",
        "translationId": "Saat bekerja semestinya selalu bersikap dingin obyektif tanpa melibatkan emosi pribadi.",
        "correctAnswer": "感情", "options": "感情, 感覚, 感動, 感心",
        "explanation": "Pergolakan batin emosional manusia disebut 感情 (kanjou - emosi/perasaan)."
    },
    {
        "id": "q_voc_n3_06", "module": "VOCAB", "targetItemId": "感動", "category": "Psikologi & Hati", "jlptLevel": 3,
        "questionJa": "映画のラストシーンがあまりにも素晴らしくて、涙が出るほど [ _____ ] しました。",
        "questionKana": "えいがのラストシーンがあまりにもすばらしくて、なみだがでるほど [ _____ ] しました。",
        "translationId": "Adegan terakhir film itu sangat luar biasa sampai saya terharu meneteskan air mata.",
        "correctAnswer": "感動", "options": "感動, 感心, 感情, 感覚",
        "explanation": "Pola 感動する bermakna 'merasa sangat terharu / tersentuh batinnya'."
    },
    {
        "id": "q_voc_n3_07", "module": "VOCAB", "targetItemId": "責任", "category": "Tanggung Jawab", "jlptLevel": 3,
        "questionJa": "プロジェクトのリーダーとして、失敗したときは全 [ _____ ] を負う覚悟です。",
        "questionKana": "プロジェクトのリーダーとして、しっぱいしたときはぜん [ _____ ] をおうかくごです。",
        "translationId": "Sebagai ketua proyek, saya siap memikul tanggung jawab penuh jika gagal.",
        "correctAnswer": "責任", "options": "責任, 義務, 権利, 役割",
        "explanation": "Pola 責任を負う (memikul tanggung jawab) memakai 責任 (sekinin)."
    },
    {
        "id": "q_voc_n3_08", "module": "VOCAB", "targetItemId": "義務", "category": "Hukum & Masyarakat", "jlptLevel": 3,
        "questionJa": "法律に基づいて税金を納めるのは、すべての国民の [ _____ ] です。",
        "questionKana": "ほうりつにもとづいてぜいきんをおさめるのは、すべてのごくみんの [ _____ ] です。",
        "translationId": "Membayar pajak sesuai ketentuan hukum merupakan kewajiban setiap warga negara.",
        "correctAnswer": "義務", "options": "義務, 責任, 権利, 役割",
        "explanation": "Kewajiban konstitusional mutlak disebut 義務 (gimu - kewajiban)."
    },
    {
        "id": "q_voc_n3_09", "module": "VOCAB", "targetItemId": "権利", "category": "Hukum & Masyarakat", "jlptLevel": 3,
        "questionJa": "すべての人間には、自由に意見を述べる基本的な [ _____ ] が保障されている。",
        "questionKana": "すべてのにんげんには、じゆうにいけんをのべるきほんてきな [ _____ ] がほしょうされている。",
        "translationId": "Setiap insan manusia dijamin memiliki hak mendasar untuk bebas berpendapat.",
        "correctAnswer": "権利", "options": "権利, 義務, 責任, 役割",
        "explanation": "Hak asasi yang boleh dituntut seseorang adalah 権利 (kenri - hak)."
    },
    {
        "id": "q_voc_n3_10", "module": "VOCAB", "targetItemId": "役割", "category": "Kerja Tim", "jlptLevel": 3,
        "questionJa": "チームの成功のために、一人ひとりが自分の [ _____ ] をしっかりと果たす必要があります。",
        "questionKana": "チームのせいこうのために、ひとりひとりがじぶんの [ _____ ] をしっかりとはたすひつようがあります。",
        "translationId": "Demi kesuksesan tim, setiap individu perlu menunaikan perannya masing-masing dengan baik.",
        "correctAnswer": "役割", "options": "役割, 責任, 義務, 権利",
        "explanation": "Pola 役割を果たす bermakna 'menjalankan peran / kontribusi fungsi'."
    },
    {
        "id": "q_voc_n3_11", "module": "VOCAB", "targetItemId": "信頼", "category": "Hubungan Sosial", "jlptLevel": 3,
        "questionJa": "長年の誠実な取引を通じて、顧客から厚い [ _____ ] を得ることができました。",
        "questionKana": "ながねんのせいじつなとりひきをつうじて、こきゃくからあつい [ _____ ] をえることができました。",
        "translationId": "Melalui transaksi jujur bertahun-tahun, kami berhasil meraih kepercayaan tinggi dari konsumen.",
        "correctAnswer": "信頼", "options": "信頼, 信用, 期待, 希望",
        "explanation": "Pola 信頼を得る bermakna 'memperoleh kepercayaan mendalam'."
    },
    {
        "id": "q_voc_n3_12", "module": "VOCAB", "targetItemId": "期待", "category": "Harapan & Ekspektasi", "jlptLevel": 3,
        "questionJa": "周囲の大きな [ _____ ] に応えるため、全力で決勝戦に挑みます。",
        "questionKana": "しゅういのおおきな [ _____ ] にこたえるため、ぜんりょくでけっしょうせんにいどみます。",
        "translationId": "Demi memenuhi ekspektasi besar orang di sekitar, saya bertarung sekuat tenaga di final.",
        "correctAnswer": "期待", "options": "期待, 希望, 信頼, 予想",
        "explanation": "Pola 期待に応える bermakna 'memenuhi ekspektasi / harapan orang lain'."
    },
    {
        "id": "q_voc_n3_13", "module": "VOCAB", "targetItemId": "予想", "category": "Analisis & Prediksi", "jlptLevel": 3,
        "questionJa": "今年の経済成長率は、当初の専門家の [ _____ ] を大きく上回った。",
        "questionKana": "ことしのけいざいせいちょうりつは、とうしょのせんもんかの [ _____ ] をおおきくうわまわった。",
        "translationId": "Tingkat pertumbuhan ekonomi tahun ini melampaui prediksi awal para pakar.",
        "correctAnswer": "予想", "options": "予想, 予定, 計画, 希望",
        "explanation": "Prediksi perkiraan data ilmiah disebut 予想 (yosou - prediksi/perkiraan)."
    },
    {
        "id": "q_voc_n3_14", "module": "VOCAB", "targetItemId": "判断", "category": "Keputusan & Akal", "jlptLevel": 3,
        "questionJa": "状況を総合的に分析した上で、冷静な [ _____ ] を下すことが求められます。",
        "questionKana": "じょうきょうをそうごうてきにぶんせきしたうえで、れいせいな [ _____ ] をくだすことがもとめられます。",
        "translationId": "Setelah menganalisis situasi secara menyeluruh, dituntut untuk mengambil keputusan yang bijak.",
        "correctAnswer": "判断", "options": "判断, 決断, 評価, 批判",
        "explanation": "Pola 判断を下す bermakna 'mengambil pertimbangan keputusan logis'."
    },
    {
        "id": "q_voc_n3_15", "module": "VOCAB", "targetItemId": "評価", "category": "Penilaian", "jlptLevel": 3,
        "questionJa": "彼のこれまでの顕著な功績は、社内外から極めて高く [ _____ ] されています。",
        "questionKana": "かれのこれまでのけんちょなこうせきは、しゃないがいからきわめてたかく [ _____ ] されています。",
        "translationId": "Pencapaian prestasinya yang gemilang selama ini diapresiasi sangat tinggi baik di dalam maupun luar kantor.",
        "correctAnswer": "評価", "options": "評価, 批判, 判断, 注目",
        "explanation": "Pola 高く評価される bermakna 'dinilai / diapresiasi sangat tinggi'."
    },
    {
        "id": "q_voc_n3_16", "module": "VOCAB", "targetItemId": "批判", "category": "Kritik & Tanggapan", "jlptLevel": 3,
        "questionJa": "政府の強引な増税方針に対して、メディア各社から厳しい [ _____ ] が集まっている。",
        "questionKana": "せいふのごういんなぞうぜいほうしんにたいして、メディアかくしゃからきびしい [ _____ ] があつまっている。",
        "translationId": "Terhadap kebijakan kenaikan pajak pemerintah yang sepihak, berbagai media melontarkan kritik pedas.",
        "correctAnswer": "批判", "options": "批判, 評価, 避難, 反対",
        "explanation": "Kecaman atau kritik tajam terhadap kebijakan disebut 批判 (hihan - kritik)."
    },
    {
        "id": "q_voc_n3_17", "module": "VOCAB", "targetItemId": "注目", "category": "Sorotan", "jlptLevel": 3,
        "questionJa": "新しく開発されたAI技術は、世界中の企業から大きな [ _____ ] を浴びています。",
        "questionKana": "あたらしくかいはつされたAIぎじゅつは、せかいじゅうのきぎょうからおおきな [ _____ ] をあびています。",
        "translationId": "Teknologi AI yang baru dikembangkan menyedot sorotan perhatian besar dari perusahaan sedunia.",
        "correctAnswer": "注目", "options": "注目, 注意, 観察, 見物",
        "explanation": "Pola 注目を浴びる / 注目を集める bermakna 'menyedot sorotan perhatian umum'."
    },
    {
        "id": "q_voc_n3_18", "module": "VOCAB", "targetItemId": "関心", "category": "Ketertarikan Intelektual", "jlptLevel": 3,
        "questionJa": "最近の若者は、環境問題や持続可能性に対して高い [ _____ ] を寄せています。",
        "questionKana": "さいきんのわかものは、かんきょうもんだいやじぞくかのうせいにたいしてたかい [ _____ ] をよせています。",
        "translationId": "Para pemuda masa kini menaruh kepedulian minat yang tinggi terhadap isu lingkungan dan keberlanjutan.",
        "correctAnswer": "関心", "options": "関心, 感心, 興味, 心配",
        "explanation": "Pola 関心を持つ / 関心を寄せる bermakna 'menaruh perhatian / kepedulian intelektual'."
    },
    {
        "id": "q_voc_n3_19", "module": "VOCAB", "targetItemId": "感心", "category": "Kagum & Apresiasi", "jlptLevel": 3,
        "questionJa": "幼い子供が一人で電車に乗っておばあちゃんを助ける姿を見て、心から [ _____ ] した。",
        "questionKana": "おさないこどもがひとりででんしゃにのっておばあちゃんをたすけるすがたをみて、こころから [ _____ ] した。",
        "translationId": "Melihat anak kecil naik kereta sendiri dan membantu nenek tua, saya sangat kagum dibuatnya.",
        "correctAnswer": "感心", "options": "感心, 関心, 感動, 感謝",
        "explanation": "Kekaguman atas sikap terpuji orang lain disebut 感心 (kanshin - kagum/salut)."
    },
    {
        "id": "q_voc_n3_20", "module": "VOCAB", "targetItemId": "感謝", "category": "Rasa Syukur", "jlptLevel": 3,
        "questionJa": "どんなときも温かく支えてくれた両親に、心からの [ _____ ] の気持ちを伝えました。",
        "questionKana": "どんなときもあたたかくささえてくれたりょうしんに、こころからの [ _____ ] のきもちをつたえました。",
        "translationId": "Kepada orang tua yang selalu mendukung saya, saya sampaikan rasa terima kasih dari lubuk hati.",
        "correctAnswer": "感謝", "options": "感謝, 感激, 感動, 感心",
        "explanation": "Rasa terima kasih mendalam disebut 感謝 (kansha)."
    },
    {
        "id": "q_voc_n3_21", "module": "VOCAB", "targetItemId": "深刻", "category": "Kondisi Masalah", "jlptLevel": 3,
        "questionJa": "若者の人口減少に伴い、地方では労働力不足がますます [ _____ ] な問題となっています。",
        "questionKana": "わかもののにんこうげんしょうにともない、ちほうではろうどうりょくぶそくがますます [ _____ ] なもんだいとなっています。",
        "translationId": "Seiring penurunan populasi pemuda, kekurangan tenaga kerja di daerah menjadi isu yang kian gawat.",
        "correctAnswer": "深刻", "options": "深刻, 厳重, 重大, 困難",
        "explanation": "Permasalahan yang sangat gawat dan pelik disebut 深刻 (shinkoku - gawat/serius)."
    },
    {
        "id": "q_voc_n3_22", "module": "VOCAB", "targetItemId": "困難", "category": "Rintangan & Cobaan", "jlptLevel": 3,
        "questionJa": "前途には数々の [ _____ ] が待ち受けていますが、チーム一丸となって乗り越えます。",
        "questionKana": "ぜんとにはかずかずの [ _____ ] がまちうけていますが、チームいちがんとなってのりこえます。",
        "translationId": "Di depan terbentang berbagai kesulitan rintangan, namun kami bersatu padu melampauinya.",
        "correctAnswer": "困難", "options": "困難, 深刻, 複雑, 邪魔",
        "explanation": "Pola 困難を乗り越える bermakna 'mengatasi rintangan kesulitan hidup'."
    },
    {
        "id": "q_voc_n3_23", "module": "VOCAB", "targetItemId": "解決", "category": "Solusi", "jlptLevel": 3,
        "questionJa": "双方が歩み寄り合意に達したことで、長年争っていた問題が無事に [ _____ ] しました。",
        "questionKana": "そうほうがあゆみよりごういにたっしたことで、ながねんあらそっていたもんだいがぶじに [ _____ ] しました。",
        "translationId": "Dengan kompromi kedua pihak tercapai kesepakatan, sengketa bertahun-tahun selesai tuntas.",
        "correctAnswer": "解決", "options": "解決, 解散, 解答, 解放",
        "explanation": "Pola 問題を解決する bermakna 'menyelesaikan masalah sampai tuntas'."
    },
    {
        "id": "q_voc_n3_24", "module": "VOCAB", "targetItemId": "発展", "category": "Kemajuan", "jlptLevel": 3,
        "questionJa": "高度な科学技術の [ _____ ] により、人々の生活水準は飛躍的に向上しました。",
        "questionKana": "こうどなかがくぎじゅつの [ _____ ] により、ひとびとのせいかつすいじゅんはひやくてきにこうじょうしました。",
        "translationId": "Berkat perkembangan pesat sains teknologi canggih, standar hidup masyarakat melonjak maju.",
        "correctAnswer": "発展", "options": "発展, 拡大, 延長, 増加",
        "explanation": "Perkembangan kemajuan teknologi atau kota disebut 発展 (hatten - perkembangan/kemajuan)."
    },
    {
        "id": "q_voc_n3_25", "module": "VOCAB", "targetItemId": "拡大", "category": "Pertumbuhan Skala", "jlptLevel": 3,
        "questionJa": "事業の海外展開に伴い、来年度は工場の生産規模を大幅に [ _____ ] する計画です。",
        "questionKana": "じぎょうのかいがいてんかいにともない、らいねんどはこうじょうのせいさんきぼをおおはばに [ _____ ] するけいかくです。",
        "translationId": "Seiring ekspansi bisnis ke luar negeri, tahun depan kami berencana memperluas kapasitas produksi pabrik.",
        "correctAnswer": "拡大", "options": "拡大, 発展, 延長, 増加",
        "explanation": "Pola 規模を拡大する bermakna 'memperluas skala / ekspansi ukuran'."
    },
    {
        "id": "q_voc_n3_26", "module": "VOCAB", "targetItemId": "増加", "category": "Kuantitas & Data", "jlptLevel": 3,
        "questionJa": "円安の影響で、日本を訪れる外国人観光客の数が前年より急激に [ _____ ] しました。",
        "questionKana": "えんやすのえいきょうで、にほんをおとずれるがいこくじんかんこうきゃくのかずがぜんねんよりきゅうげきに [ _____ ] しました。",
        "translationId": "Akibat pelemahan yen, jumlah turis asing yang berkunjung ke Jepang meningkat tajam dari tahun lalu.",
        "correctAnswer": "増加", "options": "増加, 拡大, 延長, 発展",
        "explanation": "Pertambahan angka jumlah kuantitas statistik disebut 増加 (zouka - peningkatan angka)."
    },
    {
        "id": "q_voc_n3_27", "module": "VOCAB", "targetItemId": "減少", "category": "Kuantitas & Data", "jlptLevel": 3,
        "questionJa": "少子高齢化が進み、小学校の児童数が年々著しく [ _____ ] しています。",
        "questionKana": "しょうしこうれいかがすすみ、しょうがっこうのじどうすうがねんねんいちじるしく [ _____ ] しています。",
        "translationId": "Seiring penuaan masyarakat dan minimnya kelahiran, murid SD berkurang signifikan tiap tahun.",
        "correctAnswer": "減少", "options": "減少, 低下, 不足, 縮小",
        "explanation": "Pengurangan angka kuantitas statistik disebut 減少 (genshou - penurunan jumlah)."
    },
    {
        "id": "q_voc_n3_28", "module": "VOCAB", "targetItemId": "改善", "category": "Peningkatan Kualitas", "jlptLevel": 3,
        "questionJa": "社員の労働環境を [ _____ ] するために、残業時間の削減に取り組んでいます。",
        "questionKana": "しゃいんのろうどうかんきょうを [ _____ ] するために、ざんぎょうじかんのさくげんにとりくんでいます。",
        "translationId": "Demi memperbaiki kualitas lingkungan kerja karyawan, kami berupaya memangkas jam lembur.",
        "correctAnswer": "改善", "options": "改善, 改造, 改訂, 改革",
        "explanation": "Membuat kondisi yang ada menjadi lebih baik dan nyaman adalah 改善 (kaizen - perbaikan)."
    },
    {
        "id": "q_voc_n3_29", "module": "VOCAB", "targetItemId": "維持", "category": "Kestabilan", "jlptLevel": 3,
        "questionJa": "良好な健康状態を [ _____ ] するには、バランスの取れた食事と適度な運動が不可欠です。",
        "questionKana": "りょうこうなけんこうじょうたいを [ _____ ] するには、バランスのとれたしょくじとてきどなうんどうがふかけつです。",
        "translationId": "Untuk mempertahankan kondisi kesehatan yang prima, pola makan seimbang dan olahraga teratur mutlak diperlukan.",
        "correctAnswer": "維持", "options": "維持, 保存, 管理, 保証",
        "explanation": "Pola 状態を維持する bermakna 'mempertahankan kestabilan kondisi'."
    },
    {
        "id": "q_voc_n3_30", "module": "VOCAB", "targetItemId": "管理", "category": "Manajemen & Kontrol", "jlptLevel": 3,
        "questionJa": "個人情報が外部に漏洩しないよう、データの厳重な [ _____ ] が義務付けられています。",
        "questionKana": "こじんじょうほうがいぶにろうえいしないよう、データのげんじゅうな [ _____ ] がぎむづけられています。",
        "translationId": "Agar data pribadi tidak bocor ke luar, pengelolaan data secara ketat diwajibkan secara tegas.",
        "correctAnswer": "管理", "options": "管理, 維持, 保存, 経営",
        "explanation": "Pengawasan tata kelola sistematis disebut 管理 (kanri - manajemen/kontrol)."
    },
    {
        "id": "q_voc_n3_31", "module": "VOCAB", "targetItemId": "経営", "category": "Bisnis & Manajemen", "jlptLevel": 3,
        "questionJa": "父は三十年間にわたって地元で老舗のレストランを [ _____ ] してきました。",
        "questionKana": "ちちはさんじゅうねんかんにわたってじもとでしにせのレストランを [ _____ ] してきました。",
        "translationId": "Ayah saya mengelola dan menjalankan operasional restoran legendaris di kampung selama 30 tahun.",
        "correctAnswer": "経営", "options": "経営, 管理, 運営, 営業",
        "explanation": "Pola レストランを経営する bermakna 'mengelola bisnis usaha'."
    },
    {
        "id": "q_voc_n3_32", "module": "VOCAB", "targetItemId": "営業", "category": "Bisnis & Penjualan", "jlptLevel": 3,
        "questionJa": "このデパートの平日の [ _____ ] 時間は午前十時から午後八時までです。",
        "questionKana": "このデパートのへいじつの [ _____ ] じかんはごぜんじゅうじからごごはちじまでです。",
        "translationId": "Jam buka operasional perniagaan department store ini pada hari kerja adalah jam 10.00 hingga 20.00.",
        "correctAnswer": "営業", "options": "営業, 経営, 開店, 労働",
        "explanation": "Jam operasional buka niaga toko disebut 営業時間 (eigyou jikan)."
    },
    {
        "id": "q_voc_n3_33", "module": "VOCAB", "targetItemId": "契約", "category": "Hukum Bisnis", "jlptLevel": 3,
        "questionJa": "新居のアパートを借りるために、不動産屋で賃貸 [ _____ ] を結びました。",
        "questionKana": "しんきょのアパートをかりるために、ふどうさんやでちんたい [ _____ ] をむすびました。",
        "translationId": "Untuk menyewa apartemen tempat tinggal baru, saya menandatangani perjanjian sewa di agen properti.",
        "correctAnswer": "契約", "options": "契約, 約束, 協定, 条約",
        "explanation": "Pola 契約を結ぶ (mengikat perjanjian kontrak) memakai 契約 (keiyaku)."
    },
    {
        "id": "q_voc_n3_34", "module": "VOCAB", "targetItemId": "条件", "category": "Kriteria & Syarat", "jlptLevel": 3,
        "questionJa": "提示された労働 [ _____ ] に双方が納得した上で、雇用契約書にサインしました。",
        "questionKana": "ていじされたろうどう [ _____ ] にそうほうがなっとくしたうえで、こようけいやくしょにサインしました。",
        "translationId": "Setelah kedua pihak sepakat atas syarat kerja yang diajukan, surat perjanjian kerja ditandatangani.",
        "correctAnswer": "条件", "options": "条件, 資格, 基準, 規則",
        "explanation": "Syarat ketentuan kesepakatan adalah 条件 (jouken - syarat/kondisi kerja)."
    },
    {
        "id": "q_voc_n3_35", "module": "VOCAB", "targetItemId": "基準", "category": "Tolok Ukur", "jlptLevel": 3,
        "questionJa": "厳しい安全 [ _____ ] をクリアした製品だけが、消費者の元へ出荷されます。",
        "questionKana": "きびしいあんぜん [ _____ ] をクリアしたせいひんだけが、しょうひしゃのもとへしゅっかされます。",
        "translationId": "Hanya produk yang lolos tolok ukur standar keselamatan ketat yang dikirim ke konsumen.",
        "correctAnswer": "基準", "options": "基準, 条件, 規則, 目標",
        "explanation": "Standar patokan tolok ukur resmi disebut 基準 (kijun - standar/patokan)."
    },
    {
        "id": "q_voc_n3_36", "module": "VOCAB", "targetItemId": "目標", "category": "Cita-cita & Target", "jlptLevel": 3,
        "questionJa": "今年中にJLPT N2に満点で合格するという高い [ _____ ] を掲げて勉強しています。",
        "questionKana": "ことしじゅうにJLPT N2にまんてんでごうかくするというたかい [ _____ ] をかかげてべんきょうしています。",
        "translationId": "Saya belajar giat dengan memasang target tinggi untuk lulus JLPT N2 nilai sempurna tahun ini.",
        "correctAnswer": "目標", "options": "目標, 目的, 計画, 予定",
        "explanation": "Pola 目標を掲げる (memasang target capaian) memakai 目標 (mokuhyou - target capaian)."
    },
    {
        "id": "q_voc_n3_37", "module": "VOCAB", "targetItemId": "挑戦", "category": "Keberanian", "jlptLevel": 3,
        "questionJa": "失敗を恐れずに、新しいビジネスの分野に果敢に [ _____ ] し続けます。",
        "questionKana": "しっぱいをおそれずに、あたらしいビジネスのぶんやにかかんに [ _____ ] しつづけます。",
        "translationId": "Tanpa takut gagal, saya terus berani mencoba menantang diri di sektor bisnis baru.",
        "correctAnswer": "挑戦", "options": "挑戦, 競争, 努力, 練習",
        "explanation": "Pola 挑戦する (menantang diri / mengambil tantangan) memakai 挑戦 (chousen)."
    },
    {
        "id": "q_voc_n3_38", "module": "VOCAB", "targetItemId": "競争", "category": "Kompetisi", "jlptLevel": 3,
        "questionJa": "スマートフォン市場では、各メーカーの間で激しい開発 [ _____ ] が繰り広げられている。",
        "questionKana": "スマートフォンしじょうでは、かくメーカーのあいだではげしいかいはつ [ _____ ] がくりひろげられている。",
        "translationId": "Di pasar ponsel pintar, persaingan kompetisi pengembangan produk antar vendor berlangsung sengit.",
        "correctAnswer": "競争", "options": "競争, 挑戦, 争い, 衝突",
        "explanation": "Persaingan perebutan pasar antar pihak disebut 競争 (kyousou - kompetisi/persaingan)."
    },
    {
        "id": "q_voc_n3_39", "module": "VOCAB", "targetItemId": "態度", "category": "Perilaku & Sikap", "jlptLevel": 3,
        "questionJa": "顧客からのクレームに対して、誠意ある真摯な [ _____ ] で耳を傾けました。",
        "questionKana": "こきゃくからのクレームにたいして、せいいあるしんしな [ _____ ] でみみをかたむけました。",
        "translationId": "Menghadapi keluhan pelanggan, kami mendengarkan dengan sikap sungguh-sungguh dan tulus.",
        "correctAnswer": "態度", "options": "態度, 行動, 様子, 表情",
        "explanation": "Sikap gestur pembawaan diri terhadap orang lain disebut 態度 (taido - sikap/attitude)."
    },
    {
        "id": "q_voc_n3_40", "module": "VOCAB", "targetItemId": "表情", "category": "Raut Wajah", "jlptLevel": 3,
        "questionJa": "合格通知を受け取った彼の顔には、満面の笑みと喜びの [ _____ ] が浮かんでいた。",
        "questionKana": "ごうかくつうちをうけとったかれのかおには、まんめんのえみとよろこびの [ _____ ] がうかんでいた。",
        "translationId": "Di wajahnya yang menerima surat kelulusan, terpancar senyum merekah dan ekspresi kebahagiaan.",
        "correctAnswer": "表情", "options": "表情, 態度, 様子, 感情",
        "explanation": "Raut muka ekspresi wajah manusia disebut 表情 (hyoujou - ekspresi wajah)."
    },
    {
        "id": "q_voc_n3_41", "module": "VOCAB", "targetItemId": "様子", "category": "Kondisi Keadaan", "jlptLevel": 3,
        "questionJa": "彼女はどこか浮かない [ _____ ] で、ため息ばかりついていた。",
        "questionKana": "かのじょはどこかうかない [ _____ ] で、ためいきばかりついていた。",
        "translationId": "Gerak-gerik keadaannya tampak murung, dia hanya menghela napas berkali-kali.",
        "correctAnswer": "様子", "options": "様子, 状態, 状況, 態度",
        "explanation": "Gerak-gerik keadaan yang tampak dari luar disebut 様子 (yousu)."
    },
    {
        "id": "q_voc_n3_42", "module": "VOCAB", "targetItemId": "状態", "category": "Kondisi Fisik", "jlptLevel": 3,
        "questionJa": "定期点検のおかげで、工場の設備は極めて良好な [ _____ ] を保っています。",
        "questionKana": "ていきてんけんのおかげで、こうじょうのせつびはきわめてりょうこうな [ _____ ] をたもっています。",
        "translationId": "Berkat inspeksi rutin, fasilitas mesin pabrik terjaga dalam kondisi yang sangat prima.",
        "correctAnswer": "状態", "options": "状態, 状況, 様子, 態度",
        "explanation": "Kondisi fisik material mesin atau benda disebut 状態 (joutai - status/kondisi)."
    },
    {
        "id": "q_voc_n3_43", "module": "VOCAB", "targetItemId": "状況", "category": "Situasi Keadaan", "jlptLevel": 3,
        "questionJa": "事故現場の詳しい [ _____ ] を把握するため、警察が関係者に聞き取り調査を行っている。",
        "questionKana": "じこげんばのくわしい [ _____ ] をはあくするため、けいさつがかんけいしゃにききとりちょうさをおこなっている。",
        "translationId": "Untuk memahami situasi keadaan di TKP kecelakaan secara rinci, polisi memeriksa saksi terkait.",
        "correctAnswer": "状況", "options": "状況, 状態, 様子, 環境",
        "explanation": "Konstelasi situasi dinamika lapangan disebut 状況 (joukyou - situasi/keadaan)."
    },
    {
        "id": "q_voc_n3_44", "module": "VOCAB", "targetItemId": "立場", "category": "Posisi Sosial", "jlptLevel": 3,
        "questionJa": "相手の [ _____ ] に立って物事を考えることが、円滑な人間関係を築く秘訣です。",
        "questionKana": "あいての [ _____ ] にたってものごとをかんがえることが、えんかつなにんげんかんけいをきずくひけつです。",
        "translationId": "Berpikir dengan menempatkan diri pada sudut pandang posisi orang lain adalah kunci membina relasi harmonis.",
        "correctAnswer": "立場", "options": "立場, 場所, 地位, 役職",
        "explanation": "Pola 相手の立場に立つ (menempatkan diri di posisi orang lain) memakai 立場 (tachiba)."
    },
    {
        "id": "q_voc_n3_45", "module": "VOCAB", "targetItemId": "資格", "category": "Kualifikasi", "jlptLevel": 3,
        "questionJa": "弁護士として法廷に立つには、国家試験に合格して法曹 [ _____ ] を得る必要がある。",
        "questionKana": "べんごしとしてほうていにたつには、こっかしけんにごうかくしてほうそう [ _____ ] をえるひつようがある。",
        "translationId": "Untuk berdiri di pengadilan sebagai pengacara, wajib lulus ujian negara dan memperoleh lisensi kualifikasi hukum.",
        "correctAnswer": "資格", "options": "資格, 条件, 権利, 義務",
        "explanation": "Lisensi hukum resmi disebut 資格 (shikaku)."
    },
    {
        "id": "q_voc_n3_46", "module": "VOCAB", "targetItemId": "能力", "category": "Kemampuan & Bakat", "jlptLevel": 3,
        "questionJa": "彼女は外国語を素早く習得する優れた語学 [ _____ ] を持っている。",
        "questionKana": "かのじょはがいこくごをすばやくしゅうとくするすぐれたごがく [ _____ ] をもっている。",
        "translationId": "Dia memiliki kecakapan kemampuan linguistik unggul dalam menguasai bahasa asing secara cepat.",
        "correctAnswer": "能力", "options": "能力, 実力, 才能, 資格",
        "explanation": "Kecakapan kapasitas kemampuan disebut 能力 (nouryoku - kemampuan/kapasitas)."
    },
    {
        "id": "q_voc_n3_47", "module": "VOCAB", "targetItemId": "才能", "category": "Bakat Alami", "jlptLevel": 3,
        "questionJa": "彼は幼い頃から絵画の分野で非凡な [ _____ ] を発揮していた。",
        "questionKana": "かれはおさないころからかいがのぶんやでひぼんな [ _____ ] をはっきしていた。",
        "translationId": "Sejak masih kecil dia sudah memperlihatkan talenta bakat luar biasa di bidang seni lukis.",
        "correctAnswer": "才能", "options": "才能, 能力, 実力, 資格",
        "explanation": "Bakat alami bawaan sejak lahir disebut 才能 (sainou - talenta/bakat)."
    },
    {
        "id": "q_voc_n3_48", "module": "VOCAB", "targetItemId": "技術", "category": "Teknologi & Keterampilan", "jlptLevel": 3,
        "questionJa": "日本の伝統工芸を支える熟練職人の高度な [ _____ ] は、後世に継承されるべきだ。",
        "questionKana": "にほんのでんとうこうげいをささえるじゅくれんしょくにんのこうどな [ _____ ] は、こうせいにけいしょうされるべきだ。",
        "translationId": "Keahlian teknik tingkat tinggi para pengrajin ulung penyokong kriya tradisional Jepang patut diwariskan.",
        "correctAnswer": "技術", "options": "技術, 芸術, 学問, 知識",
        "explanation": "Keterampilan teknik terasah disebut 技術 (gijutsu - teknik/teknologi)."
    },
    {
        "id": "q_voc_n3_49", "module": "VOCAB", "targetItemId": "知識", "category": "Pengetahuan & Intelek", "jlptLevel": 3,
        "questionJa": "読書を通じて幅広い教養と専門的な [ _____ ] を身につけることができます。",
        "questionKana": "どくしょをつうじてはばひろいきょうようとせんもんてきな [ _____ ] をみにつけることができます。",
        "translationId": "Melalui membaca buku kita dapat menguasai wawasan luas dan pengetahuan spesialis yang mendalam.",
        "correctAnswer": "知識", "options": "知識, 意識, 技術, 情報",
        "explanation": "Wawasan ilmu pengetahuan disebut 知識 (chishiki - pengetahuan)."
    },
    {
        "id": "q_voc_n3_50", "module": "VOCAB", "targetItemId": "意識", "category": "Kesadaran Batin", "jlptLevel": 3,
        "questionJa": "健康診断で数値を指摘されたことで、食生活を見直す高い [ _____ ] が芽生えた。",
        "questionKana": "けんこうしんだんですうちをしてきされたことで、しょくせいかつをみなおすたかい [ _____ ] がめばえた。",
        "translationId": "Ditegur oleh hasil cek kesehatan memicu tumbuhnya kesadaran tinggi untuk memperbaiki pola makan.",
        "correctAnswer": "意識", "options": "意識, 知識, 意思, 意見",
        "explanation": "Kesadaran batin / mindset disebut 意識 (ishiki - kesadaran/mindset)."
    }
]
