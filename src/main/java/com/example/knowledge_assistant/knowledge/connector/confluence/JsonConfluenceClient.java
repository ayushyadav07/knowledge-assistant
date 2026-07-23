package com.example.knowledge_assistant.knowledge.connector.confluence;

import com.example.knowledge_assistant.knowledge.KnowledgeContext;
import com.example.knowledge_assistant.knowledge.connector.confluence.model.ConfluencePage;
import com.example.knowledge_assistant.knowledge.loader.JsonKnowledgeLoader;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(
        prefix = "app.knowledge",
        name = "source",
        havingValue = "json"
)
public class JsonConfluenceClient implements ConfluenceClient {

    private final JsonKnowledgeLoader loader;

    @Override
    public List<ConfluencePage> search(KnowledgeContext context) {

        return loader.load(
                "knowledge/confluence/pages.json",
                new TypeReference<List<ConfluencePage>>() {
                }
        );

    }

}