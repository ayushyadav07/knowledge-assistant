package com.example.knowledge_assistant.service;

import com.example.knowledge_assistant.knowledge.KnowledgeContext;
import com.example.knowledge_assistant.knowledge.KnowledgeSourceType;
import com.example.knowledge_assistant.knowledge.connector.KnowledgeConnector;
import com.example.knowledge_assistant.knowledge.model.KnowledgeDocument;
import com.example.knowledge_assistant.llm.retrieval.SearchResult;
import com.example.knowledge_assistant.llm.retrieval.SemanticRetriever;
import com.example.knowledge_assistant.llm.vector.VectorStore;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RetrievalService {

    private final List<KnowledgeConnector> connectors;
    private final VectorStore vectorStore;
    private final SemanticRetriever semanticRetriever;

    public List<SearchResult> retrieve(
            KnowledgeContext context,
            List<KnowledgeSourceType> sources
    ) {

        List<KnowledgeDocument> documents = new ArrayList<>();

        for (KnowledgeConnector connector : connectors) {

            if (!sources.contains(connector.getType())) {
                continue;
            }

            if (connector.getType() == KnowledgeSourceType.TECHNICAL_REFERENCE
                    && !context.isTechnicalReferences()) {
                continue;
            }

            documents.addAll(connector.retrieve(context));

        }

        vectorStore.addAll(documents);

        return semanticRetriever.retrieve(
                context.getQuestion(),
                5
        );

    }
}