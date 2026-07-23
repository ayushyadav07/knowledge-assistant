package com.example.knowledge_assistant.knowledge.connector.confluence;

import com.example.knowledge_assistant.knowledge.KnowledgeContext;
import com.example.knowledge_assistant.knowledge.connector.KnowledgeConnector;
import com.example.knowledge_assistant.knowledge.connector.confluence.model.ConfluencePage;
import com.example.knowledge_assistant.knowledge.model.KnowledgeDocument;
import com.example.knowledge_assistant.knowledge.KnowledgeSourceType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class ConfluenceConnector implements KnowledgeConnector {

    private final ConfluenceClient confluenceClient;

    @Override
    public KnowledgeSourceType getType() {
        return KnowledgeSourceType.CONFLUENCE;
    }

    @Override
    public List<KnowledgeDocument> retrieve(KnowledgeContext context) {

        List<ConfluencePage> pages = confluenceClient.search(context);

        return pages.stream()
                .map(page ->
                        KnowledgeDocument.builder()
                                .id(page.getId())
                                .title(page.getTitle())
                                .source(KnowledgeSourceType.CONFLUENCE)
                                .reference(page.getUrl())
                                .content(page.getContent())
                                .build()
                )
                .toList();

    }

}