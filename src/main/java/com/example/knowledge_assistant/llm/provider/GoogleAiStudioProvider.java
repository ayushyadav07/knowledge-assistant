package com.example.knowledge_assistant.llm.provider;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GoogleAiStudioProvider implements LlmProvider {

    private final ChatClient chatClient;

    @Override
    public String generate(String prompt) {

        return chatClient.prompt(prompt)
                .call()
                .content();
    }
}