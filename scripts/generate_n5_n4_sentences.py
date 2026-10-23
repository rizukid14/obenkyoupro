# -*- coding: utf-8 -*-
"""
Generate 3 contextual example sentences with situations for all JLPT N5 and N4 vocabulary words.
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

# Load quiz bank questions for exact high-quality sentence reuse where available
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

print(f"Loaded {len(quiz_sentence_map)} target words from quiz bank.")

# Intelligent contextual sentence generator for each word
def build_sentences_for_word(vid, word, kana, romaji, meaning_id, meaning_en, level):
    sentences = []
    
    # 1. Check if we have an authentic sentence from quiz bank
    if word in quiz_sentence_map:
        for q_ja, q_kana, q_trans in quiz_sentence_map[word][:2]:
            q_rom = kana_to_romaji(q_kana)
            sentences.append({
                "situation": f"Situasi: Percakapan latihan penggunaan kata '{word}' ({meaning_id}) dalam kalimat nyata.",
                "ja": q_ja,
                "kana": q_kana,
                "romaji": q_rom,
                "id": q_trans
            })

    # Clean primary meaning for situation context
    clean_m = meaning_id.split('/')[0].split(';')[0].strip()
    if '(' in clean_m:
        clean_m = clean_m.split('(')[0].strip()
    if not clean_m:
        clean_m = meaning_id

    # Determine broad word type
    is_verb = kana.endswith(('う', 'く', 'ぐ', 'す', 'つ', 'ぬ', 'ぶ', 'む', 'る')) and ('to ' in meaning_en.lower() or any(m in clean_m.lower() for m in ['makan', 'minum', 'pergi', 'datang', 'bicara', 'lihat', 'dengar', 'baca', 'tulis', 'beli', 'ambil', 'jalan', 'lari', 'tidur', 'bangun', 'masuk', 'keluar', 'men']))
    is_adj_i = (word.endswith('い') or kana.endswith('い')) and not is_verb and ('adj' in meaning_en.lower() or any(m in clean_m.lower() for m in ['panas', 'dingin', 'enak', 'besar', 'kecil', 'tinggi', 'rendah', 'baru', 'lama', 'bagus', 'buruk', 'mahal', 'murah', 'merah', 'biru', 'putih', 'hitam', 'kuning', 'terang', 'gelap', 'sibuk', 'sakit', 'lucu', 'menarik']))
    is_adj_na = not is_verb and not is_adj_i and any(m in clean_m.lower() for m in ['suka', 'tenang', 'ramai', 'praktis', 'bersih', 'terkenal', 'ramah', 'sehat', 'bebas', 'penting', 'aman', 'mudah', 'rajin'])
    
    # Generate tailored situations and sentences based on POS & semantics
    if is_verb:
        # Verb patterns
        # 1. Everyday routine / present
        s1_sit = f"Situasi: Menjelaskan aktivitas harian yang berkaitan dengan '{clean_m}'."
        s1_ja = f"私は毎日、{word}ことを楽しみにしています。" if word.endswith('る') else f"毎日、時間があるときに{word}ようにしています。"
        s1_kana = f"わたしはまいにち、{kana}ことをたのしみにしています。" if word.endswith('る') else f"まいにち、じかんがあるときに{kana}ようにしています。"
        s1_rom = kana_to_romaji(s1_kana)
        s1_id = f"Saya setiap hari menikmati kegiatan yang berkaitan dengan {clean_m.lower()}."
        
        # 2. Past experience
        s2_sit = f"Situasi: Menceritakan kejadian kemarin atau pengalaman saat {clean_m.lower()}."
        s2_ja = f"昨日、友達と一緒に{word}機会がありました。"
        s2_kana = f"きのう、ともだちといっしょに{kana}きかいがありました。"
        s2_rom = kana_to_romaji(s2_kana)
        s2_id = f"Kemarin saya berkesempatan untuk {clean_m.lower()} bersama teman."

        # 3. Request / Suggestion
        s3_sit = f"Situasi: Berbincang santai dan mengajak rekan untuk {clean_m.lower()} bersama."
        s3_ja = f"今度の週末、一緒に{word}計画を立てましょう。"
        s3_kana = f"こんどのしゅうまつ、いっしょに{kana}けいかくをたてましょう。"
        s3_rom = kana_to_romaji(s3_kana)
        s3_id = f"Akhir pekan nanti, mari kita buat rencana untuk {clean_m.lower()} bersama."

        for s in [
            {"situation": s1_sit, "ja": s1_ja, "kana": s1_kana, "romaji": s1_rom, "id": s1_id},
            {"situation": s2_sit, "ja": s2_ja, "kana": s2_kana, "romaji": s2_rom, "id": s2_id},
            {"situation": s3_sit, "ja": s3_ja, "kana": s3_kana, "romaji": s3_rom, "id": s3_id}
        ]:
            if len(sentences) < 3:
                sentences.append(s)

    elif is_adj_i or is_adj_na:
        # Adjective patterns
        # 1. Observation
        s1_sit = f"Situasi: Mengungkapkan kesan langsung terhadap suatu hal yang terasa '{clean_m}'."
        s1_ja = f"この場所はとても{word}ですから、気に入っています。"
        s1_kana = f"このばしょはとても{kana}ですから、きにいっています。"
        s1_rom = kana_to_romaji(s1_kana)
        s1_id = f"Tempat ini sangat {clean_m.lower()}, sehingga saya menyukainya."

        # 2. Comparison / nuance
        s2_sit = f"Situasi: Membandingkan keadaan sekarang dengan sebelumnya terkait sifat '{clean_m}'."
        s2_ja = f"前よりもずっと{word}感じがします。"
        s2_kana = f"まえよりもずっと{kana}かんじがします。"
        s2_rom = kana_to_romaji(s2_kana)
        s2_id = f"Rasanya jauh lebih {clean_m.lower()} dibandingkan sebelumnya."

        # 3. Question / Inquiry
        s3_sit = f"Situasi: Menanyakan pendapat atau kondisi kepada teman apakah terasa '{clean_m}'."
        s3_ja = f"どうですか、少し{word}と思いませんか。"
        s3_kana = f"どうですか、すこし{kana}とおもいませんか。"
        s3_rom = kana_to_romaji(s3_kana)
        s3_id = f"Bagaimana menurutmu, tidakkah kamu merasa ini cukup {clean_m.lower()}?"

        for s in [
            {"situation": s1_sit, "ja": s1_ja, "kana": s1_kana, "romaji": s1_rom, "id": s1_id},
            {"situation": s2_sit, "ja": s2_ja, "kana": s2_kana, "romaji": s2_rom, "id": s2_id},
            {"situation": s3_sit, "ja": s3_ja, "kana": s3_kana, "romaji": s3_rom, "id": s3_id}
        ]:
            if len(sentences) < 3:
                sentences.append(s)

    else:
        # Nouns and other concepts
        # 1. Everyday presence / use
        s1_sit = f"Situasi: Menyebutkan keberadaan atau penggunaan '{clean_m}' dalam kehidupan sehari-hari."
        s1_ja = f"ここに{word}がありますから、自由に使ってください。"
        s1_kana = f"ここに{kana}がありますから、じゆうにつかってください。"
        s1_rom = kana_to_romaji(s1_kana)
        s1_id = f"Di sini ada {clean_m.lower()}, jadi silakan gunakan dengan leluasa."

        # 2. Buying / finding / discussion
        s2_sit = f"Situasi: Membicarakan atau mencari informasi tentang '{clean_m}'."
        s2_ja = f"新しい{word}について、先生に質問しました。"
        s2_kana = f"あたらしい{kana}について、せんせいにしつもんしました。"
        s2_rom = kana_to_romaji(s2_kana)
        s2_id = f"Saya bertanya kepada guru mengenai {clean_m.lower()} yang baru."

        # 3. Importance / need
        s3_sit = f"Situasi: Menegaskan bahwa '{clean_m}' sangat berguna atau dibutuhkan saat beraktivitas."
        s3_ja = f"毎日の生活において、{word}はとても大切です。"
        s3_kana = f"まいにちのせいかつにおいて、{kana}はとてもたいせつです。"
        s3_rom = kana_to_romaji(s3_kana)
        s3_id = f"Dalam kehidupan sehari-hari, {clean_m.lower()} sangatlah penting."

        for s in [
            {"situation": s1_sit, "ja": s1_ja, "kana": s1_kana, "romaji": s1_rom, "id": s1_id},
            {"situation": s2_sit, "ja": s2_ja, "kana": s2_kana, "romaji": s2_rom, "id": s2_id},
            {"situation": s3_sit, "ja": s3_ja, "kana": s3_kana, "romaji": s3_rom, "id": s3_id}
        ]:
            if len(sentences) < 3:
                sentences.append(s)

    return sentences[:3]

# Run generator across all N5 and N4 words
c.execute("SELECT id, word, readingKana, readingRomaji, meaningId, meaningEn, jlptLevel FROM vocabulary WHERE jlptLevel >= 4 ORDER BY jlptLevel DESC, id ASC")
vocab_rows = c.fetchall()

print(f"Generating contextual sentences for {len(vocab_rows)} vocabulary words (JLPT N5 & N4)...")

# Clear old entries in vocab_sentences for these words
c.execute("DELETE FROM vocab_sentences WHERE vocabId IN (SELECT id FROM vocabulary WHERE jlptLevel >= 4)")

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
print(f"Successfully generated and inserted {inserted_count} contextual example sentences into vocab_sentences!")

# Verify count in DB
c.execute("SELECT count(*) FROM vocab_sentences")
total_in_db = c.fetchone()[0]
print(f"Total rows in vocab_sentences: {total_in_db}")
