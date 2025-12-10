package com.roman.myserver.controller;

import com.roman.myserver.dto.TaskRequest;
import com.roman.myserver.entity.Task;
import com.roman.myserver.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {
    private final TaskService taskService;

    @GetMapping
    public Collection<Task> getAllTasks(){
        return taskService.getTasks();
    }
    @GetMapping("/{taskId}")
    public Task getTaskById(@PathVariable long taskId){
        return taskService.getTaskById(taskId);
    }

    @PostMapping
    public Task createTask(@Valid @RequestBody TaskRequest request){
        return taskService.createTask(request);
    }

    @DeleteMapping("/{taskId}")
    public ResponseEntity<String> deleteTask(@PathVariable long taskId){
        taskService.deleteTask(taskId);
        return ResponseEntity.ok("Task with id: " + taskId + " deleted");
    }

    @PatchMapping("/{taskId}")
    public Task updateTask(@Valid @RequestBody TaskRequest request,
                           @PathVariable long taskId){
        return taskService.updateTask(request, taskId);
    }
    @PutMapping("/{taskId}")
    public Task absoluteUpdateTask(@Valid @RequestBody TaskRequest request,
                                   @PathVariable long taskId){
        return taskService.absoluteUpdateTask(request, taskId);
    }
}
