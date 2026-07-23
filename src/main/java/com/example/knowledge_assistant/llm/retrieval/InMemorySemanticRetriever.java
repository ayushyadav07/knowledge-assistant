package com.example.knowledge_assistant.llm.retrieval;

import com.example.knowledge_assistant.knowledge.model.KnowledgeDocument;
import com.example.knowledge_assistant.llm.vector.VectorStore;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class InMemorySemanticRetriever implements SemanticRetriever {

    private final VectorStore vectorStore;

    @Override
    public List<SearchResult> retrieve(
            String question,
            int topK
    ) {

        return vectorStore.search(
                question,
                topK
        );

    }

}