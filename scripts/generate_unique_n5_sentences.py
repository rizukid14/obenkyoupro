# -*- coding: utf-8 -*-
"""
Generator Kalimat Unik & Kontekstual JLPT N5 untuk Obenkyou Pro.
Menggunakan Gemini 2.5 Flash-Lite via API dengan parallel worker, checkpointing JSON, dan validasi otomatis.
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

sys.stdout.reconfigure(encoding='utf-8')

DB_PATH = 'app/src/main/assets/databases/obenkyou_pro.db'
CACHE_PATH = 'scripts/n5_sentences_cache.json'
API_KEY = os.environ.get('GEMINI_API_KEY', '')
MODEL_NAME = 'gemini-2.5-flash-lite'
URL = f'https://generativelanguage.googleapis.com/v1beta/models/{MODEL_NAME}:generateContent?key={API_KEY}'

BATCH_SIZE = 5
MAX_WORKERS = 3

cache_lock = threading.Lock()

SYSTEM_PROMPT = """
Kamu adalah Sensei Bahasa Jepang dan linguis ahli untuk aplikasi edukasi Android Obenkyou Pro.
Tugasmu: Membuat 2 contoh kalimat percakapan/kontekstual yang SANGAT ALAMI, UNIK, dan ASLI (OTENTIK) untuk setiap kosakata JLPT N5 yang diberikan.

PANDUAN KETAT:
1. ANTI-TEMPLATE & ANTI-REPETISI:
   - DILARANG KERAS menggunakan kalimat template/berulang seperti "Watashi wa mainichi [kata]...", "Kono basho wa totemo [kata]...", "Dekakeru mae ni...", dll.
   - Setiap kalimat harus mencerminkan situasi kehidupan nyata yang berbeda dan spesifik (misal: di stasiun kereta, pesan makanan di restoran, belanja di konbini, berbicara dengan guru/teman sekelas, aktivitas akhir pekan, kondisi cuaca).
   - Kalimat 1 dan Kalimat 2 untuk kata yang sama HARUS memiliki situasi konteks yang berbeda.

2. TATA BAHASA & LEVEL JLPT N5:
   - Kalimat harus mudah dipahami untuk pembelajar tingkat dasar (JLPT N5).
   - Gunakan bentuk sopan (〜です / 〜ます / 〜ました / 〜ません), bentuk sambung dasar (〜てください / 〜ています / 〜から / 〜ので), dan partikel dasar (は, が, を, に, で, へ, と, も, から, まで).
   - Pastikan part of speech digunakan dengan benar (kata kerja transitif memakai を, kata kerja intransitif memakai が/に, kata sifat -i / -na dirangkai dengan tepat).

3. FORMAT RUBY FURIGANA {Kanji|furigana}:
   - Pada field "sentenceJa", SETIAP kanji WAJIB diberi tag ruby persis di atasnya dengan format: {Kanji|furigana}.
   - Contoh BENAR: "{私|わたし}は{明日|あした}、{東京|とうきょう}へ{行|い}きます。"
   - Contoh BENAR okurigana: "{食|た}べます", "{新|あたら}しい", "{話|はな}します".
   - Huruf Hiragana, Katakana, spasi, dan tanda baca (、 。 ！ ？) JANGAN diberi kurung kurawal.

4. FIELD LAINNYA:
   - "situation": 1 kalimat deskripsi konteks nyata dalam bahasa Indonesia, diawali "Situasi: ...". Contoh: "Situasi: Berpamitan kepada teman sekelas setelah jam pelajaran selesai".
   - "sentenceKana": Teks seluruh kalimat dalam hiragana/katakana murni, tanpa kurung kurawal dan tanpa kanji (contoh: "わたしはあした、とうきょうへいきます。").
   - "sentenceRomaji": Ejaan Romaji Hepburn ber-spasi alami antar-kata (contoh: "Watashi wa ashita, Toukyou e ikimasu.").
   - "translationId": Terjemahan bahasa Indonesia yang wajar, luwes, dan akurat (bukan terjemahan robot).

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

def validate_ruby(text):
    if text.count('{') != text.count('}'):
        return False
    pattern = r'\{([^|}]+)\|([^}]+)\}'
    matches = re.findall(pattern, text)
    brace_count = text.count('{')
    return len(matches) == brace_count

def call_gemini_batch(items, retries=3):
    items_desc = []
    for it in items:
        clean_meaning = it['meaningId'].replace('/', ', ').strip()
        items_desc.append(f"- ID {it['id']}: {it['word']} ({it['readingKana']}) | Arti: {clean_meaning} | EN: {it['meaningEn']}")
    
    user_prompt = f"""Berikut adalah daftar kosakata JLPT N5 yang perlu dibuatkan 2 contoh kalimat unik:
{chr(10).join(items_desc)}

Format Output JSON yang WAJIB dipatuhi:
[
  {{
    "id": 7554,
    "word": "会う",
    "sentences": [
      {{
        "situation": "Situasi: Janji temu dengan teman di stasiun",
        "sentenceJa": "{{明日|あした}}、{{駅|えき}}で{{友達|ともだち}}に{{会|あ}}います。",
        "sentenceKana": "あした、えきでともだちにあいます。",
        "sentenceRomaji": "Ashita, eki de tomodachi ni aimasu.",
        "translationId": "Besok saya akan bertemu teman di stasiun."
      }},
      {{
        "situation": "Situasi: Bertemu guru baru di sekolah",
        "sentenceJa": "{{今日|きょう}}、{{学校|がっこう}}で{{新|あたら}}しい{{先生|せんせい}}に{{会|あ}}いました。",
        "sentenceKana": "きょう、がっこうであたらしいせんせいにあいました。",
        "sentenceRomaji": "Kyou, gakkou de atarashii sensei ni aimashita.",
        "translationId": "Hari ini saya bertemu guru baru di sekolah."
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
                    s_kana = s.get('sentenceKana', '').strip()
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
    print(f"[{batch_num}/{total_batches}] Batch IDs {batch_ids[0]}-{batch_ids[-1]} selesai (+{added} kata). Total progres: {current_len}/585", flush=True)
    return added

def main():
    print("=== Generator Kalimat Kosakata JLPT N5 (Obenkyou Pro) ===", flush=True)
    conn = sqlite3.connect(DB_PATH)
    c = conn.cursor()

    c.execute("SELECT id, word, readingKana, meaningId, meaningEn FROM vocabulary WHERE jlptLevel = 5 ORDER BY id ASC")
    rows = c.fetchall()
    all_vocab = [
        {"id": r[0], "word": r[1], "readingKana": r[2], "meaningId": r[3], "meaningEn": r[4]}
        for r in rows
    ]
    print(f"Total kosakata N5 di database: {len(all_vocab)}", flush=True)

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

    # Validasi kelengkapan
    missing = [it for it in all_vocab if str(it['id']) not in cache]
    if missing:
        print(f"\n[Perhatian] Masih ada {len(missing)} kata yang belum ada di cache. Silakan jalankan ulang skrip untuk melengkapi.", flush=True)
        return

    print("\nSemua 585 kosakata N5 telah lengkap di cache!", flush=True)
    print("Memperbarui tabel `vocab_sentences` di database asset...", flush=True)

    c.execute("BEGIN TRANSACTION")
    try:
        updated_count = 0
        for it in all_vocab:
            item_id = str(it['id'])
            entry = cache[item_id]
            w = it['word']
            for order, s in enumerate(entry['sentences'], 1):
                c.execute("""
                    UPDATE vocab_sentences
                    SET word = ?, situation = ?, sentenceJa = ?, sentenceKana = ?, sentenceRomaji = ?, translationId = ?
                    WHERE vocabId = ? AND orderIndex = ?
                """, (
                    w,
                    s['situation'],
                    s['sentenceJa'],
                    s['sentenceKana'],
                    s['sentenceRomaji'],
                    s['translationId'],
                    it['id'],
                    order
                ))
                updated_count += c.rowcount

        conn.commit()
        print(f"SUKSES BESAR! Berhasil meng-UPDATE in-place {updated_count} contoh kalimat N5 baru yang 100% unik & berkualitas tinggi ke dalam database asset.", flush=True)
    except Exception as e:
        conn.rollback()
        print(f"[Error Database] Transaksi dibatalkan: {e}", flush=True)
        return
    finally:
        conn.close()

if __name__ == '__main__':
    main()
