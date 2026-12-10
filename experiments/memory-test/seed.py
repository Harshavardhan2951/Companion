import json
import urllib.request

OS = "http://localhost:9200/memory_v1/_doc/"
# VEC = [0.1] * 384  # placeholder until the real model is added

from sentence_transformers import SentenceTransformer

model = SentenceTransformer("all-MiniLM-L6-v2")

docs = [
    (1, "CONVERSATION", "I fell in the kitchen this morning"),
    (1, "CONVERSATION", "My knee hurts when I climb stairs"),
    (1, "CONVERSATION", "I take my blood pressure tablet after breakfast"),
    (1, "CARE_NOTE", "Prefers tea over coffee"),
    (1, "CARE_NOTE", "Doctor appointment on Thursday with Dr. Rao"),
    (1, "CONVERSATION", "What is the weather like today"),
    (1, "CONVERSATION", "Can you play some old Hindi songs"),
    (1, "CONVERSATION", "I forgot where I kept my glasses"),
    (1, "CARE_NOTE", "Allergic to penicillin"),
    (1, "CONVERSATION", "I felt dizzy after standing up"),
    (2, "CONVERSATION", "My son is visiting on Sunday"),
    (2, "CONVERSATION", "I want to go for a short walk in the park"),
    (2, "CARE_NOTE", "Uses a walker outdoors"),
    (2, "CONVERSATION", "Remind me to drink water every hour"),
    (2, "CONVERSATION", "I slipped on the bathroom floor"),
    (2, "CARE_NOTE", "Prefers morning appointments"),
    (2, "CONVERSATION", "Tell me a story before bed"),
    (2, "CONVERSATION", "My hands feel numb today"),
    (2, "CARE_NOTE", "Lives alone, daughter checks in daily"),
    (2, "CONVERSATION", "I cannot remember what I ate for lunch"),
]

for i, (user_id, source, text) in enumerate(docs, start=100):
    vector = model.encode(text).tolist()
    body = json.dumps({
        "userId": user_id,
        "source": source,
        "text": text,
        "timestamp": "2026-10-21T08:00:00Z",
        "embedding": vector,
    }).encode()
    req = urllib.request.Request(
        OS + str(i), data=body, method="PUT",
        headers={"Content-Type": "application/json"},
        )
    urllib.request.urlopen(req).read()

print(f"Indexed {len(docs)} documents with real embeddings")