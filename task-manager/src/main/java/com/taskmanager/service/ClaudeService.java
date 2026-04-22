package com.taskmanager.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskmanager.dto.TaskResponseDto;
import com.taskmanager.exception.ClaudeServiceException;
import com.taskmanager.model.Priority;
import com.taskmanager.model.Status;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class ClaudeService implements TaskSuggestionService {

    private static final String CLAUDE_API_URL = "https://api.anthropic.com/v1/messages";
    private static final String ANTHROPIC_VERSION = "2023-06-01";
    private static final Logger log = LoggerFactory.getLogger(ClaudeService.class);

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    @Value("${claude.api.key}")
    private String apiKey;

    @Value("${claude.model}")
    private String model;

    @Value("${claude.max-tokens}")
    private int maxTokens;

    public ClaudeService(RestClient claudeRestClient, ObjectMapper objectMapper) {
        this.restClient = claudeRestClient;
        this.objectMapper = objectMapper;
    }

    @Override
    public TaskResponseDto suggestTask(String description) {
        String prompt = """
                Based on the following description, suggest a task.
                Return ONLY a valid JSON object with exactly these fields:
                - title (String)
                - description (String)
                - dueDate (String in YYYY-MM-DD format, or null if not applicable)
                - priority (one of: LOW, MEDIUM, HIGH)
                - status (always: TODO)

                Description: %s
                """.formatted(description);

        Map<String, Object> requestBody = Map.of(
                "model", model,
                "max_tokens", maxTokens,
                "messages", List.of(
                        Map.of("role", "user", "content", prompt)
                )
        );

        String rawResponse;
        try {
            rawResponse = restClient.post()
                    .uri(CLAUDE_API_URL)
                    .header("x-api-key", apiKey)
                    .header("anthropic-version", ANTHROPIC_VERSION)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(String.class);
        } catch (Exception e) {
            log.error("Claude API request failed", e);
            throw new ClaudeServiceException("Unable to generate a task suggestion right now.", e);
        }

        if (rawResponse == null) {
            throw new ClaudeServiceException("Unable to generate a task suggestion right now.");
        }

        try {
            JsonNode root = objectMapper.readTree(rawResponse);
            JsonNode contentNode = root.path("content");
            if (!contentNode.isArray() || contentNode.isEmpty()) {
                throw new ClaudeServiceException("Claude response did not include content.");
            }

            String text = contentNode.get(0).path("text").asText();
            if (text == null || text.isBlank()) {
                throw new ClaudeServiceException("Claude response content was blank.");
            }

            String json = text.strip();
            if (json.startsWith("```")) {
                json = json.replaceAll("^```[a-zA-Z]*\\r?\\n?", "").replaceAll("\\r?\\n?```$", "").strip();
            }

            JsonNode taskNode = objectMapper.readTree(json);

            TaskResponseDto dto = new TaskResponseDto();
            dto.setTitle(taskNode.path("title").asText());
            dto.setDescription(taskNode.path("description").asText(null));
            dto.setPriority(parsePriority(taskNode.path("priority").asText(null)));
            dto.setStatus(parseStatus(taskNode.path("status").asText(null)));

            JsonNode dueDateNode = taskNode.path("dueDate");
            if (!dueDateNode.isNull() && !dueDateNode.isMissingNode() && !dueDateNode.asText().isBlank()) {
                dto.setDueDate(LocalDate.parse(dueDateNode.asText()));
            }

            return dto;
        } catch (ClaudeServiceException e) {
            log.warn("Claude response validation failed", e);
            throw e;
        } catch (Exception e) {
            log.error("Failed to parse Claude response payload", e);
            throw new ClaudeServiceException("Unable to process the task suggestion response.", e);
        }
    }

    private Priority parsePriority(String value) {
        if (value == null || value.isBlank()) {
            return Priority.MEDIUM;
        }

        try {
            return Priority.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new ClaudeServiceException("Claude returned an unsupported priority value.");
        }
    }

    private Status parseStatus(String value) {
        if (value == null || value.isBlank()) {
            return Status.TODO;
        }

        try {
            return Status.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new ClaudeServiceException("Claude returned an unsupported status value.");
        }
    }
}
