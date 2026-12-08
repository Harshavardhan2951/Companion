#!/bin/bash
curl -X PUT http://localhost:9200/memory_index_v1 \
 -H "Content-Type: application/json" \
 -d '{
"settings": { "index": { "knn": true } },
    "mappings": {
      "properties": {
        "userId":    { "type": "integer" },
        "source":    { "type": "keyword" },
        "text":      { "type": "text" },
        "timestamp": { "type": "date" },
        "embedding": {
          "type": "knn_vector",
          "dimension": 384,
          "method": { "name": "hnsw", "space_type": "cosinesimil", "engine": "lucene" }
        }
      }
    }
  }'
