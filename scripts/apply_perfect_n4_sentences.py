# -*- coding: utf-8 -*-
"""
Terapkan kalimat N4 (dan re-verifikasi N5) dengan Ruby Furigana dan Spaced Romaji sempurna 100%.
Menggunakan extractor teks murni + tokenizer Janome + Pykakasi secara deterministik.
"""

import sqlite3
import json
import re
import sys
from janome.tokenizer import Tokenizer
import pykakasi

sys.stdout.reconfigure(encoding='utf-8')

DB_PATH = 'app/src/main/assets/databases/obenkyou_pro.db'

print("Menginisialisasi Janome Tokenizer dan Pykakasi...", flush=True)
t = Tokenizer()
k = pykakasi.kakasi()

def is_kanji(ch):
    return ('\u4e00' <= ch <= '\u9faf') or ch == '々'

def kata_to_hira(kata):
    return "".join(chr(ord(c) - 96) if 'ァ' <= c <= 'ン' else c for c in kata)

def extract_pure_kanji_text(raw_text):
    text = raw_text.lstrip('=').strip()
    text = text.replace('一緖', '一緒').replace('緖', '緒')
    # 1. Pasang kurung pembuka jika ada Kanji|furigana}
    text = re.sub(r'(?<!\{)([\u4e00-\u9faf]+)\|([^}]+)\}', r'{\1|\2}', text)
    # 2. Tangani nested braces
    while re.search(r'\{[^{}]*\{([^|}]+)\|[^}]+\}[^{}]*\}', text):
        text = re.sub(r'\{([^{}]*)\{([^|}]+)\|([^}]+)\}([^{}]*)\}', r'\1{\2|\3}\4', text)
    # 3. Sekarang hapus ruby untuk mendapatkan teks bersih murni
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

def main():
    conn = sqlite3.connect(DB_PATH)
    c = conn.cursor()

    # 1. Update N4 dari cache
    print("Membaca scripts/n4_sentences_cache.json...", flush=True)
    with open('scripts/n4_sentences_cache.json', 'r', encoding='utf-8') as f:
        cache_n4 = json.load(f)

    c.execute("SELECT id, word FROM vocabulary WHERE jlptLevel = 4 ORDER BY id ASC")
    vocab_n4 = c.fetchall()

    print(f"Mengupdate {len(vocab_n4)} kosakata N4 (ID 6961 s/d 8106) in-place...", flush=True)
    target_id = 6961
    c.execute("BEGIN TRANSACTION")

    for vid, word in vocab_n4:
        entry = cache_n4.get(str(vid))
        if not entry:
            print(f"Error: missing N4 cache for ID {vid}", flush=True)
            continue

        for oidx, s in enumerate(entry['sentences'], 1):
            perf_ja = clean_to_perfect_ruby(s['sentenceJa'])
            perf_rom = to_perfect_romaji(perf_ja)
            clean_kana = s['sentenceKana'].replace('？', '?').replace('！', '!').strip()
            sit = s['situation'].strip()
            trans = s['translationId'].strip()

            c.execute("""
                UPDATE vocab_sentences
                SET word = ?, situation = ?, sentenceJa = ?, sentenceKana = ?, sentenceRomaji = ?, translationId = ?
                WHERE id = ?
            """, (word, sit, perf_ja, clean_kana, perf_rom, trans, target_id))
            target_id += 1

    conn.commit()
    print(f"Sukses update N4! target_id akhir: {target_id - 1}.", flush=True)

    # 2. Re-sanitasi N5
    print("Membaca scripts/n5_sentences_cache.json untuk N5...", flush=True)
    with open('scripts/n5_sentences_cache.json', 'r', encoding='utf-8') as f:
        cache_n5 = json.load(f)

    c.execute("SELECT id, word FROM vocabulary WHERE jlptLevel = 5 ORDER BY id ASC")
    vocab_n5 = c.fetchall()

    target_id_n5 = 5791
    c.execute("BEGIN TRANSACTION")

    for vid, word in vocab_n5:
        entry = cache_n5.get(str(vid))
        if not entry:
            continue

        for oidx, s in enumerate(entry['sentences'], 1):
            perf_ja = clean_to_perfect_ruby(s['sentenceJa'])
            perf_rom = to_perfect_romaji(perf_ja)
            clean_kana = s['sentenceKana'].replace('？', '?').replace('！', '!').strip()
            sit = s['situation'].strip()
            trans = s['translationId'].strip()

            c.execute("""
                UPDATE vocab_sentences
                SET word = ?, situation = ?, sentenceJa = ?, sentenceKana = ?, sentenceRomaji = ?, translationId = ?
                WHERE id = ?
            """, (word, sit, perf_ja, clean_kana, perf_rom, trans, target_id_n5))
            target_id_n5 += 1

    conn.commit()
    print(f"Sukses update N5! target_id akhir: {target_id_n5 - 1}.", flush=True)
    conn.close()

if __name__ == '__main__':
    main()
