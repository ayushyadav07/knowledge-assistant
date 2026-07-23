package com.example.knowledge_assistant.llm.embedding;

import com.google.genai.Client;
import com.google.genai.types.ContentEmbedding;
import com.google.genai.types.EmbedContentResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GeminiEmbeddingProvider implements EmbeddingProvider {

    private final Client client;

    @Override
    public float[] embed(String text) {

        EmbedContentResponse response =
                client.models.embedContent(
                        "gemini-embedding-2",
                        text,
                        null
                );

        ContentEmbedding embedding = response.embeddings()
                .orElseThrow(() -> new IllegalStateException("No embeddings returned"))
                .getFirst();

        List<Float> values = embedding.values()
                .orElseThrow(() -> new IllegalStateException("No embedding values returned"));

        float[] result = new float[values.size()];
        for (int i = 0; i < values.size(); i++) {
            result[i] = values.get(i);
        }

        return result;
    }

}