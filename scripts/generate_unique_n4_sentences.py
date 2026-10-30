# -*- coding: utf-8 -*-
"""
Generator Kalimat Unik & Kontekstual JLPT N4 untuk Obenkyou Pro (Fase 2).
573 kosakata -> 1.146 contoh kalimat unik.
Fitur:
- Parallel workers dengan auto-retry
- Checkpointing JSON (scripts/n4_sentences_cache.json)
- Sanitasi Ruby {Kanji|furigana} otomatis & terintegrasi
- Spaced Hepburn Romaji otomatis via Janome + Pykakasi
- Update 100% in-place pada ID eksisting (6961 s/d 8106)
"""

import sqlite3
import urllib.request
import urllib.error
import json
import time
import os
import re
import sys
import threading
from concurrent.futures import ThreadPoolExecutor, as_completed
from janome.tokenizer import Tokenizer
import pykakasi

sys.stdout.reconfigure(encoding='utf-8')

DB_PATH = 'app/src/main/assets/databases/obenkyou_pro.db'
CACHE_PATH = 'scripts/n4_sentences_cache.json'
API_KEY = os.environ.get('GEMINI_API_KEY', '')
MODEL_NAME = 'gemini-2.5-flash-lite'
URL = f'https://generativelanguage.googleapis.com/v1beta/models/{MODEL_NAME}:generateContent?key={API_KEY}'

BATCH_SIZE = 5
MAX_WORKERS = 4

cache_lock = threading.Lock()

print("Menginisialisasi Janome Tokenizer dan Pykakasi...", flush=True)
t = Tokenizer()
k = pykakasi.kakasi()

def is_kanji(ch):
    return ('\u4e00' <= ch <= '\u9faf') or ch == '々'

def get_furigana(kanji_text):
    tokens = list(t.tokenize(kanji_text))
    readings = []
    for tok in tokens:
        if tok.reading and tok.reading != '*':
            res = k.convert(tok.reading)
            readings.append(''.join(x['hira'] for x in res))
        else:
            res = k.convert(tok.surface)
            readings.append(''.join(x['hira'] for x in res))
    return ''.join(readings)

def to_perfect_romaji(ruby_text):
    if not ruby_text:
        return ""
    clean_kanji_text = re.sub(r'\{([^|}]+)\|[^}]+\}', r'\1', ruby_text)
    ruby_map = {}
    for match in re.finditer(r'\{([^|}]+)\|([^}]+)\}', ruby_text):
        ruby_map[match.group(1)] = match.group(2)
        
    tokens = list(t.tokenize(clean_kanji_text))
    roms = []
    
    for token in tokens:
        surface = token.surface
        pos = token.part_of_speech.split(',')
        pos_major = pos[0]
        pos_sub1 = pos[1] if len(pos) > 1 else ''
        
        if surface in '、,':
            if roms:
                roms[-1] += ','
            continue
        if surface in '。.':
            if roms:
                roms[-1] += '.'
            continue
        if surface in '!?':
            if roms:
                roms[-1] += surface
            continue
            
        if surface == 'は' and pos_major == '助詞':
            roms.append('wa')
            continue
        if surface == 'を' and pos_major == '助詞':
            roms.append('o')
            continue
        if surface == 'へ' and pos_major == '助詞':
            roms.append('e')
            continue
            
        if surface in ruby_map:
            read_kana = ruby_map[surface]
            res = k.convert(read_kana)
            rom = ''.join(x['hepburn'] for x in res)
        elif token.reading and token.reading != '*':
            res = k.convert(token.reading)
            rom = ''.join(x['hepburn'] for x in res)
        else:
            res = k.convert(surface)
            rom = ''.join(x['hepburn'] for x in res)
            
        if pos_major == '助動詞' or (pos_major == '助詞' and pos_sub1 == '接続助詞' and surface in ['て', 'で']):
            if roms:
                roms[-1] += rom
            else:
                roms.append(rom)
        elif pos_major == '動詞' and pos_sub1 == '非自立' and roms:
            roms[-1] += rom
        elif pos_sub1 == '接尾' and roms:
            roms[-1] += rom
        else:
            roms.append(rom)
            
    line = ' '.join(roms)
    line = re.sub(r'\s+([,.\?!])', r'\1', line)
    line = re.sub(r'\s+', ' ', line).strip()
    return line[:1].upper() + line[1:] if line else ''

def sanitize_ruby(ja):
    if not ja:
        return ""
    # 1. Ganti ']' atau ')' yang seharusnya '}'
    ja = re.sub(r'\{([^|}]+)\|([^}\]]+)\]', r'{\1|\2}', ja)
    ja = re.sub(r'\{([^|}]+)\|([^}\)]+)\)', r'{\1|\2}', ja)
    ja = re.sub(r'(?<!\{)([\u4e00-\u9faf]+)\|([^}\]]+)\]', r'{\1|\2}', ja)
    ja = re.sub(r'(?<!\{)([\u4e00-\u9faf]+)\|([^}]+)\}', r'{\1|\2}', ja)

    # 2. Tangani double closing/opening braces
    ja = ja.replace('}}', '}').replace('{{', '{')

    # 3. Tangani pembungkus seluruh kalimat
    if ja.startswith('{') and ja.endswith('}') and ja[1:].count('{') > 0:
        ja = ja[1:-1]
    if ja.startswith('{') and not re.match(r'^\{[^|}]+(?:\|[^}]+)?\}', ja):
        ja = ja[1:]

    # 4. Nested braces
    nested_pattern = r'\{([^{}]*)\{([^|}]+)\|([^}]+)\}([^{}]*)\}'
    while re.search(nested_pattern, ja):
        ja = re.sub(nested_pattern, r'\1{\2|\3}\4', ja)

    # 5. Kurung tanpa pipe
    def fix_pipe_missing(m):
        content = m.group(1).strip()
        if not content:
            return ""
        if any(is_kanji(c) for c in content):
            return f"{{{content}|{get_furigana(content)}}}"
        return content

    ja = re.sub(r'\{([^{}|]+)\}', fix_pipe_missing, ja)

    # 6. Unwrap jika base pure kana
    def unwrap_kana_ruby(m):
        base, furi = m.group(1), m.group(2)
        if not any(is_kanji(c) for c in base):
            return base
        return f"{{{base}|{furi}}}"

    ja = re.sub(r'\{([^|}]+)\|([^}]+)\}', unwrap_kana_ruby, ja)

    # 7. Imbalance cleanup
    while ja.count('{') > ja.count('}'):
        open_indices = [idx for idx, ch in enumerate(ja) if ch == '{']
        close_indices = [idx for idx, ch in enumerate(ja) if ch == '}']
        found = False
        for op in open_indices:
            if not any(cl > op for cl in close_indices):
                ja = ja[:op] + ja[op+1:]
                found = True
                break
        if not found:
            ja = ja.replace('{', '', 1)

    while ja.count('}') > ja.count('{'):
        ja = ja.replace('}', '', 1)

    return ja

SYSTEM_PROMPT = """
Kamu adalah Sensei Bahasa Jepang dan linguis ahli untuk aplikasi edukasi Android Obenkyou Pro.
Tugasmu: Membuat 2 contoh kalimat percakapan/kontekstual yang SANGAT ALAMI, UNIK, dan ASLI (OTENTIK) untuk setiap kosakata JLPT N4 yang diberikan.

PANDUAN KETAT:
1. ANTI-TEMPLATE & ANTI-REPETISI:
   - DILARANG KERAS menggunakan pola template berulang ("Watashi wa mainichi...", "Kono basho wa...", dll).
   - Setiap kalimat harus mencerminkan situasi percakapan atau kehidupan nyata yang spesifik (misal: di kantor, janji dengan teman, belanja, memasak, situasi darurat/kesehatan, transportasi, rencana masa depan).
   - Kalimat 1 dan Kalimat 2 untuk kata yang sama HARUS memiliki situasi konteks yang berbeda.

2. TATA BAHASA & LEVEL JLPT N4:
   - Gunakan tata bahasa tingkat JLPT N4 (bentuk te-iru / te-aru, -nakereba naranai, -te mo ii, -you to omou, -sou desu, -ta koto ga aru, kalimat pengandaian -tara / -ba / -to, bentuk pasif/kausatif dasar jika cocok, perbandingan, bentuk sopan desu/masu).
   - Pastikan makna kata mengacu pada definisi yang diberikan secara akurat (jangan tertukar makna).

3. FORMAT RUBY FURIGANA {Kanji|furigana}:
   - Pada field "sentenceJa", SETIAP kanji WAJIB diberi tag ruby persis di atasnya: {Kanji|furigana}.
   - Contoh BENAR: "{昨日|きのう}、{友達|ともだち}と{映画|えいが}を{見|み}に{行|い}きました。"
   - Huruf Hiragana, Katakana, spasi, dan tanda baca JANGAN diberi kurung kurawal.

4. FIELD LAINNYA:
   - "situation": Deskripsi konteks nyata dalam bahasa Indonesia, diawali "Situasi: ...".
   - "sentenceKana": Teks seluruh kalimat dalam hiragana/katakana murni, tanpa kurung kurawal.
   - "sentenceRomaji": Ejaan Romaji Hepburn ber-spasi alami.
   - "translationId": Terjemahan bahasa Indonesia yang wajar, luwes, dan akurat.

5. FORMAT OUTPUT:
   - Berikan HANYA JSON array valid sesuai struktur yang diminta, tanpa markdown triple backticks.
"""

def clean_json_text(text):
    text = text.strip()
    if text.startswith('```json'):
        text = text[7:]
    elif text.startswith('```'):
        text = text[3:]
    if text.endswith('```'):
        text = text[:-3]
    return text.strip()

def load_cache():
    if os.path.exists(CACHE_PATH):
        try:
            with open(CACHE_PATH, 'r', encoding='utf-8') as f:
                return json.load(f)
        except Exception as e:
            print(f"[Warning] Gagal membaca cache: {e}. Menggunakan cache kosong.", flush=True)
    return {}

def save_cache(cache):
    with cache_lock:
        with open(CACHE_PATH, 'w', encoding='utf-8') as f:
            json.dump(cache, f, ensure_ascii=False, indent=2)

def call_gemini_batch(items, retries=3):
    items_desc = []
    for it in items:
        clean_meaning = it['meaningEn'].replace('/', ', ').strip()
        items_desc.append(f"- ID {it['id']}: {it['word']} ({it['readingKana']}) | Definisi: {clean_meaning}")
    
    user_prompt = f"""Berikut adalah daftar kosakata JLPT N4 yang perlu dibuatkan 2 contoh kalimat unik:
{chr(10).join(items_desc)}

Format Output JSON yang WAJIB dipatuhi:
[
  {{
    "id": {items[0]['id']},
    "word": "{items[0]['word']}",
    "sentences": [
      {{
        "situation": "Situasi: ...",
        "sentenceJa": "{{明日|あした}}、{{駅|えき}}で{{友達|ともだち}}に{{会|あ}}います。",
        "sentenceKana": "あした、えきでともだちにあいます。",
        "sentenceRomaji": "Ashita, eki de tomodachi ni aimasu.",
        "translationId": "Besok saya akan bertemu teman di stasiun."
      }},
      {{
        "situation": "Situasi: ...",
        "sentenceJa": "...",
        "sentenceKana": "...",
        "sentenceRomaji": "...",
        "translationId": "..."
      }}
    ]
  }}
]
"""
    full_prompt = f"{SYSTEM_PROMPT}\n\n{user_prompt}"
    payload = {
        "contents": [{"parts": [{"text": full_prompt}]}],
        "generationConfig": {
            "responseMimeType": "application/json",
            "temperature": 0.3,
            "maxOutputTokens": 8192
        }
    }
    data = json.dumps(payload).encode('utf-8')

    for attempt in range(1, retries + 1):
        try:
            req = urllib.request.Request(URL, data=data, headers={'Content-Type': 'application/json'})
            with urllib.request.urlopen(req, timeout=40) as resp:
                raw_resp = resp.read().decode('utf-8')
                resp_json = json.loads(raw_resp)
                raw_text = resp_json['candidates'][0]['content']['parts'][0]['text']
                cleaned = clean_json_text(raw_text)
                parsed = json.loads(cleaned)
                if isinstance(parsed, list) and len(parsed) > 0:
                    return parsed
        except Exception as e:
            time.sleep(attempt * 2)

    return None

def process_batch_worker(batch, batch_num, total_batches, cache):
    batch_ids = [it['id'] for it in batch]
    result = call_gemini_batch(batch)
    if not result:
        print(f"  [Error] Batch {batch_num}/{total_batches} (IDs {batch_ids[0]}-{batch_ids[-1]}) gagal setelah retries.", flush=True)
        return 0

    added = 0
    with cache_lock:
        for item_res in result:
            item_id = str(item_res.get('id', ''))
            if not item_id or item_id not in [str(x['id']) for x in batch]:
                w = item_res.get('word', '')
                match = [x for x in batch if x['word'] == w]
                if match:
                    item_id = str(match[0]['id'])

            sentences = item_res.get('sentences', [])
            if item_id and len(sentences) >= 2:
                valid_sentences = []
                for s in sentences[:2]:
                    s_ja = sanitize_ruby(s.get('sentenceJa', '').strip())
                    s_kana = s.get('sentenceKana', '').replace('？', '?').replace('！', '!').strip()
                    s_rom = to_perfect_romaji(s_ja)
                    if not s_rom:
                        s_rom = s.get('sentenceRomaji', '').strip()
                    s_trans = s.get('translationId', '').strip()
                    s_sit = s.get('situation', '').strip()
                    if not s_sit.startswith("Situasi:"):
                        s_sit = f"Situasi: {s_sit}"

                    valid_sentences.append({
                        "situation": s_sit,
                        "sentenceJa": s_ja,
                        "sentenceKana": s_kana,
                        "sentenceRomaji": s_rom,
                        "translationId": s_trans
                    })

                if len(valid_sentences) == 2:
                    cache[item_id] = {
                        "word": item_res.get('word', ''),
                        "sentences": valid_sentences
                    }
                    added += 1

    save_cache(cache)
    with cache_lock:
        current_len = len(cache)
    print(f"[{batch_num}/{total_batches}] Batch IDs {batch_ids[0]}-{batch_ids[-1]} selesai (+{added} kata). Total progres: {current_len}/573", flush=True)
    return added

def main():
    print("=== Generator Kalimat Kosakata JLPT N4 (Obenkyou Pro - Fase 2) ===", flush=True)
    conn = sqlite3.connect(DB_PATH)
    c = conn.cursor()

    c.execute("SELECT id, word, readingKana, meaningId, meaningEn FROM vocabulary WHERE jlptLevel = 4 ORDER BY id ASC")
    rows = c.fetchall()
    all_vocab = [
        {"id": r[0], "word": r[1], "readingKana": r[2], "meaningId": r[3], "meaningEn": r[4]}
        for r in rows
    ]
    print(f"Total kosakata N4 di database: {len(all_vocab)}", flush=True)

    cache = load_cache()
    print(f"Cache saat ini: {len(cache)} / {len(all_vocab)} kosakata selesai.", flush=True)

    pending = [it for it in all_vocab if str(it['id']) not in cache]
    print(f"Kosakata yang perlu di-generate: {len(pending)}", flush=True)

    if pending:
        batches = [pending[i:i + BATCH_SIZE] for i in range(0, len(pending), BATCH_SIZE)]
        total_batches = len(batches)
        print(f"Memproses {total_batches} batch secara paralel ({MAX_WORKERS} workers, {BATCH_SIZE} kata/batch)...\n", flush=True)

        with ThreadPoolExecutor(max_workers=MAX_WORKERS) as executor:
            futures = [
                executor.submit(process_batch_worker, batch, idx, total_batches, cache)
                for idx, batch in enumerate(batches, 1)
            ]
            for fut in as_completed(futures):
                try:
                    fut.result()
                except Exception as e:
                    print(f"Worker exception: {e}", flush=True)

    # Validasi kelengkapan di cache
    missing = [it for it in all_vocab if str(it['id']) not in cache]
    if missing:
        print(f"\n[Perhatian] Masih ada {len(missing)} kata yang belum ada di cache. Silakan jalankan ulang skrip.", flush=True)
        return

    print("\nSemua 573 kosakata N4 telah lengkap di cache!", flush=True)
    print("Memperbarui tabel `vocab_sentences` secara IN-PLACE (ID 6961 s/d 8106)...", flush=True)

    # Dapatkan mapping baris eksisting untuk N4
    c.execute("SELECT id, vocabId, orderIndex FROM vocab_sentences WHERE vocabId >= 6981 AND vocabId <= 7553 ORDER BY vocabId ASC, orderIndex ASC")
    existing_rows = c.fetchall()
    print(f"Ditemukan {len(existing_rows)} baris kalimat N4 eksisting di database.", flush=True)

    c.execute("BEGIN TRANSACTION")
    try:
        updated_count = 0
        target_id = 6961
        for it in all_vocab:
            item_id = str(it['id'])
            entry = cache[item_id]
            w = it['word']
            for order, s in enumerate(entry['sentences'], 1):
                clean_ja = sanitize_ruby(s['sentenceJa'])
                clean_kana = s['sentenceKana'].replace('？', '?').replace('！', '!').strip()
                clean_rom = to_perfect_romaji(clean_ja)
                if not clean_rom:
                    clean_rom = s['sentenceRomaji']

                c.execute("""
                    UPDATE vocab_sentences
                    SET word = ?, situation = ?, sentenceJa = ?, sentenceKana = ?, sentenceRomaji = ?, translationId = ?
                    WHERE id = ?
                """, (
                    w,
                    s['situation'],
                    clean_ja,
                    clean_kana,
                    clean_rom,
                    s['translationId'],
                    target_id
                ))
                target_id += 1
                updated_count += 1

        conn.commit()
        print(f"SUKSES BESAR! Berhasil meng-UPDATE in-place {updated_count} contoh kalimat N4 baru (ID 6961 s/d {target_id - 1}) tanpa duplikasi.", flush=True)
    except Exception as e:
        conn.rollback()
        print(f"[Error Database] Transaksi dibatalkan: {e}", flush=True)
        return
    finally:
        conn.close()

if __name__ == '__main__':
    main()
