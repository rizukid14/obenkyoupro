import json
import gzip
import re
import sqlite3
import os

print("Testing Python data extraction...")

with open('obenkyou/kanji_raw.json', 'r', encoding='utf-8') as f:
    kanji_raw = json.load(f)

print(f"Loaded kanji_raw.json: {len(kanji_raw)} items")

with gzip.open('obenkyou/kanjidic2.xml.gz', 'rt', encoding='utf-8') as f:
    xml_data = f.read()

print(f"Loaded kanjidic2.xml: {len(xml_data)} chars")

char_regex = re.compile(r'<character>([\s\S]*?)</character>')
kanji_indices = {}

for match in char_regex.finditer(xml_data):
    block = match.group(1)
    lit = re.search(r'<literal>(.*?)</literal>', block)
    if not lit:
        continue
    kanji = lit.group(1)
    
    def get_ref(dr_type):
        m = re.search(rf'<dic_ref dr_type="{dr_type}">(\d+)</dic_ref>', block)
        return int(m.group(1)) if m else 0

    skip_m = re.search(r'<q_code qc_type="skip">([0-9-]+)</q_code>', block)
    skip = skip_m.group(1) if skip_m else ""

    kanji_indices[kanji] = {
        'skip': skip,
        'nelson_c': get_ref('nelson_c'),
        'nelson_n': get_ref('nelson_n'),
        'halpern_njecd': get_ref('halpern_njecd'),
        'halpern_kkld': get_ref('halpern_kkld'),
        'heisig': get_ref('heisig'),
        'kanji_in_context': get_ref('kanji_in_context'),
        'gakken': get_ref('gakken'),
        'maniette': get_ref('maniette'),
    }

print(f"Extracted dictionary indices for {len(kanji_indices)} characters")

# Check Joyo + JLPT kanji
selected_kanji = {}
for char, data in kanji_raw.items():
    grade = data.get('grade')
    jlpt = data.get('jlpt_new') or data.get('jlpt_old') or 0
    is_joyo = (grade is not None and 1 <= grade <= 8)
    has_jlpt = (jlpt and 1 <= jlpt <= 5)
    
    if is_joyo or has_jlpt:
        selected_kanji[char] = {
            'data': data,
            'indices': kanji_indices.get(char, {})
        }

print(f"Total Joyo + JLPT Kanji selected: {len(selected_kanji)}")
print("Sample 宇:", selected_kanji.get('宇'))
