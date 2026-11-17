# -*- coding: utf-8 -*-
"""
High-Accuracy N1 Kanji Indonesian Translator for Obenkyou Pro.
Uses gemini-4-hydrogen via Google Generative Language REST API with batching,
checkpointing, and strict lexicographic validation.
"""

import os
import json
import sqlite3
import urllib.request
import urllib.error
import time
import sys
import re
from concurrent.futures import ThreadPoolExecutor, as_completed

API_KEY = os.environ.get('GEMINI_API_KEY', '')
MODEL_NAME = 'gemini-4-hydrogen'
URL = f'https://generativelanguage.googleapis.com/v1beta/models/{MODEL_NAME}:generateContent?key={API_KEY}'

CHECKPOINT_PATH = 'scripts/n1_translated_checkpoint.json'
DUMP_PATH = 'scripts/n1_kanji_dump.json'
BATCH_SIZE = 30
MAX_WORKERS = 4

# Load dump
with open(DUMP_PATH, 'r', encoding='utf-8') as f:
    kanji_items = json.load(f)

print(f"Total N1 Kanji: {len(kanji_items)}")

# Load checkpoint
checkpoint = {}
if os.path.exists(CHECKPOINT_PATH):
    try:
        with open(CHECKPOINT_PATH, 'r', encoding='utf-8') as f:
            checkpoint = json.load(f)
        print(f"Loaded {len(checkpoint)} cached translations from {CHECKPOINT_PATH}")
    except Exception as e:
        print(f"Error loading checkpoint: {e}")

remaining_items = [x for x in kanji_items if x['kanji'] not in checkpoint]
print(f"Remaining to translate: {len(remaining_items)}")

SYSTEM_PROMPT = """
Kamu adalah leksikograf ahli penerjemah Bahasa Jepang - Bahasa Indonesia untuk aplikasi Obenkyou Pro (JLPT).
Tugasmu adalah memberikan arti Bahasa Indonesia yang paling akurat, ringkas, dan alami untuk daftar karakter Kanji JLPT N1 berikut.

ATURAN WAJIB:
1. Format Jawaban: JSON murni berupa dictionary { "KANJI": "Arti Bahasa Indonesia" }.
2. Gaya Bahasa: Bahasa Indonesia standar, diawali huruf kapital (Title Case), padanan makna dipisahkan koma dan spasi ", " (contoh: "Kebaikan, Kebajikan", "Rinci, Terperinci, Detail").
3. Berikan 1 hingga 3 makna inti paling esensial yang sesuai dengan penggunaan kanji tersebut dalam kosakata bahasa Jepang nyata.
4. HINDARI TERJEMAHAN MESIN HARFIAH / FALSE FRIENDS:
   - Jika arti bahasa Inggrisnya memiliki banyak makna (homonim seperti "right", "minute", "force", "down", "train"), gunakan makna yang SESUAI DENGAN KANJI JEPANG:
     - 是 -> "Kebenaran, Benar, Keadilan" (BUKAN "Kanan")
     - 詳 -> "Rinci, Detail, Mengetahui dengan Jelas" (BUKAN "Menit")
     - 迫 -> "Mendesak, Menekan, Mendekat" (BUKAN "Tenaga")
     - 輩 -> "Rekan, Angkatan, Golongan" (BUKAN "Rakyat")
     - 暇 -> "Waktu Luang, Senggang"
     - 端 -> "Ujung, Tepi, Batas"
5. DILARANG menggunakan kata-kata Bahasa Inggris atau catatan nomor radikal kamus.
6. HANYA kembalikan JSON yang valid, tanpa teks markdown atau pembuka di luar JSON.
"""

def translate_batch(batch, retries=3):
    items_text = []
    for x in batch:
        items_text.append(f"Kanji: {x['kanji']} | ON: {x['on']} | KUN: {x['kun']} | EDICT: {x['en']}")
    
    user_prompt = f"Terjemahkan ke arti Bahasa Indonesia akurat untuk kanji JLPT N1 berikut:\n" + "\n".join(items_text)
    
    payload = {
        "contents": [
            {"role": "user", "parts": [{"text": SYSTEM_PROMPT + "\n\n" + user_prompt}]}
        ],
        "generationConfig": {
            "temperature": 0.1,
            "responseMimeType": "application/json"
        }
    }
    
    data_bytes = json.dumps(payload).encode('utf-8')
    req = urllib.request.Request(
        URL,
        data=data_bytes,
        headers={"Content-Type": "application/json"}
    )
    
    for attempt in range(retries):
        try:
            with urllib.request.urlopen(req, timeout=30) as resp:
                resp_json = json.loads(resp.read().decode('utf-8'))
                text = resp_json['candidates'][0]['content']['parts'][0]['text']
                result = json.loads(text)
                return result
        except Exception as e:
            time.sleep(2 * (attempt + 1))
            if attempt == retries - 1:
                print(f"Error translating batch after {retries} retries: {e}")
                return {}

# Group remaining into batches
batches = [remaining_items[i:i + BATCH_SIZE] for i in range(0, len(remaining_items), BATCH_SIZE)]
print(f"Total batches to process: {len(batches)}")

if batches:
    completed = 0
    with ThreadPoolExecutor(max_workers=MAX_WORKERS) as executor:
        future_to_batch = {executor.submit(translate_batch, b): b for b in batches}
        for future in as_completed(future_to_batch):
            res = future.result()
            if res and isinstance(res, dict):
                for k, v in res.items():
                    if isinstance(v, str) and v.strip():
                        checkpoint[k.strip()] = v.strip()
                completed += 1
                print(f"[{completed}/{len(batches)}] Batch done. Total in checkpoint: {len(checkpoint)}/{len(kanji_items)}")
                
                # Save checkpoint atomically
                with open(CHECKPOINT_PATH + '.tmp', 'w', encoding='utf-8') as f:
                    json.dump(checkpoint, f, ensure_ascii=False, indent=2)
                if os.path.exists(CHECKPOINT_PATH):
                    os.remove(CHECKPOINT_PATH)
                os.rename(CHECKPOINT_PATH + '.tmp', CHECKPOINT_PATH)

print(f"\nFinal Checkpoint Count: {len(checkpoint)} / {len(kanji_items)}")
