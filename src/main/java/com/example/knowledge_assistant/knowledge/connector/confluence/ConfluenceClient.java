package com.example.knowledge_assistant.knowledge.connector.confluence;

import com.example.knowledge_assistant.knowledge.KnowledgeContext;
import com.example.knowledge_assistant.knowledge.connector.confluence.model.ConfluencePage;

import java.util.List;

public interface ConfluenceClient {

    List<ConfluencePage> search(KnowledgeContext context);

}