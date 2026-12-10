import json
import urllib.request
from sentence_transformers import SentenceTransformer

model = SentenceTransformer("all-MiniLM-L6-v2")
query = "why are u even alive in this world"
vector = model.encode(query).tolist()

body = json.dumps({
    "size": 5,
    "_source": ["text", "source"],
    "query": {"bool": {
        "filter": [{"term": {"userId": 1}}],
        "must": [{"knn": {"embedding": {"vector": vector, "k": 5}}}],
    }},
}).encode()

req = urllib.request.Request(
    "http://localhost:9200/memory_v1/_search", data=body, method="POST",
    headers={"Content-Type": "application/json"},
)
result = json.load(urllib.request.urlopen(req))
for hit in result["hits"]["hits"]:
    print(round(hit["_score"], 3), hit["_source"]["source"], hit["_source"]["text"])