package com.aicompanion.conversation.controller;

import com.aicompanion.conversation.service.ConversationRouter;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/conversation")
public class ConversationController {

    private final ConversationRouter conversationRouter;

    public ConversationController(ConversationRouter conversationRouter) {
        this.conversationRouter = conversationRouter;
    }

    @PostMapping("/turn")
    public ConversationRouter.TurnResponse turn(@RequestBody TurnRequest request) {
        return conversationRouter.route(request.userId(), request.text());
    }

    public record TurnRequest(Integer userId, String text) {}
}
