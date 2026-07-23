package com.example.knowledge_assistant.controller;

import com.example.knowledge_assistant.model.ChatRequest;
import com.example.knowledge_assistant.model.ChatResponse;
import com.example.knowledge_assistant.service.AiOrchestrator;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final AiOrchestrator aiOrchestrator;

    @PostMapping
    public ChatResponse chat(@RequestBody ChatRequest request) {
        return aiOrchestrator.chat(request);
    }
}