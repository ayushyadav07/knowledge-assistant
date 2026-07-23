package com.example.knowledge_assistant.knowledge;

import lombok.*;

@Data
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class KnowledgeContext {

    /**
     * User question
     */
    private String question;

    /**
     * Application name
     * Example: Risk Assessment Platform
     */
    private String application;

    /**
     * Current Assessment
     */
    private String assessmentId;

    /**
     * Whether technical references should be included
     */
    private boolean technicalReferences;

    /**
     * Current UI page
     * Dashboard / Assessment / History
     */
    private String currentPage;

    /**
     * Current logged-in user role
     */
    private String userRole;

    /**
     * Language requested by user
     */
    @Builder.Default
    private String language = "en";

}