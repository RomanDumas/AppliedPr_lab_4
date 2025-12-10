package com.roman.myserver.repository;

import com.roman.myserver.entity.Task;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Repository
public class TaskRepository {
    private Map<Long ,Task> tasks = new HashMap();
    private long currentIndex = 1;

    public Task save(Task task){
        if(task.getId() == null){
            task.setId(currentIndex++);
        }
        tasks.put(task.getId(), task);
        return task;
    }
    public Optional<Task> findById(long id){
        Optional<Task> task = Optional.ofNullable(tasks.get(id));
        return task;
    }
    public Map<Long, Task> findAll(){
        return tasks;
    }
    public void deleteTask(long taskId){
        tasks.remove(taskId);
    }
}
