package com.example.knowledge_assistant.service;

import com.example.knowledge_assistant.knowledge.KnowledgeContext;
import com.example.knowledge_assistant.knowledge.KnowledgeSourceType;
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
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AiOrchestrator {

    private final SemanticRetriever semanticRetriever;

    private final KnowledgePlanner knowledgePlanner;

    private final PromptBuilder promptBuilder;

    private final LlmProvider llmProvider;

    private final MockRiskAnalyticsService mockRiskAnalyticsService;

    public ChatResponse chat(ChatRequest request) {

        KnowledgeContext context = KnowledgeContext.builder()
                .question(request.getQuestion())
                .application(request.getApplication())
                .assessmentId(request.getAssessmentId())
                .technicalReferences(request.isTechnicalReferences())
                .language("en")
                .build();

        List<KnowledgeDocument> documents;
        List<String> suggestedQuestions;

        if (isAnalyticsQuestion(context.getQuestion())) {

            String analyticsData = mockRiskAnalyticsService.resolveAnswer(context.getQuestion());

            String content = analyticsData != null
                    ? analyticsData
                    : "Available risk assessment data: 9 assessments, 9 customers, 6 risk rules. Ask about counts, risk scores, loan amounts, AML/PEP flags, credit scores, rules, or specific application numbers (RA-1001 to RA-1009).";

            documents = List.of(
                    KnowledgeDocument.builder()
                            .id("analytics-data")
                            .title("Risk Assessment Analytics Data")
                            .source(KnowledgeSourceType.DATABASE)
                            .content(content)
                            .reference("risk-assessment-database")
                            .build()
            );

            suggestedQuestions = List.of(
                    "How many high-risk cases do we have?",
                    "What is the average risk score?",
                    "Show cases by status"
            );

        } else {

            List<SearchResult> results = semanticRetriever.retrieve(context.getQuestion(), 5);

            documents = results.stream()
                    .map(SearchResult::getDocument)
                    .toList();

            suggestedQuestions = List.of(
                    "Explain in simple terms",
                    "Show related Jira",
                    "Show related Confluence"
            );

        }

        String prompt = promptBuilder.build(context, documents);

        String answer = llmProvider.generate(prompt);

        List<ReferenceResponse> references = documents.stream()
                .map(document -> ReferenceResponse.builder()
                        .title(document.getTitle())
                        .source(document.getSource())
                        .reference(document.getReference())
                        .build())
                .toList();

        return ChatResponse.builder()
                .answer(answer)
                .references(references)
                .suggestedQuestions(suggestedQuestions)
                .build();

    }

    /**
     * Returns true for data/analytics questions about the risk assessment database.
     * Returns false for documentation/process/Jira/Confluence questions.
     */
    private boolean isAnalyticsQuestion(String question) {

        if (question == null || question.isBlank()) {
            return false;
        }

        String q = question.toLowerCase(Locale.ROOT);

        // Explicit knowledge-base triggers → NOT analytics
        if (q.contains("jira") || q.contains("confluence") || q.contains("ticket") ||
                q.contains("release note") || q.contains("feature request")) {
            return false;
        }
        if (q.contains("how to") || q.contains("tutorial") || q.contains("guide me") ||
                q.contains("step by step")) {
            return false;
        }

        // Strong analytics signals
        return q.contains("how many") ||
               q.contains("total") ||
               q.contains("average") || q.contains("avg") ||
               q.contains("risk score") ||
               q.contains("loan amount") || q.contains("loan_amount") ||
               q.contains("credit score") || q.contains("credit_score") ||
               q.contains("debt to income") || q.contains("debt-to-income") || q.contains("dti") ||
               q.contains("aml") || q.contains("pep") ||
               q.contains("collateral") ||
               q.contains("risk rule") || q.contains("risk_rule") ||
               q.contains("assessor") ||
               q.contains("high-risk") || q.contains("high risk") ||
               q.contains("distribution") || q.contains("breakdown") || q.contains("trend") ||
               q.contains("ra-") ||
               q.contains("show latest") || q.contains("latest application") ||
               q.contains("top 10") || q.contains("top ten") ||
               q.contains("approval rate") || q.contains("loan exposure") ||
               q.contains("by country") || q.contains("by category") || q.contains("by status") ||
               q.contains("employment type") || q.contains("customer type") ||
               q.contains("approved") || q.contains("rejected") || q.contains("pending") || q.contains("under review") ||
               q.contains("assessment") || q.contains("applications were");

    }

}