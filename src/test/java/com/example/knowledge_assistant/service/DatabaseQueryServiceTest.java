package com.example.knowledge_assistant.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertTrue;

class DatabaseQueryServiceTest {

	private DatabaseQueryService service;

	@BeforeEach
	void setUp() {

		DriverManagerDataSource dataSource = new DriverManagerDataSource();
		dataSource.setDriverClassName("org.h2.Driver");
		dataSource.setUrl("jdbc:h2:mem:db_query_service_test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1");
		dataSource.setUsername("sa");
		dataSource.setPassword("");

		JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);

		jdbcTemplate.execute("DROP TABLE IF EXISTS jira_issues");
		jdbcTemplate.execute("DROP TABLE IF EXISTS confluence_pages");

		jdbcTemplate.execute("""
				CREATE TABLE jira_issues (
					issue_key VARCHAR(50) PRIMARY KEY,
					summary VARCHAR(255) NOT NULL,
					description TEXT NOT NULL,
					url VARCHAR(255),
					labels TEXT,
					module_name VARCHAR(255),
					release_version VARCHAR(50)
				)
				""");

		jdbcTemplate.execute("""
				CREATE TABLE confluence_pages (
					id VARCHAR(50) PRIMARY KEY,
					title VARCHAR(255) NOT NULL,
					content TEXT NOT NULL,
					url VARCHAR(255),
					space_name VARCHAR(255),
					labels TEXT,
					category VARCHAR(255)
				)
				""");

		jdbcTemplate.update(
				"INSERT INTO jira_issues (issue_key, summary, description, labels, module_name, release_version) VALUES (?, ?, ?, ?, ?, ?)",
				"RISK-184", "Assessment creation restricted", "Assessment creation must only be available to Loan Officers.", "assessment,loan,authorization", "Assessment", "1.2.0"
		);
		jdbcTemplate.update(
				"INSERT INTO jira_issues (issue_key, summary, description, labels, module_name, release_version) VALUES (?, ?, ?, ?, ?, ?)",
				"RISK-310", "Assessment Creation Disabled", "Assessment creation feature is disabled in Release 1.2 because of pending approval workflow.", "assessment,release", "Assessment", "1.2.0"
		);
		jdbcTemplate.update(
				"INSERT INTO jira_issues (issue_key, summary, description, labels, module_name, release_version) VALUES (?, ?, ?, ?, ?, ?)",
				"RISK-221", "History Filters", "History page should support search and risk category filters.", "history,filter", "History", "1.2.0"
		);

		jdbcTemplate.update(
				"INSERT INTO confluence_pages (id, title, content, url, space_name, labels, category) VALUES (?, ?, ?, ?, ?, ?, ?)",
				"CONF-001", "Role Access Matrix", "Risk Analysts can review and approve assessments.", "CONF-001", "Risk Platform", "roles,authorization,security", "Access Control"
		);

		service = new DatabaseQueryService(jdbcTemplate);
	}

	@Test
	void returnsAssessmentCount() {

		Optional<DatabaseQueryService.DatabaseAnswer> answer =
				service.query("What is the number of assessments?");

		assertTrue(answer.isPresent());
		assertTrue(answer.get().result().contains("total_jira_issues = 2"));
	}

	@Test
	void returnsApprovedAssessmentCount() {

		Optional<DatabaseQueryService.DatabaseAnswer> answer =
				service.query("Provide number of approved assessments");

		assertTrue(answer.isPresent());
		assertTrue(answer.get().result().contains("total_jira_issues = 1"));
	}

	@Test
	void returnsConfluenceCount() {

		Optional<DatabaseQueryService.DatabaseAnswer> answer =
				service.query("How many confluence pages are there?");

		assertTrue(answer.isPresent());
		assertTrue(answer.get().result().contains("total_confluence_pages = 1"));
	}

	@Test
	void ignoresNonCountQuestion() {

		Optional<DatabaseQueryService.DatabaseAnswer> answer =
				service.query("Show all assessments from database");

		assertTrue(answer.isEmpty());
	}
}

