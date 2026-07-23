package com.example.knowledge_assistant.knowledge;

import com.example.knowledge_assistant.knowledge.connector.KnowledgeConnector;
import com.example.knowledge_assistant.knowledge.model.KnowledgeDocument;
import com.example.knowledge_assistant.llm.vector.VectorStore;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class KnowledgeIndexer {

    private final List<KnowledgeConnector> connectors;

    private final VectorStore vectorStore;

    @PostConstruct
    public void initialize() {

        KnowledgeContext context = KnowledgeContext.builder()
                .question("")
                .language("en")
                .build();

        List<KnowledgeDocument> documents = new ArrayList<>();

        for (KnowledgeConnector connector : connectors) {

            documents.addAll(
                    connector.retrieve(context)
            );

        }

        vectorStore.addAll(documents);

        System.out.println("--------------------------------");

        System.out.println("Knowledge indexed : "
                + vectorStore.size());

        System.out.println("--------------------------------");

    }

}