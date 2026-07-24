package com.example.knowledge_assistant.knowledge.connector.jira;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "jira")
@Data
public class JiraConfig {
    private Api api;

    @Data
    public static class Api {
        private String url;
        private String email;
        private String token;
    }

    private int boardId;
}
