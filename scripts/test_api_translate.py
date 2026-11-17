import os
import urllib.request
import json

API_KEY = os.environ.get('GEMINI_API_KEY', '')
MODEL_NAME = 'gemini-2.5-flash-lite' # or gemini-2.0-flash or gemini-2.5-flash
# Let's check which model endpoint responds with the API key
for model in ['gemini-2.5-flash', 'gemini-2.0-flash', 'gemini-1.5-flash']:
    url = f'https://generativelanguage.googleapis.com/v1beta/models/{model}:generateContent?key={API_KEY}'
    payload = {
        "contents": [{"parts": [{"text": "Translate the following kanji to natural Indonesian Title Case meanings: 丁, 里, 善. Return JSON: {\"丁\": \"...\", \"里\": \"...\", \"善\": \"...\"}"}]}],
        "generationConfig": {"temperature": 0.1, "responseMimeType": "application/json"}
    }
    req = urllib.request.Request(url, data=json.dumps(payload).encode('utf-8'), headers={'Content-Type': 'application/json'})
    try:
        with urllib.request.urlopen(req, timeout=10) as resp:
            data = json.loads(resp.read().decode('utf-8'))
            print(f"Success with {model}:", data['candidates'][0]['content']['parts'][0]['text'])
            break
    except Exception as e:
        print(f"Failed {model}:", e)
