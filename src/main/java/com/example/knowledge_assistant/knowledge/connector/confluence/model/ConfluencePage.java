package com.example.knowledge_assistant.knowledge.connector.confluence.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConfluencePage {

    private String id;

    private String title;

    private String content;

    private String url;

    private String space;

    private String category;

    private List<String> labels;

}