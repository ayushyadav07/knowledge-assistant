package com.example.knowledge_assistant.service;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DatabaseQueryService {

    private final JdbcTemplate jdbcTemplate;

    public Optional<DatabaseAnswer> query(String question) {

        String normalizedQuestion = normalize(question);

        Optional<String> sql = buildSql(normalizedQuestion);

        if (sql.isEmpty()) {
            return Optional.empty();
        }

        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql.get());

        return Optional.of(
                new DatabaseAnswer(sql.get(), formatRows(rows))
        );
    }

    private Optional<String> buildSql(String normalizedQuestion) {

        if (!isCountIntent(normalizedQuestion)) {
            return Optional.empty();
        }

        if (containsAny(normalizedQuestion, "confluence", "pages", "page")) {
            return Optional.of("SELECT COUNT(*) AS total_confluence_pages FROM confluence_pages");
        }

        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) AS total_jira_issues FROM jira_issues WHERE 1=1"
        );
        String searchableText = jiraSearchableText();

        if (containsAny(
                normalizedQuestion,
                "assessment",
                "assessments",
                "assesment",
                "assesments"
        )) {
            sql.append(" AND ").append(searchableText).append(" LIKE '%assessment%'");
        }

        if (containsAny(normalizedQuestion, "history", "histories")) {
            sql.append(" AND ").append(searchableText).append(" LIKE '%history%'");
        }

        if (containsAny(normalizedQuestion, "approved", "approval")) {
            sql.append(" AND ").append(searchableText).append(" LIKE '%approv%'");
        }

        if (containsAny(normalizedQuestion, "pending")) {
            sql.append(" AND ").append(searchableText).append(" LIKE '%pending%'");
        }

        if (containsAny(normalizedQuestion, "disabled")) {
            sql.append(" AND ").append(searchableText).append(" LIKE '%disabled%'");
        }

        if (containsAny(normalizedQuestion, "rejected")) {
            sql.append(" AND ").append(searchableText).append(" LIKE '%rejected%'");
        }

        if (containsAny(normalizedQuestion, "1.2", "1.2.0", "release 1.2")) {
            sql.append(" AND ").append(searchableText).append(" LIKE '%1.2.0%'");
        }

        return Optional.of(sql.toString());
    }

    private boolean isCountIntent(String normalizedQuestion) {

        return containsAny(
                normalizedQuestion,
                "how many",
                "count",
                "number of",
                "total",
                "provide number",
                "give me number"
        );
    }

    private String jiraSearchableText() {

        return "LOWER(COALESCE(issue_key, '') || ' ' || "
                + "COALESCE(summary, '') || ' ' || "
                + "COALESCE(description, '') || ' ' || "
                + "COALESCE(url, '') || ' ' || "
                + "COALESCE(labels, '') || ' ' || "
                + "COALESCE(module_name, '') || ' ' || "
                + "COALESCE(release_version, ''))";
    }

    private String normalize(String question) {
        return question == null ? "" : question.toLowerCase().trim();
    }

    private boolean containsAny(String text, String... keywords) {

        for (String keyword : keywords) {
            if (text.contains(keyword)) {
                return true;
            }
        }

        return false;
    }

    private String formatRows(List<Map<String, Object>> rows) {

        if (rows.isEmpty()) {
            return "No rows returned.";
        }

        StringBuilder result = new StringBuilder();

        for (int rowIndex = 0; rowIndex < rows.size(); rowIndex++) {

            Map<String, Object> row = rows.get(rowIndex);

            result.append(rowIndex + 1)
                    .append(") ");

            int fieldIndex = 0;

            for (Map.Entry<String, Object> entry : row.entrySet()) {

                if (fieldIndex > 0) {
                    result.append(" | ");
                }

                result.append(entry.getKey())
                        .append(" = ")
                        .append(entry.getValue());

                fieldIndex++;
            }

            result.append("\n");
        }

        return result.toString().trim();
    }

    public record DatabaseAnswer(String sql, String result) {
    }
}

