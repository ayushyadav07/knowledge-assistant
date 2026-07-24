package com.example.knowledge_assistant.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatResponse {

    private String answer;

    private List<ReferenceResponse> references;

    private List<String> suggestedQuestions;

    private String technicalInsight;
}