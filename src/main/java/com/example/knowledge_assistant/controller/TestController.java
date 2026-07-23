package com.example.knowledge_assistant.controller;

import com.example.knowledge_assistant.llm.embedding.EmbeddingProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class TestController {

    private final EmbeddingProvider embeddingProvider;

        @Value("${GEMINI_API_KEY:NOT_FOUND}")
        private String apiKey;

        @GetMapping("/test/key")
        public String key() {
            return "";
        }


    @GetMapping("/test/embed")
    public String testEmbedding() {

        float[] embedding =
                embeddingProvider.embed(
                        "Loan Officers can create assessments."
                );

        return "Embedding dimension = " + embedding.length;

    }

}