package com.example.knowledge_assistant.knowledge.model;

import com.example.knowledge_assistant.knowledge.KnowledgeSourceType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KnowledgeDocument {

    /**
     * Unique identifier
     * Example:
     * RISK-123
     * CONF-45
     */
    private String id;

    /**
     * Human readable title
     */
    private String title;

    /**
     * JIRA / CONFLUENCE / ASSESSMENT / BACKEND
     */
    private KnowledgeSourceType source;

    /**
     * Actual content sent to LLM
     */
    private String content;

    /**
     * Optional URL for future
     */
    private String reference;

}