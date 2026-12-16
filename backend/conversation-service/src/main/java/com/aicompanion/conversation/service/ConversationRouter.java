package com.aicompanion.conversation.service;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class ConversationRouter {

    public record IntentReply(String intent, Double confidence, String matchedKeyword, Long latencyMs) {}

    public record TurnResponse(Integer userId, String intent, String route) {}

    private final RestClient emergencyClient = RestClient.create("http://localhost:8082");

    public TurnResponse route(Integer userId, String text) {
        IntentReply reply = emergencyClient.post()
                .uri("/api/emergency/intent")
                .contentType(MediaType.TEXT_PLAIN)
                .body(text == null ? "" : text)
                .retrieve()
                .body(IntentReply.class);

        if (reply == null || reply.intent() == null) {
            throw new IllegalStateException("Emergency service returned no intent for text: " + text);
        }

        boolean emergency = "EMERGENCY".equals(reply.intent());
        return new TurnResponse(userId, reply.intent(), emergency ? "emergency-service" : "memory-service");
    }
}