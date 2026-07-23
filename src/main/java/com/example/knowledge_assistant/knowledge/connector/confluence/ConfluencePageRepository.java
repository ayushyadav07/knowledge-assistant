package com.example.knowledge_assistant.knowledge.connector.confluence;

import com.example.knowledge_assistant.knowledge.connector.confluence.entity.ConfluencePageEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConfluencePageRepository extends JpaRepository<ConfluencePageEntity, String> {
}

