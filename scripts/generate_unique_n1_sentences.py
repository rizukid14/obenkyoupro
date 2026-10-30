# -*- coding: utf-8 -*-
"""
Generator Kalimat Unik & Kontekstual JLPT N1 untuk Obenkyou Pro (Fase 5 - Final).
3.462 kosakata -> 6.924 contoh kalimat unik.
Fitur:
- Parallel workers (MAX_WORKERS = 6) dengan auto-retry
- Checkpointing JSON (scripts/n1_sentences_cache.json)
- Sanitasi Ruby {Kanji|furigana} otomatis via Janome + Pykakasi
- Spaced Hepburn Romaji otomatis via Janome
- Update 100% in-place pada ID eksisting (15143 s/d 22066)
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
CACHE_PATH = 'scripts/n1_sentences_cache.json'
API_KEY = os.environ.get('GEMINI_API_KEY', '')
MODEL_NAME = 'gemini-2.5-flash-lite'
URL = f'https://generativelanguage.googleapis.com/v1beta/models/{MODEL_NAME}:generateContent?key={API_KEY}'

BATCH_SIZE = 6
MAX_WORKERS = 6

cache_lock = threading.Lock()

print("Menginisialisasi Janome Tokenizer dan Pykakasi...", flush=True)
t = Tokenizer()
k = pykakasi.kakasi()

def is_kanji(ch):
    return ('\u4e00' <= ch <= '\u9faf') or ch == '々'

def kata_to_hira(kata):
    return "".join(chr(ord(c) - 96) if 'ァ' <= c <= 'ン' else c for c in kata)

def extract_pure_kanji_text(raw_text):
    if not raw_text:
        return ""
    text = raw_text.strip()
    # Normalisasi tanda kurung dan glitch LLM
    text = re.sub(r'\{([^|}]+)\|([^}\]]+)\]', r'{\1|\2}', text)
    text = text.replace('【', '').replace('】', '').replace('=', '').replace('"', '').replace('”', '').replace('“', '')
    text = text.replace(']', '}')
    text = text.replace('一緖', '一緒').replace('緖', '緒')
    text = re.sub(r'(?<!\{)([\u4e00-\u9faf]+)\|([^}]+)\}', r'{\1|\2}', text)
    while re.search(r'\{[^{}]*\{([^|}]+)\|[^}]+\}[^{}]*\}', text):
        text = re.sub(r'\{([^{}]*)\{([^|}]+)\|([^}]+)\}([^{}]*)\}', r'\1{\2|\3}\4', text)
    clean = re.sub(r'\{([^|}]+)\|[^}]+\}', r'\1', text)
    clean = clean.replace('{', '').replace('}', '').replace('|', '').strip()
    return clean

def align_token_ruby(surface, reading_kata):
    if not any(is_kanji(c) for c in surface):
        return surface
    
    if surface == '一緒' or surface == '一緖':
        return '{一緒|いっしょ}'
    
    if not reading_kata or reading_kata == '*':
        res = k.convert(surface)
        reading_hira = "".join(x['hira'] for x in res)
    else:
        reading_hira = kata_to_hira(reading_kata)

    if not reading_hira:
        return surface

    if all(is_kanji(c) for c in surface):
        return f"{{{surface}|{reading_hira}}}"

    for i in range(len(surface) - 1, 0, -1):
        if not is_kanji(surface[i]):
            suffix_kana = surface[i:]
            if reading_hira.endswith(suffix_kana):
                kanji_prefix = surface[:i]
                furi_prefix = reading_hira[:-len(suffix_kana)]
                if all(is_kanji(c) for c in kanji_prefix):
                    return f"{{{kanji_prefix}|{furi_prefix}}}{suffix_kana}"
                return align_token_ruby(kanji_prefix, furi_prefix) + suffix_kana
        else:
            break

    for i in range(1, len(surface)):
        if not is_kanji(surface[i - 1]):
            prefix_kana = surface[:i]
            if reading_hira.startswith(prefix_kana):
                kanji_suffix = surface[i:]
                furi_suffix = reading_hira[len(prefix_kana):]
                if all(is_kanji(c) for c in kanji_suffix):
                    return f"{prefix_kana}{{{kanji_suffix}|{furi_suffix}}}"
                return prefix_kana + align_token_ruby(kanji_suffix, furi_suffix)
        else:
            break

    return f"{{{surface}|{reading_hira}}}"

def clean_to_perfect_ruby(raw_text):
    pure_kanji = extract_pure_kanji_text(raw_text)
    tokens = list(t.tokenize(pure_kanji))
    result = []
    for tok in tokens:
        result.append(align_token_ruby(tok.surface, tok.reading))
    return "".join(result)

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

SYSTEM_PROMPT = """
Kamu adalah Sensei Bahasa Jepang dan linguis ahli untuk aplikasi edukasi Android Obenkyou Pro.
Tugasmu: Membuat 2 contoh kalimat percakapan/kontekstual yang SANGAT ALAMI, UNIK, dan ASLI (OTENTIK) untuk setiap kosakata JLPT N1 yang diberikan.

PANDUAN KETAT:
1. ANTI-TEMPLATE & ANTI-REPETISI:
   - DILARANG KERAS menggunakan pola template berulang ("Watashi wa mainichi...", "Kono basho wa...", dll).
   - Setiap kalimat harus mencerminkan wacana mendalam, jurnalisme, sastra, bisnis tingkat eksekutif, akademik, opini kritis, atau kehidupan bermasyarakat di Jepang tingkat N1 (Advanced).
   - Kalimat 1 dan Kalimat 2 untuk kata yang sama HARUS memiliki situasi konteks yang berbeda.

2. TATA BAHASA & LEVEL JLPT N1:
   - Gunakan tata bahasa tingkat JLPT N1 (pola 〜であれ, 〜とあれば, 〜ならでは, 〜をおいて他にない, 〜極まりない, 〜まじき, 〜に足る, 〜余儀なくされる, 〜を皮切りに, 〜にたえない, 〜たるもの, 〜そばから, 〜ともなると, 〜が早いか, ungkapan formal atau keigo yang elegan).
   - Pastikan part of speech dan arti kata digunakan dengan tepat.

3. FORMAT RUBY FURIGANA {Kanji|furigana}:
   - Pada field "sentenceJa", SETIAP kanji WAJIB diberi tag ruby persis di atasnya: {Kanji|furigana}.
   - Huruf Hiragana, Katakana, spasi, dan tanda baca JANGAN diberi kurung kurawal.

4. FIELD LAINNYA:
   - "situation": Deskripsi konteks nyata dalam bahasa Indonesia, diawali "Situasi: ...".
   - "sentenceKana": Teks seluruh kalimat dalam hiragana/katakana murni.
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
        clean_meaning = (it['meaningId'] or it['meaningEn']).replace('/', ', ').strip()
        items_desc.append(f"- ID {it['id']}: {it['word']} ({it['readingKana']}) | Makna: {clean_meaning} | EN: {it['meaningEn']}")
    
    user_prompt = f"""Berikut adalah daftar kosakata JLPT N1 yang perlu dibuatkan 2 contoh kalimat unik:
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
                    s_ja = s.get('sentenceJa', '').strip()
                    s_kana = s.get('sentenceKana', '').replace('？', '?').replace('！', '!').strip()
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
    print(f"[{batch_num}/{total_batches}] Batch IDs {batch_ids[0]}-{batch_ids[-1]} selesai (+{added} kata). Total progres: {current_len}/3462", flush=True)
    return added

def main():
    print("=== Generator Kalimat Kosakata JLPT N1 (Obenkyou Pro - Fase 5) ===", flush=True)
    conn = sqlite3.connect(DB_PATH)
    c = conn.cursor()

    c.execute("SELECT id, word, readingKana, meaningId, meaningEn FROM vocabulary WHERE jlptLevel = 1 ORDER BY id ASC")
    rows = c.fetchall()
    all_vocab = [
        {"id": r[0], "word": r[1], "readingKana": r[2], "meaningId": r[3], "meaningEn": r[4]}
        for r in rows
    ]
    print(f"Total kosakata N1 di database: {len(all_vocab)}", flush=True)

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

    missing = [it for it in all_vocab if str(it['id']) not in cache]
    if missing:
        print(f"\n[Perhatian] Masih ada {len(missing)} kata yang belum ada di cache. Silakan jalankan ulang skrip.", flush=True)
        return

    print("\nSemua 3.462 kosakata N1 telah lengkap di cache!", flush=True)
    print("Memperbarui tabel `vocab_sentences` secara IN-PLACE (ID 15143 s/d 22066) dengan ruby & romaji sempurna...", flush=True)

    c.execute("BEGIN TRANSACTION")
    try:
        updated_count = 0
        target_id = 15143
        for it in all_vocab:
            item_id = str(it['id'])
            entry = cache[item_id]
            w = it['word']
            for order, s in enumerate(entry['sentences'], 1):
                perf_ja = clean_to_perfect_ruby(s['sentenceJa'])
                perf_rom = to_perfect_romaji(perf_ja)
                clean_kana = s['sentenceKana'].replace('？', '?').replace('！', '!').strip()

                c.execute("""
                    UPDATE vocab_sentences
                    SET word = ?, situation = ?, sentenceJa = ?, sentenceKana = ?, sentenceRomaji = ?, translationId = ?
                    WHERE id = ?
                """, (
                    w,
                    s['situation'],
                    perf_ja,
                    clean_kana,
                    perf_rom,
                    s['translationId'],
                    target_id
                ))
                target_id += 1
                updated_count += 1

        conn.commit()
        print(f"SUKSES BESAR! Berhasil meng-UPDATE in-place {updated_count} contoh kalimat N1 baru (ID 15143 s/d {target_id - 1}) tanpa duplikasi.", flush=True)
    except Exception as e:
        conn.rollback()
        print(f"[Error Database] Transaksi dibatalkan: {e}", flush=True)
        return
    finally:
        conn.close()

if __name__ == '__main__':
    main()
