import sqlite3
import re

conn = sqlite3.connect('app/src/main/assets/databases/obenkyou_pro.db')
c = conn.cursor()

c.execute("SELECT id, sentenceJa, sentenceKana, translationId FROM vocab_sentences")
vocab_rows = c.fetchall()

FURIGANA_KANJI_REGEX = re.compile(r'\{([^|]+)\|[^}]+\}')
FURIGANA_KANA_REGEX = re.compile(r'\{[^|]+\|([^}]+)\}')
TOKEN_SPLIT_REGEX = re.compile(r'(\{[^|]+\|[^}]+\}[^\{]*|[^{]+)')

def strip_furigana(text):
    return FURIGANA_KANJI_REGEX.sub(r'\1', text)

def extract_kana(text):
    return FURIGANA_KANA_REGEX.sub(r'\1', text)

duplicated_kanji_sentences = []

for id_, s_ja, s_kana, trans in vocab_rows:
    if not s_ja: continue
    clean = strip_furigana(s_ja)
    # Check if any kanji is immediately followed by its reading or reading is duplicated
    # Like 月つき, or any kanji followed by its kana
    # Let's check for "月つき" specifically first:
    if "月つき" in clean or "月つき" in s_ja:
        duplicated_kanji_sentences.append((id_, s_ja, clean, trans))

print(f"Sentences containing '月つき' in vocab_sentences: {len(duplicated_kanji_sentences)}")
for r in duplicated_kanji_sentences:
    print(r)

# What about other kanji duplicated with their reading?
# Let's check if {Kanji|kana} is followed by kana in s_ja:
pattern = re.compile(r'\{([^|}]+)\|([ぁ-んァ-ン]+)\}(\2)')
dup_matches = []
for id_, s_ja, s_kana, trans in vocab_rows:
    if not s_ja: continue
    m = pattern.findall(s_ja)
    if m:
        dup_matches.append((id_, s_ja, m, trans))

print(f"\nSentences with {{Kanji|kana}}kana in vocab_sentences: {len(dup_matches)}")
for r in dup_matches[:10]:
    print(r)

conn.close()
