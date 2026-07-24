package com.example.knowledge_assistant.controller;

import com.example.knowledge_assistant.knowledge.connector.jira.JiraConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.util.Base64;

@Slf4j
@RestController
@RequestMapping("/api/debug")
@RequiredArgsConstructor
public class JiraDebugController {

    private final JiraConfig jiraConfig;
    private final RestTemplate restTemplate;

    @GetMapping("/jira-test")
    public JiraTestResponse testJiraConnection() {
        try {
            String url = String.format(
                    "%s/rest/agile/1.0/board/1/issue?fields=summary,description",
                    jiraConfig.getApi().getUrl()
            );

            String email = jiraConfig.getApi().getEmail();
            String token = jiraConfig.getApi().getToken();

            log.info("Testing Jira connection with email: {}", email);
            log.info("Token length: {}", token != null ? token.length() : 0);

            HttpHeaders headers = new HttpHeaders();
            String auth = email + ":" + token;
            String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());
            headers.set("Authorization", "Basic " + encodedAuth);
            headers.set("Content-Type", "application/json");

            log.info("URL: {}", url);
            log.info("Auth header (first 20 chars): Basic {}...", encodedAuth.substring(0, Math.min(20, encodedAuth.length())));

            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    String.class
            );

            return JiraTestResponse.builder()
                    .success(true)
                    .statusCode(response.getStatusCode().value())
                    .message("Connection successful")
                    .responseLength(response.getBody() != null ? response.getBody().length() : 0)
                    .build();

        } catch (Exception e) {
            log.error("Test failed: {}", e.getMessage(), e);
            return JiraTestResponse.builder()
                    .success(false)
                    .message(e.getMessage())
                    .errorType(e.getClass().getSimpleName())
                    .build();
        }
    }

    @GetMapping("/jira-config")
    public JiraConfigResponse getJiraConfig() {
        return JiraConfigResponse.builder()
                .url(jiraConfig.getApi().getUrl())
                .email(jiraConfig.getApi().getEmail())
                .tokenSet(jiraConfig.getApi().getToken() != null && !jiraConfig.getApi().getToken().isEmpty())
                .tokenLength(jiraConfig.getApi().getToken() != null ? jiraConfig.getApi().getToken().length() : 0)
                .boardId(jiraConfig.getBoardId())
                .build();
    }

    @lombok.Data
    @lombok.Builder
    public static class JiraTestResponse {
        private boolean success;
        private int statusCode;
        private String message;
        private int responseLength;
        private String errorType;
    }

    @lombok.Data
    @lombok.Builder
    public static class JiraConfigResponse {
        private String url;
        private String email;
        private boolean tokenSet;
        private int tokenLength;
        private int boardId;
    }
}
