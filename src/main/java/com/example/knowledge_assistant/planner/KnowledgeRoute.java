package com.example.knowledge_assistant.planner;

import com.example.knowledge_assistant.knowledge.KnowledgeSourceType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KnowledgeRoute {

    private List<KnowledgeSourceType> sources;

}