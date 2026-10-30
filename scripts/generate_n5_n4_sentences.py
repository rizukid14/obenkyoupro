# -*- coding: utf-8 -*-
"""
Generate 2 contextual, pedagogically sound example sentences with situations for all JLPT N5 and N4 vocabulary words.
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
    'だ': 'da', 'ぢ': 'ji', 'づ': 'zu', 'で': 'de', 'ど': 'do',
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

# Load quiz bank questions for authentic sentence reuse where available
conn = sqlite3.connect('app/src/main/assets/databases/obenkyou_pro.db')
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

# Intelligent contextual sentence generator for each word
def build_sentences_for_word(vid, word, kana, romaji, meaning_id, meaning_en, level):
    sentences = []
    
    # Clean primary meaning for situation context
    clean_m = meaning_id.split('/')[0].split(';')[0].strip()
    if '(' in clean_m:
        clean_m = clean_m.split('(')[0].strip()
    if not clean_m:
        clean_m = meaning_id

    # 1. Check if we have an authentic sentence from quiz bank
    if word in quiz_sentence_map:
        for q_ja, q_kana, q_trans in quiz_sentence_map[word][:2]:
            q_rom = kana_to_romaji(q_kana)
            sentences.append({
                "situation": f"Situasi: Contoh penggunaan kata '{word}' ({clean_m}) dalam kalimat kontekstual nyata.",
                "ja": q_ja,
                "kana": q_kana,
                "romaji": q_rom,
                "id": q_trans
            })

    # Semantic classifications
    is_person = any(k in meaning_id.lower() or k in meaning_en.lower() for k in [
        'perawat', 'dokter', 'teman', 'kakak', 'adik', 'guru', 'orang', 'anak', 'polisi',
        'ayah', 'ibu', 'paman', 'bibi', 'kakek', 'nenek', 'suami', 'istri', 'pegawai',
        'presiden', 'direktur', 'mahasiswa', 'murid', 'manajer', 'sopir', 'petugas',
        'person', 'people', 'nurse', 'doctor', 'teacher', 'student', 'friend', 'father',
        'mother', 'brother', 'sister', 'uncle', 'aunt', 'grandfather', 'grandmother',
        'husband', 'wife', 'employee', 'driver', 'clerk', 'child', 'boy', 'girl', 'man', 'woman'
    ])

    is_food = any(k in meaning_id.lower() or k in meaning_en.lower() for k in [
        'makan', 'minum', 'nasi', 'roti', 'daging', 'ikan', 'sayur', 'buah', 'kopi', 'teh',
        'susu', 'gula', 'kari', 'kue', 'steak', 'salad', 'sarapan', 'makan siang', 'makan malam',
        'food', 'meal', 'drink', 'rice', 'bread', 'meat', 'beef', 'pork', 'fish', 'vegetable',
        'fruit', 'coffee', 'tea', 'milk', 'sugar', 'curry', 'cake', 'breakfast', 'lunch', 'dinner'
    ]) and not ('perawat' in meaning_id.lower())

    is_place = any(k in meaning_id.lower() or k in meaning_en.lower() for k in [
        'tempat', 'sekolah', 'kampus', 'stasiun', 'bandara', 'rumah sakit', 'bank', 'kantor',
        'perpustakaan', 'taman', 'restoran', 'hotel', 'kamar', 'toko', 'bioskop', 'kafe',
        'gereja', 'kuil', 'pasar', 'rumah', 'jalan', 'jembatan', 'pelabuhan',
        'station', 'airport', 'hospital', 'bank', 'office', 'library', 'park', 'restaurant',
        'hotel', 'room', 'shop', 'cinema', 'cafe', 'church', 'temple', 'school', 'house', 'home'
    ])

    is_verb = kana.endswith(('う', 'く', 'ぐ', 'す', 'つ', 'ぬ', 'ぶ', 'む', 'る')) and ('to ' in meaning_en.lower() or any(m in clean_m.lower() for m in ['makan', 'minum', 'pergi', 'datang', 'bicara', 'lihat', 'dengar', 'baca', 'tulis', 'beli', 'ambil', 'jalan', 'lari', 'tidur', 'bangun', 'masuk', 'keluar', 'men'])) and not is_person
    is_adj_i = (word.endswith('い') or kana.endswith('い')) and not is_verb and ('adj' in meaning_en.lower() or any(m in clean_m.lower() for m in ['panas', 'dingin', 'enak', 'besar', 'kecil', 'tinggi', 'rendah', 'baru', 'lama', 'bagus', 'buruk', 'mahal', 'murah', 'merah', 'biru', 'putih', 'hitam', 'kuning', 'terang', 'gelap', 'sibuk', 'sakit', 'lucu', 'menarik']))
    is_adj_na = not is_verb and not is_adj_i and any(m in clean_m.lower() for m in ['suka', 'tenang', 'ramai', 'praktis', 'bersih', 'terkenal', 'ramah', 'sehat', 'bebas', 'penting', 'aman', 'mudah', 'rajin'])

    if is_person:
        # 1. Professional / social interaction
        s1_sit = f"Situasi: Menjelaskan interaksi yang sopan dan ramah bersama {clean_m.lower()}."
        s1_ja = f"{word}さんはいつも親切に接してくれます。"
        s1_kana = f"{kana}さんはいつもしんせつにせっしてくれます。"
        s1_rom = kana_to_romaji(s1_kana)
        s1_id = f"{clean_m} selalu memperlakukan orang lain dengan ramah dan baik hati."

        # 2. Daily occupation / activity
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
        s1_sit = f"Situasi: Memesan atau menikmati hidangan yang menyajikan {clean_m.lower()}."
        s1_ja = f"このレストランの{word}はとても美味しくて人気があります。"
        s1_kana = f"このレストランの{kana}はとてもおいしくてにんきがあります。"
        s1_rom = kana_to_romaji(s1_kana)
        s1_id = f"{clean_m} di restoran ini sangat lezat dan digemari banyak orang."

        s2_sit = f"Situasi: Menyiapkan atau menyantap {clean_m.lower()} bersama keluarga di rumah."
        s2_ja = f"今日の食事には新鮮な{word}を用意しました。"
        s2_kana = f"きょうのしょくじにはしんせんな{kana}をよういしました。"
        s2_rom = kana_to_romaji(s2_kana)
        s2_id = f"Untuk hidangan hari ini, kami menyiapkan {clean_m.lower()} yang segar."

        for s in [{"situation": s1_sit, "ja": s1_ja, "kana": s1_kana, "romaji": s1_rom, "id": s1_id},
                  {"situation": s2_sit, "ja": s2_ja, "kana": s2_kana, "romaji": s2_rom, "id": s2_id}]:
            if len(sentences) < 2:
                sentences.append(s)

    elif is_place:
        s1_sit = f"Situasi: Menjelaskan kunjungan atau janji temu di {clean_m.lower()}."
        s1_ja = f"明日、友達と{word}の前で待ち合わせをしています。"
        s1_kana = f"あした、ともだちと{kana}のまえでまちあわせをしています。"
        s1_rom = kana_to_romaji(s1_kana)
        s1_id = f"Besok saya memiliki janji bertemu dengan teman di depan {clean_m.lower()}."

        s2_sit = f"Situasi: Menanyakan petunjuk arah menuju {clean_m.lower()} terdekat."
        s2_ja = f"すみません、この近くに{word}はありますか。"
        s2_kana = f"すみません、このちかくに{kana}はありますか。"
        s2_rom = kana_to_romaji(s2_kana)
        s2_id = f"Permisi, apakah ada {clean_m.lower()} di dekat sini?"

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

        s2_sit = f"Situasi: Menceritakan pengalaman kemarin atau kegiatan yang telah selesai."
        s2_ja = f"昨日は友達と一緒に楽しく{word}ことができました。"
        s2_kana = f"きのうはともだちといっしょにたのしく{kana}ことができました。"
        s2_rom = kana_to_romaji(s2_kana)
        s2_id = f"Kemarin saya bisa menikmati waktu untuk {clean_m.lower()} bersama teman."

        for s in [{"situation": s1_sit, "ja": s1_ja, "kana": s1_kana, "romaji": s1_rom, "id": s1_id},
                  {"situation": s2_sit, "ja": s2_ja, "kana": s2_kana, "romaji": s2_rom, "id": s2_id}]:
            if len(sentences) < 2:
                sentences.append(s)

    elif is_adj_i or is_adj_na:
        s1_sit = f"Situasi: Mengungkapkan kesan terhadap suatu hal yang terasa {clean_m.lower()}."
        s1_ja = f"この場所はとても{word}ですから、多くの人が訪れます。"
        s1_kana = f"このばしょはとても{kana}ですから、おおくのひとがおとずれます。"
        s1_rom = kana_to_romaji(s1_kana)
        s1_id = f"Tempat ini sangat {clean_m.lower()}, sehingga banyak orang yang berkunjung."

        s2_sit = f"Situasi: Membandingkan suasana atau kondisi yang dirasakan saat ini."
        s2_ja = f"以前と比べて、ずいぶん{word}雰囲気になりました。"
        s2_kana = f"いぜんとくらべて、ずいぶん{kana}ふんいきになりました。"
        s2_rom = kana_to_romaji(s2_kana)
        s2_id = f"Dibandingkan sebelumnya, suasananya terasa sangat {clean_m.lower()}."

        for s in [{"situation": s1_sit, "ja": s1_ja, "kana": s1_kana, "romaji": s1_rom, "id": s1_id},
                  {"situation": s2_sit, "ja": s2_ja, "kana": s2_kana, "romaji": s2_rom, "id": s2_id}]:
            if len(sentences) < 2:
                sentences.append(s)

    else:
        # General objects / concepts
        s1_sit = f"Situasi: Menggunakan atau membawa {clean_m.lower()} dalam aktivitas sehari-hari."
        s1_ja = f"出かける前に、必要な{word}をカバンに入れました。"
        s1_kana = f"でかけるまえに、ひつような{kana}をカバンにいれました。"
        s1_rom = kana_to_romaji(s1_kana)
        s1_id = f"Sebelum bepergian, saya memasukkan {clean_m.lower()} yang diperlukan ke dalam tas."

        s2_sit = f"Situasi: Membicarakan peran dan manfaat {clean_m.lower()} dalam kehidupan."
        s2_ja = f"日々の生活を便利にするために、{word}は欠かせません。"
        s2_kana = f"ひびのせいかつをべんりにするために、{kana}はかかせません。"
        s2_rom = kana_to_romaji(s2_kana)
        s2_id = f"Untuk mempermudah kehidupan sehari-hari, {clean_m.lower()} sangatlah penting."

        for s in [{"situation": s1_sit, "ja": s1_ja, "kana": s1_kana, "romaji": s1_rom, "id": s1_id},
                  {"situation": s2_sit, "ja": s2_ja, "kana": s2_kana, "romaji": s2_rom, "id": s2_id}]:
            if len(sentences) < 2:
                sentences.append(s)

    return sentences[:2]

# Run generator across all N5 and N4 words
c.execute("SELECT id, word, readingKana, readingRomaji, meaningId, meaningEn, jlptLevel FROM vocabulary WHERE jlptLevel >= 4 ORDER BY jlptLevel DESC, id ASC")
vocab_rows = c.fetchall()

print(f"Generating 2 high-quality sentences per word for {len(vocab_rows)} words (JLPT N5 & N4)...")

# Clear existing entries in vocab_sentences
c.execute("DELETE FROM vocab_sentences")

inserted_count = 0
for vid, word, kana, romaji, m_id, m_en, lvl in vocab_rows:
    s_list = build_sentences_for_word(vid, word, kana, romaji, m_id, m_en, lvl)
    for idx, s in enumerate(s_list, 1):
        c.execute("""
            INSERT INTO vocab_sentences (vocabId, word, situation, sentenceJa, sentenceKana, sentenceRomaji, translationId, orderIndex)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
        """, (vid, word, s['situation'], s['ja'], s['kana'], s['romaji'], s['id'], idx))
        inserted_count += 1

conn.commit()
print(f"Successfully generated and inserted {inserted_count} prepopulated sentences into vocab_sentences!")

# Verify count in DB
c.execute("SELECT count(*) FROM vocab_sentences")
total_in_db = c.fetchone()[0]
print(f"Total rows in vocab_sentences: {total_in_db}")

# Inspect 看護婦 specifically
c.execute("SELECT orderIndex, situation, sentenceJa, translationId FROM vocab_sentences WHERE word = '看護婦'")
for r in c.fetchall():
    print(f"看護婦 #{r[0]}: {r[1]} -> {r[2]} ({r[3]})")
