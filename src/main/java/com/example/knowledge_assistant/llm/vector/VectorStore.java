package com.example.knowledge_assistant.llm.vector;

import com.example.knowledge_assistant.knowledge.model.KnowledgeDocument;
import com.example.knowledge_assistant.llm.retrieval.SearchResult;

import java.util.List;

public interface VectorStore {

    void add(KnowledgeDocument document);

    void addAll(List<KnowledgeDocument> documents);

    List<SearchResult> search(
            String question,
            int topK
    );

    int size();

}