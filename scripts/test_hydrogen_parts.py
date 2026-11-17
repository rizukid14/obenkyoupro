import os
import urllib.request
import json

API_KEY = os.environ.get('GEMINI_API_KEY', '')
url = f'https://generativelanguage.googleapis.com/v1beta/models/gemini-4-hydrogen:generateContent?key={API_KEY}'

payload = {
    'contents': [{'parts': [{'text': 'Kamu adalah Kyoben sensei. Jelaskan kanji 日 dalam 2 kalimat.'}]}],
    'generationConfig': {
        'temperature': 0.6,
        'maxOutputTokens': 2000,
        'thinkingConfig': {'thinkingBudget': 0}
    }
}

req = urllib.request.Request(url, data=json.dumps(payload).encode('utf-8'), headers={'Content-Type': 'application/json'})

try:
    with urllib.request.urlopen(req, timeout=15) as resp:
        data = json.loads(resp.read().decode('utf-8'))
        cand = data['candidates'][0]
        print("Status:", resp.status)
        print("Usage:", data.get('usageMetadata'))
        for i, p in enumerate(cand['content']['parts']):
            print(f"Part {i}: text={repr(p.get('text'))}")
except Exception as e:
    print("Error:", e)
