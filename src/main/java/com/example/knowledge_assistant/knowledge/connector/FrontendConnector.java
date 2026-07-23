package com.example.knowledge_assistant.knowledge.connector;

import com.example.knowledge_assistant.knowledge.KnowledgeContext;
import com.example.knowledge_assistant.knowledge.model.KnowledgeDocument;
import com.example.knowledge_assistant.knowledge.KnowledgeSourceType;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class FrontendConnector implements KnowledgeConnector {

    @Override
    public KnowledgeSourceType getType() {
        return KnowledgeSourceType.FRONTEND;
    }

    @Override
    public List<KnowledgeDocument> retrieve(KnowledgeContext context) {

        return Collections.emptyList();

    }

}