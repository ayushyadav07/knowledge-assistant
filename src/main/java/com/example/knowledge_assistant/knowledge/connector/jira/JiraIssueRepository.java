package com.example.knowledge_assistant.knowledge.connector.jira;

import com.example.knowledge_assistant.knowledge.connector.jira.entity.JiraIssueEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JiraIssueRepository extends JpaRepository<JiraIssueEntity, String> {
}

