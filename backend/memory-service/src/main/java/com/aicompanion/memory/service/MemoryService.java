package com.aicompanion.memory.service;

import lombok.extern.slf4j.Slf4j;
import org.apache.hc.core5.http.HttpHost;
import org.opensearch.client.json.jackson.JacksonJsonpMapper;
import org.opensearch.client.opensearch.OpenSearchClient;
import org.opensearch.client.opensearch._types.FieldValue;
import org.opensearch.client.opensearch.core.SearchResponse;
import org.opensearch.client.opensearch.core.search.Hit;
import org.opensearch.client.transport.rest_client.RestClientTransport;
import org.opensearch.client.opensearch.core.SearchRequest;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

@Service
@Slf4j
public class MemoryService {

    private static final String INDEX = "memory_v1";
    private OpenSearchClient client;

    @PostConstruct
    public void init() {
        var transport = new RestClientTransport(
                org.opensearch.client.RestClient.builder(new HttpHost("localhost", 9200)).build(),
                new JacksonJsonpMapper()
        );
        this.client = new OpenSearchClient(transport);
    }

    public List<Map<String, Object>> search(Integer userId, List<Float> queryVector, int k) throws Exception {
        SearchResponse<Map> response = client.search(SearchRequest.of(s -> s
                .index(INDEX)
                .size(k)
                .source(src -> src.filter(f -> f.excludes("embedding")))
                .query(q -> q.bool(b -> b
                        .filter(f -> f.term(t -> t.field("userId").value(FieldValue.of(userId))))
                        .must(m -> m.knn(kn -> kn.field("embedding").vector(queryVector).k(k)))
                ))
        ), Map.class);

        List<Map<String, Object>> results = new ArrayList<>();
        for (Hit<Map> hit : response.hits().hits()) {
            results.add(hit.source());
        }
        return results;
    }
}