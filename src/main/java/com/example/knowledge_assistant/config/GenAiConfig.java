package com.example.knowledge_assistant.config;

import com.google.genai.Client;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

@Configuration
public class GenAiConfig {

    @Bean
    public Client googleGenAiClient(
            Environment environment
    ) {

        String apiKey = environment.getProperty("spring.ai.google.genai.api-key");

        return Client.builder()
                .apiKey(apiKey)
                .build();

    }

}