package com.example.knowledge_assistant.prompt;

import com.example.knowledge_assistant.knowledge.KnowledgeContext;
import com.example.knowledge_assistant.knowledge.KnowledgeSourceType;
import com.example.knowledge_assistant.knowledge.model.KnowledgeDocument;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PromptBuilder {

    public String build(KnowledgeContext context,
                        List<KnowledgeDocument> documents) {

        StringBuilder prompt = new StringBuilder();

        prompt.append("""
You are an AI Knowledge Assistant for the Risk Assessment Platform.

Always answer ONLY using the supplied knowledge.

If the answer cannot be found,
say that the information is unavailable.

""");

        prompt.append("""
Question:

""");

        prompt.append(context.getQuestion());

        prompt.append("\n\n");

        prompt.append("""
Knowledge Base

""");

        prompt.append("""
Business Knowledge
------------------

""");
        boolean technicalAdded = false;
        for (KnowledgeDocument document : documents) {

            if (document.getSource() == KnowledgeSourceType.TECHNICAL_REFERENCE) {
                continue;
            }

            if (!technicalAdded) {

                prompt.append("""

Technical Implementation
------------------------

""");

                technicalAdded = true;

            }

            prompt.append("---------------------------------\n");

            prompt.append("Title : ")
                    .append(document.getTitle())
                    .append("\n");

            prompt.append(document.getContent());

            prompt.append("\n\n");

        }

        prompt.append("""

Answer:
""");

        return prompt.toString();

    }

}