import os
import sys
import json
import gzip
import re
import sqlite3

sys.stdout.reconfigure(encoding='utf-8')

print("=== Starting Obenkyou Pro Complete Database Generator ===")

DB_PATH = os.path.join("obenkyou", "app", "src", "main", "assets", "databases", "obenkyou_pro.db")
os.makedirs(os.path.dirname(DB_PATH), exist_ok=True)
if os.path.exists(DB_PATH):
    os.remove(DB_PATH)

conn = sqlite3.connect(DB_PATH)
cursor = conn.cursor()

# 1. CREATE ALL ROOM TABLES
cursor.executescript("""
CREATE TABLE IF NOT EXISTS `kanji` (
    `kanji` TEXT NOT NULL,
    `onyomi` TEXT NOT NULL,
    `kunyomi` TEXT NOT NULL,
    `meaningId` TEXT NOT NULL,
    `meaningEn` TEXT NOT NULL,
    `jlptLevel` INTEGER NOT NULL,
    `grade` INTEGER NOT NULL,
    `rank` INTEGER NOT NULL,
    `skipCode` TEXT NOT NULL,
    `strokeCount` INTEGER NOT NULL,
    `nelsonClassic` INTEGER NOT NULL,
    `newNelson` INTEGER NOT NULL,
    `halpernNjecd` INTEGER NOT NULL,
    `halpernKkld` INTEGER NOT NULL,
    `rtkHeisig` INTEGER NOT NULL,
    `kanjiInContext` INTEGER NOT NULL,
    `aNewDictUsage` INTEGER NOT NULL,
    `lesKanjisTete` INTEGER NOT NULL,
    PRIMARY KEY(`kanji`)
);

CREATE TABLE IF NOT EXISTS `kanji_compounds` (
    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    `parentKanji` TEXT NOT NULL,
    `word` TEXT NOT NULL,
    `readingKana` TEXT NOT NULL,
    `readingRomaji` TEXT NOT NULL,
    `meaningId` TEXT NOT NULL,
    `meaningEn` TEXT NOT NULL,
    `frequencyOrder` INTEGER NOT NULL,
    FOREIGN KEY(`parentKanji`) REFERENCES `kanji`(`kanji`) ON UPDATE NO ACTION ON DELETE CASCADE
);
CREATE INDEX IF NOT EXISTS `index_kanji_compounds_parentKanji` ON `kanji_compounds` (`parentKanji`);

CREATE TABLE IF NOT EXISTS `vocabulary` (
    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    `word` TEXT NOT NULL,
    `readingKana` TEXT NOT NULL,
    `readingRomaji` TEXT NOT NULL,
    `meaningId` TEXT NOT NULL,
    `meaningEn` TEXT NOT NULL,
    `jlptLevel` INTEGER NOT NULL,
    `kanjiComponents` TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS `kana` (
    `id` TEXT NOT NULL,
    `character` TEXT NOT NULL,
    `romaji` TEXT NOT NULL,
    `type` TEXT NOT NULL,
    `category` TEXT NOT NULL,
    `row` TEXT NOT NULL,
    `orderIndex` INTEGER NOT NULL,
    PRIMARY KEY(`id`)
);

CREATE TABLE IF NOT EXISTS `numbers` (
    `id` TEXT NOT NULL,
    `arabic` TEXT NOT NULL,
    `kanji` TEXT NOT NULL,
    `kana` TEXT NOT NULL,
    `romaji` TEXT NOT NULL,
    `meaningId` TEXT NOT NULL,
    `category` TEXT NOT NULL,
    `orderIndex` INTEGER NOT NULL,
    PRIMARY KEY(`id`)
);

CREATE TABLE IF NOT EXISTS `particles` (
    `particle` TEXT NOT NULL,
    `functionSummary` TEXT NOT NULL,
    `explanationId` TEXT NOT NULL,
    `exampleJa` TEXT NOT NULL,
    `exampleKana` TEXT NOT NULL,
    `exampleRomaji` TEXT NOT NULL,
    `exampleId` TEXT NOT NULL,
    `testOptions` TEXT NOT NULL,
    `jlptLevel` INTEGER NOT NULL DEFAULT 5,
    PRIMARY KEY(`particle`)
);

CREATE TABLE IF NOT EXISTS `grammar` (
    `id` TEXT NOT NULL,
    `title` TEXT NOT NULL,
    `formula` TEXT NOT NULL,
    `meaningId` TEXT NOT NULL,
    `jlptLevel` INTEGER NOT NULL,
    `explanationId` TEXT NOT NULL,
    `exampleJa` TEXT NOT NULL,
    `exampleKana` TEXT NOT NULL,
    `exampleId` TEXT NOT NULL,
    PRIMARY KEY(`id`)
);

CREATE TABLE IF NOT EXISTS `user_stats` (
    `itemId` TEXT NOT NULL,
    `category` TEXT NOT NULL,
    `statisticalWeight` INTEGER NOT NULL,
    `correctCount` INTEGER NOT NULL,
    `wrongCount` INTEGER NOT NULL,
    `lastTestedAt` INTEGER NOT NULL,
    PRIMARY KEY(`itemId`)
);

CREATE TABLE IF NOT EXISTS room_master_table (
    id INTEGER PRIMARY KEY,
    identity_hash TEXT
);
INSERT OR REPLACE INTO room_master_table (id, identity_hash) VALUES (42, '437b37b765d76f0cac9c8be7f8cd9b25');
PRAGMA user_version = 3;
""")
conn.commit()
print("Initialized SQLite schema and Room master table.")

# Kana to Romaji helper
KANA_ROMAJI_MAP = {
    'あ': 'a', 'い': 'i', 'う': 'u', 'え': 'e', 'お': 'o',
    'か': 'ka', 'き': 'ki', 'く': 'ku', 'け': 'ke', 'こ': 'ko',
    'さ': 'sa', 'し': 'shi', 'す': 'su', 'せ': 'se', 'そ': 'so',
    'た': 'ta', 'ち': 'chi', 'つ': 'tsu', 'て': 'te', 'と': 'to',
    'な': 'na', 'に': 'ni', 'ぬ': 'nu', 'ね': 'ne', 'の': 'no',
    'は': 'ha', 'ひ': 'hi', 'ふ': 'fu', 'へ': 'he', 'ほ': 'ho',
    'ま': 'ma', 'み': 'mi', 'む': 'mu', 'め': 'me', 'も': 'mo',
    'や': 'ya', 'ゆ': 'yu', 'よ': 'yo',
    'ら': 'ra', 'り': 'ri', 'る': 'ru', 'れ': 're', 'ろ': 'ro',
    'わ': 'wa', 'を': 'wo', 'ん': 'n',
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

# Add katakana equivalent
for hira, rom in list(KANA_ROMAJI_MAP.items()):
    kata = "".join(chr(ord(c) + 96) if 'ぁ' <= c <= 'ん' else c for c in hira)
    KANA_ROMAJI_MAP[kata] = rom

def kana_to_romaji(kana_text):
    if not kana_text:
        return ""
    res = []
    i = 0
    text = kana_text.replace('・', ' ').replace('/', ' / ')
    while i < len(text):
        if i + 1 < len(text) and text[i:i+2] in KANA_ROMAJI_MAP:
            res.append(KANA_ROMAJI_MAP[text[i:i+2]])
            i += 2
        elif text[i] == 'っ' or text[i] == 'ッ':
            if i + 1 < len(text):
                nxt = kana_to_romaji(text[i+1:i+2])
                res.append(nxt[:1] if nxt else 't')
            else:
                res.append('t')
            i += 1
        elif text[i] == 'ー':
            if res and res[-1][-1] in 'aiueo':
                res.append(res[-1][-1])
            i += 1
        elif text[i] in KANA_ROMAJI_MAP:
            res.append(KANA_ROMAJI_MAP[text[i]])
            i += 1
        else:
            res.append(text[i])
            i += 1
    return "".join(res)

# English to Indonesian dictionary for core learning concepts
EN_ID_DICT = {
    'one': 'satu', 'two': 'dua', 'three': 'tiga', 'four': 'empat', 'five': 'lima',
    'six': 'enam', 'seven': 'tujuh', 'eight': 'delapan', 'nine': 'sembilan', 'ten': 'sepuluh',
    'hundred': 'ratus', 'thousand': 'ribu', 'ten thousand': 'sepuluh ribu',
    'day': 'hari', 'sun': 'matahari', 'japan': 'jepang', 'moon': 'bulan', 'month': 'bulan',
    'fire': 'api', 'water': 'air', 'tree': 'pohon', 'wood': 'kayu', 'gold': 'emas', 'money': 'uang',
    'soil': 'tanah', 'earth': 'bumi', 'person': 'orang', 'people': 'rakyat / orang',
    'child': 'anak', 'woman': 'wanita', 'man': 'pria', 'mountain': 'gunung', 'river': 'sungai',
    'eye': 'mata', 'mouth': 'mulut', 'hand': 'tangan', 'foot': 'kaki', 'leg': 'kaki',
    'ear': 'telinga', 'heart': 'hati / jantung', 'mind': 'pikiran', 'spirit': 'semangat',
    'power': 'kekuatan', 'force': 'tenaga', 'dog': 'anjing', 'cat': 'kucing', 'fish': 'ikan',
    'bird': 'burung', 'flower': 'bunga', 'rain': 'hujan', 'snow': 'salju', 'wind': 'angin',
    'cloud': 'awan', 'sky': 'langit', 'heaven': 'surga / langit', 'sea': 'laut', 'ocean': 'samudra',
    'book': 'buku', 'origin': 'asal', 'main': 'utama', 'study': 'belajar', 'learning': 'ilmu / belajar',
    'school': 'sekolah', 'student': 'murid / mahasiswa', 'teacher': 'guru / guru besar',
    'life': 'kehidupan', 'birth': 'kelahiran', 'live': 'hidup', 'ahead': 'depan / sebelumnya',
    'before': 'sebelum', 'after': 'setelah', 'front': 'depan', 'back': 'belakang', 'behind': 'belakang',
    'left': 'kiri', 'right': 'kanan', 'up': 'atas', 'above': 'atas', 'down': 'bawah', 'below': 'bawah',
    'middle': 'tengah', 'inside': 'dalam', 'outside': 'luar', 'big': 'besar', 'small': 'kecil',
    'high': 'tinggi', 'expensive': 'mahal', 'low': 'rendah', 'cheap': 'murah', 'long': 'panjang',
    'short': 'pendek', 'new': 'baru', 'old': 'lama / tua', 'good': 'baik / bagus', 'bad': 'buruk',
    'eat': 'makan', 'drink': 'minum', 'see': 'melihat', 'look': 'melihat', 'hear': 'mendengar',
    'listen': 'mendengar', 'speak': 'berbicara', 'talk': 'berbicara', 'say': 'berkata',
    'write': 'menulis', 'read': 'membaca', 'go': 'pergi', 'come': 'datang', 'return': 'kembali / pulang',
    'buy': 'membeli', 'sell': 'menjual', 'meet': 'bertemu', 'stand': 'berdiri', 'sit': 'duduk',
    'enter': 'masuk', 'exit': 'keluar', 'walk': 'berjalan', 'run': 'berlari', 'stop': 'berhenti',
    'time': 'waktu', 'hour': 'jam', 'minute': 'menit', 'second': 'detik', 'year': 'tahun',
    'now': 'sekarang', 'today': 'hari ini', 'tomorrow': 'besok', 'yesterday': 'kemarin',
    'week': 'minggu', 'friend': 'teman', 'family': 'keluarga', 'father': 'ayah', 'mother': 'ibu',
    'brother': 'saudara laki-laki', 'sister': 'saudara perempuan', 'house': 'rumah', 'room': 'kamar',
    'car': 'mobil', 'train': 'kereta', 'station': 'stasiun', 'road': 'jalan', 'street': 'jalan',
    'country': 'negara', 'city': 'kota', 'town': 'kota kecil', 'village': 'desa',
    'eaves': 'atap', 'roof': 'langit-langit', 'universe': 'alam semesta', 'cosmos': 'kosmos',
    'placement': 'meletakkan', 'put': 'menaruh', 'set': 'memasang', 'nation': 'bangsa',
    'citizen': 'warga negara', 'democracy': 'demokrasi', 'position': 'posisi / lokasi',
    'location': 'lokasi', 'every day': 'setiap hari', 'adult': 'orang dewasa', 'college': 'perguruan tinggi',
    'university': 'universitas', 'japanese person': 'orang jepang', 'space': 'ruang angkasa'
}

def translate_to_id(english_text):
    if not english_text:
        return ""
    parts = [p.strip().lower() for p in re.split(r'[,;/]+', english_text) if p.strip()]
    id_parts = []
    for p in parts:
        if p in EN_ID_DICT:
            id_parts.append(EN_ID_DICT[p])
        else:
            # check single word match
            words = p.split()
            if len(words) == 1 and words[0] in EN_ID_DICT:
                id_parts.append(EN_ID_DICT[words[0]])
    if id_parts:
        # Title case first letter
        unique = list(dict.fromkeys(id_parts))
        res = " / ".join(unique)
        return res[:1].upper() + res[1:]
    # Fallback to Title Cased English with clear label
    return english_text.title()

# 2. LOAD KANJI RAW & KANJIDIC2
print("Loading KANJIDIC2 XML and Kanji Data...")
with open('obenkyou/kanji_raw.json', 'r', encoding='utf-8') as f:
    kanji_raw = json.load(f)

with gzip.open('obenkyou/kanjidic2.xml.gz', 'rt', encoding='utf-8') as f:
    xml_data = f.read()

char_regex = re.compile(r'<character>([\s\S]*?)</character>')
kanji_indices = {}

for match in char_regex.finditer(xml_data):
    block = match.group(1)
    lit = re.search(r'<literal>(.*?)</literal>', block)
    if not lit:
        continue
    kanji_char = lit.group(1)
    
    def get_ref(dr_type):
        m = re.search(rf'<dic_ref dr_type="{dr_type}">(\d+)</dic_ref>', block)
        return int(m.group(1)) if m else 0

    skip_m = re.search(r'<q_code qc_type="skip">([0-9-]+)</q_code>', block)
    skip = skip_m.group(1) if skip_m else ""

    kanji_indices[kanji_char] = {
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

kanji_rows = []
inserted_kanji_set = set()

for char, data in kanji_raw.items():
    grade = data.get('grade')
    jlpt = data.get('jlpt_new') or data.get('jlpt_old') or 0
    is_joyo = (grade is not None and 1 <= grade <= 8)
    has_jlpt = (jlpt and 1 <= jlpt <= 5)
    
    if not (is_joyo or has_jlpt):
        continue

    # Map JLPT level: if 0, infer from Joyo grade
    final_jlpt = jlpt
    if final_jlpt == 0:
        if grade in [1, 2]: final_jlpt = 5
        elif grade in [3, 4]: final_jlpt = 4
        elif grade in [5, 6]: final_jlpt = 3
        elif grade == 8: final_jlpt = 2
        else: final_jlpt = 1

    onyomi = ", ".join(data.get('readings_on', []))
    kunyomi = ", ".join(data.get('readings_kun', []))
    if not kunyomi:
        kunyomi = "-"
    if not onyomi:
        onyomi = "-"

    meanings_en = ", ".join(data.get('meanings', [])[:4])
    meaning_id = translate_to_id(meanings_en)
    
    idx = kanji_indices.get(char, {})
    rank = data.get('freq') or 9999
    grade_val = grade if grade is not None else 9
    stroke_val = data.get('strokes') or 1
    skip_val = idx.get('skip', '')

    kanji_rows.append((
        char,
        onyomi,
        kunyomi,
        meaning_id,
        meanings_en,
        final_jlpt,
        grade_val,
        rank,
        skip_val,
        stroke_val,
        idx.get('nelson_c', 0),
        idx.get('nelson_n', 0),
        idx.get('halpern_njecd', 0),
        idx.get('halpern_kkld', 0),
        idx.get('heisig', 0),
        idx.get('kanji_in_context', 0),
        idx.get('gakken', 0),
        idx.get('maniette', 0)
    ))
    inserted_kanji_set.add(char)

print(f"Prepared {len(kanji_rows)} Kanji entries. Inserting into DB...")
cursor.executemany("""
INSERT INTO `kanji` VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)
""", kanji_rows)
conn.commit()
print("Kanji insertion complete.")

# 3. LOAD JMDICT & GENERATE COMPOUNDS
print("Processing JMdict common compounds...")
with open('obenkyou/jmdict_extracted/jmdict-eng-common-3.6.2.json', 'r', encoding='utf-8') as f:
    jmdict = json.load(f)

words = jmdict.get('words', [])
compound_rows = []
kanji_compound_count = {}

for w in words:
    kanji_entries = w.get('kanji', [])
    kana_entries = w.get('kana', [])
    sense_entries = w.get('sense', [])

    if not kanji_entries or not kana_entries or not sense_entries:
        continue

    word_text = kanji_entries[0].get('text', '')
    reading_kana = kana_entries[0].get('text', '')
    
    glosses = []
    for s in sense_entries:
        for g in s.get('gloss', []):
            t = g.get('text')
            if t: glosses.append(t)
    
    meaning_en = ", ".join(glosses[:3])
    if not word_text or not meaning_en:
        continue

    reading_romaji = kana_to_romaji(reading_kana)
    meaning_id = translate_to_id(meaning_en)

    unique_kanji_in_word = set([c for c in word_text if c in inserted_kanji_set])
    for parent_k in unique_kanji_in_word:
        curr_count = kanji_compound_count.get(parent_k, 0)
        if curr_count >= 6:  # limit to top 6 authentic compounds per kanji
            continue
        kanji_compound_count[parent_k] = curr_count + 1
        compound_rows.append((
            None,
            parent_k,
            word_text,
            reading_kana,
            reading_romaji,
            meaning_id,
            meaning_en,
            curr_count + 1
        ))

print(f"Generated {len(compound_rows)} Kanji Compound entries. Inserting into DB...")
cursor.executemany("""
INSERT INTO `kanji_compounds` VALUES (?,?,?,?,?,?,?,?)
""", compound_rows)
conn.commit()
print("Compounds insertion complete.")

# 4. LOAD VOCABULARY
print("Processing JLPT Vocabulary...")
with open('obenkyou/vocab_raw.json', 'r', encoding='utf-8') as f:
    vocab_raw = json.load(f)

vocab_rows = []
jmdict_lookup = {}
for w in words:
    if w.get('kanji'):
        k_txt = w['kanji'][0].get('text')
        if k_txt and k_txt not in jmdict_lookup:
            kana_txt = w['kana'][0].get('text', '') if w.get('kana') else ''
            glosses = [g.get('text') for s in w.get('sense', []) for g in s.get('gloss', []) if g.get('text')]
            jmdict_lookup[k_txt] = (kana_txt, ", ".join(glosses[:3]))

for word_text, entries in vocab_raw.items():
    if not entries:
        continue
    first_entry = entries[0]
    reading_kana = first_entry.get('reading', '')
    jlpt_level = first_entry.get('level', 5)

    meaning_en = ""
    if word_text in jmdict_lookup:
        meaning_en = jmdict_lookup[word_text][1]
        if not reading_kana:
            reading_kana = jmdict_lookup[word_text][0]
    
    if not meaning_en:
        meaning_en = f"JLPT N{jlpt_level} vocabulary"

    reading_romaji = kana_to_romaji(reading_kana)
    meaning_id = translate_to_id(meaning_en)
    
    # Extract kanji components
    kanji_comps = [c for c in word_text if '\u4e00' <= c <= '\u9faf']
    kanji_components_str = ",".join(kanji_comps)

    vocab_rows.append((
        None,
        word_text,
        reading_kana,
        reading_romaji,
        meaning_id,
        meaning_en,
        jlpt_level,
        kanji_components_str
    ))

print(f"Prepared {len(vocab_rows)} Vocabulary entries. Inserting into DB...")
cursor.executemany("""
INSERT INTO `vocabulary` VALUES (?,?,?,?,?,?,?,?)
""", vocab_rows)
conn.commit()
print("Vocabulary insertion complete.")

# 5. INSERT KANA, NUMBERS, PARTICLES, GRAMMAR
print("Inserting Kana, Numbers, Particles, Grammar...")

# Hiragana Seion, Dakuon, Yoon
hira_seion = [
    ("あ","a"),("い","i"),("う","u"),("え","e"),("お","o"),
    ("か","ka"),("き","ki"),("く","ku"),("け","ke"),("こ","ko"),
    ("さ","sa"),("し","shi"),("す","su"),("せ","se"),("そ","so"),
    ("た","ta"),("ち","chi"),("つ","tsu"),("て","te"),("と","to"),
    ("な","na"),("に","ni"),("ぬ","nu"),("ね","ne"),("の","no"),
    ("は","ha"),("ひ","hi"),("ふ","fu"),("へ","he"),("ほ","ho"),
    ("ま","ma"),("み","mi"),("む","mu"),("め","me"),("も","mo"),
    ("や","ya"),("ゆ","yu"),("よ","yo"),
    ("ら","ra"),("り","ri"),("る","ru"),("れ","re"),("ろ","ro"),
    ("わ","wa"),("を","wo"),("ん","n")
]
hira_dakuon = [
    ("が","ga"),("ぎ","gi"),("ぐ","gu"),("げ","ge"),("ご","go"),
    ("ざ","za"),("じ","ji"),("ず","zu"),("ぜ","ze"),("ぞ","zo"),
    ("だ","da"),("ぢ","ji"),("づ","zu"),("で","de"),("ど","do"),
    ("ば","ba"),("び","bi"),("ぶ","bu"),("べ","be"),("ぼ","bo"),
    ("ぱ","pa"),("ぴ","pi"),("ぷ","pu"),("ぺ","pe"),("ぽ","po")
]
hira_yoon = [
    ("きゃ","kya"),("きゅ","kyu"),("きょ","kyo"),
    ("しゃ","sha"),("しゅ","shu"),("しょ","sho"),
    ("ちゃ","cha"),("ちゅ","chu"),("ちょ","cho"),
    ("にゃ","nya"),("にゅ","nyu"),("にょ","nyo"),
    ("ひゃ","hya"),("ひゅ","hyu"),("ひょ","hyo"),
    ("みゃ","mya"),("みゅ","myu"),("みょ","myo"),
    ("りゃ","rya"),("りゅ","ryu"),("りょ","ryo"),
    ("ぎゃ","gya"),("ぎゅ","gyu"),("ぎょ","gyo"),
    ("じゃ","ja"),("じゅ","ju"),("じょ","jo"),
    ("びゃ","bya"),("びゅ","byu"),("びょ","byo"),
    ("ぴゃ","pya"),("ぴゅ","pyu"),("ぴょ","pyo")
]

kana_rows = []
order = 0
for ch, ro in hira_seion:
    kana_rows.append((f"hira_s_{order}_{ro}", ch, ro, "HIRAGANA", "SEION", ro[0].upper(), order))
    order += 1
for ch, ro in hira_dakuon:
    kana_rows.append((f"hira_d_{order}_{ro}", ch, ro, "HIRAGANA", "DAKUON", ro[0].upper(), order))
    order += 1
for ch, ro in hira_yoon:
    kana_rows.append((f"hira_y_{order}_{ro}", ch, ro, "HIRAGANA", "YOON", ro[0].upper(), order))
    order += 1

# Katakana equivalents
def to_kata(h):
    return "".join(chr(ord(c) + 96) if 'ぁ' <= c <= 'ん' else c for c in h)

for ch, ro in hira_seion:
    kch = to_kata(ch)
    kana_rows.append((f"kata_s_{order}_{ro}", kch, ro, "KATAKANA", "SEION", ro[0].upper(), order))
    order += 1
for ch, ro in hira_dakuon:
    kch = to_kata(ch)
    kana_rows.append((f"kata_d_{order}_{ro}", kch, ro, "KATAKANA", "DAKUON", ro[0].upper(), order))
    order += 1
for ch, ro in hira_yoon:
    kch = to_kata(ch)
    kana_rows.append((f"kata_y_{order}_{ro}", kch, ro, "KATAKANA", "YOON", ro[0].upper(), order))
    order += 1

cursor.executemany("INSERT INTO `kana` VALUES (?,?,?,?,?,?,?)", kana_rows)

# Numbers
number_rows = [
    ("num_1", "1", "一", "いち", "ichi", "Satu", "BASIC", 1),
    ("num_2", "2", "二", "に", "ni", "Dua", "BASIC", 2),
    ("num_3", "3", "三", "さん", "san", "Tiga", "BASIC", 3),
    ("num_4", "4", "四", "よん / し", "yon / shi", "Empat", "BASIC", 4),
    ("num_5", "5", "五", "ご", "go", "Lima", "BASIC", 5),
    ("num_6", "6", "六", "ろく", "roku", "Enam", "BASIC", 6),
    ("num_7", "7", "七", "なな / しち", "nana / shichi", "Tujuh", "BASIC", 7),
    ("num_8", "8", "八", "はち", "hachi", "Delapan", "BASIC", 8),
    ("num_9", "9", "九", "きゅう / く", "kyū / ku", "Sembilan", "BASIC", 9),
    ("num_10", "10", "十", "じゅう", "jū", "Sepuluh", "BASIC", 10),
    ("num_11", "11", "十一", "じゅういち", "jūichi", "Sebelas", "BASIC", 11),
    ("num_12", "12", "十二", "じゅうに", "jūni", "Dua belas", "BASIC", 12),
    ("num_20", "20", "二十", "にじゅう", "nijū", "Dua puluh", "BASIC", 20),
    ("num_30", "30", "三十", "さんじゅう", "sanjū", "Tiga puluh", "BASIC", 30),
    ("num_50", "50", "五十", "ごじゅう", "gojū", "Lima puluh", "BASIC", 50),
    ("num_100", "100", "百", "ひゃく", "hyaku", "Seratus", "BASIC", 100),
    ("num_300", "300", "三百", "さんびゃく", "sanbyaku", "Tiga ratus", "BASIC", 300),
    ("num_600", "600", "六百", "ろっぴゃく", "roppyaku", "Enam ratus", "BASIC", 600),
    ("num_800", "800", "八百", "はっぴゃく", "happyaku", "Delapan ratus", "BASIC", 800),
    ("num_1000", "1,000", "千", "せん", "sen", "Seribu", "BASIC", 1000),
    ("num_3000", "3,000", "三千", "さんぜん", "sanzen", "Tiga ribu", "BASIC", 3000),
    ("num_8000", "8,000", "八千", "はっせん", "hassen", "Delapan ribu", "BASIC", 8000),
    ("num_10000", "10,000", "一万", "いちまん", "ichiman", "Sepuluh ribu", "LARGE_NUMBERS", 10000),
    ("num_100000", "100,000", "十万", "じゅうまん", "jūman", "Seratus ribu", "LARGE_NUMBERS", 100000),
    ("num_1000000", "1,000,000", "百万", "ひゃくまん", "hyakuman", "Satu juta", "LARGE_NUMBERS", 1000000),
    ("num_100000000", "100,000,000", "一億", "いちおく", "ichioku", "Seratus juta", "LARGE_NUMBERS", 100000000)
]
cursor.executemany("INSERT INTO `numbers` VALUES (?,?,?,?,?,?,?,?)", number_rows)

# Particles
particle_rows = [
    ("は", "Penanda Topik Utama Kalimat", "Partikel 'wa' (ditulis は) digunakan untuk menandai subjek pembicaraan utama atau topik yang sedang dibahas.", "私 [ は ] 学生です。", "わたし [ は ] がくせいです。", "Watashi [ wa ] gakusei desu.", "Saya adalah seorang pelajar.", "は,が,を,に"),
    ("が", "Penanda Subjek Spesifik / Penegas Informasi Baru", "Partikel 'ga' (が) menegaskan pelaku spesifik yang melakukan tindakan atau subjek kata sifat.", "雨 [ が ] 降っています。", "あめ [ が ] ふっています。", "Ame [ ga ] futte imasu.", "Hujan sedang turun.", "が,は,を,で"),
    ("を", "Penanda Objek Penderita Tindakan (Akusatif)", "Partikel 'o' (ditulis を) menandakan benda/objek langsung yang dikenai pekerjaan oleh kata kerja transitif.", "ご飯 [ を ] 食べます。", "ごはん [ を ] たべます。", "Gohan [ o ] tabemasu.", "Makan nasi.", "を,に,で,へ"),
    ("に", "Penanda Waktu, Tujuan Lokasi, atau Arah Kedatangan", "Partikel 'ni' (に) dipakai untuk waktu tertentu, tujuan kedatangan, atau penerima objek.", "七時 [ に ] 起きます。", "しちじ [ に ] おきます。", "Shichiji [ ni ] okimasu.", "Bangun pada jam tujuh.", "に,で,へ,を"),
    ("で", "Penanda Tempat Terjadinya Aksi atau Alat / Sarana Transportasi", "Partikel 'de' (def) menunjukkan lokasi di mana aktivitas berlangsung atau alat yang dipakai.", "図書館 [ で ] 勉強します。", "としょかん [ で ] べんきょうします。", "Toshokan [ de ] benkyō shimasu.", "Belajar di perpustakaan.", "で,に,を,は"),
    ("へ", "Penanda Arah Tujuan Pergerakan", "Partikel 'e' (ditulis へ) menunjukkan arah ke mana seseorang atau kendaraan sedang menuju.", "日本 [ へ ] 行きます。", "にほん [ へ ] いきます。", "Nihon [ e ] ikimasu.", "Pergi menuju Jepang.", "へ,に,で,を"),
    ("と", "Penanda 'Dan' (Penyambung Benda Tertutup) atau 'Bersama'", "Partikel 'to' (と) digunakan untuk menghubungkan kata benda secara lengkap atau bermakna bersama seseorang.", "友だち [ と ] 遊びます。", "ともだち [ と ] あそびます。", "Tomodachi [ to ] asobimasu.", "Bermain bersama teman.", "と,も,や,に"),
    ("も", "Penanda 'Juga' / 'Pun'", "Partikel 'mo' (も) menggantikan は, が, atau を untuk menyatakan bahwa sesuatu juga sama seperti sebelumnya.", "私 [ も ] 行きます。", "わたし [ も ] いきます。", "Watashi [ mo ] ikimasu.", "Saya juga ikut pergi.", "も,は,が,と"),
    ("から", "Penanda Titik Awal Waktu atau Asal Tempat ('Dari')", "Partikel 'kara' (から) menandai titik keberangkatan waktu atau lokasi mula-mula.", "九時 [ から ] 働きます。", "くじ [ から ] はたらきます。", "Kuji [ kara ] hatarakimasu.", "Bekerja dari jam 9.", "から,まで,に,で"),
    ("まで", "Penanda Titik Akhir Waktu atau Batas Wilayah ('Sampai')", "Partikel 'made' (まで) menandai batas waktu akhir atau ujung tempat pencapaian.", "東京 [ まで ] 行きます。", "とうきょう [ まで ] いきます。", "Tōkyō [ made ] ikimasu.", "Pergi sampai ke Tokyo.", "まで,から,に,へ"),
    ("より", "Penanda Perbandingan ('Daripada')", "Partikel 'yori' (より) menandai objek pembanding saat membandingkan dua hal.", "犬 [ より ] 猫が好きです。", "いぬ [ より ] ねこがすきです。", "Inu [ yori ] neko ga suki desu.", "Lebih suka kucing daripada anjing.", "より,ほど,から,と"),
    ("だけ", "Penanda Batasan Eksklusif ('Hanya' / 'Cuma')", "Partikel 'dake' (だけ) menyatakan pembatasan positif bahwa hanya itu saja.", "一つ [ だけ ] 買いました。", "ひとつ [ だけ ] かいました。", "Hitotsu [ dake ] kaimashita.", "Hanya membeli satu buah.", "だけ,しか,ばかり,ほど"),
    ("しか", "Penanda 'Hanya' yang Selalu Berpasangan Kalimat Negatif", "Partikel 'shika' (しか) wajib diikuti bentuk predikat negatif (〜ない).", "百円 [ しか ] ありません。", "ひゃくえん [ しか ] ありません。", "Hyaku-en [ shika ] arimasen.", "Hanya punya 100 yen (tidak ada selain itu).", "しか,だけ,あまり,ぜんぜん"),
    ("ね", "Penanda Kesepakatan / Permintaan Konfirmasi di Akhir Kalimat ('Kan?')", "Partikel 'ne' ditaruh di akhir tuturan untuk mencari kesepahaman ramah dengan lawan bicara.", "今日はいい天気です [ ね ]。", "きょうはいいてんきです [ ね ]。", "Kyō wa ii tenki desu [ ne ].", "Cuacanya bagus hari ini ya, kan?", "ね,よ,わ,な"),
    ("よ", "Penanda Informasi Baru / Penegasan di Akhir Kalimat", "Partikel 'yo' di akhir kalimat memberi tahu hal baru yang lawan bicara belum tahu atau menegaskan pendirian.", "これはおいしいです [ よ ]。", "これはおいしいです [ よ ]。", "Kore wa oishii desu [ yo ].", "Ini enak banget lho!", "よ,ね,ぜ,ぞ")
]
cursor.executemany(
    "INSERT INTO `particles` (particle, functionSummary, explanationId, exampleJa, exampleKana, "
    "exampleRomaji, exampleId, testOptions) VALUES (?,?,?,?,?,?,?,?)",
    particle_rows,
)

# Level JLPT partikel: partikel dasar N5, sisanya N4 (harus sama dengan aset DB).
particle_levels = {
    "は": 5, "が": 5, "を": 5, "に": 5, "で": 5, "へ": 5, "と": 5, "も": 5,
    "から": 5, "まで": 5, "ね": 5, "よ": 5,
    "より": 4, "だけ": 4, "しか": 4,
}
for particle, level in particle_levels.items():
    cursor.execute("UPDATE `particles` SET `jlptLevel` = ? WHERE `particle` = ?", (level, particle))

# Grammar
grammar_rows = [
    ("g_n5_01", "〜てください (~te kudasai)", "Kata Kerja Bentuk-Te + ください", "Tolong... / Silakan... (Meminta dengan sopan)", 5, "Pola kalimat sopan untuk meminta lawan bicara melakukan sesuatu.", "ちょっと待ってください。", "ちょっとまってください。", "Tolong tunggu sebentar."),
    ("g_n5_02", "〜てもいいです (~te mo ii desu)", "Kata Kerja Bentuk-Te + もいいです", "Boleh... (Meminta / memberi izin)", 5, "Digunakan untuk menyatakan bahwa suatu tindakan diizinkan atau diperbolehkan.", "写真を撮ってもいいですか。", "しゃしんをとってもいいですか。", "Bolehkah saya mengambil foto?"),
    ("g_n5_03", "〜てはいけません (~te wa ikemasen)", "Kata Kerja Bentuk-Te + はいけません", "Tidak boleh... / Dilarang... (Larangan keras)", 5, "Digunakan untuk aturan formal yang melarang suatu tindakan.", "ここでタバコを吸ってはいけません。", "ここでたばこをすってはいけません。", "Dilarang merokok di sini."),
    ("g_n5_04", "〜たいです (~tai desu)", "Kata Kerja Stem (Masu-cut) + たいです", "Ingin... (Menyatakan keinginan diri sendiri)", 5, "Menyatakan keinginan orang pertama (saya) untuk melakukan suatu aksi.", "日本へ行きたいです。", "にほんへいきたいです。", "Saya ingin pergi ke Jepang."),
    ("g_n5_05", "〜ないでください (~naide kudasai)", "Kata Kerja Bentuk-Nai + でください", "Tolong jangan... (Larangan sopan)", 5, "Meminta dengan halus agar seseorang tidak melakukan hal tersebut.", "心配しないでください。", "しんぱいしないでください。", "Tolong jangan khawatir."),
    ("g_n4_01", "〜たことがあります (~ta koto ga arimasu)", "Kata Kerja Bentuk-Ta + ことがあります", "Pernah... (Pengalaman masa lalu)", 4, "Menyatakan bahwa pembicara memiliki pengalaman masa lalu.", "富士山に登ったことがあります。", "ふじさんにのぼったことがあります。", "Saya pernah mendaki Gunung Fuji."),
    ("g_n4_02", "〜たり〜たりします (~tari ~tari shimasu)", "Kata Kerja Bentuk-Ta + り、... + します", "Kadang melakukan A, kadang melakukan B", 4, "Menyebutkan contoh kegiatan di antara berbagai hal yang dilakukan.", "休日は本を読んだり散歩したりします。", "きゅうじつはほんをよんだりさんぽしたりします。", "Saat libur saya membaca buku, jalan-jalan, dan lain-lain."),
    ("g_n4_03", "〜すぎます (~sugimasu)", "Kata Kerja Stem / Kata Sifat + すぎます", "Terlalu... (Berlebihan melampaui batas wajar)", 4, "Menyatakan derajat suatu keadaan melampaui batas yang diinginkan.", "昨日お酒を飲みすぎました。", "きのうおさけをのみすぎました。", "Kemarin saya terlalu banyak minum alkohol."),
    ("g_n4_04", "〜ようと思います (~you to omoimasu)", "Kata Kerja Bentuk Maksud (Volitional) + と思います", "Berencana / bermaksud untuk...", 4, "Menyatakan niat atau keputusan yang sudah direncanakan.", "来年日本に留学しようと思います。", "らいねんにほんにりゅうがくしようとおもいます。", "Saya berniat belajar ke Jepang tahun depan."),
    ("g_n4_05", "〜なければなりません (~nakereba narimasen)", "Kata Kerja Bentuk-Nai (cut i) + ければなりません", "Harus... (Kewajiban)", 4, "Menyatakan keharusan mutlak melakukan sesuatu.", "明日までに宿題を出さなければなりません。", "あしたまでにしゅくだいをださなければなりません。", "Saya harus mengumpulkan PR paling lambat besok.")
]
cursor.executemany("INSERT INTO `grammar` VALUES (?,?,?,?,?,?,?,?,?)", grammar_rows)

# Initial User Stats
user_stat_rows = []
for k in kanji_rows:
    user_stat_rows.append((k[0], "KANJI", 100, 0, 0, 0))
for v in vocab_rows[:1000]:  # Seed top 1000 vocab for initial tracking
    user_stat_rows.append((v[1], "VOCAB", 100, 0, 0, 0))
for kn in kana_rows:
    user_stat_rows.append((kn[1], "KANA", 100, 0, 0, 0))
for p in particle_rows:
    user_stat_rows.append((p[0], "PARTICLE", 100, 0, 0, 0))

cursor.executemany("INSERT OR REPLACE INTO `user_stats` VALUES (?,?,?,?,?,?)", user_stat_rows)

conn.commit()
conn.close()

file_size_mb = os.path.getsize(DB_PATH) / (1024 * 1024)
print(f"=== Successfully built obenkyou_pro.db! File size: {file_size_mb:.2f} MB ===")
