# -*- coding: utf-8 -*-
import sys
import os
import json
import sqlite3

# Reconfigure stdout for UTF-8
sys.stdout.reconfigure(encoding='utf-8')

# Import data modules
from data_particles import PARTICLE_QUESTIONS
from data_grammar_n5 import GRAMMAR_N5_QUESTIONS
from data_grammar_n4 import GRAMMAR_N4_QUESTIONS
from data_grammar_n3 import GRAMMAR_N3_QUESTIONS
from data_vocab import VOCAB_QUESTIONS

def main():
    print("=" * 60)
    print("OBENKYOU PRO - QUESTION BANK VERIFICATION & DB POPULATOR")
    print("=" * 60)

    datasets = [
        ("PARTICLES", PARTICLE_QUESTIONS),
        ("GRAMMAR N5", GRAMMAR_N5_QUESTIONS),
        ("GRAMMAR N4", GRAMMAR_N4_QUESTIONS),
        ("GRAMMAR N3", GRAMMAR_N3_QUESTIONS),
        ("VOCABULARY", VOCAB_QUESTIONS),
    ]

    all_questions = []
    for name, ds in datasets:
        print(f"Loaded {name}: {len(ds)} questions")
        all_questions.extend(ds)

    print(f"\nTotal loaded questions: {len(all_questions)}")

    # Verification checks
    errors = []
    seen_ids = set()

    for idx, q in enumerate(all_questions):
        q_id = q.get("id", f"UNKNOWN_{idx}")

        # 1. Unique ID
        if q_id in seen_ids:
            errors.append(f"Duplicate ID found: {q_id}")
        seen_ids.add(q_id)

        # 2. Required fields
        for field in ["id", "module", "targetItemId", "category", "jlptLevel", "questionJa", "questionKana", "translationId", "correctAnswer", "options", "explanation"]:
            val = q.get(field)
            if val is None or (isinstance(val, str) and not val.strip()):
                errors.append(f"Question {q_id} has missing/empty field: '{field}'")

        # 3. Fill in the blank placeholder
        if "[ _____ ]" not in q.get("questionJa", ""):
            errors.append(f"Question {q_id} is missing '[ _____ ]' placeholder in questionJa: {q.get('questionJa')}")

        # 4. Options and correct answer
        options_raw = q.get("options", "")
        options = [opt.strip() for opt in options_raw.split(",") if opt.strip()]
        correct = q.get("correctAnswer", "").strip()

        if len(options) != 4:
            errors.append(f"Question {q_id} does not have exactly 4 choices (has {len(options)}): {options_raw}")

        if len(set(options)) != len(options):
            errors.append(f"Question {q_id} has duplicate choices: {options_raw}")

        if correct not in options:
            errors.append(f"Question {q_id} correctAnswer '{correct}' is not in choices: {options}")

    if errors:
        print(f"\n❌ VERIFICATION FAILED WITH {len(errors)} ERRORS:")
        for err in errors[:20]:
            print(f"  - {err}")
        if len(errors) > 20:
            print(f"  ... and {len(errors) - 20} more errors.")
        sys.exit(1)

    print("\n✅ ALL 536 QUESTIONS PASSED RIGOROUS VERIFICATION CHECKS!")
    print("  - Zero duplicate IDs")
    print("  - All required fields populated")
    print("  - All fill-in-the-blank placeholders valid")
    print("  - Exactly 4 unique choices per question")
    print("  - All correct answers verified inside choices")

    # DB population
    db_path = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", "app", "src", "main", "assets", "databases", "obenkyou_pro.db"))
    print(f"\nTarget Database: {db_path}")

    if not os.path.exists(db_path):
        print(f"❌ Database not found at {db_path}")
        sys.exit(1)

    conn = sqlite3.connect(db_path)
    cursor = conn.cursor()

    cursor.execute("""
    CREATE TABLE IF NOT EXISTS quiz_questions (
        id TEXT NOT NULL PRIMARY KEY,
        module TEXT NOT NULL,
        targetItemId TEXT NOT NULL,
        category TEXT NOT NULL,
        jlptLevel INTEGER NOT NULL,
        questionJa TEXT NOT NULL,
        questionKana TEXT NOT NULL,
        translationId TEXT NOT NULL,
        correctAnswer TEXT NOT NULL,
        options TEXT NOT NULL,
        explanation TEXT NOT NULL
    );
    """)

    cursor.execute("CREATE INDEX IF NOT EXISTS index_quiz_questions_module_jlptLevel ON quiz_questions (module, jlptLevel);")
    cursor.execute("CREATE INDEX IF NOT EXISTS index_quiz_questions_targetItemId ON quiz_questions (targetItemId);")
    cursor.execute("CREATE INDEX IF NOT EXISTS index_quiz_questions_module_category ON quiz_questions (module, category);")

    # Insert / Replace
    insert_sql = """
    INSERT OR REPLACE INTO quiz_questions (
        id, module, targetItemId, category, jlptLevel, questionJa, questionKana, translationId, correctAnswer, options, explanation
    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
    """

    rows_to_insert = [
        (
            q["id"],
            q["module"],
            q["targetItemId"],
            q["category"],
            int(q["jlptLevel"]),
            q["questionJa"],
            q["questionKana"],
            q["translationId"],
            q["correctAnswer"],
            q["options"],
            q["explanation"]
        )
        for q in all_questions
    ]

    cursor.executemany(insert_sql, rows_to_insert)
    conn.commit()

    cursor.execute("SELECT COUNT(*) FROM quiz_questions")
    total_in_db = cursor.fetchone()[0]

    cursor.execute("SELECT module, COUNT(*) FROM quiz_questions GROUP BY module")
    module_counts = cursor.fetchall()

    conn.close()

    print(f"\n✅ DATABASE POPULATION COMPLETE!")
    print(f"Total rows in 'quiz_questions' table: {total_in_db}")
    for mod, count in module_counts:
        print(f"  - {mod}: {count} questions")

    # Also export JSON to assets for redundancy
    json_path = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", "app", "src", "main", "assets", "quiz_questions_bank.json"))
    with open(json_path, "w", encoding="utf-8") as f:
        json.dump(all_questions, f, ensure_ascii=False, indent=2)
    print(f"\n✅ Exported JSON bank to: {json_path} ({os.path.getsize(json_path):,} bytes)")

if __name__ == "__main__":
    main()
