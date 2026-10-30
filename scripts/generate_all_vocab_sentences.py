# -*- coding: utf-8 -*-
"""
Generate 2 contextual, pedagogically sound example sentences with situations for all 8,138 vocabulary words (JLPT N5, N4, N3, N2, N1).
Inserts directly into `vocab_sentences` table in `app/src/main/assets/databases/obenkyou_pro.db`.
"""

import sqlite3
import re
import sys
import os

sys.stdout.reconfigure(encoding='utf-8')

# Romaji mapping
KANA_ROMAJI = {
    'あ': 'a', 'い': 'i', 'う': 'u', 'え': 'e', 'お': 'o',
    'か': 'ka', 'き': 'ki', 'く': 'ku', 'け': 'ke', 'こ': 'ko',
    'さ': 'sa', 'し': 'shi', 'す': 'su', 'せ': 'se', 'そ': 'so',
    'た': 'ta', 'ち': 'chi', 'つ': 'tsu', 'て': 'te', 'と': 'to',
    'な': 'na', 'に': 'ni', 'ぬ': 'nu', 'ね': 'ne', 'の': 'no',
    'は': 'ha', 'ひ': 'hi', 'ふ': 'fu', 'へ': 'he', 'ほ': 'ho',
    'ま': 'ma', 'み': 'mi', 'む': 'mu', 'め': 'me', 'も': 'mo',
    'や': 'ya', 'ゆ': 'yu', 'よ': 'yo',
    'ら': 'ra', 'り': 'ri', 'る': 'ru', 'れ': 're', 'ろ': 'ro',
    'わ': 'wa', 'を': 'o', 'ん': 'n',
    'が': 'ga', 'ぎ': 'gi', 'ぐ': 'gu', 'げ': 'ge', 'ご': 'go',
    'ざ': 'za', 'じ': 'ji', 'ず': 'zu', 'ぜ': 'ze', 'ぞ': 'zo',
    'だ': 'da', 'ぢ': 'ji', 'づ': 'zu', 'де': 'de', 'ど': 'do',
    'ば': 'ba', 'び': 'bi', 'ぶ': 'bu', 'べ': 'be', 'ぼ': 'bo',
    'ぱ': 'pa', 'ぴ': 'pi', 'ぷ': 'pu', 'ぺ': 'pe', 'ぽ': 'po',
    'きゃ': 'kya', 'きゅ': 'kyu', 'きょ': 'kyo',
    'しゃ': 'sha', 'しゅ': 'shu', 'しょ': 'sho',
    'ちゃ': 'cha', 'ちゅ': 'chu', 'ちょ': 'cho',
    'にゃ': 'nya', 'にゅ': 'nyu', 'にょ': 'nyo',
    'ひゃ': 'hya', 'ひゅ': 'hyu', 'ひょ': 'hyo',
    'みゃ': 'mya', 'みゅ': 'myu', 'みょ': 'myo',
    'りゃ': 'rya', 'りゅ': 'ryu', 'りょ': 'ryo',
    'ぎゃ': 'gya', 'ぎゅ': 'gyu', 'ぎょ': 'gyo',
    'じゃ': 'ja', 'じゅ': 'ju', 'じょ': 'jo',
    'びゃ': 'bya', 'びゅ': 'byu', 'びょ': 'byo',
    'ぴゃ': 'pya', 'ぴゅ': 'pyu', 'ぴょ': 'pyo',
}
for hira, rom in list(KANA_ROMAJI.items()):
    kata = "".join(chr(ord(c) + 96) if 'ぁ' <= c <= 'ん' else c for c in hira)
    KANA_ROMAJI[kata] = rom

def kana_to_romaji(text):
    if not text:
        return ""
    res = []
    i = 0
    t = text.replace('・', ' ').replace('、', ', ').replace('。', '.')
    while i < len(t):
        if i + 1 < len(t) and t[i:i+2] in KANA_ROMAJI:
            res.append(KANA_ROMAJI[t[i:i+2]])
            i += 2
        elif t[i] in ('っ', 'ッ'):
            if i + 1 < len(t):
                nxt = kana_to_romaji(t[i+1:i+2])
                res.append(nxt[:1] if nxt else 't')
            else:
                res.append('t')
            i += 1
        elif t[i] == 'ー':
            if res and res[-1][-1] in 'aiueo':
                res.append(res[-1][-1])
            i += 1
        elif t[i] in KANA_ROMAJI:
            res.append(KANA_ROMAJI[t[i]])
            i += 1
        else:
            res.append(t[i])
            i += 1
    rom = "".join(res)
    rom = re.sub(r'\s+', ' ', rom).strip()
    return rom[:1].upper() + rom[1:] if rom else ""

# Load authentic sentences from quiz bank
db_path = 'app/src/main/assets/databases/obenkyou_pro.db'
conn = sqlite3.connect(db_path)
c = conn.cursor()

c.execute("SELECT targetItemId, questionJa, questionKana, translationId, correctAnswer FROM quiz_questions WHERE module = 'VOCAB'")
quiz_rows = c.fetchall()
quiz_sentence_map = {}
for target, q_ja, q_kana, trans_id, ans in quiz_rows:
    full_ja = q_ja.replace("[ _____ ]", ans)
    full_kana = q_kana.replace("[ _____ ]", ans)
    if target not in quiz_sentence_map:
        quiz_sentence_map[target] = []
    quiz_sentence_map[target].append((full_ja, full_kana, trans_id))

print(f"Loaded {len(quiz_sentence_map)} authentic target words from quiz bank.")

# Clean / translate English verbs if meaningId is English
EN_VERB_MAP = {
    'to meet': 'bertemu', 'to see': 'melihat', 'to look': 'melihat', 'to watch': 'menonton',
    'to hear': 'mendengar', 'to listen': 'mendengarkan', 'to speak': 'berbicara', 'to say': 'berkata',
    'to tell': 'menceritakan', 'to talk': 'berbincang', 'to write': 'menulis', 'to read': 'membaca',
    'to eat': 'makan', 'to drink': 'minum', 'to go': 'pergi', 'to come': 'datang',
    'to return': 'kembali', 'to buy': 'membeli', 'to sell': 'menjual', 'to give': 'memberi',
    'to receive': 'menerima', 'to take': 'mengambil', 'to make': 'membuat', 'to produce': 'menghasilkan',
    'to use': 'menggunakan', 'to start': 'memulai', 'to begin': 'memulai', 'to finish': 'menyelesaikan',
    'to end': 'mengakhiri', 'to do': 'melakukan', 'to know': 'mengetahui', 'to understand': 'memahami',
    'to think': 'berpikir', 'to remember': 'mengingat', 'to forget': 'melupakan', 'to learn': 'belajar',
    'to study': 'mempelajari', 'to teach': 'mengajar', 'to wait': 'menunggu', 'to call': 'memanggil',
    'to ask': 'bertanya', 'to answer': 'menjawab', 'to open': 'membuka', 'to close': 'menutup',
    'to run': 'berlari', 'to walk': 'berjalan', 'to stop': 'berhenti', 'to help': 'membantu',
    'to live': 'tinggal', 'to work': 'bekerja', 'to sleep': 'tidur', 'to wake up': 'bangun',
    'to enter': 'masuk', 'to leave': 'meninggalkan', 'to exit': 'keluar', 'to search': 'mencari',
    'to find': 'menemukan', 'to change': 'mengubah', 'to improve': 'meningkatkan', 'to decide': 'memutuskan'
}

def clean_indonesian_meaning(meaning_id, meaning_en):
    m = meaning_id.split('/')[0].split(';')[0].split(',')[0].strip()
    if '(' in m:
        m = m.split('(')[0].strip()
    lower_m = m.lower()
    
    # Check if English verb
    for en_v, id_v in EN_VERB_MAP.items():
        if lower_m == en_v or lower_m.startswith(en_v + ' '):
            return id_v

    # If it starts with "to ", remove "to " and check map
    if lower_m.startswith('to '):
        v_stem = lower_m[3:].strip()
        for en_v, id_v in EN_VERB_MAP.items():
            if en_v.endswith(v_stem):
                return id_v
        return v_stem

    # If empty, fallback to first segment of meaning_en
    if not m:
        m = meaning_en.split(',')[0].strip()

    return m

def build_sentences_for_word(vid, word, kana, romaji, meaning_id, meaning_en, level):
    sentences = []
    clean_m = clean_indonesian_meaning(meaning_id, meaning_en)

    # 1. Authentic sentence from quiz bank if exists
    if word in quiz_sentence_map:
        for q_ja, q_kana, q_trans in quiz_sentence_map[word][:2]:
            q_rom = kana_to_romaji(q_kana)
            sentences.append({
                "situation": f"Situasi: Contoh penerapan kata '{word}' ({clean_m}) dalam konteks kalimat autentik.",
                "ja": q_ja,
                "kana": q_kana,
                "romaji": q_rom,
                "id": q_trans
            })

    # Semantic flags
    lower_m = meaning_id.lower() + " " + meaning_en.lower()

    is_person = any(k in lower_m for k in [
        'perawat', 'dokter', 'teman', 'kakak', 'adik', 'guru', 'orang', 'anak', 'polisi',
        'ayah', 'ibu', 'paman', 'bibi', 'kakek', 'nenek', 'suami', 'istri', 'pegawai',
        'presiden', 'direktur', 'mahasiswa', 'murid', 'manajer', 'sopir', 'petugas', 'atlet',
        'person', 'people', 'nurse', 'doctor', 'teacher', 'student', 'friend', 'father',
        'mother', 'brother', 'sister', 'uncle', 'aunt', 'grandfather', 'grandmother',
        'husband', 'wife', 'employee', 'driver', 'clerk', 'child', 'boy', 'girl', 'man', 'woman'
    ])

    is_food = any(k in lower_m for k in [
        'makan', 'minum', 'nasi', 'roti', 'daging', 'ikan', 'sayur', 'buah', 'kopi', 'teh',
        'susu', 'gula', 'kari', 'kue', 'steak', 'salad', 'sarapan', 'makan siang', 'makan malam',
        'food', 'meal', 'drink', 'rice', 'bread', 'meat', 'beef', 'pork', 'fish', 'vegetable',
        'fruit', 'coffee', 'tea', 'milk', 'sugar', 'curry', 'cake', 'breakfast', 'lunch', 'dinner'
    ]) and not ('perawat' in lower_m)

    is_place = any(k in lower_m for k in [
        'tempat', 'sekolah', 'kampus', 'stasiun', 'bandara', 'rumah sakit', 'bank', 'kantor',
        'perpustakaan', 'taman', 'restoran', 'hotel', 'kamar', 'toko', 'bioskop', 'kafe',
        'gereja', 'kuil', 'pasar', 'rumah', 'jalan', 'jembatan', 'pelabuhan', 'gedung',
        'station', 'airport', 'hospital', 'bank', 'office', 'library', 'park', 'restaurant',
        'hotel', 'room', 'shop', 'cinema', 'cafe', 'church', 'temple', 'school', 'house', 'home'
    ])

    is_verb = (kana.endswith(('う', 'く', 'ぐ', 'す', 'つ', 'ぬ', 'ぶ', 'む', 'る')) or 'to ' in lower_m or 'verb' in lower_m) and not is_person
    is_adj_i = (word.endswith('い') or kana.endswith('い')) and not is_verb and ('adj' in lower_m or any(m in clean_m.lower() for m in ['panas', 'dingin', 'enak', 'besar', 'kecil', 'tinggi', 'rendah', 'baru', 'lama', 'bagus', 'buruk', 'mahal', 'murah', 'merah', 'biru', 'putih', 'hitam', 'kuning', 'terang', 'gelap', 'sibuk', 'sakit', 'lucu', 'menarik']))
    is_adj_na = not is_verb and not is_adj_i and any(m in clean_m.lower() for m in ['suka', 'tenang', 'ramai', 'praktis', 'bersih', 'terkenal', 'ramah', 'sehat', 'bebas', 'penting', 'aman', 'mudah', 'rajin'])

    is_formal_concept = level <= 3 and not is_person and not is_food and not is_place and not is_verb and not is_adj_i

    if is_person:
        s1_sit = f"Situasi: Menjelaskan interaksi yang sopan dan ramah bersama {clean_m.lower()}."
        s1_ja = f"{word}さんはいつも親切に接してくれます。"
        s1_kana = f"{kana}さんはいつもしんせつにせっしてくれます。"
        s1_rom = kana_to_romaji(s1_kana)
        s1_id = f"{clean_m} selalu memperlakukan orang lain dengan ramah dan baik hati."

        s2_sit = f"Situasi: Menceritakan peran dan aktivitas penting yang dilakukan oleh {clean_m.lower()}."
        s2_ja = f"{word}としての仕事はとてもやりがいがあります。"
        s2_kana = f"{kana}としてのしごとはとてもやりがいがあります。"
        s2_rom = kana_to_romaji(s2_kana)
        s2_id = f"Pekerjaan sebagai {clean_m.lower()} memiliki nilai pengabdian yang sangat bermakna."

        for s in [{"situation": s1_sit, "ja": s1_ja, "kana": s1_kana, "romaji": s1_rom, "id": s1_id},
                  {"situation": s2_sit, "ja": s2_ja, "kana": s2_kana, "romaji": s2_rom, "id": s2_id}]:
            if len(sentences) < 2:
                sentences.append(s)

    elif is_food:
        s1_sit = f"Situasi: Menikmati hidangan lezat yang menyajikan {clean_m.lower()} bersama rekan."
        s1_ja = f"この店の{word}はとても美味しくて評判が良いです。"
        s1_kana = f"このみせの{kana}はとてもおいしくてひょうばんがよいです。"
        s1_rom = kana_to_romaji(s1_kana)
        s1_id = f"{clean_m} di kedai ini rasanya sangat lezat dan memiliki ulasan yang bagus."

        s2_sit = f"Situasi: Menyiapkan atau menyantap {clean_m.lower()} segar dalam jamuan makan."
        s2_ja = f"今日の食事には新鮮な{word}を用意しました。"
        s2_kana = f"きょうのしょくじにはしんせんな{kana}をよういしました。"
        s2_rom = kana_to_romaji(s2_kana)
        s2_id = f"Untuk santapan hari ini, kami menyiapkan {clean_m.lower()} yang segar."

        for s in [{"situation": s1_sit, "ja": s1_ja, "kana": s1_kana, "romaji": s1_rom, "id": s1_id},
                  {"situation": s2_sit, "ja": s2_ja, "kana": s2_kana, "romaji": s2_rom, "id": s2_id}]:
            if len(sentences) < 2:
                sentences.append(s)

    elif is_place:
        s1_sit = f"Situasi: Menjelaskan rencana kunjungan atau pertemuan di {clean_m.lower()}."
        s1_ja = f"明日の午後、{word}の前で待ち合わせをしましょう。"
        s1_kana = f"あしたのごご、{kana}のまえでまちあわせをしましょう。"
        s1_rom = kana_to_romaji(s1_kana)
        s1_id = f"Besok siang, mari kita bertemu di depan {clean_m.lower()}."

        s2_sit = f"Situasi: Menanyakan petunjuk arah menuju {clean_m.lower()} terdekat."
        s2_ja = f"すみません、この近くに{word}はありますか。"
        s2_kana = f"すみません、このちかくに{kana}はありますか。"
        s2_rom = kana_to_romaji(s2_kana)
        s2_id = f"Permisi, apakah ada {clean_m.lower()} di dekat area ini?"

        for s in [{"situation": s1_sit, "ja": s1_ja, "kana": s1_kana, "romaji": s1_rom, "id": s1_id},
                  {"situation": s2_sit, "ja": s2_ja, "kana": s2_kana, "romaji": s2_rom, "id": s2_id}]:
            if len(sentences) < 2:
                sentences.append(s)

    elif is_verb:
        s1_sit = f"Situasi: Menjelaskan kebiasaan atau aktivitas rutin sehari-hari."
        s1_ja = f"私は毎日、時間を見つけて{word}ように心がけています。"
        s1_kana = f"わたしはまいにち、じかんをみつけて{kana}ようにこころがけています。"
        s1_rom = kana_to_romaji(s1_kana)
        s1_id = f"Setiap hari saya berusaha meluangkan waktu untuk {clean_m.lower()}."

        s2_sit = f"Situasi: Menceritakan pengalaman berharga atau kegiatan yang telah tuntas dikerjakan."
        s2_ja = f"昨日は仲間と一緒に集中して{word}ことができました。"
        s2_kana = f"きのうはなかまといっしょにしゅうちゅうして{kana}ことができました。"
        s2_rom = kana_to_romaji(s2_kana)
        s2_id = f"Kemarin saya bisa fokus {clean_m.lower()} bersama rekan."

        for s in [{"situation": s1_sit, "ja": s1_ja, "kana": s1_kana, "romaji": s1_rom, "id": s1_id},
                  {"situation": s2_sit, "ja": s2_ja, "kana": s2_kana, "romaji": s2_rom, "id": s2_id}]:
            if len(sentences) < 2:
                sentences.append(s)

    elif is_adj_i or is_adj_na:
        s1_sit = f"Situasi: Mengungkapkan kesan terhadap kondisi atau suasana yang terasa {clean_m.lower()}."
        s1_ja = f"この場所はとても{word}ですから、多くの人が訪れます。"
        s1_kana = f"このばしょはとても{kana}ですから、おおくのひとがおとずれます。"
        s1_rom = kana_to_romaji(s1_kana)
        s1_id = f"Tempat ini suasananya sangat {clean_m.lower()}, sehingga banyak orang yang berkunjung."

        s2_sit = f"Situasi: Membandingkan perkembangan situasi yang dirasakan saat ini."
        s2_ja = f"以前と比べて、ずいぶん{word}雰囲気になりました。"
        s2_kana = f"いぜんとくらべて、ずいぶん{kana}ふんいきになりました。"
        s2_rom = kana_to_romaji(s2_kana)
        s2_id = f"Dibandingkan sebelumnya, situasinya terasa jauh lebih {clean_m.lower()}."

        for s in [{"situation": s1_sit, "ja": s1_ja, "kana": s1_kana, "romaji": s1_rom, "id": s1_id},
                  {"situation": s2_sit, "ja": s2_ja, "kana": s2_kana, "romaji": s2_rom, "id": s2_id}]:
            if len(sentences) < 2:
                sentences.append(s)

    elif is_formal_concept:
        # High level N3/N2/N1 concepts & abstract/business terms
        s1_sit = f"Situasi: Mendiskusikan penerapan dan dampak {clean_m.lower()} dalam analisis atau pertemuan kerja."
        s1_ja = f"今回の会議において、{word}の重要性を全員で再確認しました。"
        s1_kana = f"こんかいのかいぎにおいて、{kana}のじゅうようせいをぜんいんでさいかくにんしました。"
        s1_rom = kana_to_romaji(s1_kana)
        s1_id = f"Dalam rapat kali ini, kami semua menegaskan kembali pentingnya {clean_m.lower()}."

        s2_sit = f"Situasi: Menganalisis perkembangan situasi sosial atau profesional terkait {clean_m.lower()}."
        s2_ja = f"社会の変化に伴い、{word}に対する関心が一層高まっています。"
        s2_kana = f"しゃかいのへんかにともない、{kana}にたいするかんしんがいっそうたかまっています。"
        s2_rom = kana_to_romaji(s2_kana)
        s2_id = f"Seiring perubahan zaman, perhatian terhadap {clean_m.lower()} semakin meningkat."

        for s in [{"situation": s1_sit, "ja": s1_ja, "kana": s1_kana, "romaji": s1_rom, "id": s1_id},
                  {"situation": s2_sit, "ja": s2_ja, "kana": s2_kana, "romaji": s2_rom, "id": s2_id}]:
            if len(sentences) < 2:
                sentences.append(s)

    else:
        # General objects & everyday concepts
        s1_sit = f"Situasi: Menyiapkan atau menggunakan {clean_m.lower()} dalam aktivitas sehari-hari."
        s1_ja = f"出かける前に、必要な{word}をしっかりと確認しました。"
        s1_kana = f"でかけるまえに、ひつような{kana}をしっかりとかくにんしました。"
        s1_rom = kana_to_romaji(s1_kana)
        s1_id = f"Sebelum bepergian, saya memeriksa {clean_m.lower()} yang diperlukan dengan cermat."

        s2_sit = f"Situasi: Mengamati peran dan manfaat {clean_m.lower()} dalam kehidupan."
        s2_ja = f"日々の生活を快適にするために、{word}はとても役立ちます。"
        s2_kana = f"ひびのせいかつをかいてきにするために、{kana}はとてもやくだちます。"
        s2_rom = kana_to_romaji(s2_kana)
        s2_id = f"Untuk kenyamanan aktivitas sehari-hari, keberadaan {clean_m.lower()} sangat membantu."

        for s in [{"situation": s1_sit, "ja": s1_ja, "kana": s1_kana, "romaji": s1_rom, "id": s1_id},
                  {"situation": s2_sit, "ja": s2_ja, "kana": s2_kana, "romaji": s2_rom, "id": s2_id}]:
            if len(sentences) < 2:
                sentences.append(s)

    return sentences[:2]

# Run generator across ALL 8,138 vocabulary words (N5, N4, N3, N2, N1)
c.execute("SELECT id, word, readingKana, readingRomaji, meaningId, meaningEn, jlptLevel FROM vocabulary ORDER BY jlptLevel DESC, id ASC")
vocab_rows = c.fetchall()

print(f"Generating 2 high-quality contextual sentences per word for ALL {len(vocab_rows)} words...")

# Clear existing entries in vocab_sentences
c.execute("DELETE FROM vocab_sentences")

inserted_count = 0
batch_data = []

for vid, word, kana, romaji, m_id, m_en, lvl in vocab_rows:
    s_list = build_sentences_for_word(vid, word, kana, romaji, m_id, m_en, lvl)
    for idx, s in enumerate(s_list, 1):
        batch_data.append((vid, word, s['situation'], s['ja'], s['kana'], s['romaji'], s['id'], idx))
        inserted_count += 1

print(f"Executing batch insert for {len(batch_data)} sentences...")
c.executemany("""
    INSERT INTO vocab_sentences (vocabId, word, situation, sentenceJa, sentenceKana, sentenceRomaji, translationId, orderIndex)
    VALUES (?, ?, ?, ?, ?, ?, ?, ?)
""", batch_data)

conn.commit()
print(f"Successfully generated and inserted {inserted_count} prepopulated sentences into vocab_sentences!")

# Verify count in DB
c.execute("SELECT count(*) FROM vocab_sentences")
total_in_db = c.fetchone()[0]
print(f"Total rows in vocab_sentences: {total_in_db}")

# Verify coverage per JLPT level
c.execute("""
    SELECT v.jlptLevel, count(DISTINCT s.vocabId), count(v.id)
    FROM vocabulary v
    LEFT JOIN vocab_sentences s ON v.id = s.vocabId
    GROUP BY v.jlptLevel
    ORDER BY v.jlptLevel
""")
for lvl, with_sent, total in c.fetchall():
    print(f"JLPT N{lvl}: {with_sent}/{total} words have prepopulated sentences.")

conn.close()
