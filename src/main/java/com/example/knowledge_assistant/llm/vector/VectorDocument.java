package com.example.knowledge_assistant.llm.vector;

import com.example.knowledge_assistant.knowledge.model.KnowledgeDocument;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VectorDocument {

    private String id;

    private KnowledgeDocument document;

    private float[] embedding;
}