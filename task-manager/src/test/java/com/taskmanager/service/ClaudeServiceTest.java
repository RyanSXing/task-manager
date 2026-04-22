package com.taskmanager.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskmanager.exception.ClaudeServiceException;
import com.taskmanager.model.Priority;
import com.taskmanager.model.Status;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClaudeServiceTest {

    @Mock
    private RestClient restClient;

    @Mock
    private RestClient.RequestBodyUriSpec requestBodyUriSpec;

    @Mock
    private RestClient.ResponseSpec responseSpec;

    private ClaudeService claudeService;

    @BeforeEach
    void setUp() {
        claudeService = new ClaudeService(restClient, new ObjectMapper());
        ReflectionTestUtils.setField(claudeService, "apiKey", "test-key");
        ReflectionTestUtils.setField(claudeService, "model", "test-model");
        ReflectionTestUtils.setField(claudeService, "maxTokens", 512);

        when(restClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri(anyString())).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.header(anyString(), anyString())).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.contentType(any())).thenReturn(requestBodyUriSpec);
        doReturn(requestBodyUriSpec).when(requestBodyUriSpec).body(anyMap());
        when(requestBodyUriSpec.retrieve()).thenReturn(responseSpec);
    }

    @Test
    void suggestTask_parsesMarkdownWrappedJson() {
        when(responseSpec.body(String.class)).thenReturn("""
                {"content":[{"text":"```json\\n{\\"title\\":\\"Finish report\\",\\"description\\":\\"Finalize Q2 report\\",\\"dueDate\\":\\"2026-04-25\\",\\"priority\\":\\"HIGH\\",\\"status\\":\\"TODO\\"}\\n```"}]}
                """);

        var result = claudeService.suggestTask("finish the report");

        assertThat(result.getTitle()).isEqualTo("Finish report");
        assertThat(result.getDescription()).isEqualTo("Finalize Q2 report");
        assertThat(result.getDueDate()).isEqualTo(LocalDate.of(2026, 4, 25));
        assertThat(result.getPriority()).isEqualTo(Priority.HIGH);
        assertThat(result.getStatus()).isEqualTo(Status.TODO);
    }

    @Test
    void suggestTask_rejectsUnsupportedPriority() {
        when(responseSpec.body(String.class)).thenReturn("""
                {"content":[{"text":"{\\"title\\":\\"Finish report\\",\\"description\\":\\"Finalize Q2 report\\",\\"dueDate\\":null,\\"priority\\":\\"URGENT\\",\\"status\\":\\"TODO\\"}"}]}
                """);

        assertThatThrownBy(() -> claudeService.suggestTask("finish the report"))
                .isInstanceOf(ClaudeServiceException.class)
                .hasMessageContaining("unsupported priority");
    }

    @Test
    void suggestTask_rejectsUnsupportedStatus() {
        when(responseSpec.body(String.class)).thenReturn("""
                {"content":[{"text":"{\\"title\\":\\"Finish report\\",\\"description\\":\\"Finalize Q2 report\\",\\"dueDate\\":null,\\"priority\\":\\"HIGH\\",\\"status\\":\\"LATER\\"}"}]}
                """);

        assertThatThrownBy(() -> claudeService.suggestTask("finish the report"))
                .isInstanceOf(ClaudeServiceException.class)
                .hasMessageContaining("unsupported status");
    }
}
