package com.example.knowledge_assistant.planner;

import org.springframework.stereotype.Component;

@Component
public class PlannerPromptBuilder {

    public String build(String question) {

        return """
You are an AI Router.

Available knowledge sources are:

- JIRA
- CONFLUENCE
- ASSESSMENT
- BACKEND
- FRONTEND
- DATABASE

Return ONLY the source names separated by commas.

Question:

"""
                + question;

    }

}