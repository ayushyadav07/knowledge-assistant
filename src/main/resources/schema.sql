CREATE TABLE IF NOT EXISTS confluence_pages (
    id VARCHAR(50) PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    url VARCHAR(255),
    space_name VARCHAR(255),
    labels TEXT,
    category VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS jira_issues (
    issue_key VARCHAR(50) PRIMARY KEY,
    summary VARCHAR(255) NOT NULL,
    description TEXT NOT NULL,
    url VARCHAR(255),
    labels TEXT,
    module_name VARCHAR(255),
    release_version VARCHAR(50)
);

