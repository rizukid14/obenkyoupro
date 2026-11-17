import os
import urllib.request
import json

API_KEY = os.environ.get('GEMINI_API_KEY', '')
url = f'https://generativelanguage.googleapis.com/v1beta/models/gemini-4-hydrogen:generateContent?key={API_KEY}'

# Test 1: askSensei
print("--- TEST 1: askSensei ---")
payload1 = {
    "contents": [{"parts": [{"text": "Kamu adalah Kyoben-sensei. Jelaskan kanji 日 dan cara bacanya dalam bahasa Indonesia."}]}],
    "generationConfig": {
        "temperature": 0.6,
        "maxOutputTokens": 2500,
        "thinkingConfig": {"thinkingBudget": 0}
    }
}
req1 = urllib.request.Request(url, data=json.dumps(payload1).encode('utf-8'), headers={'Content-Type': 'application/json'})
with urllib.request.urlopen(req1, timeout=15) as resp:
    data = json.loads(resp.read().decode('utf-8'))
    print("Status:", resp.status)
    print("Text length:", len(data['candidates'][0]['content']['parts'][0]['text']))
    print("Preview:", data['candidates'][0]['content']['parts'][0]['text'][:150])

# Test 2: generateQuizQuestions
print("\n--- TEST 2: generateQuizQuestions ---")
payload2 = {
    "contents": [{"parts": [{"text": "Buat 3 soal kuis pilihan ganda JLPT N5 dalam JSON array of objects dengan keys: prompt, options, correctIndex, explanation"}]}],
    "generationConfig": {
        "temperature": 0.85,
        "maxOutputTokens": 3000,
        "responseMimeType": "application/json",
        "thinkingConfig": {"thinkingBudget": 0}
    }
}
req2 = urllib.request.Request(url, data=json.dumps(payload2).encode('utf-8'), headers={'Content-Type': 'application/json'})
with urllib.request.urlopen(req2, timeout=15) as resp:
    data = json.loads(resp.read().decode('utf-8'))
    print("Status:", resp.status)
    print("Text length:", len(data['candidates'][0]['content']['parts'][0]['text']))
    print("Preview:", data['candidates'][0]['content']['parts'][0]['text'][:150])
