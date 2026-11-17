# -*- coding: utf-8 -*-
"""
Items 33 - 64 untuk BUSINESS CONVO (jlptLevel = 20, grammarId = g_biz_01)
"""

BIZ_ITEMS_33_64 = [
    # 33 - 48: Pelaporan (Hou-Ren-So), Konsultasi & Pengajuan Izin
    {
        "situation": "Situasi: Melaporkan perkembangan proyek baru kepada atasan di divisi.",
        "sentenceJa": "{新規|しんき}{案件|あんけん}の{進捗|しんちょく}について、ご{報告|ほうこく}{申|もう}し{上|あ}げます。",
        "sentenceKana": "しんきあんけんのしんちょくについて、ごほうこくもうしあげます。",
        "sentenceRomaji": "Shinki anken no shinchoku ni tsuite, gohoukoku moushiagemasu.",
        "translationId": "Mengenai kemajuan proyek baru, izinkan saya menyampaikan laporannya.",
        "chunks": [
            {"textKanji": "新規案件の進捗について、", "textKana": "しんきあんけんのしんちょくについて、", "role": "TOPIC_SUBJECT"},
            {"textKanji": "ご報告", "textKana": "ごほうこく", "role": "TIME_PLACE"},
            {"textKanji": "申し上げます。", "textKana": "もうしあげます。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Meminta izin kepada manajer divisi untuk meluangkan sedikit waktu guna berdiskusi.",
        "sentenceJa": "{部長|ぶちょう}、ただいま{少|すこ}しだけお{時間|じかん}をいただいてもよろしいでしょうか？",
        "sentenceKana": "ぶちょう、ただいますこしだけおじかんをいただいてもよろしいでしょうか？",
        "sentenceRomaji": "Buchou, tadaima sukoshi dake ojikan o itadaitemo yoroshii deshou ka ？",
        "translationId": "Bapak Manajer, apakah saat ini saya boleh meminta sedikit waktu luang Bapak?",
        "chunks": [
            {"textKanji": "部長、", "textKana": "ぶちょう、", "role": "TOPIC_SUBJECT"},
            {"textKanji": "ただいま少しだけ", "textKana": "ただいますこしだけ", "role": "TIME_PLACE"},
            {"textKanji": "お時間をいただいても", "textKana": "おじかんをいただいても", "role": "OBJECT_NOUN"},
            {"textKanji": "よろしいでしょうか？", "textKana": "よろしいでしょうか？", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mengajukan konsultasi satu poin penting perihal rencana anggaran periode berikutnya.",
        "sentenceJa": "{来期|らいき}の{予算|よさん}{案|あん}について、{一点|いってん}ご{相談|そうだん}させていただけますでしょうか。",
        "sentenceKana": "らいきのよさんあんについて、いってんごそうだんさせていただけますでしょうか。",
        "sentenceRomaji": "Raiki no yosan'an ni tsuite, itten gosoudan saseteitadakemasu deshou ka.",
        "translationId": "Mengenai rancangan anggaran periode berikutnya, bolehkah saya mengonsultasikan satu hal?",
        "chunks": [
            {"textKanji": "来期の予算案について、", "textKana": "らいきのよさんあんについて、", "role": "TOPIC_SUBJECT"},
            {"textKanji": "一点ご相談させて", "textKana": "いってんごそうだんさせて", "role": "TIME_PLACE"},
            {"textKanji": "いただけますでしょうか。", "textKana": "いただけますでしょうか。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Memberitahukan bahwa notula rapat kemarin sudah diarsipkan di folder bersama kantor.",
        "sentenceJa": "{昨日|きのう}の{会議|かいぎ}の{議事録|ぎじろく}を、{共有|きょうゆう}フォルダに{保存|ほぞん}いたしました。",
        "sentenceKana": "きのうのかいぎのぎじろくを、きょうゆうふぉるだにほぞんいたしました。",
        "sentenceRomaji": "Kinou no kaigi no gijiroku o, kyouyuu foruda ni hozon itashimashita.",
        "translationId": "Notula hasil rapat kemarin telah saya simpan di dalam folder bersama.",
        "chunks": [
            {"textKanji": "昨日の会議の議事録を、", "textKana": "きのうのかいぎのぎじろくを、", "role": "OBJECT_NOUN"},
            {"textKanji": "共有フォルダに", "textKana": "きょうゆうふぉるだに", "role": "TIME_PLACE"},
            {"textKanji": "保存いたしました。", "textKana": "ほぞんいたしました。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mengajukan cuti sakit hari ini kepada atasan karena kondisi badan tiba-tiba menurun drastis.",
        "sentenceJa": "{体調|たいちょう}を{崩|くず}してしまいましたため、{本日|ほんじつ}は{有給|ゆうきゅう}{休暇|きゅうか}をいただきたく{存|ぞん}じます。",
        "sentenceKana": "たいちょうをくずしてしまいましたため、ほんじつはゆうきゅうきゅうかをいただきたくぞんじます。",
        "sentenceRomaji": "Taichou o kuzushiteshimaimashita tame, honjitsu wa yuukyuu kyuuka o itadakitaku zonjimasu.",
        "translationId": "Dikarenakan kondisi fisik saya menurun, pada hari ini saya bermaksud mengajukan cuti berbayar.",
        "chunks": [
            {"textKanji": "体調を崩してしまいましたため、", "textKana": "たいちょうをくずしてしまいましたため、", "role": "CONJUNCTIVE"},
            {"textKanji": "本日は有給休暇を", "textKana": "ほんじつはゆうきゅうきゅうかを", "role": "OBJECT_NOUN"},
            {"textKanji": "いただきたく存じます。", "textKana": "いただきたくぞんじます。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Berjanji akan segera menyelidiki penyebab dan solusi gangguan kendala server sistem.",
        "sentenceJa": "システムの{不具合|ふぐあい}につきまして、{原因|げんいん}と{対策|たいさく}を{早急|さっきゅう}に{調査|ちょうさ}いたします。",
        "sentenceKana": "しすてむのふぐあいにつきまして、げんいんとたいさくをさっきゅうにちょうさいたします。",
        "sentenceRomaji": "Shisutemu no fuguai ni tsukimashite, gen'in to taisaku o sakkyuu ni chousa itashimasu.",
        "translationId": "Mengenai kendala malafungsi pada sistem, kami akan segera menyelidiki penyebab beserta langkah solusinya.",
        "chunks": [
            {"textKanji": "システムの不具合につきまして、", "textKana": "しすてむのふぐあいにつきまして、", "role": "TOPIC_SUBJECT"},
            {"textKanji": "原因と対策を早急に", "textKana": "げんいんとたいさくをさっきゅうに", "role": "OBJECT_NOUN"},
            {"textKanji": "調査いたします。", "textKana": "ちょうさいたします。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Melaporkan bahwa jadwal perlu disusun ulang akibat perubahan spesifikasi mendadak dari klien.",
        "sentenceJa": "{仕様|しよう}{変更|へんこう}により、スケジュールの{再調整|さいちょうせい}が{必要|ひつよう}となりました。",
        "sentenceKana": "しようへんこうにより、すけじゅーるのさいちょうせいがひつようとなりました。",
        "sentenceRomaji": "Shiyouhenkou ni yori, sukejuuru no saichousei ga hitsuyou to narimashita.",
        "translationId": "Akibat perubahan spesifikasi, penyesuaian ulang jadwal menjadi perlu dilakukan.",
        "chunks": [
            {"textKanji": "仕様変更により、", "textKana": "しようへんこうにより、", "role": "CONJUNCTIVE"},
            {"textKanji": "スケジュールの再調整が", "textKana": "すけじゅーるのさいちょうせいが", "role": "TOPIC_SUBJECT"},
            {"textKanji": "必要となりました。", "textKana": "ひつようとなりました。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Menanyakan kepada rekan kerja siapa pihak pemegang wewenang keputusan akhir proyek ini.",
        "sentenceJa": "この{案件|あんけん}の{最終|さいしゅう}{決定|けってい}は、どなたにお{伺|うかが}いすればよろしいでしょうか？",
        "sentenceKana": "このあんけんのさいしゅうけっていは、どなたにおうかがいすればよろしいでしょうか？",
        "sentenceRomaji": "Kono anken no saishuu kettei wa, donata ni oukagai sureba yoroshii deshou ka ？",
        "translationId": "Mengenai keputusan final proyek ini, kepada siapakah sebaiknya saya meminta arahan?",
        "chunks": [
            {"textKanji": "この案件の最終決定は、", "textKana": "このあんけんのさいしゅうけっていは、", "role": "TOPIC_SUBJECT"},
            {"textKanji": "どなたにお伺いすれば", "textKana": "どなたにおうかがいすれば", "role": "TIME_PLACE"},
            {"textKanji": "よろしいでしょうか？", "textKana": "よろしいでしょうか？", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Memberitahukan bahwa ada berkas formulir permohonan yang perlu diverifikasi oleh kepala bagian.",
        "sentenceJa": "{部長|ぶちょう}にご{確認|かくにん}いただきたい{申請書|しんせいしょ}が、{手元|てもと}にございます。",
        "sentenceKana": "ぶちょうにごかくにんいただきたいしんせいしょが、てもとにございます。",
        "sentenceRomaji": "Buchou ni gokakunin itadakitai shinseisho ga, temoto ni gozaimasu.",
        "translationId": "Ada formulir permohonan yang ingin kami mintakan pemeriksaan Bapak Manajer di tangan saya.",
        "chunks": [
            {"textKanji": "部長にご確認いただきたい", "textKana": "ぶちょうにごかくにんいただきたい", "role": "TOPIC_SUBJECT"},
            {"textKanji": "申請書が、手元に", "textKana": "しんせいしょが、てもとに", "role": "TIME_PLACE"},
            {"textKanji": "ございます。", "textKana": "ございます。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Menawarkan bantuan untuk mencetak materi presentasi yang akan digunakan siang nanti.",
        "sentenceJa": "{午後|ごご}からの{資料|しりょう}の{印刷|いんさつ}を、お手伝いさせていただきましょうか？",
        "sentenceKana": "ごごからのしりょうのいんさつを、おてつだいさせていただきましょうか？",
        "sentenceRomaji": "Gogo kara no shiryou no insatsu o, otetsudai saseteitadakimashou ka ？",
        "translationId": "Untuk pencetakan dokumen presentasi siang nanti, apakah boleh saya bantu?",
        "chunks": [
            {"textKanji": "午後からの資料の印刷を、", "textKana": "ごごからのしりょうのいんさつを、", "role": "OBJECT_NOUN"},
            {"textKanji": "お手伝いさせて", "textKana": "おてつだいさせて", "role": "TIME_PLACE"},
            {"textKanji": "いただきましょうか？", "textKana": "いただきましょうか？", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mengumumkan waktu dan lokasi ruang rapat untuk pertemuan rutin esok hari.",
        "sentenceJa": "{明日|あす}の{定例|ていれい}ミーティングは、{午前|ごぜん}{十時|じゅうじ}から{第二|だいに}{会議室|かいぎしつ}にて{開催|かいさい}いたします。",
        "sentenceKana": "あすのていれいみーてぃんぐは、ごぜんじゅうじからだいにかいぎしつにてかいさいいたします。",
        "sentenceRomaji": "Asu no teirei miitingu wa, gozen juuji kara daini kaigishitsu nite kaisai itashimasu.",
        "translationId": "Rapat rutin besok akan diselenggarakan di Ruang Rapat 2 mulai pukul sepuluh pagi.",
        "chunks": [
            {"textKanji": "明日の定例ミーティングは、", "textKana": "あすのていれいみーてぃんぐは、", "role": "TOPIC_SUBJECT"},
            {"textKanji": "午前十時から第二会議室にて", "textKana": "ごぜんじゅうじからだいにかいぎしつにて", "role": "TIME_PLACE"},
            {"textKanji": "開催いたします。", "textKana": "かいさいいたします。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mempersilakan rekan kerja membaca rangkuman berkas serah terima tugas pekerjaan.",
        "sentenceJa": "{業務|ぎょうむ}の{引|ひ}き{継|つ}ぎ{資料|しりょう}を、まとめましたのでご{一読|いちどく}ください。",
        "sentenceKana": "ぎょうむのひきつぎしりょうを、まとめましたのでごいちどくください。",
        "sentenceRomaji": "Gyoumu no hikitsugi shiryou o, matamemashita node goichidoku kudasai.",
        "translationId": "Karena berkas serah terima tugas pekerjaan telah saya rangkum, mohon untuk dibaca sekilas.",
        "chunks": [
            {"textKanji": "業務の引き継ぎ資料を、", "textKana": "ぎょうむのひきつぎしりょうを、", "role": "OBJECT_NOUN"},
            {"textKanji": "まとめましたので", "textKana": "まとめましたので", "role": "CONJUNCTIVE"},
            {"textKanji": "ご一読ください。", "textKana": "ごいちどくください。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Meminta rekan kerja atau atasan mengoreksi tanpa sungkan jika pemahaman kita ada kekeliruan.",
        "sentenceJa": "{私|わたし}の{認識|にんしき}に{誤|あやま}りがございましたら、ご{指摘|してき}いただけますと{幸|さいわ}いです。",
        "sentenceKana": "わたしのにんしきにあやまりがございましたら、ごしてきいただけますとさいわいです。",
        "sentenceRomaji": "Watashi no ninshiki ni ayamari ga gozaimashitara, goshiteki itadakemasu to saiwai desu.",
        "translationId": "Apabila terdapat kekeliruan dalam pemahaman saya, kami sangat berterima kasih jika Anda berkenan menegurnya.",
        "chunks": [
            {"textKanji": "私の認識に誤りがございましたら、", "textKana": "わたしのにんしきにあやまりがございましたら、", "role": "CONJUNCTIVE"},
            {"textKanji": "ご指摘いただけますと", "textKana": "ごしてきいただけますと", "role": "TIME_PLACE"},
            {"textKanji": "幸いです。", "textKana": "さいわいです。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Berencana mengagendakan sesi dengar pendapat untuk meminta masukan dari pakar eksternal.",
        "sentenceJa": "{専門家|せんもんか}の{意見|いけん}を{仰|あお}ぐため、ヒアリングの{機会|きかい}を{設|もう}けたいと{思|おも}います。",
        "sentenceKana": "せんもんかのいけんをあおぐため、ひありんぐのきかいをもうけたいとおもいます。",
        "sentenceRomaji": "Semmonka no iken o aogu tame, hiaringu no kikai o mouketai to omoimasu.",
        "translationId": "Guna memohon pendapat dari tenaga ahli pakar, kami bermaksud mengadakan kesempatan wawancara masukan.",
        "chunks": [
            {"textKanji": "専門家の意見を仰ぐため、", "textKana": "せんもんかのいけんをあおぐため、", "role": "CONJUNCTIVE"},
            {"textKanji": "ヒアリングの機会を", "textKana": "ひありんぐのきかいを", "role": "OBJECT_NOUN"},
            {"textKanji": "設けたいと思います。", "textKana": "もうけたいとおもいます。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Berjanji merevisi draf desain secara sigap berlandaskan masukan dari klien.",
        "sentenceJa": "いただいたご{意見|いけん}を{踏|ふ}まえ、デザイン{案|あん}を{早急|さっきゅう}に{修正|しゅうせい}いたします。",
        "sentenceKana": "いただいたごいけんをふまえ、でざいんあんをさっきゅうにしゅうせいいいたします。", # check
        "sentenceKana": "いただいたごいけんをふまえ、でざいんあんをさっきゅうにしゅうせいいたします。",
        "sentenceRomaji": "Itadaita goiken o fumae, dezain'an o sakkyuu ni shuusei itashimasu.",
        "translationId": "Berdasarkan masukan pendapat yang telah diberikan, kami akan segera merevisi draf desain tersebut.",
        "chunks": [
            {"textKanji": "いただいたご意見を踏まえ、", "textKana": "いただいたごいけんをふまえ、", "role": "CONJUNCTIVE"},
            {"textKanji": "デザイン案を早急に", "textKana": "でざいんあんをさっきゅうに", "role": "OBJECT_NOUN"},
            {"textKanji": "修正いたします。", "textKana": "しゅうせいいたします。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Menjanjikan bahwa laporan akhir perkara ini akan diserahkan sebelum petang esok hari.",
        "sentenceJa": "{本件|ほんけん}の{最終|さいしゅう}{報告書|ほうこくしょ}は、{明日|あす}の{夕方|ゆうがた}までに{提出|ていしゅつ}いたします。",
        "sentenceKana": "ほんけんのさいしゅうほうこくしょは、あすのゆうがたまでにていしゅついたします。",
        "sentenceRomaji": "Honken no saishuu houkokusho wa, asu no yuugata made ni teishutsu itashimasu.",
        "translationId": "Mengenai laporan akhir perkara ini, akan kami serahkan paling lambat besok petang.",
        "chunks": [
            {"textKanji": "本件の最終報告書は、", "textKana": "ほんけんのさいしゅうほうこくしょは、", "role": "TOPIC_SUBJECT"},
            {"textKanji": "明日の夕方までに", "textKana": "あすのゆうがたまでに", "role": "TIME_PLACE"},
            {"textKanji": "提出いたします。", "textKana": "ていしゅついたします。", "role": "PREDICATE_VERB"}
        ]
    },

    # 49 - 64: Permintaan Maaf, Negosiasi, Jamuan & Etika Klien
    {
        "situation": "Situasi: Memohon maaf sedalam-dalamnya atas kekeliruan fatal dari pihak internal perusahaan.",
        "sentenceJa": "{当方|とうほう}の{手違|てちが}いにより、ご{迷惑|めいわく}をおかけしたことを{深|ふか}くお{詫|わ}び{申|もう}し{上|あ}げます。",
        "sentenceKana": "とうほうのてちがいにより、ごめいわくをおかけしたことをふかくおわびもうしあげます。",
        "sentenceRomaji": "Touhou no techigai ni yori, gomeiwaku o okakeshita koto o fukaku owabi moushiagemasu.",
        "translationId": "Akibat kekeliruan dari pihak kami, kami memohon maaf yang sebesar-besarnya atas segala kesulitan yang ditimbulkan.",
        "chunks": [
            {"textKanji": "当方の手違いにより、", "textKana": "とうほうのてちがいにより、", "role": "CONJUNCTIVE"},
            {"textKanji": "ご迷惑をおかけしたことを", "textKana": "ごめいわくをおかけしたことを", "role": "OBJECT_NOUN"},
            {"textKanji": "深くお詫び申し上げます。", "textKana": "ふかくおわびもうしあげます。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Berkomitmen memperketat sistem verifikasi internal agar kelalaian serupa tidak terulang kembali.",
        "sentenceJa": "{再発|さいはつ}{防止|ぼうし}のため、{社内|しゃない}の{確認|かくにん}{体制|たいせい}を{徹底|てってい}いたします。",
        "sentenceKana": "さいはつぼうしのため、しゃないのかくにんたいせいをてっていいたします。",
        "sentenceRomaji": "Saihatsuboushi no tame, shanai no kakunin taisei o tettei itashimasu.",
        "translationId": "Demi mencegah terulangnya kejadian serupa, kami akan memperketat dan menegakkan sistem verifikasi di internal perusahaan.",
        "chunks": [
            {"textKanji": "再発防止のため、", "textKana": "さいはつぼうしのため、", "role": "CONJUNCTIVE"},
            {"textKanji": "社内の確認体制を", "textKana": "しゃないのかくにんたいせいを", "role": "OBJECT_NOUN"},
            {"textKanji": "徹底いたします。", "textKana": "てっていいたします。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Memohon kemurahan hati klien untuk memahami dan bekerja sama di tengah keterbatasan perusahaan.",
        "sentenceJa": "こちらの{都合|つごう}で{恐縮|きょうしゅく}ですが、ご{理解|りかい}とご{協力|きょうりょく}をお{願|ねが}いいたします。",
        "sentenceKana": "こちらのつごうできょうしゅくですが、ごりかいとごきょうりょくをおねがいいたします。",
        "sentenceRomaji": "Kochira no tsugou de kyoushuku desu ga, gorikai to gokyouryoku o onegai itashimasu.",
        "translationId": "Mohon maaf atas alasan kenyamanan pihak kami, namun kami sangat memohon pengertian dan kerja samanya.",
        "chunks": [
            {"textKanji": "こちらの都合で恐縮ですが、", "textKana": "こちらのつごうできょうしゅくですが、", "role": "CONJUNCTIVE"},
            {"textKanji": "ご理解とご協力を", "textKana": "ごりかいとごきょうりょくを", "role": "OBJECT_NOUN"},
            {"textKanji": "お願いいたします。", "textKana": "おねがいいたします。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mengungkapkan rasa syukur mendalam apabila mitra berkenan mempertimbangkan proposal secara positif.",
        "sentenceJa": "{前向|まえむ}きにご{検討|けんとう}いただけますと、{大変|たいへん}ありがたく{存|ぞん}じます。",
        "sentenceKana": "まえむきにごけんとういただけますと、たいへんありがたくぞんじます。",
        "sentenceRomaji": "Maemuki ni gokentou itadakemasu to, taihen arigataku zonjimasu.",
        "translationId": "Apabila Anda berkenan mempertimbangkannya secara positif, kami akan merasa sangat berterima kasih.",
        "chunks": [
            {"textKanji": "前向きにご検討いただけますと、", "textKana": "まえむきにごけんとういただけますと、", "role": "CONJUNCTIVE"},
            {"textKanji": "大変", "textKana": "たいへん", "role": "TIME_PLACE"},
            {"textKanji": "ありがたく存じます。", "textKana": "ありがたくぞんじます。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mengucapkan terima kasih atas kesediaan mitra datang berkunjung dari tempat yang jauh.",
        "sentenceJa": "{遠方|えんぽう}よりご{足労|そくろう}いただき、{誠|まこと}にありがとうございました。",
        "sentenceKana": "えんぽうよりごそくろういただき、まことにありがとうございました。",
        "sentenceRomaji": "Empou yori gosokurou itadaki, makoto ni arigatou gozaimashita.",
        "translationId": "Terima kasih yang sebesar-besarnya Anda telah berkenan repot-repot menempuh perjalanan jauh ke tempat kami.",
        "chunks": [
            {"textKanji": "遠方より", "textKana": "えんぽうより", "role": "TIME_PLACE"},
            {"textKanji": "ご足労いただき、", "textKana": "ごそくろういただき、", "role": "CONJUNCTIVE"},
            {"textKanji": "誠にありがとうございました。", "textKana": "まことにありがとうございました。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Menawarkan minuman teh pengganti karena teh tamu di meja sudah mendingin.",
        "sentenceJa": "{冷|さ}めてしまいましたので、お{茶|ちゃ}のおかわりをお{持|も}ちいたしましょうか？",
        "sentenceKana": "さめてしまいましたので、おちゃのおかわりをおもちいたしましょうか？",
        "sentenceRomaji": "Sameteshimaimashita node, ocha no okawari o omochi itashimashou ka ？",
        "translationId": "Karena sudah menjadi dingin, apakah berkenan saya bawakan pengganti teh yang baru?",
        "chunks": [
            {"textKanji": "冷めてしまいましたので、", "textKana": "さめてしまいましたので、", "role": "CONJUNCTIVE"},
            {"textKanji": "お茶のおかわりを", "textKana": "おちゃのおかわりを", "role": "OBJECT_NOUN"},
            {"textKanji": "お持ちいたしましょうか？", "textKana": "おもちいたしましょうか？", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Menyatakan akan mengantar tamu kehormatan sampai ke depan lorong lift kantor.",
        "sentenceJa": "エレベーターホールまで、{私|わたくし}がお{見送|みおく}りさせていただきます。",
        "sentenceKana": "えれべーたーほーるまで、わたくしがおみおくりさせていただきます。",
        "sentenceRomaji": "Erebeetaahooru made, watakushi ga omiokuri saseteitadakimasu.",
        "translationId": "Sampai ke area lorong lobi lift, izinkan saya yang mengantarkan kepulangan Anda.",
        "chunks": [
            {"textKanji": "エレベーターホールまで、", "textKana": "えれべーたーほーるまで、", "role": "TIME_PLACE"},
            {"textKanji": "私がお見送り", "textKana": "わたくしがおみおくり", "role": "TOPIC_SUBJECT"},
            {"textKanji": "させていただきます。", "textKana": "させていただきます。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mengingatkan tamu agar berhati-hati melangkah pulang karena hujan di luar semakin deras.",
        "sentenceJa": "{雨脚|あまあし}が{強|つよ}くなってまいりましたので、どうぞお{気|き}をつけてお{帰|かえ}りください。",
        "sentenceKana": "あまあしがつよくなってまいりましたので、どうぞおきをつけておかえりください。",
        "sentenceRomaji": "Amaashi ga tsuyoku nattemairimashita node, douzo okio tsukete okaeri kudasai.",
        "translationId": "Karena curah hujan semakin lebat, silakan berhati-hati dalam perjalanan pulang Anda.",
        "chunks": [
            {"textKanji": "雨脚が強くなってまいりましたので、", "textKana": "あまあしがつよくなってまいりましたので、", "role": "CONJUNCTIVE"},
            {"textKanji": "どうぞお気をつけて", "textKana": "どうぞおきをつけて", "role": "TIME_PLACE"},
            {"textKanji": "お帰りください。", "textKana": "おかえりください。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Menolak tawaran kerja sama dengan amat halus dan penuh rasa hormat penyesalan.",
        "sentenceJa": "{誠|まこと}に{心苦|こころぐる}しい{限|かぎ}りですが、{今回|こんかい}は見{送|おく}らせていただきます。",
        "sentenceKana": "まことにこころぐるしいかぎりですが、こんかいはみおくらせていただきます。",
        "sentenceRomaji": "Makoto ni kokorogurushii kagiri desu ga, konkai wa miokuraseteitadakimasu.",
        "translationId": "Sungguh ini sangat memberatkan hati kami, namun untuk kesempatan kali ini dengan berat hati kami izin melewatkannya.",
        "chunks": [
            {"textKanji": "誠に心苦しい限りですが、", "textKana": "まことにこころぐるしいかぎりですが、", "role": "CONJUNCTIVE"},
            {"textKanji": "今回は", "textKana": "こんかいは", "role": "TIME_PLACE"},
            {"textKanji": "見送らせていただきます。", "textKana": "みおくらせていただきます。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Membawa pulang poin persyaratan yang diajukan untuk dirapatkan secara positif di internal perusahaan.",
        "sentenceJa": "ご{提示|ていじ}いただいた{条件|じょうけん}は、{社内|しゃない}に{持|も}ち{帰|かえ}って{協議|きょうぎ}いたします。",
        "sentenceKana": "ごていじいただいたじょうけんは、しゃないにもちかえってきょうぎいたします。",
        "sentenceRomaji": "Goteiji itadaita jouken wa, shanai ni mochikaette kyougi itashimasu.",
        "translationId": "Kondisi persyaratan yang telah Anda ajukan, akan kami bawa kembali ke internal kantor untuk dimusyawarahkan.",
        "chunks": [
            {"textKanji": "ご提示いただいた条件は、", "textKana": "ごていじいただいたじょうけんは、", "role": "TOPIC_SUBJECT"},
            {"textKanji": "社内に持ち帰って", "textKana": "しゃないにもちかえって", "role": "TIME_PLACE"},
            {"textKanji": "協議いたします。", "textKana": "きょうぎいたします。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mengabarkan bahwa proses telaah hukum bersama tim penasihat hukum sedang berlangsung.",
        "sentenceJa": "{契約|けいやく}の{締結|ていけつ}に{向|む}けて、リーガルチェックを{進|すす}めております。",
        "sentenceKana": "けいやくのていけつにむけて、りーがるちぇっくをすすめております。",
        "sentenceRomaji": "Keiyaku no teiketsu ni mukete, riigaruchekku o susumeteorimasu.",
        "translationId": "Menjelang penandatanganan kesepakatan kontrak, kami sedang menjalankan telaah hukum (legal check).",
        "chunks": [
            {"textKanji": "契約の締結に向けて、", "textKana": "けいやくのていけつにむけて、", "role": "TIME_PLACE"},
            {"textKanji": "リーガルチェックを", "textKana": "りーがるちぇっくを", "role": "OBJECT_NOUN"},
            {"textKanji": "進めております。", "textKana": "すすめております。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Berkomitmen memanfaatkan masukan berharga dari klien demi penyempurnaan layanan di masa depan.",
        "sentenceJa": "いただいた{貴重|きちょう}なご{意見|いけん}は、サービスの{改善|かいぜん}に{活|い}かしてまいります。",
        "sentenceKana": "いただいたきちょうなごいけんは、さーびすのかいぜんにいかしてまいります。",
        "sentenceRomaji": "Itadaita kichou na goiken wa, saabisu no kaizen ni ikashitemairimasu.",
        "translationId": "Pendapat berharga yang telah kami terima, pasti akan kami manfaatkan untuk perbaikan mutu layanan kami.",
        "chunks": [
            {"textKanji": "いただいた貴重なご意見は、", "textKana": "いただいたきちょうなごいけんは、", "role": "TOPIC_SUBJECT"},
            {"textKanji": "サービスの改善に", "textKana": "さーびすのかいぜんに", "role": "TIME_PLACE"},
            {"textKanji": "活かしてまいります。", "textKana": "いかしてまいります。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mengucapkan terima kasih mendalam atas tercapainya target penjualan tahun fiskal ini bersama tim.",
        "sentenceJa": "{今年度|こんねんど}の{目標|もくひょう}を{達成|たっせい}でき、{心|こころ}より{感謝|かんしゃ}{申|もう}し{上|あ}げます。",
        "sentenceKana": "こんねんどのもくひょうをたっせいでき、こころよりかんしゃもうしあげます。",
        "sentenceRomaji": "Konnendo no mokuhyou o tassei deki, kokoro yori kansha moushiagemasu.",
        "translationId": "Berkat berhasil tercapainya target kerja tahun buku ini, dari lubuk hati terdalam kami menyampaikan rasa terima kasih.",
        "chunks": [
            {"textKanji": "今年度の目標を達成でき、", "textKana": "こんねんどのもくひょうをたっせいでき、", "role": "CONJUNCTIVE"},
            {"textKanji": "心より感謝", "textKana": "こころよりかんしゃ", "role": "TIME_PLACE"},
            {"textKanji": "申し上げます。", "textKana": "もうしあげます。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Memberitahukan bahwa perusahaan akan mengambil libur musim panas pada hari Senin pekan depan.",
        "sentenceJa": "{勝手|かって}ながら、{弊社|へいしゃ}は{来週|らいしゅう}{月曜日|げつようび}を{夏季|かき}{休業|きゅうぎょう}といたします。",
        "sentenceKana": "かってながら、へいしゃはらいしゅうげつようびをかききゅうぎょうといたします。",
        "sentenceRomaji": "Katte nagara, heisha wa raishuu getsuyoubi o kaki kyuugyou to itashimasu.",
        "translationId": "Mohon maaf atas ketidaknyamanannya, kantor kami akan menetapkan hari Senin depan sebagai libur musim panas.",
        "chunks": [
            {"textKanji": "勝手ながら、", "textKana": "かってながら、", "role": "CONJUNCTIVE"},
            {"textKanji": "弊社は来週月曜日を", "textKana": "へいしゃはらいしゅうげつようびを", "role": "TOPIC_SUBJECT"},
            {"textKanji": "夏季休業といたします。", "textKana": "かききゅうぎょうといたします。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Mengungkapkan rasa terima kasih mendalam atas dukungan dan naungan selama bertahun-tahun.",
        "sentenceJa": "{長年|ながねん}にわたるご{愛顧|あいこ}に、{深|ふか}く{感謝|かんしゃ}の{意|い}を{表|ひょう}します。",
        "sentenceKana": "ながねんにわたるごあいこに、ふかくかんしゃのいをひょうします。",
        "sentenceRomaji": "Naganen ni wataru goaiko ni, fukaku kansha no i o hyoushimasu.",
        "translationId": "Atas naungan dan dukungan setia Anda selama bertahun-tahun, kami menyampaikan rasa terima kasih yang mendalam.",
        "chunks": [
            {"textKanji": "長年にわたるご愛顧に、", "textKana": "ながねんにわたるごあいこに、", "role": "TIME_PLACE"},
            {"textKanji": "深く感謝の意を", "textKana": "ふかくかんしゃのいを", "role": "OBJECT_NOUN"},
            {"textKanji": "表します。", "textKana": "ひょうします。", "role": "PREDICATE_VERB"}
        ]
    },
    {
        "situation": "Situasi: Memohon bimbingan dan arahan secara berkelanjutan di masa-masa mendatang.",
        "sentenceJa": "{引|ひ}き{続|つづ}きご{指導|しどう}ご{鞭撻|べんたつ}のほど、よろしくお{願|ねが}い{申|もう}し{上|あ}げます。",
        "sentenceKana": "ひきつづきごしどうごべんたつのほど、よろしくおねがいもうしあげます。",
        "sentenceRomaji": "Hikitsuzuki goshidou gobentatsu no hodo, yoroshiku onegai moushiagemasu.",
        "translationId": "Secara berkesinambungan kami memohon bimbingan dan arahan kiranya dari Anda ke depannya.",
        "chunks": [
            {"textKanji": "引き続き", "textKana": "ひきつづき", "role": "TIME_PLACE"},
            {"textKanji": "ご指導ご鞭撻のほど、", "textKana": "ごしどうごべんたつのほど、", "role": "OBJECT_NOUN"},
            {"textKanji": "よろしくお願い申し上げます。", "textKana": "よろしくおねがいもうしあげます。", "role": "PREDICATE_VERB"}
        ]
    }
]
