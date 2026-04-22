package com.taskmanager.service;

import com.taskmanager.dto.TaskRequestDto;
import com.taskmanager.dto.TaskResponseDto;
import com.taskmanager.exception.TaskNotFoundException;
import com.taskmanager.model.Priority;
import com.taskmanager.model.Status;
import com.taskmanager.model.Task;
import com.taskmanager.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceImplTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private TaskMapper taskMapper;

    @InjectMocks
    private TaskServiceImpl taskService;

    private Task savedTask() {
        Task t = new Task();
        t.setId(1L);
        t.setTitle("Write tests");
        t.setDescription("Unit and integration");
        t.setDueDate(LocalDate.of(2026, 5, 1));
        t.setPriority(Priority.HIGH);
        t.setStatus(Status.TODO);
        return t;
    }

    private TaskRequestDto requestDto() {
        TaskRequestDto dto = new TaskRequestDto();
        dto.setTitle("Write tests");
        dto.setDescription("Unit and integration");
        dto.setDueDate(LocalDate.of(2026, 5, 1));
        dto.setPriority(Priority.HIGH);
        dto.setStatus(Status.TODO);
        return dto;
    }

    @Test
    void createTask_savesEntityAndReturnsDto() {
        when(taskMapper.toEntity(any(TaskRequestDto.class))).thenReturn(savedTask());
        when(taskMapper.toDto(any(Task.class))).thenReturn(toResponseDto(savedTask()));
        when(taskRepository.save(any(Task.class))).thenReturn(savedTask());

        TaskResponseDto result = taskService.createTask(requestDto());

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getTitle()).isEqualTo("Write tests");
        assertThat(result.getPriority()).isEqualTo(Priority.HIGH);
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    void getAllTasks_returnsMappedList() {
        when(taskMapper.toDto(any(Task.class))).thenReturn(toResponseDto(savedTask()));
        when(taskRepository.findAll()).thenReturn(List.of(savedTask()));

        List<TaskResponseDto> result = taskService.getAllTasks();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getTitle()).isEqualTo("Write tests");
    }

    @Test
    void getTaskById_returnsDto_whenFound() {
        when(taskMapper.toDto(any(Task.class))).thenReturn(toResponseDto(savedTask()));
        when(taskRepository.findById(1L)).thenReturn(Optional.of(savedTask()));

        TaskResponseDto result = taskService.getTaskById(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getStatus()).isEqualTo(Status.TODO);
    }

    @Test
    void getTaskById_throwsTaskNotFoundException_whenNotFound() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.getTaskById(99L))
                .isInstanceOf(TaskNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void updateTask_updatesFieldsAndReturnsDto() {
        Task existing = savedTask();
        TaskRequestDto update = requestDto();
        update.setTitle("Updated title");
        update.setStatus(Status.IN_PROGRESS);
        TaskResponseDto updatedDto = toResponseDto(existing);
        updatedDto.setTitle("Updated title");
        updatedDto.setStatus(Status.IN_PROGRESS);

        when(taskRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(taskRepository.save(existing)).thenReturn(existing);
        when(taskMapper.toDto(existing)).thenReturn(updatedDto);

        TaskResponseDto result = taskService.updateTask(1L, update);

        assertThat(result.getTitle()).isEqualTo("Updated title");
        assertThat(result.getStatus()).isEqualTo(Status.IN_PROGRESS);
        verify(taskRepository).save(existing);
    }

    @Test
    void updateTask_throwsTaskNotFoundException_whenNotFound() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.updateTask(99L, requestDto()))
                .isInstanceOf(TaskNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void deleteTask_deletesById_whenFound() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(savedTask()));

        taskService.deleteTask(1L);

        verify(taskRepository).delete(any(Task.class));
    }

    @Test
    void deleteTask_throwsTaskNotFoundException_whenNotFound() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.deleteTask(99L))
                .isInstanceOf(TaskNotFoundException.class)
                .hasMessageContaining("99");
    }

    private TaskResponseDto toResponseDto(Task task) {
        TaskResponseDto dto = new TaskResponseDto();
        dto.setId(task.getId());
        dto.setTitle(task.getTitle());
        dto.setDescription(task.getDescription());
        dto.setDueDate(task.getDueDate());
        dto.setPriority(task.getPriority());
        dto.setStatus(task.getStatus());
        return dto;
    }
}
