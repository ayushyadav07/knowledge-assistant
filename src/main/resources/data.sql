INSERT INTO confluence_pages (id, title, content, url, space_name, labels, category)
VALUES
    ('CONF-001', 'Role Access Matrix', 'Loan Officers can create new risk assessments. Risk Analysts can review and approve assessments. Business Users have read-only access to assessment data and dashboards.', 'CONF-001', 'Risk Platform', 'roles,authorization,security', 'Access Control'),
    ('CONF-002', 'Release Notes 1.2.0', 'Release 1.2.0 introduces dashboard enhancements, history filters, improved audit logging and optimized risk score calculation. Assessment creation workflow is currently under phased rollout.', 'CONF-002', 'Release Notes', 'release,v1.2', 'Release'),
    ('CONF-003', 'Risk Assessment Overview', 'The Risk Assessment Platform helps financial institutions evaluate customer applications using configurable business rules, AML checks, PEP verification, debt-to-income ratio, credit score analysis and manual review workflows.', 'CONF-003', 'Business Documentation', 'overview,risk', 'Business')
ON CONFLICT (id) DO NOTHING;

INSERT INTO jira_issues (issue_key, summary, description, url, labels, module_name, release_version)
VALUES
    ('RISK-184', 'Assessment creation restricted', 'Assessment creation must only be available to Loan Officers.', 'RISK-184', 'assessment,loan,authorization', 'Assessment', '1.2.0'),
    ('RISK-221', 'History Filters', 'History page should support search and risk category filters.', 'RISK-221', 'history,filter', 'History', '1.2.0'),
    ('RISK-310', 'Assessment Creation Disabled', 'Assessment creation feature is disabled in Release 1.2 because of pending approval workflow.', 'RISK-310', 'assessment,release', 'Assessment', '1.2.0')
ON CONFLICT (issue_key) DO NOTHING;

