package com.example.knowledge_assistant.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChatRequest {

    @NotBlank(message = "Question is required")
    private String question;

    private String application;

    private String assessmentId;

    private boolean technicalReferences;

}