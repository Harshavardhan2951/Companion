package com.aicompanion.conversation.service;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
public class ConversationRouter {

    public record IntentReply(String intent, Double confidence, String matchedKeyword, Long latencyMs) {}

    public record EmbedReply(List<Float> vector, Integer dimension) {}

    public record TurnResponse(Integer userId, String intent, String route, List<Map> memories) {}

    private final RestClient emergencyClient = RestClient.create("http://localhost:8082");
    private final RestClient embeddingClient = RestClient.create("http://localhost:8086");
    private final RestClient memoryClient = RestClient.create("http://localhost:8084");

    public TurnResponse route(Integer userId, String text) {
        IntentReply intent = emergencyClient.post()
                .uri("/api/emergency/intent")
                .contentType(MediaType.TEXT_PLAIN)
                .body(text == null ? "" : text)
                .retrieve()
                .body(IntentReply.class);

        if (intent == null || intent.intent() == null) {
            throw new IllegalStateException("Emergency service returned no intent for text: " + text);
        }

        if ("EMERGENCY".equals(intent.intent())) {
            return new TurnResponse(userId, intent.intent(), "emergency-service", List.of());
        }

        EmbedReply embedding = embeddingClient.post()
                .uri("/embed")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("text", text))
                .retrieve()
                .body(EmbedReply.class);

        List<Map> memories = memoryClient.post()
                .uri("/memory/search")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("userId", userId, "vector", embedding.vector(), "k", 3))
                .retrieve()
                .body(List.class);

        return new TurnResponse(userId, intent.intent(), "memory-service", memories);
    }
}
