package com.example.knowledge_assistant.knowledge.connector.confluence;

import com.example.knowledge_assistant.knowledge.KnowledgeContext;
import com.example.knowledge_assistant.knowledge.connector.confluence.model.ConfluencePage;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(
        prefix = "app.knowledge",
        name = "source",
        havingValue = "postgres",
        matchIfMissing = true
)
public class PostgresConfluenceClient implements ConfluenceClient {

    private final ConfluencePageRepository confluencePageRepository;

    @Override
    public List<ConfluencePage> search(KnowledgeContext context) {

        return confluencePageRepository.findAll()
                .stream()
                .map(page -> ConfluencePage.builder()
                        .id(page.getId())
                        .title(page.getTitle())
                        .content(page.getContent())
                        .url(page.getUrl())
                        .space(page.getSpace())
                        .category(page.getCategory())
                        .labels(page.getLabels())
                        .build()
                )
                .toList();
    }
}

