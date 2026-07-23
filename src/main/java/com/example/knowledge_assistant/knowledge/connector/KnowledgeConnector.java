package com.example.knowledge_assistant.knowledge.connector;

import com.example.knowledge_assistant.knowledge.KnowledgeContext;
import com.example.knowledge_assistant.knowledge.KnowledgeSourceType;
import com.example.knowledge_assistant.knowledge.model.KnowledgeDocument;

import java.util.List;

public interface KnowledgeConnector {

    KnowledgeSourceType getType();

    List<KnowledgeDocument> retrieve(KnowledgeContext context);
}