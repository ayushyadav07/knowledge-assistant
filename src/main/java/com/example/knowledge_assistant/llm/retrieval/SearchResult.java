package com.example.knowledge_assistant.llm.retrieval;

import com.example.knowledge_assistant.knowledge.model.KnowledgeDocument;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class SearchResult {

    private KnowledgeDocument document;

    private double similarity;

}