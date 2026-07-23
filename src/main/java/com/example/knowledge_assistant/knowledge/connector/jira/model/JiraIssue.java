package com.example.knowledge_assistant.knowledge.connector.jira.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JiraIssue {

    private String key;

    private String summary;

    private String description;

    private String url;

    private List<String> labels;

    private String module;

    private String release;

}