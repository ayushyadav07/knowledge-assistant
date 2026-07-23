package com.example.knowledge_assistant.llm.embedding;

import java.util.List;

public interface EmbeddingProvider {

    float[] embed(String text);

}