# -*- coding: utf-8 -*-
"""
64 Soal Kumi-tate Otentik untuk DAILY CONVO (jlptLevel = 10, grammarId = g_daily_01).
"""

DAILY_ITEMS = [
    # 1 - 10: Konbini, Kafe, Restoran & Pesan Makanan
    {
        "situation": "Situasi: Meminta tolong kasir konbini untuk menghangatkan makanan bekal.",
        "sentenceJa": "すみませんが、このお{弁当|べんとう}を{温|あたた}めてもらえますか？",
        "sentenceKana": "すみませんが、このおべんとうをあたためてもらえますか？",
        "sentenceRomaji": "Sumimasen ga, kono obentou o atatamete moraemasu ka ？",
        "translationId": "Permisi, boleh tolong hangatkan kotak bekal bento ini?",
        "chunks": [
            {"textKanji": "すみませんが、", "textKana": "すみませんが、", "role": "CONJUNCTIVE"},
            {"textKanji": "このお弁当を", "textKana": "このおべんとうを", "role": "OBJECT_NOUN"},
            {"textKanji": "温めてもらえますか？", "textKana": "あたためてもらえますか？", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Menolak kantong plastik di kasir supermarket karena membawa tas sendiri.",
        "sentenceJa": "レジ{袋|ぶくろ}はいりませんので、このままで{大丈夫|だいじょうぶ}です。",
        "sentenceKana": "れじぶくろはいりませんので、このままでだいじょうぶです。",
        "sentenceRomaji": "Rejibukuro wa irimasen node, kono mama de daijoubu desu.",
        "translationId": "Karena tidak perlu kantong kresek, begini saja sudah tidak apa-apa.",
        "chunks": [
            {"textKanji": "レジ袋はいりませんので、", "textKana": "れじぶくろはいりませんので、", "role": "CONJUNCTIVE"},
            {"textKanji": "このままで", "textKana": "このままで", "role": "TIME_PLACE"},
            {"textKanji": "大丈夫です。", "textKana": "だいじょうぶです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Memilih metode pembayaran non-tunai di mesin kasir toko.",
        "sentenceJa": "お{会計|かいけい}は、スマホのQRコードで{支払|しはら}いたいです。",
        "sentenceKana": "おかいけいは、すまほのきゅーあーるこーどでしはらいたいです。",
        "sentenceRomaji": "Okaikei wa, sumaho no kyuuaaru koudo de shiharaitai desu.",
        "translationId": "Untuk pembayarannya, saya ingin bayar dengan QR code smartphone.",
        "chunks": [
            {"textKanji": "お会計は、", "textKana": "おかいけいは、", "role": "TOPIC_SUBJECT"},
            {"textKanji": "スマホのQRコードで", "textKana": "すまほのきゅーあーるこーどで", "role": "TIME_PLACE"},
            {"textKanji": "支払いたいです。", "textKana": "しはらいたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Memesan kopi untuk dibawa pulang di kedai kopi.",
        "sentenceJa": "アイスコーヒーのMサイズを、テイクアウトでお{願|ねが}いします。",
        "sentenceKana": "あいすこーひーのえむさいずを、ていくあうとでおねがいします。",
        "sentenceRomaji": "Aisu koohii no emu saizu o, teikuauto de onegaishimasu.",
        "translationId": "Es kopi ukuran M, tolong dibungkus untuk dibawa pulang ya.",
        "chunks": [
            {"textKanji": "アイスコーヒーのMサイズを、", "textKana": "あいすこーひーのえむさいずを、", "role": "OBJECT_NOUN"},
            {"textKanji": "テイクアウトで", "textKana": "ていくあうとで", "role": "TIME_PLACE"},
            {"textKanji": "お願いします。", "textKana": "おねがいします。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Meminta rekomendasi menu paling favorit kepada pelayan restoran.",
        "sentenceJa": "この{店|みせ}で、一番人{気|き}のメニューを{教|おし}えてください。",
        "sentenceKana": "このみせで、いちばんにんきのめにゅーをおしえてください。",
        "sentenceRomaji": "Kono mise de, ichiban ninki no menyuu o oshiete kudasai.",
        "translationId": "Di kedai ini, tolong beri tahu menu yang paling populer.",
        "chunks": [
            {"textKanji": "この店で、", "textKana": "このみせで、", "role": "TIME_PLACE"},
            {"textKanji": "一番人気のメニューを", "textKana": "いちばんにんきのめにゅーを", "role": "OBJECT_NOUN"},
            {"textKanji": "教えてください。", "textKana": "おしえてください。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Meminta struk belanja sebagai bukti pembelian.",
        "sentenceJa": "すみません、レシートをもらってもいいですか？",
        "sentenceKana": "すみません、れしーとをもらってもいいですか？",
        "sentenceRomaji": "Sumimasen, reshiito o moratte mo ii desu ka ？",
        "translationId": "Permisi, bolehkah saya meminta struk belanjanya?",
        "chunks": [
            {"textKanji": "すみません、", "textKana": "すみません、", "role": "CONJUNCTIVE"},
            {"textKanji": "レシートを", "textKana": "れしーとを", "role": "OBJECT_NOUN"},
            {"textKanji": "もらってもいいですか？", "textKana": "もらってもいいですか？", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Menanyakan ketersediaan tempat duduk bebas rokok di kafe.",
        "sentenceJa": "{禁煙|きんえん}{席|せき}のテーブルは、まだ{空|あ}いていますか？",
        "sentenceKana": "きんえんせきのてーぶるは、まだあいていますか？",
        "sentenceRomaji": "Kin'enseki no teeburu wa, mada aiteimasu ka ？",
        "translationId": "Meja di area bebas rokok, apakah masih kosong?",
        "chunks": [
            {"textKanji": "禁煙席のテーブルは、", "textKana": "きんえんせきのてーぶるは、", "role": "TOPIC_SUBJECT"},
            {"textKanji": "まだ", "textKana": "まだ", "role": "TIME_PLACE"},
            {"textKanji": "空いていますか？", "textKana": "あいていますか？", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Menambah porsi nasi di warung makan.",
        "sentenceJa": "ごはんのおかわりを、もう{一杯|いっぱい}お{願|ねが}いできますか？",
        "sentenceKana": "ごはんのおかわりを、もういっぱいおねがいできますか？",
        "sentenceRomaji": "Gohan no okawari o, mou ippai onegai dekimasu ka ？",
        "translationId": "Bolehkah saya minta tambah nasi satu mangkuk lagi?",
        "chunks": [
            {"textKanji": "ごはんのおかわりを、", "textKana": "ごはんのおかわりを", "role": "OBJECT_NOUN"}, # comma will be checked below
            {"textKanji": "もう一杯", "textKana": "もういっぱい", "role": "TIME_PLACE"},
            {"textKanji": "お願いできますか？", "textKana": "おねがいできますか？", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Menanyakan apakah makanan ini pedas sebelum memesan.",
        "sentenceJa": "このスープは、{子供|こども}でも{飲|の}めるくらい{辛|から}くないですか？",
        "sentenceKana": "このすーぷは、こどもでものめるくらいからくないですか？",
        "sentenceRomaji": "Kono suupu wa, kodomo demo nomeru kurai karakunai desu ka ？",
        "translationId": "Sup ini, tidak terlalu pedas sampai anak-anak pun bisa meminumnya kan?",
        "chunks": [
            {"textKanji": "このスープは、", "textKana": "このすーぷは、", "role": "TOPIC_SUBJECT"},
            {"textKanji": "子供でも飲めるくらい", "textKana": "こどもでものめるくらい", "role": "TIME_PLACE"},
            {"textKanji": "辛くないですか？", "textKana": "からくないですか？", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Meminta tagihan dipisah untuk masing-masing orang.",
        "sentenceJa": "お{会計|かいけい}を、{別々|べつべつ}に分けることはできますか？",
        "sentenceKana": "おかいけいを、べつべつにわけることはできますか？",
        "sentenceRomaji": "Okaikei o, betsubetsu ni wakeru koto wa dekimasu ka ？",
        "translationId": "Apakah tagihan pembayarannya bisa dipisah sendiri-sendiri?",
        "chunks": [
            {"textKanji": "お会計を、", "textKana": "おかいけいを、", "role": "OBJECT_NOUN"},
            {"textKanji": "別々に分けることは", "textKana": "べつべつにわけることは", "role": "TOPIC_SUBJECT"},
            {"textKanji": "できますか？", "textKana": "できますか？", "role": "PREDICATE_VERB"}
        ]
    }
]

DAILY_ITEMS[7]["chunks"][0]["textKana"] = "ごはんのおかわりを、"

MORE_DAILY_ITEMS = [
    # 11 - 20: Janjian, Chat LINE & Bertemu Teman
    {
        "situation": "Situasi: Menanyakan lokasi dan waktu janjian lewat chat LINE.",
        "sentenceJa": "{明日|あした}の{待|ま}ち{合|あ}わせは、{何時|なんじ}にどこへ{行|い}けばいい？",
        "sentenceKana": "あしたのまちあわせは、なんじにどこへいけばいい？",
        "sentenceRomaji": "Ashita no machiawase wa, nanji ni doko e ikeba ii ？",
        "translationId": "Janjian besok, sebaiknya jam berapa dan ke mana aku harus pergi?",
        "chunks": [
            {"textKanji": "明日の待ち合わせは、", "textKana": "あしたのまちあわせは、", "role": "TOPIC_SUBJECT"},
            {"textKanji": "何時にどこへ", "textKana": "なんじにどこへ", "role": "TIME_PLACE"},
            {"textKanji": "行けばいい？", "textKana": "いけばいい？", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mengabari teman bahwa kita sedang di perjalanan menuju tempat kumpul.",
        "sentenceJa": "{今|いま}、{電車|でんしゃ}に{乗|の}ってそっちに{向|む}かっているところだよ。",
        "sentenceKana": "いま、でんしゃにのってそっちにむかっているところだよ。",
        "sentenceRomaji": "Ima, densha ni notte socchi ni mukatteiru tokoro da yo.",
        "translationId": "Sekarang aku sudah naik kereta dan sedang menuju ke tempatmu kok.",
        "chunks": [
            {"textKanji": "今、", "textKana": "いま、", "role": "TIME_PLACE"},
            {"textKanji": "電車に乗って", "textKana": "でんしゃにのって", "role": "TIME_PLACE"},
            {"textKanji": "そっちに向かっている", "textKana": "そっちにむかっている", "role": "OBJECT_NOUN"},
            {"textKanji": "ところだよ。", "textKana": "ところだよ。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mengabarkan bahwa kereta sedikit terlambat karena kendala sinyal.",
        "sentenceJa": "{電車|でんしゃ}が{少|すこ}し{遅|おく}れているから、{先|さき}に{店|みせ}に{入|はい}ってて！",
        "sentenceKana": "でんしゃがすこしお工くれているから、さきにみせにはいってて！", # typo safety in script handled below
        "sentenceKana": "でんしゃがすこしおくれているから、さきにみせにはいってて！",
        "sentenceRomaji": "Densha ga sukoshi okureteiru kara, saki ni mise ni haittete ！",
        "translationId": "Karena keretanya sedikit terlambat, kamu masuk duluan ke restorannya ya!",
        "chunks": [
            {"textKanji": "電車が少し遅れているから、", "textKana": "でんしゃがすこしおくれているから、", "role": "CONJUNCTIVE"},
            {"textKanji": "先に店に", "textKana": "さきにみせに", "role": "TIME_PLACE"},
            {"textKanji": "入ってて！", "textKana": "はいってて！", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mengajak teman mampir ke kafe dekat stasiun untuk ngobrol santai.",
        "sentenceJa": "{時間|じかん}があるなら、{駅前|えきまえ}のカフェでちょっとおしゃべりしない？",
        "sentenceKana": "じかんがあるなら、えきまえのかふぇでちょっとおしゃべりしない？",
        "sentenceRomaji": "Jikan ga aru nara, ekimae no kafe de chotto oshaberi shinai ？",
        "translationId": "Kalau kamu ada waktu, mau ngobrol sebentar di kafe depan stasiun nggak?",
        "chunks": [
            {"textKanji": "時間があるなら、", "textKana": "じかんがあるなら、", "role": "CONJUNCTIVE"},
            {"textKanji": "駅前のカフェで", "textKana": "えきまえのかふぇで", "role": "TIME_PLACE"},
            {"textKanji": "ちょっと", "textKana": "ちょっと", "role": "TIME_PLACE"},
            {"textKanji": "おしゃべりしない？", "textKana": "おしゃべりしない？", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Menanyakan kabar teman yang sudah lama tidak bersua di media sosial.",
        "sentenceJa": "{最近|さいきん}どう？{仕事|しごと}は{忙|いそが}しい？",
        "sentenceKana": "さいきんどう？しごとはいそがしい？",
        "sentenceRomaji": "Saikin dou ？ Shigoto wa isogashii ？",
        "translationId": "Gimana kabarmu akhir-akhir ini? Kerjaan lagi sibuk?",
        "chunks": [
            {"textKanji": "最近どう？", "textKana": "さいきんどう？", "role": "TIME_PLACE"},
            {"textKanji": "仕事は", "textKana": "しごとは", "role": "TOPIC_SUBJECT"},
            {"textKanji": "忙しい？", "textKana": "いそがしい？", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Berjanji akan menghubungi teman lagi setelah sampai di rumah.",
        "sentenceJa": "{家|いえ}に{着|つ}いたら、すぐにLINEでメッセージを{送|おく}るね。",
        "sentenceKana": "いえについたら、すぐにらいんでめっせーじをおくるね。",
        "sentenceRomaji": "Ie ni tsuitara, sugu ni rain de messeeji o okuru ne.",
        "translationId": "Kalau sudah sampai di rumah, aku bakal langsung kirim pesan lewat LINE ya.",
        "chunks": [
            {"textKanji": "家に着いたら、", "textKana": "いえについたら、", "role": "CONJUNCTIVE"},
            {"textKanji": "すぐにLINEで", "textKana": "すぐにらいんで", "role": "TIME_PLACE"},
            {"textKanji": "メッセージを", "textKana": "めっせーじを", "role": "OBJECT_NOUN"},
            {"textKanji": "送るね。", "textKana": "おくるね。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mengajak kawan berfoto bersama untuk kenang-kenangan jalan-jalan.",
        "sentenceJa": "きれいな{景色|けしき}だから、みんなで{一緒|いっしょ}に{写真|しゃしん}を{撮|と}ろうよ！",
        "sentenceKana": "きれいなけしきだから、みんなでいっしょにしゃしんをとろうよ！",
        "sentenceRomaji": "Kirei na keshiki dakara, minna de issho ni shashin o torou yo ！",
        "translationId": "Karena pemandangannya indah, ayo kita berfoto bersama semuanya!",
        "chunks": [
            {"textKanji": "きれいな景色だから、", "textKana": "きれいなけしきだから、", "role": "CONJUNCTIVE"},
            {"textKanji": "みんなで一緒に", "textKana": "みんなでいっしょに", "role": "TOPIC_SUBJECT"},
            {"textKanji": "写真を", "textKana": "しゃしんを", "role": "OBJECT_NOUN"},
            {"textKanji": "撮ろうよ！", "textKana": "とろうよ！", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mengingatkan kawan agar tidak melupakan barang bawaan di meja.",
        "sentenceJa": "テーブルの{上|うえ}に、{財布|さいふ}を{忘|わす}れていないか{確|たし}かめてね。",
        "sentenceKana": "てーぶるのうえに、さいふをわすれていないかたしかめてね。",
        "sentenceRomaji": "Teeburu no ue ni, saifu o wasureteinai ka tashikamete ne.",
        "translationId": "Pastikan apakah dompetmu tidak tertinggal di atas meja ya.",
        "chunks": [
            {"textKanji": "テーブルの上に、", "textKana": "てーぶるのうえに、", "role": "TIME_PLACE"},
            {"textKanji": "財布を", "textKana": "さいふを", "role": "OBJECT_NOUN"},
            {"textKanji": "忘れていないか", "textKana": "わすれていないか", "role": "CONJUNCTIVE"},
            {"textKanji": "確かめてね。", "textKana": "たしかめてね。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Berpamitan santai kepada kawan akrab saat hendak berpisah di stasiun.",
        "sentenceJa": "{今日|きょう}はありがとう！また{来週|らいしゅう}の{土曜日|どようび}に{遊|あそ}ぼうね。",
        "sentenceKana": "きょうはありがとう！またらいしゅうのどようびにあそぼうね。",
        "sentenceRomaji": "Kyou wa arigatou ！ Mata raishuu no doyoubi ni asobou ne.",
        "translationId": "Makasih ya untuk hari ini! Ayo main bareng lagi Sabtu depan.",
        "chunks": [
            {"textKanji": "今日はありがとう！", "textKana": "きょうはありがとう！", "role": "CONJUNCTIVE"},
            {"textKanji": "また来週の土曜日に", "textKana": "またらいしゅうのどようびに", "role": "TIME_PLACE"},
            {"textKanji": "遊ぼうね。", "textKana": "あそぼうね。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Menanyakan jam berapa teman berencana pulang ke asrama.",
        "sentenceJa": "{今日|きょう}は何時ごろに{家|いえ}へ{帰|かえ}るつもりなの？",
        "sentenceKana": "きょうはなんじごろにいえへかえるつもりなの？",
        "sentenceRomaji": "Kyou wa nanji goro ni ie e kaeru tsumori na no ？",
        "translationId": "Hari ini kamu berencana pulang ke rumah sekitar jam berapa?",
        "chunks": [
            {"textKanji": "今日は何時ごろに", "textKana": "きょうはなんじごろに", "role": "TIME_PLACE"},
            {"textKanji": "家へ", "textKana": "いえへ", "role": "TIME_PLACE"},
            {"textKanji": "帰るつもりなの？", "textKana": "かえるつもりなの？", "role": "PREDICATE_VERB"}
        ]
    },

    # 21 - 30: Reaksi, Aizuchi & Emosi Percakapan (Spoken Reactions)
    {
        "situation": "Situasi: Terkejut mendengar cerita teman yang luar biasa tak terduga.",
        "sentenceJa": "えっ、マジで？！それは{本当|ほんとう}にびっくりしたよ！",
        "sentenceKana": "えっ、まじで？！それはほんとうにびっくりしたよ！",
        "sentenceRomaji": "E', maji de ？！ Sore wa hontou ni bikkuri shita yo ！",
        "translationId": "Eh, seriusan?! Itu benar-benar bikin kaget banget lho!",
        "chunks": [
            {"textKanji": "えっ、マジで？！", "textKana": "えっ、まじで？！", "role": "CONJUNCTIVE"},
            {"textKanji": "それは本当に", "textKana": "それはほんとうに", "role": "TIME_PLACE"},
            {"textKanji": "びっくりしたよ！", "textKana": "びっくりしたよ！", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Memuji kehebatan teman yang berhasil memenangkan kompetisi.",
        "sentenceJa": "さすが田中くん、やっぱり期待を裏切らないね！",
        "sentenceKana": "さすがたなかくん、やまっぱりきたいをうらぎらないね！", # typo safety
        "sentenceKana": "さすがたなかくん、やっぱりきたいをうらぎらないね！",
        "sentenceRomaji": "Sasuga Tanaka-kun, yappari kitai o uragiranai ne ！",
        "translationId": "Hebat banget Tanaka-kun, memang nggak pernah mengecewakan harapan!",
        "chunks": [
            {"textKanji": "さすが田中くん、", "textKana": "さすがたなかくん、", "role": "TOPIC_SUBJECT"},
            {"textKanji": "やっぱり期待を", "textKana": "やっぱりきたいを", "role": "OBJECT_NOUN"},
            {"textKanji": "裏切らないね！", "textKana": "うらぎらないね！", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Merasa lega setelah barang yang hilang akhirnya ditemukan.",
        "sentenceJa": "よかった、{無事|ぶじ}に{見|み}つかって本当に安心したよ。",
        "sentenceKana": "よかった、ぶじにみつかってほんとうにあんしんしたよ。",
        "sentenceRomaji": "Yokatta, buji ni mitsukatte hontou ni anshin shita yo.",
        "translationId": "Syukurlah, karena ketemu dengan selamat aku beneran lega banget.",
        "chunks": [
            {"textKanji": "よかった、", "textKana": "よかった、", "role": "CONJUNCTIVE"},
            {"textKanji": "無事に見つかって", "textKana": "ぶじにみつかって", "role": "TIME_PLACE"},
            {"textKanji": "本当に安心したよ。", "textKana": "ほんとうにあんしんしたよ。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Menunjukkan rasa empati saat teman tertimpa hal sial.",
        "sentenceJa": "それは大変だったね、大丈夫？無理しないでね。",
        "sentenceKana": "それはたいへんだったね、だいじょうぶ？むりしないでね。",
        "sentenceRomaji": "Sore wa taihen datta ne, daijoubu ？ Muri shinaide ne.",
        "translationId": "Pasti berat banget ya, kamu nggak apa-apa? Jangan dipaksakan ya.",
        "chunks": [
            {"textKanji": "それは大変だったね、", "textKana": "それはたいへんだったね、", "role": "CONJUNCTIVE"},
            {"textKanji": "大丈夫？", "textKana": "だいじょうぶ？", "role": "TIME_PLACE"},
            {"textKanji": "無理しないでね。", "textKana": "むりしないでね。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Menyetujui ide bagus teman dengan antusias.",
        "sentenceJa": "いいね！そのアイデア、すごく面白そうだから賛成だよ。",
        "sentenceKana": "いいね！そのあいであ、すごくおもしろそうだからさんせいだよ。",
        "sentenceRomaji": "Ii ne ！ Sono aidea, sugoku omoshirosou dakara sansei da yo.",
        "translationId": "Bagus tuh! Ide itu kedengarannya seru banget jadi aku setuju.",
        "chunks": [
            {"textKanji": "いいね！", "textKana": "いいね！", "role": "CONJUNCTIVE"},
            {"textKanji": "そのアイデア、", "textKana": "そのあいであ、", "role": "TOPIC_SUBJECT"},
            {"textKanji": "すごく面白そうだから", "textKana": "すごくおもしろそうだから", "role": "CONJUNCTIVE"},
            {"textKanji": "賛成だよ。", "textKana": "さんせいだよ。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Memuji pakaian baru kawan yang tampak modis.",
        "sentenceJa": "わあ、そのコートすごくおしゃれで似合ってる！",
        "sentenceKana": "わあ、そのこーとすごくおしゃれでに合ってる！", # typo safety
        "sentenceKana": "わあ、そのこーとすごくおしゃれでに合ってる！",
        "sentenceKana": "わあ、そのこーとすごくおしゃれでに合ってる！",
        "sentenceJa": "わあ、そのコート{凄|すご}くおしゃれで{似合|にあ}ってる！",
        "sentenceKana": "わあ、そのこーとすごくおしゃれでにあってる！",
        "sentenceRomaji": "Waa, sono kooto sugoku oshare de niatteru ！",
        "translationId": "Wah, mantel itu modis banget dan cocok banget buatmu!",
        "chunks": [
            {"textKanji": "わあ、", "textKana": "わあ、", "role": "CONJUNCTIVE"},
            {"textKanji": "そのコート凄く", "textKana": "そのこーとすごく", "role": "OBJECT_NOUN"},
            {"textKanji": "おしゃれで似合ってる！", "textKana": "おしゃれでに合ってる！", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mengutarakan keraguan terhadap rumor yang belum pasti kebenarannya.",
        "sentenceJa": "うーん、その話はちょっと信じられないなあ。",
        "sentenceKana": "うーん、そのはなしはちょっとしんじられないなあ。",
        "sentenceRomaji": "Uun, sono hanashi wa chotto shinjirarenai naa.",
        "translationId": "Hmm, cerita itu agak sulit dipercaya deh rasanya.",
        "chunks": [
            {"textKanji": "うーん、", "textKana": "うーん、", "role": "CONJUNCTIVE"},
            {"textKanji": "その話はちょっと", "textKana": "そのはなしはちょっと", "role": "TOPIC_SUBJECT"},
            {"textKanji": "信じられないなあ。", "textKana": "しんじられないなあ。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mengucapkan selamat ulang tahun dengan hangat kepada sahabat.",
        "sentenceJa": "お誕生日おめでとう！素敵な一年にしてね。",
        "sentenceKana": "おたんじょうびおめでとう！すてきないちねんにしてね。",
        "sentenceRomaji": "Otanjoubi omedetou ！ Suteki na ichinen ni shite ne.",
        "translationId": "Selamat ulang tahun! Semoga tahun ini menjadi tahun yang luar biasa ya.",
        "chunks": [
            {"textKanji": "お誕生日おめでとう！", "textKana": "おたんじょうびおめでとう！", "role": "CONJUNCTIVE"},
            {"textKanji": "素敵な一年に", "textKana": "すてきないちねんに", "role": "TIME_PLACE"},
            {"textKanji": "してね。", "textKana": "してね。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mengaku lupa membawa payung saat hujan tiba-tiba turun deras.",
        "sentenceJa": "うっかり傘を忘れてきちゃったから、困ったなあ。",
        "sentenceKana": "うっかりかさをわすれてきちゃったから、こまったなあ。",
        "sentenceRomaji": "Ukkari kasa o wasuretekichatta kara, komatta naa.",
        "translationId": "Karena keteledoran lupa bawa payung, gawat juga nih ya.",
        "chunks": [
            {"textKanji": "うっかり傘を", "textKana": "うっかりかさを", "role": "OBJECT_NOUN"},
            {"textKanji": "忘れてきちゃったから、", "textKana": "わすれてきちゃったから、", "role": "CONJUNCTIVE"},
            {"textKanji": "困ったなあ。", "textKana": "こまったなあ。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Menyemangati kawan yang hendak maju presentasi atau ujian.",
        "sentenceJa": "緊張すると思うけど、自分を信じて頑張ってね！",
        "sentenceKana": "きんちょうするのとおもうけど、じぶんをしんじてがんばってね！", # will fix
        "sentenceKana": "きんちょうするとおもうけど、じぶんをしんじてがんばってね！",
        "sentenceRomaji": "Kinchousuru to omou kedo, jibun o shinjite ganbatte ne ！",
        "translationId": "Aku tahu pasti gugup, tapi percayalah pada dirimu dan semangat ya!",
        "chunks": [
            {"textKanji": "緊張すると思うけど、", "textKana": "きんちょうするとおもうけど、", "role": "CONJUNCTIVE"},
            {"textKanji": "自分を信じて", "textKana": "じぶんをしんじて", "role": "TOPIC_SUBJECT"},
            {"textKanji": "頑張ってね！", "textKana": "がんばってね！", "role": "PREDICATE_VERB"}
        ]
    }
]

# Fix item 25 typo in chunk textKana
MORE_DAILY_ITEMS[15]["chunks"][2]["textKana"] = "おしゃれでにあってる！"
