# -*- coding: utf-8 -*-
"""
Regenerate naturally spaced Romaji for all 16,276 sentences in `vocab_sentences`
using Janome morphological tokenizer + Pykakasi Hepburn conversion.
"""

import sqlite3
import re
import sys
import time
from janome.tokenizer import Tokenizer
import pykakasi

sys.stdout.reconfigure(encoding='utf-8')

DB_PATH = 'app/src/main/assets/databases/obenkyou_pro.db'

print(f"Loading Janome Tokenizer and Pykakasi...")
t = Tokenizer()
k = pykakasi.kakasi()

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
        
        # Punctuation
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
            
        # Particles
        if surface == 'は' and pos_major == '助詞':
            roms.append('wa')
            continue
        if surface == 'を' and pos_major == '助詞':
            roms.append('o')
            continue
        if surface == 'へ' and pos_major == '助詞':
            roms.append('e')
            continue
            
        # Reading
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
            
        # Suffix attachment:
        # Auxiliary verbs (た, ます, です, ない, たい), connective particles (て, で)
        if pos_major == '助動詞' or (pos_major == '助詞' and pos_sub1 == '接続助詞' and surface in ['て', 'で']):
            if roms:
                roms[-1] += rom
            else:
                roms.append(rom)
        elif pos_major == '動詞' and pos_sub1 == '非自立' and roms: # e.g. いる in しています
            roms[-1] += rom
        elif pos_sub1 == '接尾' and roms: # suffixes like さ, み, たち, がた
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
    c.execute("SELECT id, sentenceJa FROM vocab_sentences")
    rows = c.fetchall()
    total = len(rows)
    print(f"Total sentences to process: {total}")
    
    start_time = time.time()
    batch = []
    
    for i, (sid, sja) in enumerate(rows):
        rom = to_perfect_romaji(sja)
        batch.append((rom, sid))
        
        if len(batch) >= 500:
            c.executemany("UPDATE vocab_sentences SET sentenceRomaji = ? WHERE id = ?", batch)
            conn.commit()
            batch = []
            if (i + 1) % 2000 == 0 or (i + 1) == total:
                elapsed = time.time() - start_time
                print(f"Processed {i + 1}/{total} ({(i + 1)/elapsed:.1f} rows/s)...")
                
    if batch:
        c.executemany("UPDATE vocab_sentences SET sentenceRomaji = ? WHERE id = ?", batch)
        conn.commit()
        
    conn.close()
    print("All sentences updated with perfect spaced Romaji!")

if __name__ == '__main__':
    main()
