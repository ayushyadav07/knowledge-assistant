package com.example.knowledge_assistant.llm.vector;

import com.example.knowledge_assistant.knowledge.model.KnowledgeDocument;
import com.example.knowledge_assistant.llm.embedding.EmbeddingProvider;
import com.example.knowledge_assistant.llm.retrieval.SearchResult;
import com.example.knowledge_assistant.llm.similarity.CosineSimilarity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@RequiredArgsConstructor
public class InMemoryVectorStore implements VectorStore {

    private final EmbeddingProvider embeddingProvider;

    /**
     * documentId -> VectorDocument
     */
    private final Map<String, VectorDocument> vectors =
            new ConcurrentHashMap<>();

    @Override
    public void add(KnowledgeDocument document) {

        float[] embedding =
                embeddingProvider.embed(document.getContent());

        VectorDocument vectorDocument =
                VectorDocument.builder()
                        .id(document.getId())
                        .document(document)
                        .embedding(embedding)
                        .build();

        vectors.put(
                document.getId(),
                vectorDocument
        );

    }

    @Override
    public void addAll(List<KnowledgeDocument> documents) {

        documents.forEach(this::add);

    }

    @Override
    public List<SearchResult> search(
            String question,
            int topK
    ) {

        float[] questionEmbedding =
                embeddingProvider.embed(question);

        List<SearchResult> results =  vectors.values()
                .stream()

                .map(vectorDocument -> {

                    double score =
                            CosineSimilarity.calculate(
                                    questionEmbedding,
                                    vectorDocument.getEmbedding()
                            );

                    return SearchResult.builder()
                            .document(vectorDocument.getDocument())
                            .similarity(score)
                            .build();

                })

                .sorted(
                        Comparator.comparingDouble(
                                SearchResult::getSimilarity
                        ).reversed()
                )

                .limit(topK)

                .toList();
        results.forEach(result ->
                System.out.println(
                        result.getDocument().getTitle()
                                + " -> "
                                + result.getSimilarity()
                ));

        return results;
    }

    @Override
    public int size() {

        return vectors.size();

    }

}