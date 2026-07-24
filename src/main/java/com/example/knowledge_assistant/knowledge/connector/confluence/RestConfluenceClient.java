package com.example.knowledge_assistant.knowledge.connector.confluence;

import com.example.knowledge_assistant.knowledge.KnowledgeContext;
import com.example.knowledge_assistant.knowledge.connector.confluence.model.ConfluencePage;
import com.example.knowledge_assistant.knowledge.connector.confluence.model.ConfluenceApiResponse;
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

import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
@Primary
public class RestConfluenceClient implements ConfluenceClient {
    
    private final ConfluenceConfig confluenceConfig;
    private final RestTemplate restTemplate;

    @Override
    public List<ConfluencePage> search(KnowledgeContext context) {
        List<ConfluencePage> pages = new ArrayList<>();

        if (confluenceConfig.getPageIds() == null || confluenceConfig.getPageIds().isEmpty()) {
            log.warn("No page IDs configured");
            return pages;
        }

        for (Integer pageId : confluenceConfig.getPageIds()) {
            try {
                String url = String.format(
                        "%s/rest/api/content/%d?expand=body.storage",
                        confluenceConfig.getApi().getUrl(),
                        pageId
                );

                HttpHeaders headers = new HttpHeaders();
                String auth = confluenceConfig.getApi().getEmail() + ":" + confluenceConfig.getApi().getToken();
                String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes());
                headers.set("Authorization", "Basic " + encodedAuth);
                headers.set("Content-Type", "application/json");

                log.info("Fetching Confluence page ID: {}", pageId);

                HttpEntity<String> entity = new HttpEntity<>(headers);
                ResponseEntity<ConfluenceApiResponse> response = restTemplate.exchange(
                        url,
                        HttpMethod.GET,
                        entity,
                        ConfluenceApiResponse.class
                );

                if (response.getBody() != null) {
                    ConfluenceApiResponse apiResponse = response.getBody();
                    ConfluencePage page = mapToConfluencePage(apiResponse);
                    pages.add(page);
                    log.info("Successfully fetched page: {} (ID: {})", apiResponse.getTitle(), pageId);
                } else {
                    log.warn("No page found for ID: {}", pageId);
                }

            } catch (RestClientException e) {
                log.error("Error fetching page ID {}: {}", pageId, e.getMessage(), e);
            }
        }

        log.info("Fetched total {} pages from Confluence", pages.size());
        return pages;
    }

    private ConfluencePage mapToConfluencePage(ConfluenceApiResponse apiResponse) {
        String content = "";
        if (apiResponse.getBody() != null && 
            apiResponse.getBody().getStorage() != null && 
            apiResponse.getBody().getStorage().getValue() != null) {
            content = apiResponse.getBody().getStorage().getValue();
        }

        String url = "";
        if (apiResponse.getLinks() != null && apiResponse.getLinks().getWebui() != null) {
            String webuiPath = apiResponse.getLinks().getWebui();
            
            // Check if it's already a full URL or just a relative path
            if (webuiPath.startsWith("http")) {
                // Already has protocol
                url = webuiPath;
            } else {
                // Relative path - construct full URL
                url = String.format(
                        "%s%s",
                        confluenceConfig.getApi().getUrl(),
                        webuiPath
                );
            }
            
            log.debug("Constructed Confluence URL: {} from path: {}", url, webuiPath);
        }

        return ConfluencePage.builder()
                .id(apiResponse.getId())
                .title(apiResponse.getTitle())
                .content(content)
                .url(url)
                .build();
    }
}
