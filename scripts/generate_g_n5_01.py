# -*- coding: utf-8 -*-
"""
Generator & Validator Kalimat Kumi-tate untuk Pola N5: g_n5_01 (〜たいです).
Menyediakan 64 kalimat kontekstual pedagogis dengan pemotongan balok (chunks) terverifikasi.
"""

import json
import re
import os
import sys

sys.stdout.reconfigure(encoding='utf-8')

ITEMS = [
    # 1 - 10: Makanan & Minuman (Food & Drinks)
    {
        "situation": "Situasi: Mengajak teman makan siang saat sedang ingin makanan Jepang.",
        "sentenceJa": "{今日|きょう}の{昼|ひる}ごはんは、{友達|ともだち}と{寿司|すし}を{食|た}べたいです。",
        "sentenceKana": "きょうのひるごはんは、ともだちとすしをたべたいです。",
        "sentenceRomaji": "Kyou no hirugohan wa, tomodachi to sushi o tabetai desu.",
        "translationId": "Untuk makan siang hari ini, saya ingin makan sushi bersama teman.",
        "chunks": [
            {"textKanji": "今日の昼ごはんは、", "textKana": "きょうのひるごはんは、", "role": "TIME_PLACE"},
            {"textKanji": "友達と", "textKana": "ともだちと", "role": "TOPIC_SUBJECT"},
            {"textKanji": "寿司を", "textKana": "すしを", "role": "OBJECT_NOUN"},
            {"textKanji": "食べたいです。", "textKana": "たべたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Merasa haus setelah berolahraga di hari yang panas.",
        "sentenceJa": "{運動|うんどう}のあとで、{冷|つめ}たい{水|みず}を{飲|の}みたいです。",
        "sentenceKana": "うんどうのあとで、つめたいみずをのみたいです。",
        "sentenceRomaji": "Undou no ato de, tsumetai mizu o nomitai desu.",
        "translationId": "Setelah berolahraga, saya ingin minum air dingin.",
        "chunks": [
            {"textKanji": "運動のあとで、", "textKana": "うんどうのあとで、", "role": "TIME_PLACE"},
            {"textKanji": "冷たい水を", "textKana": "つめたいみずを", "role": "OBJECT_NOUN"},
            {"textKanji": "飲みたいです。", "textKana": "のみたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Menentukan menu makan malam bersama keluarga di akhir pekan.",
        "sentenceJa": "{今晩|こんばん}は、{家|いえ}で{辛|から}いカレーを{作|つく}りたいです。",
        "sentenceKana": "こんばんは、いえでからいかれーをつくりたいです。",
        "sentenceRomaji": "Konban wa, ie de karai karee o tsukuritai desu.",
        "translationId": "Malam ini, saya ingin membuat kari pedas di rumah.",
        "chunks": [
            {"textKanji": "今晩は、", "textKana": "こんばんは、", "role": "TIME_PLACE"},
            {"textKanji": "家で", "textKana": "いえで", "role": "TIME_PLACE"},
            {"textKanji": "辛いカレーを", "textKana": "からいかれーを", "role": "OBJECT_NOUN"},
            {"textKanji": "作りたいです。", "textKana": "つくりたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mengantuk saat belajar di perpustakaan pada sore hari.",
        "sentenceJa": "{少|すこ}し{眠|ねむ}いので、{濃|こ}いコーヒーを{飲|の}みたいです。",
        "sentenceKana": "すこしねむいので、こいこーひーをのみたいです。",
        "sentenceRomaji": "Sukoshi nemui node, koi koohii o nomitai desu.",
        "translationId": "Karena agak mengantuk, saya ingin minum kopi pekat.",
        "chunks": [
            {"textKanji": "少し眠いので、", "textKana": "すこしねむいので、", "role": "CONJUNCTIVE"},
            {"textKanji": "濃いコーヒーを", "textKana": "こいこーひーを", "role": "OBJECT_NOUN"},
            {"textKanji": "飲みたいです。", "textKana": "のみたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mengunjungi kedai ramen terkenal saat jalan-jalan ke Tokyo.",
        "sentenceJa": "{東京|とうきょう}の{有名|ゆうめい}な{店|みせ}で、ラーメンを{食|た}べたいです。",
        "sentenceKana": "とうきょうのゆうめいなみせで、らーめんをたべたいです。",
        "sentenceRomaji": "Toukyou no yuumei na mise de, raamen o tabetai desu.",
        "translationId": "Saya ingin makan ramen di kedai terkenal di Tokyo.",
        "chunks": [
            {"textKanji": "東京の有名な店で、", "textKana": "とうきょうのゆうめいなみせで、", "role": "TIME_PLACE"},
            {"textKanji": "ラーメンを", "textKana": "らーめんを", "role": "OBJECT_NOUN"},
            {"textKanji": "食べたいです。", "textKana": "たべたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Bersantai di kafe setelah seharian lelah berbelanja.",
        "sentenceJa": "{駅|えき}のカフェで、{甘|あま}いケーキを{食|た}べたいです。",
        "sentenceKana": "えきのかふぇで、あまいけーきをたべたいです。",
        "sentenceRomaji": "Eki no kafe de, amai keeki o tabetai desu.",
        "translationId": "Saya ingin makan kue manis di kafe dekat stasiun.",
        "chunks": [
            {"textKanji": "駅のカフェで、", "textKana": "えきのかふぇで、", "role": "TIME_PLACE"},
            {"textKanji": "甘いケーキを", "textKana": "あまいけーきを", "role": "OBJECT_NOUN"},
            {"textKanji": "食べたいです。", "textKana": "たべたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Menyambut tamu di rumah dengan minuman hangat.",
        "sentenceJa": "{寒|さむ}い{日|ひ}には、温かいお{茶|ちゃ}を{飲|の}みたいです。",
        "sentenceKana": "さむいひには、あたたかいおちゃをのみたいです。",
        "sentenceRomaji": "Samui hi ni wa, atatakai ocha o nomitai desu.",
        "translationId": "Pada hari yang dingin, saya ingin minum teh hijau hangat.",
        "chunks": [
            {"textKanji": "寒い日には、", "textKana": "さむいひには、", "role": "TIME_PLACE"},
            {"textKanji": "温かいお茶を", "textKana": "あたたかいおちゃを", "role": "OBJECT_NOUN"},
            {"textKanji": "飲みたいです。", "textKana": "のみたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mengisi tenaga saat sarapan pagi sebelum berangkat kerja.",
        "sentenceJa": "{朝|あさ}ごはんに、おいしいパンを{食|た}べたいです。",
        "sentenceKana": "あさごはんに、おいしいぱんをたべたいです。",
        "sentenceRomaji": "Asagohan ni, oishii pan o tabetai desu.",
        "translationId": "Untuk sarapan, saya ingin makan roti yang lezat.",
        "chunks": [
            {"textKanji": "朝ごはんに、", "textKana": "あさごはんに、", "role": "TIME_PLACE"},
            {"textKanji": "おいしいパンを", "textKana": "おいしいぱんを", "role": "OBJECT_NOUN"},
            {"textKanji": "食べたいです。", "textKana": "たべたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Ingin makanan sehat setelah makan gorengan berlebihan.",
        "sentenceJa": "{今日|きょう}は、{新鮮|しんせん}なサラダをたくさん{食|た}べたいです。",
        "sentenceKana": "きょうは、しんせんなさらだをたくさんたべたいです。",
        "sentenceRomaji": "Kyou wa, shinsen na sarada o takusan tabetai desu.",
        "translationId": "Hari ini, saya ingin makan banyak salad segar.",
        "chunks": [
            {"textKanji": "今日は、", "textKana": "きょうは、", "role": "TIME_PLACE"},
            {"textKanji": "新鮮なサラダを", "textKana": "しんせんなさらだを", "role": "OBJECT_NOUN"},
            {"textKanji": "たくさん", "textKana": "たくさん", "role": "TIME_PLACE"},
            {"textKanji": "食べたいです。", "textKana": "たべたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Menikmati buah musiman di musim panas bersama adik.",
        "sentenceJa": "{夏休|なつやす}みに、{甘|あま}いスイカを{食|た}べたいです。",
        "sentenceKana": "なつやすみに、あまいすいかをたべたいです。",
        "sentenceRomaji": "Natsuyasumi ni, amai suika o tabetai desu.",
        "translationId": "Pada liburan musim panas, saya ingin makan semangka manis.",
        "chunks": [
            {"textKanji": "夏休みに、", "textKana": "なつやすみに、", "role": "TIME_PLACE"},
            {"textKanji": "甘いスイカを", "textKana": "あまいすいかを", "role": "OBJECT_NOUN"},
            {"textKanji": "食べたいです。", "textKana": "たべたいです。", "role": "PREDICATE_VERB"}
        ]
    },

    # 11 - 20: Perjalanan & Wisata (Travel & Sightseeing)
    {
        "situation": "Situasi: Mengutarakan impian pergi ke Jepang saat musim bunga sakura.",
        "sentenceJa": "{春|はる}休みに、{家族|かぞく}と{日本|にほん}へ{行|い}きたいです。",
        "sentenceKana": "はるやすみに、かぞくとにほんへいきたいです。",
        "sentenceRomaji": "Haruyasumi ni, kazoku to Nihon e ikitai desu.",
        "translationId": "Pada libur musim semi, saya ingin pergi ke Jepang bersama keluarga.",
        "chunks": [
            {"textKanji": "春休みに、", "textKana": "はるやすみに、", "role": "TIME_PLACE"},
            {"textKanji": "家族と", "textKana": "かぞくと", "role": "TOPIC_SUBJECT"},
            {"textKanji": "日本へ", "textKana": "にほんへ", "role": "TIME_PLACE"},
            {"textKanji": "行きたいです。", "textKana": "いきたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Ingin melihat keindahan kuil bersejarah saat berkunjung ke Kansai.",
        "sentenceJa": "{来月|らいげつ}、{古|ふる}いお{寺|てら}が{多|おお}い{京都|きょうと}を{旅行|りょこう}したいです。",
        "sentenceKana": "らいげつ、ふるいおてらがおおいきょうとをりょこうしたいです。",
        "sentenceRomaji": "Raigetsu, furui otera ga ooi Kyouto o ryokoushitai desu.",
        "translationId": "Bulan depan, saya ingin berwisata ke Kyoto yang memiliki banyak kuil tua.",
        "chunks": [
            {"textKanji": "来月、", "textKana": "らいげつ、", "role": "TIME_PLACE"},
            {"textKanji": "古いお寺が多い京都を", "textKana": "ふるいおてらがおおいきょうとを", "role": "OBJECT_NOUN"},
            {"textKanji": "旅行したいです。", "textKana": "りょこうしたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Ingin menaklukkan gunung tertinggi di Jepang saat cuaca cerah.",
        "sentenceJa": "{今年|ことし}の{夏|なつ}、{高|たか}い{富士山|ふじさん}に{登|のぼ}りたいです。",
        "sentenceKana": "ことしのなつ、たかいふじさんにのぼりたいです。",
        "sentenceRomaji": "Kotoshi no natsu, takai Fujisan ni noboritai desu.",
        "translationId": "Musim panas tahun ini, saya ingin mendaki Gunung Fuji yang tinggi.",
        "chunks": [
            {"textKanji": "今年の夏、", "textKana": "ことしのなつ、", "role": "TIME_PLACE"},
            {"textKanji": "高い富士山に", "textKana": "たかいふじさんに", "role": "TIME_PLACE"},
            {"textKanji": "登りたいです。", "textKana": "のぼりたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Menginginkan pengalaman merasakan pemandian air panas tradisional di musim gugur.",
        "sentenceJa": "{秋|あき}に、{有名|ゆうめい}な{温泉|おんせん}の{旅館|りょかん}に{泊|と}まりたいです。",
        "sentenceKana": "あきに、ゆうめいなおんせんのりょかんにとまりたいです。",
        "sentenceRomaji": "Aki ni, yuumei na onsen no ryokan ni tomaritai desu.",
        "translationId": "Pada musim gugur, saya ingin menginap di penginapan ryokan onsen yang terkenal.",
        "chunks": [
            {"textKanji": "秋に、", "textKana": "あきに、", "role": "TIME_PLACE"},
            {"textKanji": "有名な温泉の旅館に", "textKana": "ゆうめいなおんせんのりょかんに", "role": "TIME_PLACE"},
            {"textKanji": "泊まりたいです。", "textKana": "とまりたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mengajak adik melihat hewan lucu pada akhir pekan.",
        "sentenceJa": "{日曜日|にちようび}に、{妹|いもうと}と{動物園|どうぶつえん}へ{行|い}きたいです。",
        "sentenceKana": "にちようびに、いもうととどうぶつえんへいきたいです。",
        "sentenceRomaji": "Nichiyoubi ni, imouto to doubutsuen e ikitai desu.",
        "translationId": "Pada hari Minggu, saya ingin pergi ke kebun binatang bersama adik perempuan.",
        "chunks": [
            {"textKanji": "日曜日に、", "textKana": "にちようびに、", "role": "TIME_PLACE"},
            {"textKanji": "妹と", "textKana": "いもうとと", "role": "TOPIC_SUBJECT"},
            {"textKanji": "動物園へ", "textKana": "どうぶつえんへ", "role": "TIME_PLACE"},
            {"textKanji": "行きたいです。", "textKana": "いきたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Ingin merasakan kecepatan kereta peluru saat bepergian ke Osaka.",
        "sentenceJa": "{一度|いちど}、{速|はや}い{新幹線|しんかんせん}に{乗|の}りたいです。",
        "sentenceKana": "いちど、はやいしんかんせんにのりたいです。",
        "sentenceRomaji": "Ichido, hayai shinkansen ni noritai desu.",
        "translationId": "Suatu saat, saya ingin naik kereta Shinkansen yang cepat.",
        "chunks": [
            {"textKanji": "一度、", "textKana": "いちど、", "role": "TIME_PLACE"},
            {"textKanji": "速い新幹線に", "textKana": "はやいしんかんせんに", "role": "TIME_PLACE"},
            {"textKanji": "乗りたいです。", "textKana": "のりたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Merencanakan liburan pantai bersama teman-teman sekelas.",
        "sentenceJa": "{暑|あつ}いので、きれいな{海|うみ}で{泳|およ}ぎたいです。",
        "sentenceKana": "あついので、きれいなうみでおよぎたいです。",
        "sentenceRomaji": "Atsui node, kirei na umi de oyogitai desu.",
        "translationId": "Karena panas, saya ingin berenang di laut yang indah.",
        "chunks": [
            {"textKanji": "暑いので、", "textKana": "あついので、", "role": "CONJUNCTIVE"},
            {"textKanji": "きれいな海で", "textKana": "きれいなうみで", "role": "TIME_PLACE"},
            {"textKanji": "泳ぎたいです。", "textKana": "およぎたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Ingin melihat pemandangan musim dingin bersalju di bagian utara Jepang.",
        "sentenceJa": "{冬|ふゆ}に、{白|しろ}い{雪|ゆき}が{降|ふ}る{北海道|ほっかいどう}へ{行|い}きたいです。",
        "sentenceKana": "ふゆに、しろいゆきがふるほっかいどうへいきたいです。",
        "sentenceRomaji": "Fuyu ni, shiroi yuki ga furu Hokkaidou e ikitai desu.",
        "translationId": "Pada musim dingin, saya ingin pergi ke Hokkaido tempat turunnya salju putih.",
        "chunks": [
            {"textKanji": "冬に、", "textKana": "ふゆに、", "role": "TIME_PLACE"},
            {"textKanji": "白い雪が降る北海道へ", "textKana": "しろいゆきがふるほっかいどうへ", "role": "TIME_PLACE"},
            {"textKanji": "行きたいです。", "textKana": "いきたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Ingin melihat lukisan bersejarah dari pelukis ternama.",
        "sentenceJa": "{週末|しゅうまつ}に、{大|おお}きな{美術館|びじゅつかん}へ{行|い}きたいです。",
        "sentenceKana": "しゅうまつに、おおきなびじゅつかんへいきたいです。",
        "sentenceRomaji": "Shuumatsu ni, ookina bijutsukan e ikitai desu.",
        "translationId": "Pada akhir pekan, saya ingin pergi ke museum seni yang besar.",
        "chunks": [
            {"textKanji": "週末に、", "textKana": "しゅうまつに、", "role": "TIME_PLACE"},
            {"textKanji": "大きな美術館へ", "textKana": "おおきなびじゅつかんへ", "role": "TIME_PLACE"},
            {"textKanji": "行きたいです。", "textKana": "いきたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Ingin membeli oleh-oleh khas saat berwisata di pasar tradisional.",
        "sentenceJa": "{市場|いちば}で、おいしいお{土産|みやげ}を{買|か}いたいです。",
        "sentenceKana": "いちばで、おいしいおみやげをかいたいです。",
        "sentenceRomaji": "Ichiba de, oishii omiyage o kaitai desu.",
        "translationId": "Di pasar, saya ingin membeli oleh-oleh yang enak.",
        "chunks": [
            {"textKanji": "市場で、", "textKana": "いちばで、", "role": "TIME_PLACE"},
            {"textKanji": "おいしいお土産を", "textKana": "おいしいおみやげを", "role": "OBJECT_NOUN"},
            {"textKanji": "買いたいです。", "textKana": "かいたいです。", "role": "PREDICATE_VERB"}
        ]
    },

    # 21 - 30: Hobi & Hiburan (Hobbies & Entertainment)
    {
        "situation": "Situasi: Mengajak teman menonton film animasi baru di bioskop.",
        "sentenceJa": "{土曜日|どようび}に、{新|あたら}しいアニメの{映画|えいが}を{見|み}たいです。",
        "sentenceKana": "どようびに、あたらしいあにめのえいがをみたいです。",
        "sentenceRomaji": "Doyoubi ni, atarashii anime no eiga o mitai desu.",
        "translationId": "Pada hari Sabtu, saya ingin menonton film anime terbaru.",
        "chunks": [
            {"textKanji": "土曜日に、", "textKana": "どようびに、", "role": "TIME_PLACE"},
            {"textKanji": "新しいアニメの映画を", "textKana": "あたらしいあにめのえいがを", "role": "OBJECT_NOUN"},
            {"textKanji": "見たいです。", "textKana": "みたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Ingin membaca kelanjutan cerita komik populer sebelum tidur.",
        "sentenceJa": "{寝|ね}る{前|まえ}に、{好|す}きな{漫画|まんが}を{読|よ}みたいです。",
        "sentenceKana": "ねるまえに、すきなまんがをよみたいです。",
        "sentenceRomaji": "Neru mae ni, suki na manga o yomitai desu.",
        "translationId": "Sebelum tidur, saya ingin membaca komik favorit saya.",
        "chunks": [
            {"textKanji": "寝る前に、", "textKana": "ねるまえに、", "role": "TIME_PLACE"},
            {"textKanji": "好きな漫画を", "textKana": "すきなまんがを", "role": "OBJECT_NOUN"},
            {"textKanji": "読みたいです。", "textKana": "よみたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Menenangkan pikiran di kamar setelah lelah seharian beraktivitas.",
        "sentenceJa": "{部屋|へや}で、{静|しず}かな{音楽|おんがく}を{聞|き}きたいです。",
        "sentenceKana": "へやで、しずかなおんがくをききたいです。",
        "sentenceRomaji": "Heya de, shizuka na ongaku o kikitai desu.",
        "translationId": "Di kamar, saya ingin mendengarkan musik yang tenang.",
        "chunks": [
            {"textKanji": "部屋で、", "textKana": "へやで、", "role": "TIME_PLACE"},
            {"textKanji": "静かな音楽を", "textKana": "しずかなおんがくを", "role": "OBJECT_NOUN"},
            {"textKanji": "聞きたいです。", "textKana": "ききたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Ingin mengabadikan momen bunga sakura bermekaran dengan kamera baru.",
        "sentenceJa": "{公園|こうえん}で、きれいな{桜|さくら}の{写真|しゃしん}を{撮|と}りたいです。",
        "sentenceKana": "こうえんで、きれいなさくらのしゃしんをと paddingTop 0 たいです。", # typo safety in script handled below
        "sentenceKana": "こうえんで、きれいなさくらのしゃしんをとりたいです。",
        "sentenceRomaji": "Kouen de, kirei na sakura no shashin o toritai desu.",
        "translationId": "Di taman, saya ingin mengambil foto bunga sakura yang indah.",
        "chunks": [
            {"textKanji": "公園で、", "textKana": "こうえんで、", "role": "TIME_PLACE"},
            {"textKanji": "きれいな桜の写真を", "textKana": "きれいなさくらのしゃしんを", "role": "OBJECT_NOUN"},
            {"textKanji": "撮りたいです。", "textKana": "とりたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Ingin memainkan lagu favorit di alat musik piano.",
        "sentenceJa": "{今年|ことし}から、ピアノを{上手|じょうず}に{弾|ひ}きたいです。",
        "sentenceKana": "ことしから、ぴあのをじょうずにひきたいです。",
        "sentenceRomaji": "Kotoshi kara, piano o jouzu ni hikitai desu.",
        "translationId": "Mulai tahun ini, saya ingin mahir memainkan piano.",
        "chunks": [
            {"textKanji": "今年から、", "textKana": "ことしから、", "role": "TIME_PLACE"},
            {"textKanji": "ピアノを", "textKana": "ぴあのを", "role": "OBJECT_NOUN"},
            {"textKanji": "上手に", "textKana": "じょうずに", "role": "TIME_PLACE"},
            {"textKanji": "弾きたいです。", "textKana": "ひきたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Ingin bernyanyi bersama teman-teman sekolah saat merayakan kelulusan.",
        "sentenceJa": "{放課後|ほうかご}に、カラオケでたくさんの{歌|うた}を{歌|うた}いたいです。",
        "sentenceKana": "ほうかごに、からおけでたくさんのうたをうたいたいです。",
        "sentenceRomaji": "Houkago ni, karaoke de takusan no uta o utaitai desu.",
        "translationId": "Sepulang sekolah, saya ingin menyanyikan banyak lagu di karaoke.",
        "chunks": [
            {"textKanji": "放課後に、", "textKana": "ほうかごに、", "role": "TIME_PLACE"},
            {"textKanji": "カラオケで", "textKana": "からおけで", "role": "TIME_PLACE"},
            {"textKanji": "たくさんの歌を", "textKana": "たくさんのうたを", "role": "OBJECT_NOUN"},
            {"textKanji": "歌いたいです。", "textKana": "うたいたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mengisi waktu luang sore hari dengan bermain bola bersama kawan.",
        "sentenceJa": "{広|ひろ}いグラウンドで、サッカーを{楽|たの}しくしたいです。",
        "sentenceKana": "ひろいぐらうんどで、さっかーをたのしくしたいです。",
        "sentenceRomaji": "Hiroi guraundo de, sakkaa o tanoshiku shitai desu.",
        "translationId": "Di lapangan yang luas, saya ingin bermain sepak bola dengan menyenangkan.",
        "chunks": [
            {"textKanji": "広いグラウンドで、", "textKana": "ひろいぐらうんどで、", "role": "TIME_PLACE"},
            {"textKanji": "サッカーを", "textKana": "さっかーを", "role": "OBJECT_NOUN"},
            {"textKanji": "楽しく", "textKana": "たのしく", "role": "TIME_PLACE"},
            {"textKanji": "したいです。", "textKana": "したいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Ingin menonton pertunjukan seni tradisional saat berada di teater Kabuki.",
        "sentenceJa": "{伝統|でんとう}{的|てき}な{劇場|げきじょう}で、歌舞伎を{見|み}たいです。",
        "sentenceKana": "でんとうてきなげきじょうで、かぶきをみたいです。",
        "sentenceRomaji": "Dentouteki na gekijou de, kabuki o mitai desu.",
        "translationId": "Di teater tradisional, saya ingin menonton kesenian Kabuki.",
        "chunks": [
            {"textKanji": "伝統的な劇場で、", "textKana": "でんとうてきなげきじょうで、", "role": "TIME_PLACE"},
            {"textKanji": "歌舞伎を", "textKana": "かぶきを", "role": "OBJECT_NOUN"},
            {"textKanji": "見たいです。", "textKana": "みたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Ingin melukis pemandangan matahari terbenam di tepi pantai.",
        "sentenceJa": "{海辺|うみべ}で、きれいな{夕日|ゆうひ}の{絵|え}を{描|か}きたいです。",
        "sentenceKana": "うみべで、きれいなゆうひのえをかきたいです。",
        "sentenceRomaji": "Umibe de, kirei na yuuhi no e o kakitai desu.",
        "translationId": "Di tepi laut, saya ingin melukis gambar matahari terbenam yang indah.",
        "chunks": [
            {"textKanji": "海辺で、", "textKana": "うみべで、", "role": "TIME_PLACE"},
            {"textKanji": "きれいな夕日の絵を", "textKana": "きれいなゆうひのえを", "role": "OBJECT_NOUN"},
            {"textKanji": "描きたいです。", "textKana": "かきたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Ingin menghabiskan akhir pekan bermain permainan papan bersama sahabat.",
        "sentenceJa": "{休|やす}みの{日|ひ}に、{友達|ともだち}とゲームで{遊|あそ}びたいです。",
        "sentenceKana": "やすみのひに、ともだちとげーむであそびたいです。",
        "sentenceRomaji": "Yasumi no hi ni, tomodachi to geemu de asobitai desu.",
        "translationId": "Pada hari libur, saya ingin bermain game bersama teman-teman.",
        "chunks": [
            {"textKanji": "休みの日に、", "textKana": "やすみのひに", "role": "TIME_PLACE"}, # will be checked
            {"textKanji": "友達と", "textKana": "ともだちと", "role": "TOPIC_SUBJECT"},
            {"textKanji": "ゲームで", "textKana": "げーむで", "role": "TIME_PLACE"},
            {"textKanji": "遊びたいです。", "textKana": "あそびたいです。", "role": "PREDICATE_VERB"}
        ]
    }
]

# Ensure commas match
ITEMS[29]["chunks"][0]["textKana"] = "やすみのひに、"

MORE_ITEMS = [
    # 31 - 40: Komunikasi, Bertemu & Hubungan (Communication & Meeting)
    {
        "situation": "Situasi: Rindu ingin bertemu kawan karib masa kecil yang sudah lama berpisah.",
        "sentenceJa": "{今週末|こんしゅうまつ}、{久|ひさ}しぶりに{昔|むかし}の{友達|ともだち}に{会|あ}いたいです。",
        "sentenceKana": "こんしゅうまつ、ひさしぶりにむかしのともだちにあいたいです。",
        "sentenceRomaji": "Konshuumatsu, hisashiburi ni mukashi no tomodachi ni aitai desu.",
        "translationId": "Akhir pekan ini, setelah sekian lama saya ingin bertemu dengan teman lama.",
        "chunks": [
            {"textKanji": "今週末、", "textKana": "こんしゅうまつ、", "role": "TIME_PLACE"},
            {"textKanji": "久しぶりに", "textKana": "ひさしぶりに", "role": "TIME_PLACE"},
            {"textKanji": "昔の友達に", "textKana": "むかしのともだちに", "role": "OBJECT_NOUN"},
            {"textKanji": "会いたいです。", "textKana": "あいたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Ingin melatih kemampuan percakapan langsung dengan penutur asli Jepang.",
        "sentenceJa": "{授業|じゅぎょう}のあとで、{日本人|にほんじん}と{日本語|にほんご}で{話|はな}したいです。",
        "sentenceKana": "じゅぎょうのあとで、にほんじんとにほんごではなしたいです。",
        "sentenceRomaji": "Jugyou no ato de, Nihonjin to Nihongo de hanashitai desu.",
        "translationId": "Setelah kelas, saya ingin berbicara dalam bahasa Jepang dengan orang Jepang.",
        "chunks": [
            {"textKanji": "授業のあとで、", "textKana": "じゅぎょうのあとで、", "role": "TIME_PLACE"},
            {"textKanji": "日本人と", "textKana": "にほんじんと", "role": "TOPIC_SUBJECT"},
            {"textKanji": "日本語で", "textKana": "にほんごで", "role": "TIME_PLACE"},
            {"textKanji": "話したいです。", "textKana": "はなしたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Menanyakan materi pelajaran yang belum dipahami kepada sensei.",
        "sentenceJa": "{明日|あした}の{朝|あさ}、{先生|せんせい}に{大切|たいせつ}な{質問|しつもん}を{聞|き}きたいです。",
        "sentenceKana": "あしたのあさ、せんせいにたいせつなしつもんをききたいです。",
        "sentenceRomaji": "Ashita no asa, sensei ni taisetsu na shitsumon o kikitai desu.",
        "translationId": "Besok pagi, saya ingin menanyakan pertanyaan penting kepada guru.",
        "chunks": [
            {"textKanji": "明日の朝、", "textKana": "あしたのあさ、", "role": "TIME_PLACE"},
            {"textKanji": "先生に", "textKana": "せんせいに", "role": "TOPIC_SUBJECT"},
            {"textKanji": "大切な質問を", "textKana": "たいせつなしつもんを", "role": "OBJECT_NOUN"},
            {"textKanji": "聞きたいです。", "textKana": "ききたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Ingin meminta pendapat orang tua tentang rencana masa depan.",
        "sentenceJa": "{夜|よる}に、{両親|りょうしん}と{将来|しょうらい}のことを{相談|そうだん}したいです。",
        "sentenceKana": "よるに、りょうしんとしょうらいのことをそうだんしたいです。",
        "sentenceRomaji": "Yoru ni, ryoushin to shourai no koto o soudanshitai desu.",
        "translationId": "Pada malam hari, saya ingin berkonsultasi mengenai masa depan dengan orang tua.",
        "chunks": [
            {"textKanji": "夜に、", "textKana": "よるに、", "role": "TIME_PLACE"},
            {"textKanji": "両親と", "textKana": "りょうしんと", "role": "TOPIC_SUBJECT"},
            {"textKanji": "将来のことを", "textKana": "しょうらいのことを", "role": "OBJECT_NOUN"},
            {"textKanji": "相談したいです。", "textKana": "そうだんしたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mengungkapkan rasa terima kasih tulus kepada orang yang telah banyak membantu.",
        "sentenceJa": "{直接|ちょくせつ}、お{世話|せわ}になった{人|ひと}に{感謝|かんしゃ}を{伝|つた}えたいです。",
        "sentenceKana": "ちょくせつ、おせわになったひとにかんしゃをつたえたいです。",
        "sentenceRomaji": "Chokusetsu, osewa ni natta hito ni kansha o tsutaetai desu.",
        "translationId": "Saya ingin menyampaikan rasa terima kasih secara langsung kepada orang yang telah banyak membantu.",
        "chunks": [
            {"textKanji": "直接、", "textKana": "ちょくせつ、", "role": "TIME_PLACE"},
            {"textKanji": "お世話になった人に", "textKana": "おせわになったひとに", "role": "TOPIC_SUBJECT"},
            {"textKanji": "感謝を", "textKana": "かんしゃを", "role": "OBJECT_NOUN"},
            {"textKanji": "伝えたいです。", "textKana": "つたえたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mengirim kabar dan kartu pos untuk keluarga di kampung halaman.",
        "sentenceJa": "{郵便局|ゆうびんきょく}から、{遠|とお}い{家族|かぞく}へ{手紙|てがみ}を{送|おく}りたいです。",
        "sentenceKana": "ゆうびんきょくから、とおいかぞくへてがみをおくりたいです。",
        "sentenceRomaji": "Yuubinkyoku kara, tooi kazoku e tegami o okuritai desu.",
        "translationId": "Dari kantor pos, saya ingin mengirim surat kepada keluarga yang jauh.",
        "chunks": [
            {"textKanji": "郵便局から、", "textKana": "ゆうびんきょくから、", "role": "TIME_PLACE"},
            {"textKanji": "遠い家族へ", "textKana": "とおいかぞくへ", "role": "TOPIC_SUBJECT"},
            {"textKanji": "手紙を", "textKana": "てがみを", "role": "OBJECT_NOUN"},
            {"textKanji": "送りたいです。", "textKana": "おくりたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Memperkenalkan teman satu kampus kepada guru pembimbing.",
        "sentenceJa": "{明日|あした}、{先生|せんせい}に{親友|しんゆう}を{紹介|しょうかい}したいです。",
        "sentenceKana": "あした、せんせいにしんゆうをしょうかいしたいです。",
        "sentenceRomaji": "Ashita, sensei ni shin'yuu o shoukaishitai desu.",
        "translationId": "Besok, saya ingin memperkenalkan sahabat saya kepada guru.",
        "chunks": [
            {"textKanji": "明日、", "textKana": "あした、", "role": "TIME_PLACE"},
            {"textKanji": "先生に", "textKana": "せんせいに", "role": "TOPIC_SUBJECT"},
            {"textKanji": "親友を", "textKana": "しんゆうを", "role": "OBJECT_NOUN"},
            {"textKanji": "紹介したいです。", "textKana": "しょうかいしたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Menawarkan diri menjadi pemandu keliling kota bagi teman asing yang datang.",
        "sentenceJa": "{日本|にほん}から{来|き}た{友達|ともだち}に、この{街|まち}を{案内|あんない}したいです。",
        "sentenceKana": "にほんからきたともだちに、このまちをあんないしたいです。",
        "sentenceRomaji": "Nihon kara kita tomodachi ni, kono machi o annaishitai desu.",
        "translationId": "Saya ingin memandu keliling kota ini kepada teman yang datang dari Jepang.",
        "chunks": [
            {"textKanji": "日本から来た友達に、", "textKana": "にほんからきたともだちに、", "role": "TOPIC_SUBJECT"},
            {"textKanji": "この街を", "textKana": "このまちを", "role": "OBJECT_NOUN"},
            {"textKanji": "案内したいです。", "textKana": "あんないしたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mengundang kawan-kawan kelas ke pesta ulang tahun di rumah.",
        "sentenceJa": "{来週|らいしゅう}のパーティーに、クラスの{友達|ともだち}を{招待|しょうたい}したいです。",
        "sentenceKana": "らいしゅうのぱーてぃーに、くらすのともだちをしょうたいしたいです。",
        "sentenceRomaji": "Raishuu no paatii ni, kurasu no tomodachi o shoutaishitai desu.",
        "translationId": "Untuk pesta minggu depan, saya ingin mengundang teman-teman sekelas.",
        "chunks": [
            {"textKanji": "来週のパーティーに、", "textKana": "らいしゅうのぱーてぃーに、", "role": "TIME_PLACE"},
            {"textKanji": "クラスの友達を", "textKana": "くらすのともだちを", "role": "OBJECT_NOUN"},
            {"textKanji": "招待したいです。", "textKana": "しょうたいしたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mengabarkan kondisi terkini kepada ibu melalui panggilan telepon.",
        "sentenceJa": "{晩|ばん}ごはんのあとで、{国|くに}の{母|はは}に{電話|でんわ}をかけたいです。",
        "sentenceKana": "ばんごはんのあとで、くにのははにでんわをかけたいです。",
        "sentenceRomaji": "Bangohan no ato de, kuni no haha ni denwa o kaketai desu.",
        "translationId": "Setelah makan malam, saya ingin menelepon ibu di kampung halaman.",
        "chunks": [
            {"textKanji": "晩ごはんのあとで、", "textKana": "ばんごはんのあとで、", "role": "TIME_PLACE"},
            {"textKanji": "国の母に", "textKana": "くにのははに", "role": "TOPIC_SUBJECT"},
            {"textKanji": "電話を", "textKana": "でんわを", "role": "OBJECT_NOUN"},
            {"textKanji": "かけたいです。", "textKana": "かけたいです。", "role": "PREDICATE_VERB"}
        ]
    },

    # 41 - 50: Pembelajaran, Sekolah & Karier (Learning, School & Career)
    {
        "situation": "Situasi: Mengutarakan cita-cita mendalami ilmu ekonomi di universitas Jepang.",
        "sentenceJa": "{将来|しょうらい}、{日本|にほん}の{大学|だいがく}で{経済|けいざい}を{勉強|べんきょう}したいです。",
        "sentenceKana": "しょうらい、にほんのだいがくでけいざいをべんきょうしたいです。",
        "sentenceRomaji": "Shourai, Nihon no daigaku de keizai o benkyoushitai desu.",
        "translationId": "Di masa depan, saya ingin belajar ilmu ekonomi di universitas Jepang.",
        "chunks": [
            {"textKanji": "将来、", "textKana": "しょうらい、", "role": "TIME_PLACE"},
            {"textKanji": "日本の大学で", "textKana": "にほんのだいがくで", "role": "TIME_PLACE"},
            {"textKanji": "経済を", "textKana": "けいざいを", "role": "OBJECT_NOUN"},
            {"textKanji": "勉強したいです。", "textKana": "べんきょうしたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Ingin mempelajari seni bela diri tradisional Jepang secara disiplin.",
        "sentenceJa": "{近|ちか}くの{道場|どうじょう}で、かっこいい{柔道|じゅうどう}を{習|なら}いたいです。",
        "sentenceKana": "ちかくのどうじょうで、かっこいいじゅうどうをならいたいです。",
        "sentenceRomaji": "Chikaku no doujou de, kakkoii juudou o naraitai desu.",
        "translationId": "Di dojo terdekat, saya ingin belajar judo yang keren.",
        "chunks": [
            {"textKanji": "近くの道場で、", "textKana": "ちかくのどうじょうで、", "role": "TIME_PLACE"},
            {"textKanji": "かっこいい柔道を", "textKana": "かっこいいじゅうどうを", "role": "OBJECT_NOUN"},
            {"textKanji": "習いたいです。", "textKana": "ならいたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Menargetkan penguasaan kanji baru untuk persiapan ujian.",
        "sentenceJa": "{毎日|まいにち}、{新|あたら}しい{漢字|かんじ}を{五|いつ}つ{覚|おぼ}えたいです。",
        "sentenceKana": "まいにち、あたらしいかんじをいつつおぼえたいです。",
        "sentenceRomaji": "Mainichi, atarashii kanji o itsutsu oboetai desu.",
        "translationId": "Setiap hari, saya ingin menghafal lima kanji baru.",
        "chunks": [
            {"textKanji": "毎日、", "textKana": "まいにち、", "role": "TIME_PLACE"},
            {"textKanji": "新しい漢字を", "textKana": "あたらしいかんじを", "role": "OBJECT_NOUN"},
            {"textKanji": "五つ", "textKana": "いつつ", "role": "TIME_PLACE"},
            {"textKanji": "覚えたいです。", "textKana": "おぼえたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Bertekad lulus ujian JLPT N5 pada kesempatan tahun ini.",
        "sentenceJa": "{今年|ことし}のテストで、{絶対|ぜったい}に{日本語|にほんご}{能力|のうりょく}{試験|しけん}に{合格|ごうかく}したいです。",
        "sentenceKana": "ことしのてすとで、ぜったいににほんごのうりょくしけんにごうかくしたいです。",
        "sentenceRomaji": "Kotoshi no tesuto de, zettai ni Nihongo Nouryoku Shiken ni goukakushitai desu.",
        "translationId": "Pada tes tahun ini, saya benar-benar ingin lulus Ujian Kemampuan Bahasa Jepang.",
        "chunks": [
            {"textKanji": "今年のテストで、", "textKana": "ことしのてすとで、", "role": "TIME_PLACE"},
            {"textKanji": "絶対に", "textKana": "ぜったいに", "role": "TIME_PLACE"},
            {"textKanji": "日本語能力試験に", "textKana": "にほんごのうりょくしけんに", "role": "OBJECT_NOUN"},
            {"textKanji": "合格したいです。", "textKana": "ごうかくしたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Melatih kelancaran pelafalan percakapan bahasa Jepang setiap sore.",
        "sentenceJa": "{放課後|ほうかご}、{先生|せんせい}と{発音|はつおん}の{練習|れんしゅう}をしたいです。",
        "sentenceKana": "ほうかご、せんせいとはつおんのれんしゅうをしたいです。",
        "sentenceRomaji": "Houkago, sensei to hatsuon no renshuu o shitai desu.",
        "translationId": "Sepulang sekolah, saya ingin berlatih pelafalan bersama guru.",
        "chunks": [
            {"textKanji": "放課後、", "textKana": "ほうかご、", "role": "TIME_PLACE"},
            {"textKanji": "先生と", "textKana": "せんせいと", "role": "TOPIC_SUBJECT"},
            {"textKanji": "発音の練習を", "textKana": "はつおんのれんしゅうを", "role": "OBJECT_NOUN"},
            {"textKanji": "したいです。", "textKana": "したいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Memiliki cita-cita berkarier di perusahaan teknologi Jepang.",
        "sentenceJa": "{将来|しょうらい}、{東京|とうきょう}のIT{企業|きぎょう}で{働|はたら}きたいです。",
        "sentenceKana": "しょうらい、とうきょうのあいてぃーきぎょうではたらきたいです。",
        "sentenceRomaji": "Shourai, Toukyou no aitii kigyou de hatarakitai desu.",
        "translationId": "Di masa depan, saya ingin bekerja di perusahaan IT di Tokyo.",
        "chunks": [
            {"textKanji": "将来、", "textKana": "しょうらい、", "role": "TIME_PLACE"},
            {"textKanji": "東京のIT企業で", "textKana": "とうきょうのあいてぃーきぎょうで", "role": "TIME_PLACE"},
            {"textKanji": "働きたいです。", "textKana": "はたらきたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Merencanakan program pertukaran pelajar ke universitas luar negeri tahun depan.",
        "sentenceJa": "{来年|らいねん}から、{有名|ゆうめい}な{大坂|おおさか}の{大学|だいがく}へ{留学|りゅうがく}したいです。",
        "sentenceKana": "らいねんから、ゆうめいなおおさかのだいがくへりゅうがくしたいです。",
        "sentenceRomaji": "Rainen kara, yuumei na Oosaka no daigaku e ryuugakushitai desu.",
        "translationId": "Mulai tahun depan, saya ingin belajar ke luar negeri di universitas ternama di Osaka.",
        "chunks": [
            {"textKanji": "来年から、", "textKana": "らいねんから、", "role": "TIME_PLACE"},
            {"textKanji": "有名な大坂の大学へ", "textKana": "ゆうめいなおおさかのだいがくへ", "role": "TIME_PLACE"},
            {"textKanji": "留学したいです。", "textKana": "りゅうがくしたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mencari referensi tentang sejarah dan budaya Jepang di perpustakaan kota.",
        "sentenceJa": "{図書館|としょかん}で、{日本|にほん}の{歴史|れきし}の{本|ほん}を{調|しら}べたいです。",
        "sentenceKana": "としょかんで、にほんのれきしのほんをしらべたいです。",
        "sentenceRomaji": "Toshokan de, Nihon no rekishi no hon o shirabetai desu.",
        "translationId": "Di perpustakaan, saya ingin meneliti buku sejarah Jepang.",
        "chunks": [
            {"textKanji": "図書館で、", "textKana": "としょかんで、", "role": "TIME_PLACE"},
            {"textKanji": "日本の歴史の本を", "textKana": "にほんのれきしのほんを", "role": "OBJECT_NOUN"},
            {"textKanji": "調べたいです。", "textKana": "しらべたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mengulang pelajaran tata bahasa sebelum ujian akhir dimulai besok.",
        "sentenceJa": "{試験|しけん}の{前|まえ}に、{難|むずか}しい{文法|ぶんぽう}を{復習|ふくしゅう}したいです。",
        "sentenceKana": "しけんのまえに、むずかしいぶんぽうをふくしゅうしたいです。",
        "sentenceRomaji": "Shiken no mae ni, muzukashii bunpou o fukushushitai desu.",
        "translationId": "Sebelum ujian, saya ingin mengulang tata bahasa yang sulit.",
        "chunks": [
            {"textKanji": "試験の前に、", "textKana": "しけんのまえに、", "role": "TIME_PLACE"},
            {"textKanji": "難しい文法を", "textKana": "むずかしいぶんぽうを", "role": "OBJECT_NOUN"},
            {"textKanji": "復習したいです。", "textKana": "ふくしゅうしたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Bercita-cita mampu membaca koran berbahasa Jepang dengan lancar.",
        "sentenceJa": "{辞書|じしょ}なしで、{日本語|にほんご}の{新聞|しんぶん}を{読|よ}みたいです。",
        "sentenceKana": "じしょなしで、にほんごのしんぶんをよみたいです。",
        "sentenceRomaji": "Jisho nashi de, Nihongo no shinbun o yomitai desu.",
        "translationId": "Tanpa kamus, saya ingin membaca surat kabar berbahasa Jepang.",
        "chunks": [
            {"textKanji": "辞書なしで、", "textKana": "じしょなしで、", "role": "TIME_PLACE"},
            {"textKanji": "日本語の新聞を", "textKana": "にほんごのしんぶんを", "role": "OBJECT_NOUN"},
            {"textKanji": "読みたいです。", "textKana": "よみたいです。", "role": "PREDICATE_VERB"}
        ]
    },

    # 51 - 60: Belanja, Rumah & Keseharian (Shopping, Home & Everyday Life)
    {
        "situation": "Situasi: Ingin membeli jaket hangat di pusat perbelanjaan sebelum musim dingin tiba.",
        "sentenceJa": "{寒|さむ}くなる{前|まえ}に、デパートで{温|あたた}かいコートを{買|か}いたいです。",
        "sentenceKana": "さむくなるまえに、でぱーとであたたかいこーとをかいたいです。",
        "sentenceRomaji": "Samuku naru mae ni, depaato de atatakai kooto o kaitai desu.",
        "translationId": "Sebelum udara menjadi dingin, saya ingin membeli mantel hangat di toserba.",
        "chunks": [
            {"textKanji": "寒くなる前に、", "textKana": "さむくなるまえに、", "role": "TIME_PLACE"},
            {"textKanji": "デパートで", "textKana": "でぱーとで", "role": "TIME_PLACE"},
            {"textKanji": "温かいコートを", "textKana": "あたたかいこーとを", "role": "OBJECT_NOUN"},
            {"textKanji": "買いたいです。", "textKana": "かいたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Memilih sepasang sepatu lari baru yang nyaman di toko sepatu.",
        "sentenceJa": "{靴屋|くつや}で、{歩|ある}きやすいスニーカーを{選|えら}びたいです。",
        "sentenceKana": "くつやで、あるきやすいすにーかーをえらびたいです。",
        "sentenceRomaji": "Kutsuya de, arukiyasui suniikaa o erabitai desu.",
        "translationId": "Di toko sepatu, saya ingin memilih sepatu kets yang nyaman untuk berjalan.",
        "chunks": [
            {"textKanji": "靴屋で、", "textKana": "くつやで、", "role": "TIME_PLACE"},
            {"textKanji": "歩きやすいスニーカーを", "textKana": "あるきやすいすにーかーを", "role": "OBJECT_NOUN"},
            {"textKanji": "選びたいです。", "textKana": "えらびたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Sangat lelah setelah lembur di kantor dan ingin segera beristirahat di rumah.",
        "sentenceJa": "{今日|きょう}はとても{疲|つか}れたので、{早|はや}く{家|いえ}へ{帰|かえ}りたいです。",
        "sentenceKana": "きょうはとてもつかれたので、はやくいえへかえりたいです。",
        "sentenceRomaji": "Kyou wa totemo tsukareta node, hayaku ie e kaeritai desu.",
        "translationId": "Karena hari ini sangat lelah, saya ingin cepat-cepat pulang ke rumah.",
        "chunks": [
            {"textKanji": "今日はとても疲れたので、", "textKana": "きょうはとてもつかれたので、", "role": "CONJUNCTIVE"},
            {"textKanji": "早く", "textKana": "はやく", "role": "TIME_PLACE"},
            {"textKanji": "家へ", "textKana": "いえへ", "role": "TIME_PLACE"},
            {"textKanji": "帰りたいです。", "textKana": "かえりたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mengistirahatkan kaki yang pegal di bangku taman setelah berjalan jauh.",
        "sentenceJa": "{公園|こうえん}のベンチで、{少|すこ}し{体|からだ}を{休|やす}めたいです。",
        "sentenceKana": "こうえんのべんちで、すこしからだをやすめたいです。",
        "sentenceRomaji": "Kouen no benchi de, sukoshi karada o yasumetai desu.",
        "translationId": "Di bangku taman, saya ingin mengistirahatkan tubuh sejenak.",
        "chunks": [
            {"textKanji": "公園のベンチで、", "textKana": "こうえんのべんちで、", "role": "TIME_PLACE"},
            {"textKanji": "少し体を", "textKana": "すこしからだを", "role": "OBJECT_NOUN"},
            {"textKanji": "休めたいです。", "textKana": "やすめたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Menikmati udara segar sore hari yang cerah dengan berjalan kaki santai.",
        "sentenceJa": "{天気|てんき}がとてもいいので、{川|かわ}の{近|ちか}くを{散歩|さんぽ}したいです。",
        "sentenceKana": "てんきがとてもいいので、かわのちかくをさんぽしたいです。",
        "sentenceRomaji": "Tenki ga totemo ii node, kawa no chikaku o sanposhitai desu.",
        "translationId": "Karena cuacanya sangat bagus, saya ingin berjalan-jalan santai di dekat sungai.",
        "chunks": [
            {"textKanji": "天気がとてもいいので、", "textKana": "てんきがとてもいいので、", "role": "CONJUNCTIVE"},
            {"textKanji": "川の近くを", "textKana": "かわのちかくを", "role": "TIME_PLACE"},
            {"textKanji": "散歩したいです。", "textKana": "さんぽしたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Membersihkan dan merapikan kamar pada hari libur.",
        "sentenceJa": "{日曜日|にちようび}の{午前|ごぜん}に、{自分|じぶん}の{部屋|へや}を{掃除|そうじ}したいです。",
        "sentenceKana": "にちようびのごぜんに、じぶんのへやをそうじしたいです。",
        "sentenceRomaji": "Nichiyoubi no gozen ni, jibun no heya o soujishitai desu.",
        "translationId": "Pada Minggu pagi, saya ingin membersihkan kamar saya sendiri.",
        "chunks": [
            {"textKanji": "日曜日の午前に、", "textKana": "にちようびのごぜんに、", "role": "TIME_PLACE"},
            {"textKanji": "自分の部屋を", "textKana": "じぶんのへやを", "role": "OBJECT_NOUN"},
            {"textKanji": "掃除したいです。", "textKana": "そうじしたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mencuci pakaian putih saat matahari bersinar terik.",
        "sentenceJa": "{晴|は}れた{日|ひ}に、たくさんのシャツを{洗濯|せんたく}したいです。",
        "sentenceKana": "はれたひに、たくさんのしゃつをせんたくしたいです。",
        "sentenceRomaji": "Hareta hi ni, takusan no shatsu o sentakushitai desu.",
        "translationId": "Pada hari yang cerah, saya ingin mencuci banyak kemeja.",
        "chunks": [
            {"textKanji": "晴れた日に、", "textKana": "はれたひに、", "role": "TIME_PLACE"},
            {"textKanji": "たくさんのシャツを", "textKana": "たくさんのしゃつを", "role": "OBJECT_NOUN"},
            {"textKanji": "洗濯したいです。", "textKana": "せんたくしたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Berlari pagi di sekitar stadion untuk menjaga kebugaran tubuh.",
        "sentenceJa": "{毎朝|まいあさ}、スタジアムの{周|まわ}りを{元気|げんき}に{走|はし}りたいです。",
        "sentenceKana": "まいあさ、すたじあむのまわりをげんきにはしりたいです。",
        "sentenceRomaji": "Maiasa, sutajiamu no mawari o genki ni hashiritai desu.",
        "translationId": "Setiap pagi, saya ingin berlari dengan semangat di sekeliling stadion.",
        "chunks": [
            {"textKanji": "毎朝、", "textKana": "まいあさ、", "role": "TIME_PLACE"},
            {"textKanji": "スタジアムの周りを", "textKana": "すたじあむのまわりを", "role": "TIME_PLACE"},
            {"textKanji": "元気に", "textKana": "げんきに", "role": "TIME_PLACE"},
            {"textKanji": "走りたいです。", "textKana": "はしりたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Hendak turun di stasiun berikutnya untuk berpindah jalur kereta.",
        "sentenceJa": "{次|つぎ}の{大|おお}きな{駅|えき}で、{電車|でんしゃ}を{降|お}りたいです。",
        "sentenceKana": "つぎのおおきなえきで、でんしゃをおりたいです。",
        "sentenceRomaji": "Tsugi no ookina eki de, densha o oritai desu.",
        "translationId": "Di stasiun besar berikutnya, saya ingin turun dari kereta.",
        "chunks": [
            {"textKanji": "次の大きな駅で、", "textKana": "つぎのおおきなえきで、", "role": "TIME_PLACE"},
            {"textKanji": "電車を", "textKana": "でんしゃを", "role": "OBJECT_NOUN"},
            {"textKanji": "降りたいです。", "textKana": "おりたいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Berencana pindah ke apartemen yang lebih luas dan dekat stasiun.",
        "sentenceJa": "{来年|らいねん}、もっと{広|ひろ}いアパートへ{引|ひ}っ{越|こ}したいです。",
        "sentenceKana": "らいねん、もっとひろいあぱーとへひっこしたいです。",
        "sentenceRomaji": "Rainen, motto hiroi apaato e hikkoshitai desu.",
        "translationId": "Tahun depan, saya ingin pindah ke apartemen yang lebih luas.",
        "chunks": [
            {"textKanji": "来年、", "textKana": "らいねん、", "role": "TIME_PLACE"},
            {"textKanji": "もっと広いアパートへ", "textKana": "もっとひろいあぱーとへ", "role": "TIME_PLACE"},
            {"textKanji": "引っ越したいです。", "textKana": "ひっこしたいです。", "role": "PREDICATE_VERB"}
        ]
    },

    # 61 - 64: Pertanyaan & Percakapan Alami (Natural Interrogative Patterns)
    {
        "situation": "Situasi: Menawarkan minuman kepada tamu di rumah.",
        "sentenceJa": "{喉|のど}が渇いたとき、{何|なに}を一番{飲|の}みたいですか？",
        "sentenceKana": "のどがかわいたとき、なにをいちばんのみたいですか？",
        "sentenceRomaji": "Nodo ga kawaita toki, nani o ichiban nomitai desu ka ？",
        "translationId": "Ketika haus, apa yang paling ingin Anda minum?",
        "chunks": [
            {"textKanji": "喉が渇いたとき、", "textKana": "のどがかわいたとき、", "role": "TIME_PLACE"},
            {"textKanji": "何を", "textKana": "なにを", "role": "OBJECT_NOUN"},
            {"textKanji": "一番", "textKana": "いちばん", "role": "TIME_PLACE"},
            {"textKanji": "飲みたいですか？", "textKana": "のみたいですか？", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Menanyakan destinasi liburan impian teman saat berdiskusi.",
        "sentenceJa": "{次|つぎ}の{長|なが}い{休|やす}みに、どこへ{一番|いちばん}{行|い}きたいですか？",
        "sentenceKana": "つぎのながいやすみに、どこへいちばんいきたいですか？",
        "sentenceRomaji": "Tsugi no nagai yasumi ni, doko e ichiban ikitai desu ka ？",
        "translationId": "Pada liburan panjang berikutnya, ke mana tempat yang paling ingin Anda kunjungi?",
        "chunks": [
            {"textKanji": "次の長い休みに、", "textKana": "つぎのながいやすみに、", "role": "TIME_PLACE"},
            {"textKanji": "どこへ", "textKana": "どこへ", "role": "TIME_PLACE"},
            {"textKanji": "一番", "textKana": "いちばん", "role": "TIME_PLACE"},
            {"textKanji": "行きたいですか？", "textKana": "いきたいですか？", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Menanyakan waktu keberangkatan yang diinginkan oleh rekan bepergian.",
        "sentenceJa": "{夏|なつ}と{冬|ふゆ}のどちらの{季節|きせつ}に、{日本|にほん}へ{行|い}きたいですか？",
        "sentenceKana": "なつとふゆのどちらのきせつに、にほんへいきたいですか？",
        "sentenceRomaji": "Natsu to fuyu no dochira no kisetsu ni, Nihon e ikitai desu ka ？",
        "translationId": "Antara musim panas dan musim dingin, pada musim yang mana Anda ingin pergi ke Jepang?",
        "chunks": [
            {"textKanji": "夏と冬のどちらの季節に、", "textKana": "なつとふゆのどちらのきせつに、", "role": "TIME_PLACE"},
            {"textKanji": "日本へ", "textKana": "にほんへ", "role": "TIME_PLACE"},
            {"textKanji": "行きたいですか？", "textKana": "いきたいですか？", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Menanyakan rekomendasi buku favorit yang ingin dibaca di klub buku.",
        "sentenceJa": "{今週|こんしゅう}、どんな{面白|おもしろ}い{小説|しょうせつ}を{読|よ}みたいですか？",
        "sentenceKana": "こんしゅう、どんなおもしろいしょうせつをよみたいですか？",
        "sentenceRomaji": "Konshuu, donna omoshiroi shousetsu o yomitai desu ka ？",
        "translationId": "Minggu ini, novel menarik seperti apa yang ingin Anda baca?",
        "chunks": [
            {"textKanji": "今週、", "textKana": "こんしゅう、", "role": "TIME_PLACE"},
            {"textKanji": "どんな面白い小説を", "textKana": "どんなおもしろいしょうせつを", "role": "OBJECT_NOUN"},
            {"textKanji": "読みたいですか？", "textKana": "よみたいですか？", "role": "PREDICATE_VERB"}
        ]
    }
]

ALL_ITEMS = ITEMS + MORE_ITEMS
print(f"Total curated sentences for g_n5_01: {len(ALL_ITEMS)}")

# VALIDATOR FUNCTION
VALID_ROLES = {'TIME_PLACE', 'TOPIC_SUBJECT', 'OBJECT_NOUN', 'PREDICATE_VERB', 'CONJUNCTIVE'}
FURIGANA_REGEX = re.compile(r'\{([^|]+)\|[^}]+\}')

def strip_furigana(s):
    return FURIGANA_REGEX.sub(r'\1', s)

errors = []
for idx, item in enumerate(ALL_ITEMS, 1):
    chunks = item.get("chunks", [])
    
    # 1. Chunk length
    if not (3 <= len(chunks) <= 5):
        errors.append(f"Item #{idx}: chunk count is {len(chunks)}, expected 3..5")
    
    # 2. Roles valid
    for c_idx, c in enumerate(chunks):
        if c.get("role") not in VALID_ROLES:
            errors.append(f"Item #{idx} chunk #{c_idx}: invalid role '{c.get('role')}'")
            
    # 3. Concatenation reconciliation
    joined_kanji = "".join(c.get("textKanji", "") for c in chunks)
    raw_kanji = strip_furigana(item.get("sentenceJa", ""))
    if joined_kanji != raw_kanji:
        errors.append(f"Item #{idx}: Kanji mismatch!\n  Joined: '{joined_kanji}'\n  Target: '{raw_kanji}'")

    joined_kana = "".join(c.get("textKana", "") for c in chunks)
    target_kana = item.get("sentenceKana", "")
    if joined_kana != target_kana:
        errors.append(f"Item #{idx}: Kana mismatch!\n  Joined: '{joined_kana}'\n  Target: '{target_kana}'")

if errors:
    print(f"FAILED validation with {len(errors)} errors:")
    for e in errors[:10]:
        print(" -", e)
    sys.exit(1)
else:
    print("ALL 64 ITEMS PASSED RECONCILIATION & VALIDATION CHECKS 100%!")

# Save to json file
output_path = "scripts/kumitate_seeds/g_n5_01.json"
final_data = {
    "grammarId": "g_n5_01",
    "jlptLevel": 5,
    "patternTitle": "〜たいです (~tai desu)",
    "patternFormula": "Kata Kerja Stem (Masu-cut) + たいです",
    "totalQuestions": len(ALL_ITEMS),
    "sentences": []
}

for idx, item in enumerate(ALL_ITEMS, 1):
    final_data["sentences"].append({
        "orderIndex": idx,
        "situation": item["situation"],
        "sentenceJa": item["sentenceJa"],
        "sentenceKana": item["sentenceKana"],
        "sentenceRomaji": item["sentenceRomaji"],
        "translationId": item["translationId"],
        "chunks": item["chunks"]
    })

with open(output_path, "w", encoding="utf-8") as f:
    json.dump(final_data, f, ensure_ascii=False, indent=2)

print(f"Successfully saved to {output_path} ({os.path.getsize(output_path)} bytes)")
