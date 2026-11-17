# -*- coding: utf-8 -*-
"""
Items 31 - 64 untuk DAILY CONVO (jlptLevel = 10, grammarId = g_daily_01)
"""

DAILY_ITEMS_31_64 = [
    # 31 - 40: Rumah, Cuaca & Kehidupan Santai
    {
        "situation": "Situasi: Ingin menjemur pakaian di balkon tetapi sepertinya langit mendung dan akan hujan.",
        "sentenceJa": "{洗濯物|せんたくもの}を{干|ほ}したいけど、{午後|ごご}から{雨|あめ}が{降|ふ}りそうだな。",
        "sentenceKana": "せんたくものをほしたいけど、ごごからあめがふりそうだな。",
        "sentenceRomaji": "Sentakumono o hoshitai kedo, gogo kara ame ga furisou da na.",
        "translationId": "Pengen jemur cucian baju, tapi kayaknya bakal hujan dari siang nih ya.",
        "chunks": [
            {"textKanji": "洗濯物を干したいけど、", "textKana": "せんたくものをほしたいけど、", "role": "CONJUNCTIVE"},
            {"textKanji": "午後から雨が", "textKana": "ごごからあめが", "role": "OBJECT_NOUN"},
            {"textKanji": "降りそうだな。", "textKana": "ふりそうだな。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Berencana bersantai nonton film setelah selesai beres-beres kamar.",
        "sentenceJa": "{部屋|へや}の{掃除|そうじ}が{終|お}わったら、ゆっくり{映画|えいが}でも{見|み}よう。",
        "sentenceKana": "へやのそうじがおわったら、ゆっくりえいがでもみよう。",
        "sentenceRomaji": "Heya no souji ga owattara, yukkuri eiga demo miyou.",
        "translationId": "Kalau beres-beres kamar sudah kelar, santai sambil nonton film aja yuk.",
        "chunks": [
            {"textKanji": "部屋の掃除が終わったら、", "textKana": "へやのそうじがおわったら、", "role": "CONJUNCTIVE"},
            {"textKanji": "ゆっくり映画でも", "textKana": "ゆっくりえいがでも", "role": "TIME_PLACE"},
            {"textKanji": "見よう。", "textKana": "みよう。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Cuaca musim panas begitu terik sehingga ingin menenggak teh gandum dingin.",
        "sentenceJa": "{今日|きょう}はすごく{暑|あつ}いから、{冷|つめ}たい{麦茶|むぎちゃ}が{飲|の}みたい。",
        "sentenceKana": "きょうはすごくあついから、つめたいむぎちゃがのみたい。",
        "sentenceRomaji": "Kyou wa sugoku atsui kara, tsumetai mugicha ga nomitai.",
        "translationId": "Karena hari ini panas banget, aku pengen minum teh gandum dingin.",
        "chunks": [
            {"textKanji": "今日はすごく暑いから、", "textKana": "きょうはすごくあついから、", "role": "CONJUNCTIVE"},
            {"textKanji": "冷たい麦茶が", "textKana": "つめたいむぎちゃが", "role": "OBJECT_NOUN"},
            {"textKanji": "飲みたい。", "textKana": "のみたい。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Perut sudah keroncongan sehingga mengajak makan malam lebih cepat.",
        "sentenceJa": "お{腹|なか}がペコペコだから、{早|はや}く{夜|よる}ご飯を{食|た}べようよ。",
        "sentenceKana": "おなかがぺこぺこだから、はやくよるごはんをたべようよ。",
        "sentenceRomaji": "Onaka ga pekopeko dakara, hayaku yorugohan o tabeyou yo.",
        "translationId": "Karena perutku sudah keroncongan lapar, yuk cepat makan malam.",
        "chunks": [
            {"textKanji": "お腹がペコペコだから、", "textKana": "おなかがぺこぺこだから、", "role": "CONJUNCTIVE"},
            {"textKanji": "早く", "textKana": "はやく", "role": "TIME_PLACE"},
            {"textKanji": "夜ご飯を", "textKana": "よるごはんを", "role": "OBJECT_NOUN"},
            {"textKanji": "食べようよ。", "textKana": "たべようよ。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mengabarkan bahwa besok harus bangun pagi jadi malam ini tidur lebih awal.",
        "sentenceJa": "{明日|あした}の{朝|あさ}は{早|はや}いから、{今夜|こんや}は{早|はや}めに{寝|ね}るね。",
        "sentenceKana": "あしたのあさははやいから、こんやははやめにねるね。",
        "sentenceRomaji": "Ashita no asa wa hayai kara, kon'ya wa hayame ni neru ne.",
        "translationId": "Karena besok pagi harus bangun cepat, malam ini aku tidur lebih awal ya.",
        "chunks": [
            {"textKanji": "明日の朝は早いから、", "textKana": "あしたのあさははやいから、", "role": "CONJUNCTIVE"},
            {"textKanji": "今夜は早めに", "textKana": "こんやははやめに", "role": "TIME_PLACE"},
            {"textKanji": "寝るね。", "textKana": "ねるね。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Membuka kulkas dan menyadari isinya kosong tidak ada makanan sama sekali.",
        "sentenceJa": "{冷蔵庫|れいぞうこ}の{中|なか}に、{何|なに}も{食|た}べるものが{入|はい}っていない。",
        "sentenceKana": "れいぞうこのなかに、なにもたべるものがはいっていない。",
        "sentenceRomaji": "Reizouko no naka ni, nani mo taberu mono ga haitteinai.",
        "translationId": "Di dalam kulkas, sama sekali tidak ada makanan apa pun yang tersimpan.",
        "chunks": [
            {"textKanji": "冷蔵庫の中に、", "textKana": "れいぞうこのなかに、", "role": "TIME_PLACE"},
            {"textKanji": "何も食べるものが", "textKana": "なにもたべるものが", "role": "TOPIC_SUBJECT"},
            {"textKanji": "入っていない。", "textKana": "はいっていない。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mengajak diri sendiri berendam di ofuro hangat untuk menghilangkan rasa lelah seharian.",
        "sentenceJa": "お{風呂|ふろ}に{入|はい}って、{一日|いちにち}の{疲|つか}れをすっきり{癒|いや}そう。",
        "sentenceKana": "おふろにはいって、いちにちのつかれをすっきりいやそう。",
        "sentenceRomaji": "Ofuro ni haitte, ichinichi no tsukare o sukkiri iyasou.",
        "translationId": "Ayo berendam di bak mandi air hangat, lalu segarkan rasa lelah seharian.",
        "chunks": [
            {"textKanji": "お風呂に入って、", "textKana": "おふろにはいって、", "role": "CONJUNCTIVE"},
            {"textKanji": "一日の疲れを", "textKana": "いちにちのつかれを", "role": "OBJECT_NOUN"},
            {"textKanji": "すっきり癒そう。", "textKana": "すっきりいやそう。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mengagumi pemandangan matahari terbenam senja yang luar biasa indah di langit.",
        "sentenceJa": "{今日|きょう}の{夕焼|ゆうや}けは、{信|しん}じられないくらい{綺麗|きれい}だね。",
        "sentenceKana": "きょうのゆうやけは、しんじられないくらいきれいだね。",
        "sentenceRomaji": "Kyou no yuuyake wa, shinjirarenai kurai kirei da ne.",
        "translationId": "Langit senja hari ini, sungguh indah sampai tidak bisa dipercaya ya.",
        "chunks": [
            {"textKanji": "今日の夕焼けは、", "textKana": "きょうのゆうやけは、", "role": "TOPIC_SUBJECT"},
            {"textKanji": "信じられないくらい", "textKana": "しんじられないくらい", "role": "TIME_PLACE"},
            {"textKanji": "綺麗だね。", "textKana": "きれいだね。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Memasang alarm weker di jam setengah tujuh pagi agar tidak kesiangan.",
        "sentenceJa": "{目覚|めざ}まし{時計|どけい}を、{朝|あさ}の{六時半|ろくじはん}にセットしておいたよ。",
        "sentenceKana": "めざましどけいを、あさのろくじはんにせっとしておいたよ。",
        "sentenceRomaji": "Mezamashidokei o, asa no rokujihan ni setto shiteoita yo.",
        "translationId": "Jam alarm weker sudah kusetel pada jam enam lewat tiga puluh pagi ya.",
        "chunks": [
            {"textKanji": "目覚まし時計を、", "textKana": "めざましどけいを、", "role": "OBJECT_NOUN"},
            {"textKanji": "朝の六時半に", "textKana": "あさのろくじはんに", "role": "TIME_PLACE"},
            {"textKanji": "セットしておいたよ。", "textKana": "せっとしておいたよ。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Menginginkan akhir pekan rebahan santai saja di atas kasur tanpa kemana-mana.",
        "sentenceJa": "{週末|しゅうまつ}はずっと、ベッドの{上|うえ}でゴロゴロしていたい。",
        "sentenceKana": "しゅうまつはずっと、べっどのうえでごろごろしていたい。",
        "sentenceRomaji": "Shuumatsu wa zutto, beddo no ue de gorogoro shiteitai.",
        "translationId": "Sepanjang akhir pekan, aku cuma ingin berguling rebahan santai di kasur.",
        "chunks": [
            {"textKanji": "週末はずっと、", "textKana": "しゅうまつはずっと、", "role": "TOPIC_SUBJECT"},
            {"textKanji": "ベッドの上で", "textKana": "べっどのうえで", "role": "TIME_PLACE"},
            {"textKanji": "ゴロゴロしていたい。", "textKana": "ごろごろしていたい。", "role": "PREDICATE_VERB"}
        ]
    },

    # 41 - 50: Belanja, Toko Obat, Pakaian & Kesehatan
    {
        "situation": "Situasi: Meminta izin pada staf toko baju untuk mencoba pakaian di kamar pas.",
        "sentenceJa": "すみません、この{服|ふく}を{試着|しちゃく}してもいいですか？",
        "sentenceKana": "すみません、このふくをしちゃくしてもいいですか？",
        "sentenceRomaji": "Sumimasen, kono fuku o shichaku shitemo ii desu ka ？",
        "translationId": "Permisi, bolehkah saya mencoba pakaian ini di kamar pas?",
        "chunks": [
            {"textKanji": "すみません、", "textKana": "すみません、", "role": "CONJUNCTIVE"},
            {"textKanji": "この服を", "textKana": "このふくを", "role": "OBJECT_NOUN"},
            {"textKanji": "試着してもいいですか？", "textKana": "しちゃくしてもいいですか？", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Menanyakan obat sakit kepala yang reaksinya cepat di apotek drugstore.",
        "sentenceJa": "{頭|あたま}が{痛|いた}いので、{効|き}き{目|め}の{早|はや}い{頭痛薬|ずつうやく}はありますか？",
        "sentenceKana": "あたまがいたいので、ききめのはやいずつうやくはありますか？",
        "sentenceRomaji": "Atama ga itai node, kikime no hayai zutsuuyaku wa arimasu ka ？",
        "translationId": "Karena kepala saya sakit, apakah ada obat pereda sakit kepala yang reaksinya cepat?",
        "chunks": [
            {"textKanji": "頭が痛いので、", "textKana": "あたまがいたいので、", "role": "CONJUNCTIVE"},
            {"textKanji": "効き目の早い頭痛薬は", "textKana": "ききめのはやいずつうやくは", "role": "TOPIC_SUBJECT"},
            {"textKanji": "ありますか？", "textKana": "ありますか？", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Menanyakan apakah masih ada stok ukuran baju yang lebih kecil di gudang.",
        "sentenceJa": "もう少し{小|ちい}さいサイズのものは、{在庫|ざいこ}にありますか？",
        "sentenceKana": "もうすこしちいさいさいずのものは、ざいこにありますか？",
        "sentenceRomaji": "Mou sukoshi chiisai saizu no mono wa, zaiko ni arimasu ka ？",
        "translationId": "Barang dengan ukuran yang sedikit lebih kecil, apakah masih ada di stok persediaan?",
        "chunks": [
            {"textKanji": "もう少し小さいサイズのものは、", "textKana": "もうすこしちいさいさいずのものは、", "role": "TOPIC_SUBJECT"},
            {"textKanji": "在庫に", "textKana": "ざいこに", "role": "TIME_PLACE"},
            {"textKanji": "ありますか？", "textKana": "ありますか？", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Kasir menanyakan apakah pelanggan memiliki kartu poin belanja.",
        "sentenceJa": "ポイントカードをお{持|も}ちでしたら、ご{提示|ていじ}ください。",
        "sentenceKana": "ぽいんとかーどをおもちでしたら、ごていじください。",
        "sentenceRomaji": "Pointo kaado o omochi deshitara, goteiji kudasai.",
        "translationId": "Jika Anda membawa kartu poin, mohon ditunjukkan.",
        "chunks": [
            {"textKanji": "ポイントカードを", "textKana": "ぽいんとかーどを", "role": "OBJECT_NOUN"},
            {"textKanji": "お持ちでしたら、", "textKana": "おもちでしたら、", "role": "CONJUNCTIVE"},
            {"textKanji": "ご提示ください。", "textKana": "ごていじください。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Merasa tenggorokan gatal dan sakit sehingga ingin mampir beli permen pelega tenggorokan.",
        "sentenceJa": "ちょっと{喉|のど}が{痛|いた}いから、のど{飴|あめ}を{買|か}って{帰|かえ}ろう。",
        "sentenceKana": "ちょっとのどがいたいから、のどあめをかってかえろう。",
        "sentenceRomaji": "Chotto nodo ga itai kara, nodoame o katte kaerou.",
        "translationId": "Karena tenggorokan agak sakit, yuk beli permen pereda tenggorokan sebelum pulang.",
        "chunks": [
            {"textKanji": "ちょっと喉が痛いから、", "textKana": "ちょっとのどがいたいから、", "role": "CONJUNCTIVE"},
            {"textKanji": "のど飴を", "textKana": "のどあめを", "role": "OBJECT_NOUN"},
            {"textKanji": "買って帰ろう。", "textKana": "かってかえろう。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Memuji sepatu yang dicoba karena terasa sangat ringan dan nyaman dipakai jalan.",
        "sentenceJa": "この{靴|くつ}はとても{軽|かる}くて、{歩|ある}きやすいデザインだね。",
        "sentenceKana": "このくつはとてもかるくて、あるきやすいでざいんだね。",
        "sentenceRomaji": "Kono kutsu wa totemo karukute, arukiyasui dezain da ne.",
        "translationId": "Sepatu ini sangat ringan, dan desainnya sangat nyaman untuk dipakai berjalan ya.",
        "chunks": [
            {"textKanji": "この靴は", "textKana": "このくつは", "role": "TOPIC_SUBJECT"},
            {"textKanji": "とても軽くて、", "textKana": "とてもかるくて、", "role": "TIME_PLACE"},
            {"textKanji": "歩きやすいデザインだね。", "textKana": "あるきやすいでざいんだね。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Menanyakan letak rak plester luka perban di toko obat.",
        "sentenceJa": "すみません、{絆創膏|ばんそうこう}はどの{棚|たな}に{置|お}いてありますか？",
        "sentenceKana": "すみません、ばんそうこうはどのたなにおいてありますか？",
        "sentenceRomaji": "Sumimasen, bansoukou wa dono tana ni oitearimasu ka ？",
        "translationId": "Permisi, plester luka ditaruh di rak sebelah mana ya?",
        "chunks": [
            {"textKanji": "すみません、", "textKana": "すみません、", "role": "CONJUNCTIVE"},
            {"textKanji": "絆創膏は", "textKana": "ばんそうこうは", "role": "TOPIC_SUBJECT"},
            {"textKanji": "どの棚に", "textKana": "どのたなに", "role": "TIME_PLACE"},
            {"textKanji": "置いてありますか？", "textKana": "おいてありますか？", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Memberitahu teman bahwa jika membeli dua baju sekaligus akan mendapat potongan harga diskon.",
        "sentenceJa": "セール{中|ちゅう}だから、{二着|にちゃく}{買|か}うと{割引|わりびき}になるみたいだよ。",
        "sentenceKana": "せーるちゅうだから、にちゃくかうとわりびきになるみたいだよ。",
        "sentenceRomaji": "Seeruchuu dakara, nichaku kau to waribiki ni naru mitai da yo.",
        "translationId": "Karena lagi masa diskon sale, sepertinya kalau beli dua potong baju bakal dapat potongan.",
        "chunks": [
            {"textKanji": "セール中だから、", "textKana": "せーるちゅうだから、", "role": "CONJUNCTIVE"},
            {"textKanji": "二着買うと", "textKana": "にちゃくかうと", "role": "CONJUNCTIVE"},
            {"textKanji": "割引になるみたいだよ。", "textKana": "わりびきになるみたいだよ。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Meminta bantuan kasir agar barang belanjaan dibungkus rapi sebagai kado hadiah.",
        "sentenceJa": "プレゼント{用|よう}に、{可愛|かわい}くラッピングしてもらえますか？",
        "sentenceKana": "ぷれぜんとように、かわいくらっぴんぐしてもらえますか？",
        "sentenceRomaji": "Purezento you ni, kawaiku rappingu shitemoraemasu ka ？",
        "translationId": "Untuk keperluan kado hadiah, bisakah tolong dibungkus kado dengan lucu?",
        "chunks": [
            {"textKanji": "プレゼント用に、", "textKana": "ぷれぜんとように、", "role": "TIME_PLACE"},
            {"textKanji": "可愛くラッピングして", "textKana": "かわいくらっぴんぐして", "role": "TIME_PLACE"},
            {"textKanji": "もらえますか？", "textKana": "もらえますか？", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Kaget saat mengukur suhu tubuh dengan termometer ternyata mencapai 38 derajat celsius.",
        "sentenceJa": "{熱|ねつ}を{測|はか}ったら、三十八{度|ど}もあってびっくりしたよ。",
        "sentenceKana": "ねつをはかったら、さんじゅうはちどもあってびっくりしたよ。",
        "sentenceRomaji": "Netsu o hakattara, sanjuuhachido mo atte bikkuri shita yo.",
        "translationId": "Saat kuukur suhu badanku, ternyata sampai tiga puluh delapan derajat dan bikin kaget.",
        "chunks": [
            {"textKanji": "熱を測ったら、", "textKana": "ねつをはかったら、", "role": "CONJUNCTIVE"},
            {"textKanji": "三十八度もあって", "textKana": "さんじゅうはちどもあって", "role": "TIME_PLACE"},
            {"textKanji": "びっくりしたよ。", "textKana": "びっくりしたよ。", "role": "PREDICATE_VERB"}
        ]
    },

    # 51 - 60: Jalan-jalan, Tanya Arah, Stasiun Kereta & Transportasi
    {
        "situation": "Situasi: Bertanya di peron stasiun tentang kereta jurusan Shinjuku.",
        "sentenceJa": "{新宿|しんじゅく}{駅|えき}に{行|い}くには、どの{電車|でんしゃ}に{乗|の}ればいいですか？",
        "sentenceKana": "しんじゅくえきにいくには、どのでんしゃにのればいいですか？",
        "sentenceRomaji": "Shinjukueki ni iku ni wa, dono densha ni noreba ii desu ka ？",
        "translationId": "Untuk pergi ke Stasiun Shinjuku, kereta yang mana sebaiknya saya naiki?",
        "chunks": [
            {"textKanji": "新宿駅に行くには、", "textKana": "しんじゅくえきにいくには、", "role": "TIME_PLACE"},
            {"textKanji": "どの電車に", "textKana": "どのでんしゃに", "role": "TIME_PLACE"},
            {"textKanji": "乗ればいいですか？", "textKana": "のればいいですか？", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Bertanya letak mesin isi ulang saldo kartu elektronik Suica di stasiun.",
        "sentenceJa": "Suicaにチャージしたいのですが、{精算|せいさん}{機|き}はどこですか？",
        "sentenceKana": "すいかにちゃーじしたいのですが、せいさんきはどこですか？",
        "sentenceRomaji": "Suica ni chaaji shitai no desu ga, seisanki wa doko desu ka ？",
        "translationId": "Saya ingin mengisi saldo kartu Suica, mesin pembayarannya di mana ya?",
        "chunks": [
            {"textKanji": "Suicaにチャージしたいのですが、", "textKana": "すいかにちゃーじしたいのですが、", "role": "CONJUNCTIVE"},
            {"textKanji": "精算機は", "textKana": "せいさんきは", "role": "TOPIC_SUBJECT"},
            {"textKanji": "どこですか？", "textKana": "どこですか？", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mengingatkan kawan bahwa kereta ekspres tidak akan berhenti di stasiun tujuan mereka.",
        "sentenceJa": "{快速|かいそく}{電車|でんしゃ}に{乗|の}ると、{次|つぎ}の{駅|えき}には{止|と}まりませんよ。",
        "sentenceKana": "かいそくでんしゃにのると、つぎのえきにはとまりませんよ。",
        "sentenceRomaji": "Kaisoku densha ni noru to, tsugi no eki ni wa tomarimasen yo.",
        "translationId": "Kalau kamu naik kereta cepat ekspres, tidak akan berhenti di stasiun berikutnya lho.",
        "chunks": [
            {"textKanji": "快速電車に乗ると、", "textKana": "かいそくでんしゃにのると、", "role": "CONJUNCTIVE"},
            {"textKanji": "次の駅には", "textKana": "つぎのえきには", "role": "TIME_PLACE"},
            {"textKanji": "止まりませんよ。", "textKana": "とまりませんよ。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Bertanya kepada petugas stasiun perihal loker koin penyimpan koper terdekat.",
        "sentenceJa": "すみません、この{近|ちか}くにコインロッカーはありますか？",
        "sentenceKana": "すみません、このちかくにこいんろっかーはありますか？",
        "sentenceRomaji": "Sumimasen, kono chikaku ni koinrokkaa wa arimasu ka ？",
        "translationId": "Permisi, apakah di sekitar dekat sini ada loker koin penyimpan barang?",
        "chunks": [
            {"textKanji": "すみません、", "textKana": "すみません、", "role": "CONJUNCTIVE"},
            {"textKanji": "この近くに", "textKana": "このちかくに", "role": "TIME_PLACE"},
            {"textKanji": "コインロッカーは", "textKana": "こいんろっかーは", "role": "TOPIC_SUBJECT"},
            {"textKanji": "ありますか？", "textKana": "ありますか？", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Memberi petunjuk arah jalan ke kantor pos besar di lampu merah berikutnya.",
        "sentenceJa": "{次|つぎ}の{信号|しんごう}を{右|みぎ}に{曲|ま}がると、{大|おお}きな{郵便局|ゆうびんきょく}が{見|み}えます。",
        "sentenceKana": "つぎのしんごうをみぎにまがると、おおきなゆうびんきょくがみえます。",
        "sentenceRomaji": "Tsugi no shingou o migi ni magaru to, ookina yuubinkyoku ga miemasu.",
        "translationId": "Jika berbelok ke kanan di lampu merah berikutnya, akan terlihat kantor pos besar.",
        "chunks": [
            {"textKanji": "次の信号を", "textKana": "つぎのしんごうを", "role": "TIME_PLACE"},
            {"textKanji": "右に曲がると、", "textKana": "みぎにまがると、", "role": "CONJUNCTIVE"},
            {"textKanji": "大きな郵便局が", "textKana": "おおきなゆうびんきょくが", "role": "TOPIC_SUBJECT"},
            {"textKanji": "見えます。", "textKana": "みえます。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mengajak kawan pergi ke gardu pandang observasi untuk melihat keindahan Gunung Fuji.",
        "sentenceJa": "{富士山|ふじさん}がよく{見|み}える{展望台|てんぼうだい}へ、{一緒|いっしょ}に{行|い}ってみない？",
        "sentenceKana": "ふじさんがよくみえるてんぼうだいへ、いっしょにいってみない？",
        "sentenceRomaji": "Fujisan ga yoku mieru tenboudai e, issho ni itteminai ？",
        "translationId": "Ke gardu pandang observasi tempat melihat Gunung Fuji dengan jelas, mau pergi bareng nggak?",
        "chunks": [
            {"textKanji": "富士山がよく見える", "textKana": "ふじさんがよくみえる", "role": "TOPIC_SUBJECT"},
            {"textKanji": "展望台へ、", "textKana": "てんぼうだいへ、", "role": "TIME_PLACE"},
            {"textKanji": "一緒に行ってみない？", "textKana": "いっしょにいってみない？", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Tiket kereta hilang dan memberitahu teman akan melapor ke loket stasiun.",
        "sentenceJa": "{切符|きっぷ}を無くしちゃったので、{駅員|えきいん}さんに{聞|き}いてみるね。",
        "sentenceKana": "きっぷをなくしちゃったので、えきいんさんにきいてみるね。",
        "sentenceRomaji": "Kippu o nakushichatta node, ekiin-san ni kiitemiru ne.",
        "translationId": "Karena tiket keretaku hilang, aku coba tanyakan ke petugas stasiun ya.",
        "chunks": [
            {"textKanji": "切符を無くしちゃったので、", "textKana": "きっぷをなくしちゃったので、", "role": "CONJUNCTIVE"},
            {"textKanji": "駅員さんに", "textKana": "えきいんさんに", "role": "TIME_PLACE"},
            {"textKanji": "聞いてみるね。", "textKana": "きいてみるね。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Ketinggalan kereta terakhir dan terpaksa harus naik taksi untuk pulang.",
        "sentenceJa": "{終電|しゅうでん}を{逃|のが}しちゃったから、タクシーで{帰|かえ}るしかないよ。",
        "sentenceKana": "しゅうでんをのがしちゃったから、たくしーでかえるしかないよ。",
        "sentenceRomaji": "Shuuden o nogashichatta kara, takushii de kaeru shika nai yo.",
        "translationId": "Karena sudah ketinggalan kereta terakhir, tidak ada pilihan selain pulang naik taksi.",
        "chunks": [
            {"textKanji": "終電を逃しちゃったから、", "textKana": "しゅうでんをのがしちゃったから、", "role": "CONJUNCTIVE"},
            {"textKanji": "タクシーで", "textKana": "たくしーで", "role": "TIME_PLACE"},
            {"textKanji": "帰るしかないよ。", "textKana": "かえるしかないよ。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mengagumi pemandangan panorama lampu kota malam hari dari puncak gedung.",
        "sentenceJa": "ここからの{夜景|やけい}は、{息|いき}をのむほど{素晴|すば}らしいね。",
        "sentenceKana": "ここからのやけいは、いきをのむほどすばらしいね。",
        "sentenceRomaji": "Koko kara no yakei wa, iki o nomu hodo subarashii ne.",
        "translationId": "Pemandangan malam dari sini, begitu memukau sampai menahan napas ya.",
        "chunks": [
            {"textKanji": "ここからの夜景は、", "textKana": "ここからのやけいは、", "role": "TOPIC_SUBJECT"},
            {"textKanji": "息をのむほど", "textKana": "いきをのむほど", "role": "TIME_PLACE"},
            {"textKanji": "素晴らしいね。", "textKana": "すばらしいね。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Bertanya peron nomor berapa untuk bus limusin menuju bandara.",
        "sentenceJa": "{空港|くうこう}{行|ゆ}きのリムジンバスは、{何番|なんばん}のりばから{出|で}ますか？",
        "sentenceKana": "くうこうゆきのりむじんばすは、なんばんのりばからでますか？",
        "sentenceRomaji": "Kuukouyuki no rimujin basu wa, nanban noriba kara demasu ka ？",
        "translationId": "Bus limusin tujuan bandara, berangkat dari halte nomor berapa?",
        "chunks": [
            {"textKanji": "空港行きのリムジンバスは、", "textKana": "くうこうゆきのりむじんばすは、", "role": "TOPIC_SUBJECT"},
            {"textKanji": "何番のりばから", "textKana": "なんばんのりばから", "role": "TIME_PLACE"},
            {"textKanji": "出ますか？", "textKana": "でますか？", "role": "PREDICATE_VERB"}
        ]
    },

    # 61 - 64: Ungkapan Spoken Sehari-hari & Penutup Percakapan
    {
        "situation": "Situasi: Mengucapkan terima kasih atas kerja keras seharian kepada sahabat dan menyuruhnya istirahat.",
        "sentenceJa": "{今日|きょう}も{一日|いちにち}お{疲|つか}れさま！ゆっくり{休|やす}んでね。",
        "sentenceKana": "きょうもいちにちおつかれさま！ゆっくりやすんでね。",
        "sentenceRomaji": "Kyou mo ichinichi otsukaresama ！ Yukkuri yasunde ne.",
        "translationId": "Hari ini juga terima kasih atas kerja kerasnya seharian! Istirahat yang santai ya.",
        "chunks": [
            {"textKanji": "今日も一日", "textKana": "きょうもいちにち", "role": "TIME_PLACE"},
            {"textKanji": "お疲れさま！", "textKana": "おつかれさま！", "role": "CONJUNCTIVE"},
            {"textKanji": "ゆっくり休んでね。", "textKana": "ゆっくりやすんでね。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Hari sudah mulai gelap dan mengingatkan teman agar berhati-hati melangkah di jalan.",
        "sentenceJa": "{暗|くら}くなってきたから、{足元|あしもと}に{気|き}をつけて{帰|かえ}ってね。",
        "sentenceKana": "くらくなってきたから、あしもとにきをつけてかえってね。",
        "sentenceRomaji": "Kuraku nattekita kara, ashimoto ni ki o tsukete kaette ne.",
        "translationId": "Karena sudah mulai gelap, hati-hati langkah kakimu saat pulang ya.",
        "chunks": [
            {"textKanji": "暗くなってきたから、", "textKana": "くらくなってきたから、", "role": "CONJUNCTIVE"},
            {"textKanji": "足元に気をつけて", "textKana": "あしもとにきをつけて", "role": "TIME_PLACE"},
            {"textKanji": "帰ってね。", "textKana": "かえってね。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Merasa sangat senang dan berterima kasih karena bisa bertemu kembali setelah sekian lama.",
        "sentenceJa": "{久|ひさ}しぶりに{会|あ}えて、{本当|ほんとう}に{楽|たの}しかったよ！",
        "sentenceKana": "ひさしぶりにあえて、ほんとうにたのしかったよ！",
        "sentenceRomaji": "Hisashiburi ni aete, hontou ni tanoshikatta yo ！",
        "translationId": "Bisa bertemu setelah sekian lama, sungguh menyenangkan banget!",
        "chunks": [
            {"textKanji": "久しぶりに会えて、", "textKana": "ひさしぶりにあえて、", "role": "CONJUNCTIVE"},
            {"textKanji": "本当に", "textKana": "ほんとうに", "role": "TIME_PLACE"},
            {"textKanji": "楽しかったよ！", "textKana": "たのしかったよ！", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mengantuk dan bersiap masuk ke kasur futon karena besok harus bangun pagi.",
        "sentenceJa": "{明日|あした}も{早|はや}いから、そろそろお{布団|ふとん}に{入|はい}ろうかな。",
        "sentenceKana": "あしたもはやいから、そろそろおふとんにはいろうかな。",
        "sentenceRomaji": "Ashita mo hayai kara, sorosoro ofuton ni hairou kana.",
        "translationId": "Karena besok juga bangun pagi, sepertinya sudah saatnya masuk ke kasur futon deh.",
        "chunks": [
            {"textKanji": "明日も早いから、", "textKana": "あしたもはやいから、", "role": "CONJUNCTIVE"},
            {"textKanji": "そろそろ", "textKana": "そろそろ", "role": "TIME_PLACE"},
            {"textKanji": "お布団に入ろうかな。", "textKana": "おふとんにはいろうかな。", "role": "PREDICATE_VERB"}
        ]
    }
]
