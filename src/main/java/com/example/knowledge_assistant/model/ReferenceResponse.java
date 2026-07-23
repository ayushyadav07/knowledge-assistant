package com.example.knowledge_assistant.model;

import com.example.knowledge_assistant.knowledge.KnowledgeSourceType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReferenceResponse {

    private String title;

    private KnowledgeSourceType source;

    private String reference;
}