package com.example.knowledge_assistant.service;

import com.example.knowledge_assistant.knowledge.KnowledgeContext;
import com.example.knowledge_assistant.knowledge.model.KnowledgeDocument;
import com.example.knowledge_assistant.llm.provider.LlmProvider;
import com.example.knowledge_assistant.llm.retrieval.SearchResult;
import com.example.knowledge_assistant.llm.retrieval.SemanticRetriever;
import com.example.knowledge_assistant.model.ChatRequest;
import com.example.knowledge_assistant.model.ChatResponse;
import com.example.knowledge_assistant.model.ReferenceResponse;
import com.example.knowledge_assistant.planner.KnowledgePlanner;
import com.example.knowledge_assistant.planner.KnowledgeRoute;
import com.example.knowledge_assistant.prompt.PromptBuilder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AiOrchestrator {

    private final SemanticRetriever semanticRetriever;

    private final KnowledgePlanner knowledgePlanner;

    private final PromptBuilder promptBuilder;

    private final LlmProvider llmProvider;

    public ChatResponse chat(ChatRequest request) {

        KnowledgeContext context = KnowledgeContext.builder()
                .question(request.getQuestion())
                .application(request.getApplication())
                .assessmentId(request.getAssessmentId())
                .technicalReferences(request.isTechnicalReferences())
                .language("en")
                .build();
//        KnowledgeRoute route = knowledgePlanner.plan(request.getQuestion());
        List<SearchResult> results =
                semanticRetriever.retrieve(
                        context.getQuestion(),
                        5
                );

        List<KnowledgeDocument> documents =
                results.stream()
                        .map(SearchResult::getDocument)
                        .toList();

        String prompt =
                promptBuilder.build(
                        context,
                        documents
                );

        String answer =
                llmProvider.generate(prompt);

        List<ReferenceResponse> references =
                documents.stream()
                        .map(document -> ReferenceResponse.builder()
                                .title(document.getTitle())
                                .source(document.getSource())
                                .reference(document.getReference())
                                .build())
                        .toList();

        return ChatResponse.builder()
                .answer(answer)
                .references(references)
                .suggestedQuestions(
                        List.of(
                                "Explain in simple terms",
                                "Show related Jira",
                                "Show related Confluence"
                        )
                )
                .build();

    }

}