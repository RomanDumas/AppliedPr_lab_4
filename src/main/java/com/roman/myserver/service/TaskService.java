package com.roman.myserver.service;

import com.roman.myserver.dto.TaskRequest;
import com.roman.myserver.entity.Task;
import com.roman.myserver.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collection;

@RequiredArgsConstructor
@Service
public class TaskService {
    final private TaskRepository taskRepository;

    @CacheEvict(value = "tasks", allEntries = true)
    public Task createTask(TaskRequest request){
        Task newTask = new Task();

        newTask.setQuestion(request.getQuestion());

        return taskRepository.save(newTask);
    }
    @Cacheable("tasks")
    public Collection<Task> getTasks(){
        return taskRepository.findAll().values();
    }
    public Task getTaskById(long taskId){
        return taskRepository.findById(taskId)
                .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found with id: " + taskId));
    }
    public void deleteTask(long taskId){
        getTaskById(taskId);
        taskRepository.deleteTask(taskId);
    }
    public Task updateTask(TaskRequest request, long taskId){
        Task task = getTaskById(taskId);

        if(request.getQuestion() != null){
            task.setQuestion(request.getQuestion());
        }

        return taskRepository.save(task);
    }
    public Task absoluteUpdateTask(TaskRequest request, long taskId){
        Task task = getTaskById(taskId);

        task.setQuestion(request.getQuestion());

        return taskRepository.save(task);
    }
}
