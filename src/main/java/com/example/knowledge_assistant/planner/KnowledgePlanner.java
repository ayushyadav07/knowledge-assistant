package com.example.knowledge_assistant.planner;

import com.example.knowledge_assistant.knowledge.KnowledgeSourceType;
import com.example.knowledge_assistant.llm.provider.LlmProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class KnowledgePlanner {

    private final PlannerPromptBuilder promptBuilder;

    private final LlmProvider llmProvider;

    public KnowledgeRoute plan(String question) {

        String prompt =
                promptBuilder.build(question);

        String answer =
                llmProvider.generate(prompt);

        List<KnowledgeSourceType> sources =
                new ArrayList<>();

        for (KnowledgeSourceType type : KnowledgeSourceType.values()) {

            if (answer.toUpperCase().contains(type.name())) {

                sources.add(type);

            }

        }

        if (sources.isEmpty()) {

            sources.add(KnowledgeSourceType.CONFLUENCE);

        }

        return KnowledgeRoute.builder()
                .sources(sources)
                .build();

    }

}