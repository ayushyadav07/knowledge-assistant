package com.example.knowledge_assistant.knowledge.connector.jira;

import com.example.knowledge_assistant.knowledge.KnowledgeContext;
import com.example.knowledge_assistant.knowledge.connector.jira.model.JiraIssue;
import com.example.knowledge_assistant.knowledge.loader.JsonKnowledgeLoader;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(
        prefix = "app.knowledge",
        name = "source",
        havingValue = "json"
)
public class JsonJiraClient implements JiraClient {

    private final JsonKnowledgeLoader loader;

    @Override
    public List<JiraIssue> search(KnowledgeContext context) {

        return loader.load(
                "knowledge/jira/issues.json",
                new TypeReference<List<JiraIssue>>() {
                }
        );

    }

}