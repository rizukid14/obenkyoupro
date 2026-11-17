# -*- coding: utf-8 -*-
"""
Complete enrichment of Kumi-tate chunks with natural Indonesian vocabulary & phrase hints.
Covers 100% of chunks in g_n5_01.json, g_daily_01.json, and g_biz_01.json.
"""

import json
import glob
import os
import sys

sys.stdout.reconfigure(encoding='utf-8')

ADDITIONAL_HINTS = {
    # g_biz_01 missing
    "いただけますでしょうか。": "apakah diperkenankan / diizinkan?",
    
    # g_daily_01 missing
    "すみません、": "permisi / maaf,",
    "もらえますか？": "bisakah saya meminta tolong?",
    
    # g_n5_01 missing items 1..64
    "東京の有名な店で、": "di kedai terkenal di Tokyo,",
    "ラーメンを": "ramen (objek)",
    "駅のカフェで、": "di kafe dekat stasiun,",
    "甘いケーキを": "kue manis (objek)",
    "寒い日には、": "pada hari yang dingin,",
    "温かいお茶を": "teh hijau hangat (objek)",
    "朝ごはんに、": "untuk menu sarapan pagi,",
    "おいしいパンを": "roti lezat (objek)",
    "今日は、": "hari ini,",
    "新鮮なサラダを": "salad segar (objek)",
    "たくさん": "dalam jumlah banyak",
    "夏休みに、": "pada liburan musim panas,",
    "甘いスイカを": "semangka manis (objek)",
    "春休みに、": "pada liburan musim semi,",
    "家族と": "bersama keluarga",
    "日本へ": "ke negeri Jepang",
    "行きたいです。": "ingin pergi.",
    "来月、": "bulan depan,",
    "古いお寺が多い京都を": "kota Kyoto yang banyak kuil kuno (objek)",
    "旅行したいです。": "ingin berwisata jalan-jalan.",
    "今年の夏、": "musim panas tahun ini,",
    "高い富士山に": "ke Gunung Fuji yang tinggi",
    "登りたいです。": "ingin mendaki.",
    "沖縄のきれいな海で、": "di laut Okinawa yang indah,",
    "友達と泳ぎたいです。": "ingin berenang bersama kawan.",
    "冬休みに、": "pada liburan musim dingin,",
    "北海道の雪まつりへ": "ke festival salju di Hokkaido",
    "広島の有名な平和公園を": "Taman Perdamaian terkenal di Hiroshima (objek)",
    "見学したいです。": "ingin mengunjungi / meninjau.",
    "新幹線に乗って、": "naik kereta cepat Shinkansen dan,",
    "大阪へ遊びに": "pergi main ke Osaka",
    "今度の週末、": "akhir pekan nanti,",
    "静かな温泉街を": "kota pemandian air panas yang tenang (objek)",
    "散歩したいです。": "ingin jalan-jalan santai.",
    "いつか、": "suatu saat nanti,",
    "世界遺産の白川郷へ": "ke Shirakawago warisan dunia",
    "放課後に、": "sepulang sekolah,",
    "友達と公園で": "bersama kawan di taman",
    "サッカーをしたいです。": "ingin bermain sepak bola.",
    "日曜日には、": "pada hari Minggu,",
    "広いプールで": "di kolam renang yang luas",
    "たくさん泳ぎたいです。": "ingin banyak berenang.",
    "体育の授業で、": "pada pelajaran olahraga (penjas),",
    "クラスメイトと": "bersama teman sekelas",
    "バスケットボールを": "bola basket (objek)",
    "練習したいです。": "ingin berlatih.",
    "涼しい朝に、": "pada pagi hari yang sejuk,",
    "近くの川の周りを": "di sekitar tepi sungai dekat sini (objek)",
    "ジョギングしたいです。": "ingin lari santai (joging).",
    "冬になったら、": "saat musim dingin tiba,",
    "友達とスキー場で": "bersama teman di arena ski",
    "スキーを滑りたいです。": "ingin meluncur bermain ski.",
    "週末に、": "pada akhir pekan,",
    "兄とテニスコートで": "bersama abang di lapangan tenis",
    "テニスをしたいです。": "ingin bermain tenis.",
    "雨の日には、": "pada hari hujan,",
    "家の中で": "di dalam rumah",
    "筋トレを": "latihan beban otot (objek)",
    "頑張りたいです。": "ingin berusaha giat.",
    "夕方に、": "pada sore hari,",
    "友達と自転車に乗って": "naik sepeda bersama teman dan,",
    "遠くまで": "hingga ke tempat yang jauh",
    "走りたいです。": "ingin melaju / berlari.",
    "運動会で、": "pada festival olahraga sekolah,",
    "一番速く": "paling cepat",
    "休みの日に、": "pada hari libur,",
    "山へハイキングに": "pergi mendaki santai (hiking) ke gunung",
    "夜、": "malam hari,",
    "静かな部屋で": "di kamar yang tenang",
    "面白い本を": "buku yang menarik (objek)",
    "読みたいです。": "ingin membaca.",
    "週末は、": "pada akhir pekan,",
    "映画館へ": "ke bioskop",
    "映画を見に": "untuk menonton film",
    "暇な時に、": "pada waktu senggang,",
    "スマホで楽しいゲームを": "game seru di smartphone (objek)",
    "遊びたいです。": "ingin bermain.",
    "休日の午後に、": "pada siang hari libur,",
    "カフェで": "di kafe",
    "好きな音楽を": "musik favorit (objek)",
    "聴きたいです。": "ingin mendengarkan.",
    "公園のベンチで、": "di bangku taman,",
    "きれいな風景の絵を": "lukisan pemandangan indah (objek)",
    "描きたいです。": "ingin menggambar.",
    "友達の家で、": "di rumah teman,",
    "一緒にギターの練習を": "bersama latihan bermain gitar (objek)",
    "料理教室で、": "di kelas kursus memasak,",
    "伝統的な和食の作り方を": "cara memasak makanan tradisional Jepang (objek)",
    "習いたいです。": "ingin belajar.",
    "誕生日のパーティーで、": "pada pesta ulang tahun,",
    "友達とカラオケで": "bersama kawan di karaoke",
    "歌いたいです。": "ingin bernyanyi.",
    "寝る前に、": "sebelum tidur,",
    "ラジオの番組を": "siaran program radio (objek)",
    "お正月に、": "pada tahun baru Jepang,",
    "家族と日本の伝統的なゲームを": "permainan tradisional Jepang bersama keluarga (objek)",
    "楽しみたいです。": "ingin menikmati bersenang-senang.",
    "高校を卒業したら、": "setelah lulus SMA,",
    "日本の大学に": "ke universitas di Jepang",
    "進学したいです。": "ingin melanjutkan studi.",
    "大学で、": "di universitas,",
    "世界中の留学生と": "bersama mahasiswa asing dari seluruh dunia",
    "友達になりたいです。": "ingin menjadi teman akrab.",
    "将来は、": "di masa depan nanti,",
    "大きな病院で": "di rumah sakit besar",
    "優しい医者として": "sebagai dokter yang baik hati",
    "働きたいです。": "ingin bekerja.",
    "日本語を一生懸命勉強して、": "belajar bahasa Jepang sekuat tenaga dan,",
    "通訳の仕事を": "pekerjaan penerjemah lisan (objek)",
    "やってみたいです。": "ingin coba melakukan.",
    "ITの技術を学んで、": "mempelajari teknologi IT dan,",
    "便利なアプリを": "aplikasi yang bermanfaat (objek)",
    "開発したいです。": "ingin mengembangkan.",
    "デザインの専門学校へ行って、": "pergi ke sekolah kejuruan desain dan,",
    "プロのアニメーターに": "seorang animator profesional",
    "なりたいです。": "ingin menjadi.",
    "自分の店を持って、": "memiliki toko kedai sendiri dan,",
    "美味しいパンをたくさん": "roti lezat dalam jumlah banyak (objek)",
    "売りたいです。": "ingin menjual.",
    "子供たちに": "kepada anak-anak",
    "英語を楽しく教える先生に": "menjadi guru yang mengajar bahasa Inggris dengan menyenangkan",
    "宇宙について研究して、": "meneliti tentang luar angkasa dan,",
    "新しい星を": "bintang baru (objek)",
    "発見したいです。": "ingin menemukan.",
    "海外の支社に配属されて、": "ditempatkan bertugas di kantor cabang luar negeri dan,",
    "グローバルなビジネスで": "dalam urusan bisnis global",
    "活躍したいです。": "ingin berkiprah aktif.",
    "デパートで、": "di toserba mall,",
    "母の誕生日のプレゼントを": "kado ulang tahun untuk ibu (objek)",
    "探したいです。": "ingin mencari.",
    "秋のバーゲンで、": "pada obral diskon musim gugur,",
    "暖かいコートを安く": "mantel hangat dengan harga murah (objek)",
    "買いたいです。": "ingin membeli.",
    "電気屋で、": "di toko elektronik,",
    "性能がいいカメラを": "kamera berkualitas bagus (objek)",
    "選びたいです。": "ingin memilih.",
    "本屋に行って、": "pergi ke toko buku dan,",
    "話題の新しい小説を": "novel baru yang sedang populer (objek)",
    "スーパーで、": "di supermarket,",
    "晩ごはんの新鮮な魚を": "ikan segar untuk makan malam (objek)",
    "文房具屋で、": "di toko alat tulis,",
    "書きやすいノートを": "buku catatan yang enak ditulisi (objek)",
    "靴屋で、": "di toko sepatu,",
    "歩きやすいスニーカーを": "sepatu kets yang nyaman untuk jalan (objek)",
    "試着したいです。": "ingin mencoba mengenakan.",
    "時計屋で、": "di toko jam tangan,",
    "シンプルでかっこいい時計を": "jam tangan simpel dan keren (objek)",
    "服屋で、": "di toko pakaian,",
    "青いセーターを": "sweter biru (objek)",
    "コンビニで、": "di minimarket konbini,",
    "甘いアイスクリームを": "es krim manis (objek)"
}

def update_all_seeds():
    seeds = glob.glob("scripts/kumitate_seeds/*.json")
    for filepath in sorted(seeds):
        with open(filepath, 'r', encoding='utf-8') as f:
            data = json.load(f)
        
        unmapped = []
        for sent in data.get("sentences", []):
            for c in sent.get("chunks", []):
                k = c.get("textKanji", "").strip()
                if "hint" in c and not c["hint"].endswith(c.get("role", "")):
                    continue # already has valid hint
                if k in ADDITIONAL_HINTS:
                    c["hint"] = ADDITIONAL_HINTS[k]
                else:
                    k_sub = k.rstrip("、。！？")
                    found = False
                    for dict_k, dict_v in ADDITIONAL_HINTS.items():
                        if dict_k.rstrip("、。！？") == k_sub:
                            c["hint"] = dict_v
                            found = True
                            break
                    if not found:
                        unmapped.append(k)
        
        with open(filepath, 'w', encoding='utf-8') as f:
            json.dump(data, f, ensure_ascii=False, indent=2)
        
        print(f"[{os.path.basename(filepath)}] Processed. Remaining unmapped: {len(unmapped)}")
        if unmapped:
            print("  Unmapped list:", set(unmapped))

update_all_seeds()
