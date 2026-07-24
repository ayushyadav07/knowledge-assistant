package com.example.knowledge_assistant.knowledge.connector.jira;

import com.example.knowledge_assistant.knowledge.KnowledgeContext;
import com.example.knowledge_assistant.knowledge.connector.jira.model.JiraAgileResponse;
import com.example.knowledge_assistant.knowledge.connector.jira.model.JiraIssue;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
@Primary
public class RestJiraClient implements JiraClient {
    
    private final JiraConfig jiraConfig;
    private final RestTemplate restTemplate;

    @Override
    public List<JiraIssue> search(KnowledgeContext context) {
        try {
            String url = String.format(
                    "%s/rest/agile/1.0/board/1/issue?fields=summary,description",
                    jiraConfig.getApi().getUrl()
            );

            HttpHeaders headers = new HttpHeaders();
            String auth = jiraConfig.getApi().getEmail() + ":" + jiraConfig.getApi().getToken();
            String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());
            headers.set("Authorization", "Basic " + encodedAuth);
            headers.set("Content-Type", "application/json");

            log.info("Calling Jira API: {}", url);
            log.debug("Auth header set with Basic auth");

            HttpEntity<String> entity = new HttpEntity<>(headers);
            ResponseEntity<JiraAgileResponse> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    JiraAgileResponse.class
            );

            if (response.getBody() == null || response.getBody().getIssues() == null) {
                log.warn("No issues found from Jira API");
                return List.of();
            }

            log.info("Successfully fetched {} issues from Jira", response.getBody().getIssues().size());
            return response.getBody().getIssues().stream()
                    .map(this::mapToJiraIssue)
                    .collect(Collectors.toList());

        } catch (RestClientException e) {
            log.error("Error fetching issues from Jira API: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to fetch Jira issues: " + e.getMessage(), e);
        }
    }

    private JiraIssue mapToJiraIssue(JiraAgileResponse.JiraAgileIssue agileIssue) {
        String browseUrl = String.format(
                "%s/browse/%s",
                jiraConfig.getApi().getUrl(),
                agileIssue.getKey()
        );
        
        log.debug("Constructed Jira browse URL: {} for key: {}", browseUrl, agileIssue.getKey());
        
        return JiraIssue.builder()
                .key(agileIssue.getKey())
                .summary(agileIssue.getFields().getSummary())
                .description(agileIssue.getFields().getDescription())
                .url(browseUrl)
                .build();
    }
}

