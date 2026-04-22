package com.taskmanager.service;

import com.taskmanager.dto.TaskResponseDto;

public interface TaskSuggestionService {

    TaskResponseDto suggestTask(String description);
}
