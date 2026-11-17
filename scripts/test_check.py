import sys
import re
sys.path.append('scripts')
from data_daily_convo import DAILY_ITEMS, MORE_DAILY_ITEMS
from data_daily_items_31_64 import DAILY_ITEMS_31_64

all_items = DAILY_ITEMS + MORE_DAILY_ITEMS + DAILY_ITEMS_31_64
print('Total Daily Convo items:', len(all_items))

regex = re.compile(r'\{([^|]+)\|[^}]+\}')
valid_roles = {'TIME_PLACE', 'TOPIC_SUBJECT', 'OBJECT_NOUN', 'PREDICATE_VERB', 'CONJUNCTIVE'}
errors = []

for i, item in enumerate(all_items, 1):
    chunks = item['chunks']
    if not (3 <= len(chunks) <= 5):
        errors.append(f"Item {i} len {len(chunks)}")
    for c_idx, c in enumerate(chunks):
        if c['role'] not in valid_roles:
            errors.append(f"Item {i} chunk {c_idx} invalid role {c['role']}")
    k_join = ''.join(c['textKanji'] for c in chunks)
    k_raw = regex.sub(r'\1', item['sentenceJa'])
    if k_join != k_raw:
        errors.append(f"Item {i} Kanji mismatch: '{k_join}' != '{k_raw}'")
    h_join = ''.join(c['textKana'] for c in chunks)
    if h_join != item['sentenceKana']:
        errors.append(f"Item {i} Kana mismatch: '{h_join}' != '{item['sentenceKana']}'")

if errors:
    print('ERRORS FOUND in Daily items:')
    for e in errors:
        print(' -', e)
else:
    print('SUCCESS! ALL 64 DAILY ITEMS ARE 100% PERFECT & VALIDATED!')
