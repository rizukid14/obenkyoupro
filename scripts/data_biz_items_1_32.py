# -*- coding: utf-8 -*-
"""
64 Soal Kumi-tate Otentik untuk BUSINESS CONVO (jlptLevel = 20, grammarId = g_biz_01).
Semua kalimat menggunakan keigo otentik (Sonkeigo, Kenjougo, Teineigo) dan format Bunsetsu (partikel menempel).
"""

BIZ_ITEMS_1_32 = [
    # 1 - 16: Telepon & Sambutan Kantor (Phone Etiquette & Office Reception)
    {
        "situation": "Situasi: Membuka percakapan telepon bisnis dengan menyebutkan nama perusahaan dan identitas diri.",
        "sentenceJa": "いつもお{世話|せわ}になっております。{株式会社|かぶしきがいしゃ}ABCの{田中|たなか}と{申|もう}します。",
        "sentenceKana": "いつもおせわになっております。かぶしきがいしゃえーびーしーのたなかともうします。",
        "sentenceRomaji": "Itsumo osewa ni natteorimasu. Kabushikigaisha eibiishii no Tanaka to moushimasu.",
        "translationId": "Terima kasih selalu atas kerjasamanya. Saya Tanaka dari ABC Corporation.",
        "chunks": [
            {"textKanji": "いつもお世話になっております。", "textKana": "いつもおせわになっております。", "role": "CONJUNCTIVE"},
            {"textKanji": "株式会社ABCの田中と", "textKana": "かぶしきがいしゃえーびーしーのたなかと", "role": "OBJECT_NOUN"},
            {"textKanji": "申します。", "textKana": "もうします。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Meminta lawan bicara di telepon untuk menunggu sebentar dengan sangat sopan.",
        "sentenceJa": "{恐|おそ}れ{入|い}りますが、{少々|しょうしょう}お{待|ま}ちいただけますでしょうか？",
        "sentenceKana": "おそれいりますが、しょうしょうおまちいただけますでしょうか？",
        "sentenceRomaji": "Osoreirimasu ga, shoushou omachi itadakemasu deshou ka ？",
        "translationId": "Mohon maaf sebelumnya, apakah Anda bersedia menunggu sebentar?",
        "chunks": [
            {"textKanji": "恐れ入りますが、", "textKana": "おそれいりますが、", "role": "CONJUNCTIVE"},
            {"textKanji": "少々", "textKana": "しょうしょう", "role": "TIME_PLACE"},
            {"textKanji": "お待ちいただけますでしょうか？", "textKana": "おまちいただけますでしょうか？", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mengabarkan bahwa rekan kerja (Yamada) saat ini sedang tidak berada di meja kerjanya.",
        "sentenceJa": "あいにく{山田|やまだ}は、ただいま{席|せき}を{外|はず}しております。",
        "sentenceKana": "あいにくやまざは、ただいませきをはずしております。", # will check
        "sentenceKana": "あいにくやまざは、ただいませきをはずしております。",
        "sentenceKana": "あいにくやまだは、ただいませきをはずしております。",
        "sentenceRomaji": "Ainiku Yamada wa, tadaima seki o hazushiteorimasu.",
        "translationId": "Sayang sekali saat ini Yamada sedang meninggalkan mejanya.",
        "chunks": [
            {"textKanji": "あいにく山田は、", "textKana": "あいにくやまだは、", "role": "TOPIC_SUBJECT"},
            {"textKanji": "ただいま席を", "textKana": "ただいませきを", "role": "OBJECT_NOUN"},
            {"textKanji": "外しております。", "textKana": "はずしております。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Berjanji bahwa pihak kita akan segera menelepon balik begitu orang yang bersangkutan kembali.",
        "sentenceJa": "{戻|もど}り{次第|しだい}、こちらから{折|お}り{返|かえ}しお{電話|でんわ}{差|さ}し{上|あ}げます。",
        "sentenceKana": "もどりしだい、こちらからおりかえしおでんわさしあげます。",
        "sentenceRomaji": "Modorishidai, kochira kara orikaeshi odenwa sashiagemasu.",
        "translationId": "Segera setelah kembali, pihak kami yang akan menelepon balik ke Anda.",
        "chunks": [
            {"textKanji": "戻り次第、", "textKana": "もどりしだい、", "role": "CONJUNCTIVE"},
            {"textKanji": "こちらから折り返し", "textKana": "こちらからおりかえし", "role": "TIME_PLACE"},
            {"textKanji": "お電話差し上げます。", "textKana": "おでんわさしあげます。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Menawarkan diri untuk mencatat pesan jika penelepon ingin menitipkan pesan.",
        "sentenceJa": "よろしければ、ご{伝言|でんごん}を{承|うけたまわ}りましょうか？",
        "sentenceKana": "よろしければ、ごでんごんをうけたまわりましょうか？",
        "sentenceRomaji": "Yoroshikereba, godengon o uketamawari mashou ka ？",
        "translationId": "Jika berkenan, apakah ada pesan yang bisa saya catatkan untuk beliau?",
        "chunks": [
            {"textKanji": "よろしければ、", "textKana": "よろしければ、", "role": "CONJUNCTIVE"},
            {"textKanji": "ご伝言を", "textKana": "ごでんごんを", "role": "OBJECT_NOUN"},
            {"textKanji": "承りましょうか？", "textKana": "うけたまわりましょうか？", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Meminta maaf karena sambungan telepon sempat terputus atau ada kendala komunikasi.",
        "sentenceJa": "お{電話口|でんわぐち}のところ、{大変|たいへん}{失礼|しつれい}いたしました。",
        "sentenceKana": "おでんわぐちのところ、たいへんしつれいいたしました。",
        "sentenceRomaji": "Odenwaguchi no tokoro, taihen shitsurei itashimashita.",
        "translationId": "Saat di saluran telepon, saya sangat mohon maaf atas ketidaknyamanannya.",
        "chunks": [
            {"textKanji": "お電話口のところ、", "textKana": "おでんわぐちのところ、", "role": "CONJUNCTIVE"},
            {"textKanji": "大変", "textKana": "たいへん", "role": "TIME_PLACE"},
            {"textKanji": "失礼いたしました。", "textKana": "しつれいいたしました。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Meminta bantuan operator resepsionis untuk menyambungkan ke Bapak Suzuki di bagian Sales.",
        "sentenceJa": "{恐縮|きょうしゅく}ですが、{営業部|えいぎょうぶ}の{鈴木|すずき}{様|さま}をお{呼|よ}び{出|だ}しいただけますか？",
        "sentenceKana": "きょうしゅくですが、えいぎょうぶのすずきさまをおよびだしいただけますか？",
        "sentenceRomaji": "Kyoushuku desu ga, eigyoubu no Suzuki-sama o oyobidashi itadakemasu ka ？",
        "translationId": "Mohon maaf merepotkan, bisakah tolong disambungkan dengan Bapak Suzuki di divisi Sales?",
        "chunks": [
            {"textKanji": "恐縮ですが、", "textKana": "きょうしゅくですが、", "role": "CONJUNCTIVE"},
            {"textKanji": "営業部の鈴木様を", "textKana": "えいぎょうぶのすずきさまを", "role": "OBJECT_NOUN"},
            {"textKanji": "お呼び出しいただけますか？", "textKana": "およびだしいただけますか？", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Menjelaskan dengan sopan bahwa sinyal telepon kurang baik sehingga suara lawan bicara terdengar samar.",
        "sentenceJa": "{申|もう}し{訳|わけ}ございませんが、お{電話|でんわ}が{少|すこ}し{遠|とお}いようでございます。",
        "sentenceKana": "もうしわけございませんが、おでんわがすこしとおいようでございます。",
        "sentenceRomaji": "Moushiwake gozaimasen ga, odenwa ga sukoshi tooi you de gozaimasu.",
        "translationId": "Mohon maaf sekali, sambungan suara teleponnya terdengar agak jauh dan sayup.",
        "chunks": [
            {"textKanji": "申し訳ございませんが、", "textKana": "もうしわけございませんが、", "role": "CONJUNCTIVE"},
            {"textKanji": "お電話が少し", "textKana": "おでんわがすこし", "role": "TOPIC_SUBJECT"},
            {"textKanji": "遠いようでございます。", "textKana": "とおいようでございます。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Memastikan kepada penelepon bahwa pesan panggilannya pasti akan disampaikan kepada yang bersangkutan.",
        "sentenceJa": "{田中|たなか}{様|さま}からお{電話|でんわ}をいただいた{旨|むね}、{必|かなら}ず{申|もう}し{伝|つた}えます。",
        "sentenceKana": "たなかさまからおでんわをいただいたむね、かならずもうしつたえます。",
        "sentenceRomaji": "Tanaka-sama kara odenwa o itadaita mune, kanarazu moushitsutaemasu.",
        "translationId": "Perihal telah menerima telepon dari Bapak Tanaka, pasti akan saya sampaikan kepadanya.",
        "chunks": [
            {"textKanji": "田中様からお電話をいただいた旨、", "textKana": "たなかさまからおでんわをいただいたむね、", "role": "OBJECT_NOUN"},
            {"textKanji": "必ず", "textKana": "かならず", "role": "TIME_PLACE"},
            {"textKanji": "申し伝えます。", "textKana": "もうしつたえます。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mengucapkan terima kasih yang sebesar-besarnya atas kesediaan klien meluangkan waktu pertemuan.",
        "sentenceJa": "{本日|ほんじつ}はご{多忙|たぼう}のところ、お{時間|じかん}をいただき{誠|まこと}にありがとうございます。",
        "sentenceKana": "ほんじつはごたぼうのところ、おじかんをいただきまことにありがとうございます。",
        "sentenceRomaji": "Honjitsu wa gotabou no tokoro, ojikan o itadaki makoto ni arigatou gozaimasu.",
        "translationId": "Di tengah kesibukan Anda hari ini, terima kasih yang sebesar-besarnya telah meluangkan waktu.",
        "chunks": [
            {"textKanji": "本日はご多忙のところ、", "textKana": "ほんじつはごたぼうのところ、", "role": "TIME_PLACE"},
            {"textKanji": "お時間をいただき", "textKana": "おじかんをいただき", "role": "TIME_PLACE"},
            {"textKanji": "誠にありがとうございます。", "textKana": "まことにありがとうございます。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Menyambut tamu yang datang berkunjung ke kantor saat kondisi cuaca buruk hujan deras.",
        "sentenceJa": "お{足元|あしもと}の{悪|わる}い{中|なか}、ご{来社|らいしゃ}いただき{恐縮|きょうしゅく}でございます。",
        "sentenceKana": "おあしもとのわるいなか、ごらいしゃいただききょうしゅくでございます。",
        "sentenceRomaji": "Oashimoto no warui naka, goraisha itadaki kyoushuku de gozaimasu.",
        "translationId": "Di tengah kondisi jalan yang becek karena cuaca buruk, kami sangat berterima kasih Anda telah berkenan hadir ke kantor kami.",
        "chunks": [
            {"textKanji": "お足元の悪い中、", "textKana": "おあしもとのわるいなか、", "role": "CONJUNCTIVE"},
            {"textKanji": "ご来社いただき", "textKana": "ごらいしゃいただき", "role": "TIME_PLACE"},
            {"textKanji": "恐縮でございます。", "textKana": "きょうしゅくでございます。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Berpamitan mendahului rekan kantor saat pekerjaan kita telah usai.",
        "sentenceJa": "お{疲|つか}れさまでした。お{先|さき}に{失礼|しつれい}いたします。",
        "sentenceKana": "おつかれさまでした。おさきにしつれいいたします。",
        "sentenceRomaji": "Otsukaresama deshita. Osaki ni shitsurei itashimasu.",
        "translationId": "Terima kasih atas kerja samanya hari ini. Saya pamit pulang lebih dahulu.",
        "chunks": [
            {"textKanji": "お疲れさまでした。", "textKana": "おつかれさまでした。", "role": "CONJUNCTIVE"},
            {"textKanji": "お先に", "textKana": "おさきに", "role": "TIME_PLACE"},
            {"textKanji": "失礼いたします。", "textKana": "しつれいいたします。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Meminta lawan bicara menyebutkan kembali nama dan nomor telepon kontaknya dengan hormat.",
        "sentenceJa": "お{名前|なまえ}とご{連絡先|れんらくさき}を、もう{一度|いちど}お{伺|うかが}いできますでしょうか？",
        "sentenceKana": "おなまえとごれんらくさきを、もういちどおうかがいできますでしょうか？",
        "sentenceRomaji": "Onamae to gorenrakusaki o, mou ichido oukagai dekimasu deshou ka ？",
        "translationId": "Bolehkah saya menanyakan kembali sekali lagi nama dan nomor kontak Anda?",
        "chunks": [
            {"textKanji": "お名前とご連絡先を、", "textKana": "おなまえとごれんらくさきを、", "role": "OBJECT_NOUN"},
            {"textKanji": "もう一度", "textKana": "もういちど", "role": "TIME_PLACE"},
            {"textKanji": "お伺いできますでしょうか？", "textKana": "おうかがいできますでしょうか？", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mengawali telepon untuk mengonfirmasi jadwal janji temu pertemuan hari ini.",
        "sentenceJa": "{本日|ほんじつ}のお{打|う}ち{合|あ}わせの{件|けん}で、{確認|かくにん}のお{電話|でんわ}をいたしました。",
        "sentenceKana": "ほんじつのおうちあわせのけんで、かくにんのおでんわをいたしました。",
        "sentenceRomaji": "Honjitsu no ouchiawase no ken de, kakunin no odenwa o itashimashita.",
        "translationId": "Mengenai agenda pertemuan kita hari ini, saya menelepon untuk memastikan jadwalnya.",
        "chunks": [
            {"textKanji": "本日のお打ち合わせの件で、", "textKana": "ほんじつのおうちあわせのけんで、", "role": "TIME_PLACE"},
            {"textKanji": "確認のお電話を", "textKana": "かくにんのおでんわを", "role": "OBJECT_NOUN"},
            {"textKanji": "いたしました。", "textKana": "いたしました。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Memberitahu penelepon bahwa staf yang dicari sedang melayani saluran telepon lain.",
        "sentenceJa": "{担当|たんとう}の{佐藤|さとう}は、{現在|げんざい}{別|べつ}の{電話|でんわ}に{対応|たいおう}{中|ちゅう}でございます。",
        "sentenceKana": "たんとうのさとうは、げんざいべつのでんわにたいおうちゅうでございます。",
        "sentenceRomaji": "Tantou no Satou wa, genzai betsu no denwa ni taiouchuu de gozaimasu.",
        "translationId": "Staf penanggung jawab kami, Bapak Satou, saat ini sedang melayani telepon lain.",
        "chunks": [
            {"textKanji": "担当の佐藤は、", "textKana": "たんとうのさとうは、", "role": "TOPIC_SUBJECT"},
            {"textKanji": "現在別の電話に", "textKana": "げんざいべつのでんわに", "role": "TIME_PLACE"},
            {"textKanji": "対応中でございます。", "textKana": "たいおうちゅうでございます。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mengabarkan bahwa tautan link rapat online akan dikirimkan melalui email sesaat lagi.",
        "sentenceJa": "{後|のち}ほどメールにて、ミーティングのURLをお{送|おく}り{申|もう}し{上|あ}げます。",
        "sentenceKana": "のちほどめーるにて、みーてぃんぐのゆーあーるえるをおくりもうしあげます。",
        "sentenceRomaji": "Nochihodo meeru nite, miitingu no yuuaarueru o okuri moushiagemasu.",
        "translationId": "Nanti melalui email, saya akan mengirimkan tautan URL rapat pertemuannya.",
        "chunks": [
            {"textKanji": "後ほどメールにて、", "textKana": "のちほどめーるにて、", "role": "TIME_PLACE"},
            {"textKanji": "ミーティングのURLを", "textKana": "みーてぃんぐのゆーあーるえるを", "role": "OBJECT_NOUN"},
            {"textKanji": "お送り申し上げます。", "textKana": "おくりもうしあげます。", "role": "PREDICATE_VERB"}
        ]
    },

    # 17 - 32: Email Bisnis & Pengiriman Dokumen (Business Email & Document Dispatch)
    {
        "situation": "Situasi: Memperkenalkan identitas divisi dan nama di baris pembuka email bisnis.",
        "sentenceJa": "いつもお{世話|せわ}になっております。{企画部|きかくぶ}の{佐藤|さとう}でございます。",
        "sentenceKana": "いつもおせわになっております。きかくぶのさとうでございます。",
        "sentenceRomaji": "Itsumo osewa ni natteorimasu. Kikakubu no Satou de gozaimasu.",
        "translationId": "Terima kasih selalu atas kerjasamanya. Saya Satou dari Divisi Perencanaan.",
        "chunks": [
            {"textKanji": "いつもお世話になっております。", "textKana": "いつもおせわになっております。", "role": "CONJUNCTIVE"},
            {"textKanji": "企画部の佐藤で", "textKana": "きかくぶのさとうで", "role": "TOPIC_SUBJECT"},
            {"textKanji": "ございます。", "textKana": "ございます。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Melampirkan proposal terbaru di email dan memohon klien untuk memeriksanya.",
        "sentenceJa": "{最新|さいしん}の{企画書|きかくしょ}を{添付|てんぷ}いたしましたので、ご{査収|さしゅう}ください。",
        "sentenceKana": "さいしんのきかくしょをてんぷいたしましたので、ごさしゅうください。",
        "sentenceRomaji": "Saishin no kikakusho o tempu itashimashita node, gosashuu kudasai.",
        "translationId": "Karena kami telah melampirkan draf proposal terbaru, mohon untuk diperiksa dan diterima.",
        "chunks": [
            {"textKanji": "最新の企画書を", "textKana": "さいしんのきかくしょを", "role": "OBJECT_NOUN"},
            {"textKanji": "添付いたしましたので、", "textKana": "てんぷいたしましたので、", "role": "CONJUNCTIVE"},
            {"textKanji": "ご査収ください。", "textKana": "ごさしゅうください。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Meminta klien memeriksa isi dokumen dengan sopan di tengah kesibukan mereka.",
        "sentenceJa": "ご{多忙|たぼう}のところ{恐縮|きょうしゅく}ですが、{内容|ないよう}をご{確認|かくにん}いただけますでしょうか。",
        "sentenceKana": "ごたぼうのところきょうしゅくですが、ないようをごかくにんいただけますでしょうか。",
        "sentenceRomaji": "Gotabou no tokoro kyoushuku desu ga, naiyou o gokakunin itadakemasu deshou ka.",
        "translationId": "Mohon maaf di tengah kesibukan Anda, apakah Anda bersedia memeriksa isinya?",
        "chunks": [
            {"textKanji": "ご多忙のところ恐縮ですが、", "textKana": "ごたぼうのところきょうしゅくですが、", "role": "CONJUNCTIVE"},
            {"textKanji": "内容を", "textKana": "ないようを", "role": "OBJECT_NOUN"},
            {"textKanji": "ご確認いただけますでしょうか。", "textKana": "ごかくにんいただけますでしょうか。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mengabarkan bahwa versi revisi surat kontrak baru saja dikirimkan melalui email.",
        "sentenceJa": "{契約書|けいやくしょ}の{修正|しゅうせい}{版|ばん}を、{先|さき}ほどメールにてお{送|おく}りいたしました。",
        "sentenceKana": "けいやくしょのしゅうせいばんを、さきほどめーるにておくりいたしました。",
        "sentenceRomaji": "Keiyakusho no shuuseiban o, sakihodo meeru nite okuri itashimashita.",
        "translationId": "Versi revisi dari surat perjanjian kontrak, baru saja saya kirimkan lewat email.",
        "chunks": [
            {"textKanji": "契約書の修正版を、", "textKana": "けいやくしょのしゅうせいばんを、", "role": "OBJECT_NOUN"},
            {"textKanji": "先ほどメールにて", "textKana": "さきほどめーるにて", "role": "TIME_PLACE"},
            {"textKanji": "お送りいたしました。", "textKana": "おくりいたしました。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Menetapkan batas waktu balasan email hingga hari Selasa pekan depan.",
        "sentenceJa": "{来週|らいしゅう}の{火曜日|かようび}までに、ご{返信|へんしん}いただけますと{幸|さいわ}いです。",
        "sentenceKana": "らいしゅうのかようびまでに、ごへんしんいただけますとさいわいです。",
        "sentenceRomaji": "Raishuu no kayoubi made ni, gohenshin itadakemasu to saiwai desu.",
        "translationId": "Kami akan sangat berterima kasih jika Anda dapat memberikan balasan paling lambat Selasa depan.",
        "chunks": [
            {"textKanji": "来週の火曜日までに、", "textKana": "らいしゅうのかようびまでに、", "role": "TIME_PLACE"},
            {"textKanji": "ご返信いただけますと", "textKana": "ごへんしんいただけますと", "role": "CONJUNCTIVE"},
            {"textKanji": "幸いです。", "textKana": "さいわいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mengajukan tiga pilihan alternatif tanggal untuk jadwal pertemuan.",
        "sentenceJa": "お{打|う}ち{合|あ}わせの{日程|にってい}について、{候補|こうほ}{日|び}を{三|みっ}つご{提案|ていあん}いたします。",
        "sentenceKana": "おうちあわせのにっていについて、こうほびをみっつごていあんいたします。",
        "sentenceRomaji": "Ouchiawase no nittei ni tsuite, kouhobi o mittsu goteian itashimasu.",
        "translationId": "Mengenai tanggal pertemuan, kami ingin mengusulkan tiga alternatif pilihan hari.",
        "chunks": [
            {"textKanji": "お打ち合わせの日程について、", "textKana": "おうちあわせのにっていについて、", "role": "TOPIC_SUBJECT"},
            {"textKanji": "候補日を三つ", "textKana": "こうほびをみっつ", "role": "OBJECT_NOUN"},
            {"textKanji": "ご提案いたします。", "textKana": "ごていあんいたします。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mempersilakan klien bertanya jika ada rincian yang belum jelas pada surat penawaran harga.",
        "sentenceJa": "お{見積書|みつもりしょ}の{内容|ないよう}に、ご{不明|ふめい}な{点|てん}がございましたらお{知|し}らせください。",
        "sentenceKana": "おみつもりしょのないように、ごふめいなてんがございましたらおしらせください。",
        "sentenceRomaji": "Omitsumorisho no naiyou ni, gofumei na ten ga gozaimashitara oshirase kudasai.",
        "translationId": "Jika ada poin yang belum jelas pada isi surat penawaran harga, mohon jangan ragu untuk memberitahu kami.",
        "chunks": [
            {"textKanji": "お見積書の内容に、", "textKana": "おみつもりしょのないように、", "role": "TIME_PLACE"},
            {"textKanji": "ご不明な点がございましたら", "textKana": "ごふめいなてんがございましたら", "role": "CONJUNCTIVE"},
            {"textKanji": "お知らせください。", "textKana": "おしらせください。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mengabarkan bahwa kata sandi berkas lampiran akan dikirimkan menyusul di email terpisah.",
        "sentenceJa": "{添付|てんぷ}ファイルのパスワードは、{別|べつ}メールにてお{送|おく}りいたします。",
        "sentenceKana": "てんぷふぁいるのぱすわーどは、べつめーるにておくりいたします。",
        "sentenceRomaji": "Tempu fairu no pasuwaado wa, betsumeeru nite okuri itashimasu.",
        "translationId": "Kata sandi untuk berkas lampiran, akan kami kirimkan melalui email terpisah.",
        "chunks": [
            {"textKanji": "添付ファイルのパスワードは、", "textKana": "てんぷふぁいるのぱすわーどは、", "role": "TOPIC_SUBJECT"},
            {"textKanji": "別メールにて", "textKana": "べつめーるにて", "role": "TIME_PLACE"},
            {"textKanji": "お送りいたします。", "textKana": "おくりいたします。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Membagikan materi presentasi yang telah disesuaikan dengan masukan klien pada pertemuan sebelumnya.",
        "sentenceJa": "{先刻|せんこく}のご{要望|ようぼう}を{反映|はんえい}させた{資料|しりょう}を、{共有|きょうゆう}させていただきます。",
        "sentenceKana": "せんこくのごようぼうをはんえいさせたしりょうを、きょうゆうさせていただきます。",
        "sentenceRomaji": "Senkoku no goyoubou o han'ei saseta shiryou o, kyouyuu saseteitadakimasu.",
        "translationId": "Kami izin membagikan materi yang telah disesuaikan dengan permintaan Anda sebelumnya.",
        "chunks": [
            {"textKanji": "先刻のご要望を反映させた資料を、", "textKana": "せんこくのごようぼうをはんえいさせたしりょうを、", "role": "OBJECT_NOUN"},
            {"textKanji": "共有させて", "textKana": "きょうゆうさせて", "role": "TIME_PLACE"},
            {"textKanji": "いただきます。", "textKana": "いただきます。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Memohon maaf karena berulang kali mengirimkan permintaan konfirmasi kepada klien.",
        "sentenceJa": "{重|かさ}ねてのお{願|ねが}いとなり{恐縮|きょうしゅく}ですが、ご{確認|かくにん}のほどお{願|ねが}いします。",
        "sentenceKana": "かさねてのおねがいとなりきょうしゅくですが、ごかくにんのおねがいします。",
        "sentenceRomaji": "Kasanete no onegai to nari kyoushuku desu ga, gokakunin no onegaishimasu.",
        "translationId": "Mohon maaf karena berulang kali meminta bantuan, namun mohon untuk diperiksa kembali.",
        "chunks": [
            {"textKanji": "重ねてのお願いとなり", "textKana": "かさねてのおねがいとなり", "role": "CONJUNCTIVE"},
            {"textKanji": "恐縮ですが、", "textKana": "きょうしゅくですが、", "role": "CONJUNCTIVE"},
            {"textKanji": "ご確認のほどお願いします。", "textKana": "ごかくにんのおねがいします。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Menyampaikan ucapan terima kasih secara singkat terlebih dahulu melalui email.",
        "sentenceJa": "メールにて{大変|たいへん}{恐縮|きょうしゅく}ですが、{取|と}り{急|いそ}ぎお{礼|れい}{申|もう}し{上|あ}げます。",
        "sentenceKana": "めーるにてたいへんきょうしゅくですが、とりいそぎおれいもうしあげます。",
        "sentenceRomaji": "Meeru nite taihen kyoushuku desu ga, toriisogi orei moushiagemasu.",
        "translationId": "Meski melalui email terasa kurang sopan, izinkan saya menyampaikan terima kasih sesegera mungkin.",
        "chunks": [
            {"textKanji": "メールにて大変恐縮ですが、", "textKana": "めーるにてたいへんきょうしゅくですが、", "role": "CONJUNCTIVE"},
            {"textKanji": "取り急ぎ", "textKana": "とりいそぎ", "role": "TIME_PLACE"},
            {"textKanji": "お礼申し上げます。", "textKana": "おれいもうしあげます。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Memohon maaf sebesar-besarnya atas ketidaknyamanan karena perubahan mendadak jadwal rapat.",
        "sentenceJa": "{急|きゅう}な{日程|にってい}{変更|へんこう}により、ご{不便|ふべん}をおかけして{申|もう}し{訳|わけ}ございません。",
        "sentenceKana": "きゅうなにっていへんこうにより、ごふべんをおかけしてもうしわけございません。",
        "sentenceRomaji": "Kyuu na nitteihenkou ni yori, gofuben o okakeshite moushiwake gozaimasen.",
        "translationId": "Akibat perubahan jadwal yang mendadak, kami memohon maaf sebesar-besarnya atas ketidaknyamanan yang terjadi.",
        "chunks": [
            {"textKanji": "急な日程変更により、", "textKana": "きゅうなにっていへんこうにより、", "role": "CONJUNCTIVE"},
            {"textKanji": "ご不便をおかけして", "textKana": "ごふべんをおかけして", "role": "TIME_PLACE"},
            {"textKanji": "申し訳ございません。", "textKana": "もうしわけございません。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Menegaskan komitmen bahwa proses pekerjaan akan dituntaskan tepat sebelum tenggat waktu pengiriman.",
        "sentenceJa": "ご{指定|してい}いただいた{期日|きじつ}までに、{必|かなら}ず{納品|のうひん}できるよう{進|すす}めてまいります。",
        "sentenceKana": "ごしていいただいたきじつまでに、かならずのうひんできるようすすめてまいります。",
        "sentenceRomaji": "Goshitei itadaita kijitsu made ni, kanarazu nouhin dekiru you susumete mairimasu.",
        "translationId": "Paling lambat pada tenggat waktu yang Anda tentukan, kami akan memproses agar pengiriman pasti terselesaikan.",
        "chunks": [
            {"textKanji": "ご指定いただいた期日までに、", "textKana": "ごしていいただいたきじつまでに、", "role": "TIME_PLACE"},
            {"textKanji": "必ず納品できるよう", "textKana": "かならずのうひんできるよう", "role": "TIME_PLACE"},
            {"textKanji": "進めてまいります。", "textKana": "すすめてまいります。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Menjelaskan bahwa poin revisi telah ditandai dengan tulisan tinta merah di dokumen terlampir.",
        "sentenceJa": "{変更|へんこう}{箇所|かしょ}の{詳細|しょうさい}は、{添付|てんぷ}ファイルに{赤字|あかじ}で{記載|きさい}しております。",
        "sentenceKana": "へんこうかしょのしょうさいは、てんぷふぁいるにあかじできさいしております。",
        "sentenceRomaji": "Henkou kasho no shousai wa, tempu fairu ni akaji de kisai shiteorimasu.",
        "translationId": "Rincian bagian yang diubah telah kami cantumkan dengan tulisan merah pada berkas terlampir.",
        "chunks": [
            {"textKanji": "変更箇所の詳細は、", "textKana": "へんこうかしょのしょうさいは、", "role": "TOPIC_SUBJECT"},
            {"textKanji": "添付ファイルに赤字で", "textKana": "てんぷふぁいるにあかじで", "role": "TIME_PLACE"},
            {"textKanji": "記載しております。", "textKana": "きさいしております。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Memohon kemakluman dan permaafan atas kerepotan kerja yang ditimbulkan pada pihak mitra.",
        "sentenceJa": "お{手数|てすう}をおかけいたしますが、{何卒|なにとぞ}ご{容赦|ようしゃ}のほどお{願|ねが}いします。",
        "sentenceKana": "おてすうをおかけいたしますが、なにとぞごようしゃのほどおねがいします。",
        "sentenceRomaji": "Otesuu o okake itashimasu ga, nanitozo goyousha no hodo onegaishimasu.",
        "translationId": "Meski telah merepotkan Anda, kami sangat memohon kemakluman dan permaafan sebesar-besarnya.",
        "chunks": [
            {"textKanji": "お手数をおかけいたしますが、", "textKana": "おてすうをおかけいたしますが、", "role": "CONJUNCTIVE"},
            {"textKanji": "何卒", "textKana": "なにとぞ", "role": "TIME_PLACE"},
            {"textKanji": "ご容赦のほどお願いします。", "textKana": "ごようしゃのほどおねがいします。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Menutup email bisnis dengan harapan kerja sama yang langgeng dan berkesinambungan.",
        "sentenceJa": "{今後|こんご}とも{変|か}わらぬお{引|ひ}き{立|た}てを、{賜|たまわ}りますようお{願|ねが}い{申|もう}し{上|あ}げます。",
        "sentenceKana": "こんごともかわらぬおひきたてを、たまわりますようおねがいもうしあげます。",
        "sentenceRomaji": "Kongo tomo kawaranu ohikitate o, tamawarimasu you onegai moushiagemasu.",
        "translationId": "Untuk ke depannya pun, kami memohon kiranya Anda berkenan terus memberikan dukungan dan bimbingan kepada kami.",
        "chunks": [
            {"textKanji": "今後とも変わらぬお引き立てを、", "textKana": "こんごともかわらぬおひきたてを、", "role": "OBJECT_NOUN"},
            {"textKanji": "賜りますよう", "textKana": "たまわりますよう", "role": "CONJUNCTIVE"},
            {"textKanji": "お願い申し上げます。", "textKana": "おねがいもうしあげます。", "role": "PREDICATE_VERB"}
        ]
    }
]
