package com.example.knowledge_assistant.knowledge.connector.jira.entity;

import com.example.knowledge_assistant.knowledge.persistence.StringListConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "jira_issues")
public class JiraIssueEntity {

    @Id
    @Column(name = "issue_key")
    private String key;

    private String summary;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String url;

    @Convert(converter = StringListConverter.class)
    @Column(columnDefinition = "TEXT")
    private List<String> labels;

    @Column(name = "module_name")
    private String module;

    @Column(name = "release_version")
    private String release;
}

