package com.aicompanion.memory.service;

import org.apache.hc.core5.http.HttpHost;
import org.opensearch.client.RestClient;
import org.opensearch.client.json.jackson.JacksonJsonpMapper;
import org.opensearch.client.opensearch.OpenSearchClient;
import org.opensearch.client.opensearch._types.FieldValue;
import org.opensearch.client.opensearch.core.SearchRequest;
import org.opensearch.client.opensearch.core.SearchResponse;
import org.opensearch.client.transport.rest_client.RestClientTransport;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;
import java.util.Map;
@Service
public class MemoryService {

    private static final String INDEX = "memory_v1";
    private final OpenSearchClient client;

    public MemoryService() {
        RestClientTransport transport = new RestClientTransport(
                RestClient.builder(new HttpHost("localhost", 9200)).build(),
                new JacksonJsonpMapper());
        this.client = new OpenSearchClient(transport);
    }

    public List<Map> search(Integer userId, List<Float> vector, int k) throws IOException {
        SearchResponse<Map> response = client.search(SearchRequest.of(s -> s
                .index(INDEX)
                .size(k)
                .source(src -> src.filter(f -> f.excludes("embedding")))
                .query(q -> q.bool(b -> b
                        .filter(f -> f.term(t -> t.field("userId").value(FieldValue.of(userId))))
                        .must(m -> m.knn(kn -> kn.field("embedding").vector(vector).k(k)))
                ))), Map.class);

        return response.hits().hits().stream().map(hit -> hit.source()).toList();
    }
}

