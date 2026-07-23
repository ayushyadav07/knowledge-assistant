package com.example.knowledge_assistant.knowledge.loader;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JsonKnowledgeLoader {

    private final ObjectMapper objectMapper;

    public <T> List<T> load(String resourcePath,
                            TypeReference<List<T>> typeReference) {

        try (InputStream inputStream =
                     new ClassPathResource(resourcePath).getInputStream()) {

            return objectMapper.readValue(
                    inputStream,
                    typeReference
            );

        } catch (Exception exception) {

            throw new RuntimeException(
                    "Unable to load knowledge file : " + resourcePath,
                    exception
            );

        }

    }

}