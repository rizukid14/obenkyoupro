import sys, os, re
sys.path.insert(0, os.path.abspath('scripts'))
from build_n2_lexicon import N2_MAP

english_words = {'the', 'of', 'and', 'in', 'to', 'a', 'is', 'that', 'for', 'it', 'as', 'was', 'with', 'be', 'by', 'on', 'not', 'radical', 'counter'}

warnings = []
for k, v in N2_MAP.items():
    if not v.strip():
        warnings.append((k, 'EMPTY'))
    tokens = set(re.findall(r'[a-zA-Z]+', v.lower()))
    matches = tokens.intersection(english_words)
    if matches:
        warnings.append((k, f'English words: {matches} in "{v}"'))

print(f'Total warnings: {len(warnings)}')
for w in warnings:
    print(w)
