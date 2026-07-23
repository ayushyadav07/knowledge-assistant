package com.example.knowledge_assistant.knowledge.connector;

import com.example.knowledge_assistant.knowledge.KnowledgeContext;
import com.example.knowledge_assistant.knowledge.model.KnowledgeDocument;
import com.example.knowledge_assistant.knowledge.KnowledgeSourceType;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class AssessmentConnector implements KnowledgeConnector {

    @Override
    public KnowledgeSourceType getType() {
        return KnowledgeSourceType.ASSESSMENT;
    }

    @Override
    public List<KnowledgeDocument> retrieve(KnowledgeContext context) {

        /*
         * Phase 2:
         * Fetch assessment from database using assessmentId
         */

        return Collections.emptyList();

    }

}