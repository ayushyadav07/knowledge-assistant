package com.example.knowledge_assistant.llm.retrieval;

import com.example.knowledge_assistant.knowledge.model.KnowledgeDocument;

import java.util.List;

public interface SemanticRetriever {

    List<SearchResult> retrieve(
            String question,
            int topK
    );

}