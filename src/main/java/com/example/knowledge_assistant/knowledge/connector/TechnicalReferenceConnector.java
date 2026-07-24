package com.example.knowledge_assistant.knowledge.connector;

import com.example.knowledge_assistant.knowledge.KnowledgeContext;
import com.example.knowledge_assistant.knowledge.KnowledgeSourceType;
import com.example.knowledge_assistant.knowledge.loader.JsonKnowledgeLoader;
import com.example.knowledge_assistant.knowledge.model.KnowledgeDocument;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class TechnicalReferenceConnector implements KnowledgeConnector {

    private final JsonKnowledgeLoader loader;

    @Override
    public KnowledgeSourceType getType() {
        return KnowledgeSourceType.TECHNICAL_REFERENCE;
    }

    @Override
    public List<KnowledgeDocument> retrieve(KnowledgeContext context) {

        return loader.load(
                "knowledge/technical-overview.json",
                new TypeReference<List<KnowledgeDocument>>() {}
        );


    }

}