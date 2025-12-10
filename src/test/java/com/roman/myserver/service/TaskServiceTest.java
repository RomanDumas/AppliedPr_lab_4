package com.roman.myserver.service;

import com.roman.myserver.dto.TaskRequest;
import com.roman.myserver.entity.Task;
import com.roman.myserver.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    @Test
    void createTask_ShouldSave() {
        TaskRequest request = new TaskRequest();
        request.setQuestion("What is Java?");

        when(taskRepository.save(any(Task.class))).thenAnswer(i -> i.getArgument(0));

        Task created = taskService.createTask(request);

        assertEquals("What is Java?", created.getQuestion());
    }

    @Test
    void updateTask_ShouldUpdateQuestion() {
        Task task = new Task();
        task.setQuestion("Old Q");

        TaskRequest request = new TaskRequest();
        request.setQuestion("New Q");

        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class))).thenAnswer(i -> i.getArgument(0));

        Task updated = taskService.updateTask(request, 1L);

        assertEquals("New Q", updated.getQuestion());
    }

    @Test
    void deleteTask_ShouldThrowIfNotFound() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> taskService.deleteTask(99L));
    }
}