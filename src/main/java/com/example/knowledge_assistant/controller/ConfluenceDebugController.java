package com.example.knowledge_assistant.controller;

import com.example.knowledge_assistant.knowledge.connector.confluence.ConfluenceConfig;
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
public class ConfluenceDebugController {

    private final ConfluenceConfig confluenceConfig;
    private final RestTemplate restTemplate;

    @GetMapping("/confluence-test")
    public ConfluenceTestResponse testConfluenceConnection() {
        try {
            if (confluenceConfig.getPageIds() == null || confluenceConfig.getPageIds().isEmpty()) {
                return ConfluenceTestResponse.builder()
                        .success(false)
                        .message("No page IDs configured")
                        .errorType("ConfigurationError")
                        .build();
            }

            Integer pageId = confluenceConfig.getPageIds().get(0);
            String url = String.format(
                    "%s/rest/api/content/%d?expand=body.storage",
                    confluenceConfig.getApi().getUrl(),
                    pageId
            );

            String email = confluenceConfig.getApi().getEmail();
            String token = confluenceConfig.getApi().getToken();

            log.info("Testing Confluence connection with email: {}", email);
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

            // Extract body.storage.value from response
            String contentPreview = response.getBody() != null ? 
                    response.getBody().substring(0, Math.min(200, response.getBody().length())) : 
                    "No content";

            return ConfluenceTestResponse.builder()
                    .success(true)
                    .statusCode(response.getStatusCode().value())
                    .message("Connection successful")
                    .responseLength(response.getBody() != null ? response.getBody().length() : 0)
                    .contentPreview(contentPreview)
                    .build();

        } catch (Exception e) {
            log.error("Test failed: {}", e.getMessage(), e);
            return ConfluenceTestResponse.builder()
                    .success(false)
                    .message(e.getMessage())
                    .errorType(e.getClass().getSimpleName())
                    .build();
        }
    }

    @GetMapping("/confluence-config")
    public ConfluenceConfigResponse getConfluenceConfig() {
        return ConfluenceConfigResponse.builder()
                .url(confluenceConfig.getApi().getUrl())
                .email(confluenceConfig.getApi().getEmail())
                .tokenSet(confluenceConfig.getApi().getToken() != null && !confluenceConfig.getApi().getToken().isEmpty())
                .tokenLength(confluenceConfig.getApi().getToken() != null ? confluenceConfig.getApi().getToken().length() : 0)
                .pageIds(confluenceConfig.getPageIds())
                .build();
    }

    @lombok.Data
    @lombok.Builder
    public static class ConfluenceTestResponse {
        private boolean success;
        private int statusCode;
        private String message;
        private int responseLength;
        private String contentPreview;
        private String errorType;
    }

    @lombok.Data
    @lombok.Builder
    public static class ConfluenceConfigResponse {
        private String url;
        private String email;
        private boolean tokenSet;
        private int tokenLength;
        private java.util.List<Integer> pageIds;
    }
}
