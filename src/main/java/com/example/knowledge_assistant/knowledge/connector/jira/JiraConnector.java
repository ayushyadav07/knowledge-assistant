package com.example.knowledge_assistant.knowledge.connector.jira;

import com.example.knowledge_assistant.knowledge.KnowledgeContext;
import com.example.knowledge_assistant.knowledge.connector.KnowledgeConnector;
import com.example.knowledge_assistant.knowledge.connector.jira.model.JiraIssue;
import com.example.knowledge_assistant.knowledge.model.KnowledgeDocument;
import com.example.knowledge_assistant.knowledge.KnowledgeSourceType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class JiraConnector implements KnowledgeConnector {

    private final JiraClient jiraClient;

    @Override
    public KnowledgeSourceType getType() {
        return KnowledgeSourceType.JIRA;
    }

    @Override
    public List<KnowledgeDocument> retrieve(KnowledgeContext context) {

        List<JiraIssue> issues = jiraClient.search(context);

        return issues.stream()
                .map(issue ->
                        KnowledgeDocument.builder()
                                .id(issue.getKey())
                                .title(issue.getSummary())
                                .source(KnowledgeSourceType.JIRA)
                                .reference(issue.getUrl())
                                .content(issue.getDescription())
                                .build()
                )
                .toList();

    }

}