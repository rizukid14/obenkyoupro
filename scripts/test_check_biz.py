import sys
import re
sys.path.append('scripts')
from data_biz_items_1_32 import BIZ_ITEMS_1_32
from data_biz_items_33_64 import BIZ_ITEMS_33_64

all_biz = BIZ_ITEMS_1_32 + BIZ_ITEMS_33_64
print('Total Biz items:', len(all_biz))

regex = re.compile(r'\{([^|]+)\|[^}]+\}')
valid_roles = {'TIME_PLACE', 'TOPIC_SUBJECT', 'OBJECT_NOUN', 'PREDICATE_VERB', 'CONJUNCTIVE'}
errors = []

for i, item in enumerate(all_biz, 1):
    chunks = item['chunks']
    if not (3 <= len(chunks) <= 5):
        errors.append(f"Item {i} len {len(chunks)}")
    for c_idx, c in enumerate(chunks):
        if c['role'] not in valid_roles:
            errors.append(f"Item {i} chunk {c_idx} invalid role {c['role']}")
    k_join = ''.join(c['textKanji'] for c in chunks)
    k_raw = regex.sub(r'\1', item['sentenceJa'])
    if k_join != k_raw:
        errors.append(f"Item {i} Kanji mismatch:\n  Joined: '{k_join}'\n  Target: '{k_raw}'")
    h_join = ''.join(c['textKana'] for c in chunks)
    if h_join != item['sentenceKana']:
        errors.append(f"Item {i} Kana mismatch:\n  Joined: '{h_join}'\n  Target: '{item['sentenceKana']}'")

if errors:
    print('ERRORS FOUND in Biz items:')
    for e in errors:
        print(' -', e)
else:
    print('SUCCESS! ALL 64 BIZ ITEMS ARE 100% PERFECT & VALIDATED!')
