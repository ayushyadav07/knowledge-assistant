package com.example.knowledge_assistant.service;

import com.example.knowledge_assistant.knowledge.KnowledgeContext;
import com.example.knowledge_assistant.knowledge.KnowledgeSourceType;
import com.example.knowledge_assistant.knowledge.connector.TechnicalReferenceConnector;
import com.example.knowledge_assistant.knowledge.model.KnowledgeDocument;
import com.example.knowledge_assistant.llm.provider.LlmProvider;
import com.example.knowledge_assistant.llm.retrieval.SearchResult;
import com.example.knowledge_assistant.llm.retrieval.SemanticRetriever;
import com.example.knowledge_assistant.model.ChatRequest;
import com.example.knowledge_assistant.model.ChatResponse;
import com.example.knowledge_assistant.model.ReferenceResponse;
import com.example.knowledge_assistant.planner.KnowledgePlanner;
import com.example.knowledge_assistant.prompt.PromptBuilder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiOrchestrator {

    private final SemanticRetriever semanticRetriever;

    private final KnowledgePlanner knowledgePlanner;

    private final PromptBuilder promptBuilder;

    private final LlmProvider llmProvider;

    private final TechnicalReferenceConnector technicalReferenceConnector;

    private static final String[] UNAVAILABLE_KEYWORDS = {
            "i don't have",
            "i don't know",
            "no information",
            "not available",
            "unavailable",
            "cannot find",
            "not found",
            "unclear",
            "uncertain",
            "no data",
            "not documented",
            "not in my knowledge",
            "unable to find"
    };

    public ChatResponse chat(ChatRequest request) {

        KnowledgeContext context = KnowledgeContext.builder()
                .question(request.getQuestion())
                .application(request.getApplication())
                .assessmentId(request.getAssessmentId())
                .technicalReferences(request.isTechnicalReferences())
                .language("en")
                .build();

        List<SearchResult> results =
                semanticRetriever.retrieve(
                        context.getQuestion(),
                        5
                );

        List<KnowledgeDocument> documents =
                new ArrayList<>(results.stream()
                        .map(SearchResult::getDocument)
                        .toList());
        if (context.isTechnicalReferences()) {

            documents.addAll(
                    technicalReferenceConnector.retrieve(context)
            );

        }
        String prompt =
                promptBuilder.build(
                        context,
                        documents
                );

        String answer =
                llmProvider.generate(prompt);

        boolean isInformationUnavailable = isInformationUnavailable(answer);

        List<ReferenceResponse> references = new ArrayList<>();
        String technicalInsight = null;
        if (!isInformationUnavailable) {
            references = documents.stream()
                    .filter(this::hasValidReference)
                    .filter(document ->
                            !KnowledgeSourceType.TECHNICAL_REFERENCE.equals(document.getSource()))
                    .limit(1)
                    .map(this::mapToReference)
                    .toList();

            if (context.isTechnicalReferences()) {

                KnowledgeDocument technicalDocument = documents.stream()
                        .filter(document ->
                                KnowledgeSourceType.TECHNICAL_REFERENCE.equals(document.getSource()))
                        .findFirst()
                        .orElse(null);

                if (technicalDocument != null) {

                    technicalInsight = technicalDocument.getContent();

                    log.info("Technical Insight Found : {}",
                            technicalInsight);

                } else {

                    log.warn("No Technical Document Found");

                }

            }

            if (!references.isEmpty()) {
                ReferenceResponse ref = references.get(0);
                log.info("Information available - Sending reference - Title: {}, Source: {}, URL: {}",
                        ref.getTitle(), ref.getSource(), ref.getReference());
            }
        } else {
            log.info("Information unavailable for question: {} - No references will be sent", request.getQuestion());
        }

        return ChatResponse.builder()
                .answer(answer)
                .references(references)
                .technicalInsight(technicalInsight)
                .suggestedQuestions(
                        List.of(
                                "Explain in simple terms",
                                "Show related Jira",
                                "Show related Confluence"
                        )
                )
                .build();

    }

    private boolean isInformationUnavailable(String answer) {
        if (answer == null || answer.isEmpty()) {
            return true;
        }

        String lowerAnswer = answer.toLowerCase();

        for (String keyword : UNAVAILABLE_KEYWORDS) {
            if (lowerAnswer.contains(keyword)) {
                log.debug("Found unavailability keyword: '{}'", keyword);
                return true;
            }
        }

        return false;
    }

    private boolean hasValidReference(KnowledgeDocument document) {
        boolean isValid = document.getReference() != null && !document.getReference().trim().isEmpty();
        if (!isValid) {
            log.debug("Document {} has no valid reference URL", document.getId());
        }
        return isValid;
    }

    private ReferenceResponse mapToReference(KnowledgeDocument document) {
        return ReferenceResponse.builder()
                .title(document.getTitle())
                .source(document.getSource())
                .reference(document.getReference())
                .build();
    }

}
