package com.example.knowledge_assistant.knowledge.connector.jira;

import com.example.knowledge_assistant.knowledge.KnowledgeContext;
import com.example.knowledge_assistant.knowledge.connector.jira.model.JiraIssue;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(
        prefix = "app.knowledge",
        name = "source",
        havingValue = "postgres",
        matchIfMissing = true
)
public class PostgresJiraClient implements JiraClient {

    private final JiraIssueRepository jiraIssueRepository;

    @Override
    public List<JiraIssue> search(KnowledgeContext context) {

        return jiraIssueRepository.findAll()
                .stream()
                .map(issue -> JiraIssue.builder()
                        .key(issue.getKey())
                        .summary(issue.getSummary())
                        .description(issue.getDescription())
                        .url(issue.getUrl())
                        .labels(issue.getLabels())
                        .module(issue.getModule())
                        .release(issue.getRelease())
                        .build()
                )
                .toList();
    }
}

