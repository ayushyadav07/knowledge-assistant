package com.example.knowledge_assistant.knowledge.connector.confluence;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@ConfigurationProperties(prefix = "confluence")
@Data
public class ConfluenceConfig {
    private Api api;
    private List<Integer> pageIds = new ArrayList<>();

    @Data
    public static class Api {
        private String url;
        private String email;
        private String token;
    }
}
