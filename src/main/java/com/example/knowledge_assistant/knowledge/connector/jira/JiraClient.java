package com.example.knowledge_assistant.knowledge.connector.jira;

import com.example.knowledge_assistant.knowledge.KnowledgeContext;
import com.example.knowledge_assistant.knowledge.connector.jira.model.JiraIssue;

import java.util.List;

public interface JiraClient {

    List<JiraIssue> search(KnowledgeContext context);

}