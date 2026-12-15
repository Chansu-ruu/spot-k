"""Checks the actual migration and DAO SQL with SQLite; not a replacement for Android Room tests."""
import json
import re
import sqlite3
from pathlib import Path

root = Path(__file__).resolve().parents[1]
source = (root / "app/src/main/kotlin/com/spotk/platform/LearningDatabase.kt").read_text(encoding="utf-8")

def calls(block):
    offset = 0
    while True:
        start = block.find("db.execSQL(", offset)
        if start < 0:
            return
        position = start + len("db.execSQL(")
        end = position
        quoted = escaped = False
        depth = 1
        while depth:
            c = block[end]
            if quoted:
                if escaped: escaped = False
                elif c == "\\": escaped = True
                elif c == '"': quoted = False
            elif c == '"': quoted = True
            elif c == "(": depth += 1
            elif c == ")": depth -= 1
            end += 1
        strings = re.findall(r'"(?:[^"\\]|\\.)*"', block[position:end-1])
        yield "".join(json.loads(value) for value in strings)
        offset = end

migrations = {}
for match in re.finditer(r"val MIGRATION_(\d+)_(\d+).*?\n        }", source, re.S):
    migrations[int(match[1])] = (int(match[2]), list(calls(match[0])))
assert len(migrations) == 9, migrations.keys()
db = sqlite3.connect(":memory:")
db.executescript("""
CREATE TABLE learning_progress (signId TEXT NOT NULL PRIMARY KEY, state TEXT NOT NULL, knowStreak INTEGER NOT NULL, dueAt TEXT, lastReviewedAt TEXT);
CREATE TABLE learning_sessions (id TEXT NOT NULL PRIMARY KEY, category TEXT, baseSignIds TEXT NOT NULL, queue TEXT NOT NULL, cursor INTEGER NOT NULL, status TEXT NOT NULL, startedAt TEXT NOT NULL, completedAt TEXT);
CREATE TABLE review_events (id TEXT NOT NULL PRIMARY KEY, sessionId TEXT NOT NULL, exposureId TEXT NOT NULL, signId TEXT NOT NULL, choice TEXT NOT NULL, createdAt TEXT NOT NULL);
INSERT INTO learning_progress VALUES ('gimbap','LEARNING',0,NULL,'2026-10-31T00:00:00Z');
INSERT INTO learning_sessions VALUES ('session',NULL,'["gimbap"]','[]',0,'ACTIVE','2026-10-31T00:00:00Z',NULL);
INSERT INTO review_events VALUES ('answer','session','exposure','gimbap','LEARN','2026-10-31T00:00:00Z');
""")
for version in range(1, 10):
    next_version, statements = migrations[version]
    assert next_version == version + 1 and statements
    with db:
        for statement in statements: db.execute(statement)
assert db.execute("SELECT state FROM learning_progress WHERE signId='gimbap'").fetchone() == ("LEARNING",)
assert db.execute("SELECT mode,pendingMeaning FROM learning_sessions WHERE id='session'").fetchone() == ("NORMAL", None)
assert db.execute("SELECT voided FROM review_events WHERE id='answer'").fetchone() == (0,)
assert {"rawOcrText", "contentHash", "targetLeft"}.issubset({row[1] for row in db.execute("PRAGMA table_info(captured_signs)")})
assert "index_captured_signs_contentHash" in {row[1] for row in db.execute("PRAGMA index_list(captured_signs)")}

def query(method):
    match = re.search(r'@Query\(("(?:[^"\\]|\\.)*")\)\s+fun ' + re.escape(method) + r'\(', source)
    assert match, method
    return json.loads(match[1])

db.execute("INSERT INTO captured_signs (id,imageUri,koreanText,category,capturedAt,targetLeft,targetTop,targetRight,targetBottom,contentHash) VALUES ('capture','owned','old','PHARMACY','now',.1,.1,.9,.9,'same')")
db.execute(query("updateCapturedSign"), dict(id="capture", text="new", category="CAFE"))
assert db.execute("SELECT koreanText,targetLeft,targetTop,targetRight,targetBottom FROM captured_signs").fetchone() == ("new", None, None, None, None)
assert db.execute(query("matchingCapture"),dict(hash="same",text="new")).fetchone()[0] == "capture"
with db:
    for method in ("clearProgress", "clearSessions", "clearReviewEvents", "clearQuizzes"):
        db.execute(query(method))
    db.execute("INSERT INTO learning_settings VALUES ('study-reset','new-scope')")
assert db.execute("SELECT COUNT(*) FROM captured_signs").fetchone() == (1,)
assert db.execute(query("studyResetKey")).fetchone() == ("new-scope",)
assert db.execute("SELECT COUNT(*) FROM learning_progress").fetchone() == (0,)
print("PASS: migrations 1->10 preserve legacy records and defaults")
print("PASS: capture correction invalidates the old outline and fingerprint lookup works")
print("PASS: study reset clears study tables and preserves captured signs")
