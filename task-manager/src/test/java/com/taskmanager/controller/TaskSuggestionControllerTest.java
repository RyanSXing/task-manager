package com.taskmanager.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskmanager.dto.SuggestRequestDto;
import com.taskmanager.dto.TaskResponseDto;
import com.taskmanager.exception.GlobalExceptionHandler;
import com.taskmanager.model.Priority;
import com.taskmanager.model.Status;
import com.taskmanager.service.TaskSuggestionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TaskController.class)
@Import(GlobalExceptionHandler.class)
class TaskSuggestionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TaskSuggestionService taskSuggestionService;

    @MockBean
    private com.taskmanager.service.TaskService taskService;

    @Test
    void POST_suggest_returns200_withTitleInBody() throws Exception {
        TaskResponseDto mockResponse = new TaskResponseDto();
        mockResponse.setTitle("Review quarterly report");
        mockResponse.setDescription("Go through all sections and add comments");
        mockResponse.setDueDate(LocalDate.of(2026, 4, 30));
        mockResponse.setPriority(Priority.HIGH);
        mockResponse.setStatus(Status.TODO);

        when(taskSuggestionService.suggestTask(anyString())).thenReturn(mockResponse);

        SuggestRequestDto request = new SuggestRequestDto();
        request.setDescription("I need to review the quarterly report before the board meeting");

        mockMvc.perform(post("/tasks/suggest")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Review quarterly report"))
                .andExpect(jsonPath("$.priority").value("HIGH"))
                .andExpect(jsonPath("$.status").value("TODO"));
    }

    @Test
    void POST_suggest_returns400_whenDescriptionBlank() throws Exception {
        SuggestRequestDto bad = new SuggestRequestDto();
        bad.setDescription("");

        mockMvc.perform(post("/tasks/suggest")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bad)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").isArray());
    }
}
