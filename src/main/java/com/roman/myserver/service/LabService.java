package com.roman.myserver.service;


import com.roman.myserver.dto.LabRequest;
import com.roman.myserver.entity.Lab;
import com.roman.myserver.entity.Task;
import com.roman.myserver.repository.LabRepository;
import com.roman.myserver.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Objects;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class LabService {
    final LabRepository labRepository;
    final TaskRepository taskRepository;

    @CacheEvict(value = "labs", allEntries = true)
    public Lab createLab(LabRequest request){
        Lab newLab = new Lab();
        newLab.setTitle(request.getTitle());
        newLab.setGradeFine(request.getGradeFine());

        if (request.getYear() != null && request.getMonth() != null && request.getDayOfMonth() != null) {
            newLab.setDate(request.getYear(), request.getMonth(), request.getDayOfMonth());
        }

        return labRepository.save(newLab);
    }

    public String printGrades() {
        return labRepository.findAll()
                .values()
                .stream()
                .filter(Objects::nonNull)
                .map(lab -> {
                    String grades = lab.getGrades().entrySet().stream()
                            .map(entry -> "    "
                                    + entry.getKey().getFullName()
                                    + " - "
                                    + processGrade(entry.getValue(), lab))
                            .collect(Collectors.joining("\n"));

                    return lab.getTitle() + ":\n" + grades;
                })
                .collect(Collectors.joining("\n"));
    }
    private double processGrade(double grade, Lab lab){
        if(isDeadline(lab)){
            return grade;
        }
        return grade * lab.getGradeFine();
    }
    private boolean isDeadline(Lab lab){
        return LocalDate.now().isAfter(lab.getDeadline());
    }
    public Lab addTask(long labId, long taskId){
        Lab lab = getLabById(labId); // Використовуємо getLabById для правильної помилки

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found with id: " + taskId));

        lab.addTask(task);
        return labRepository.save(lab);
    }
    @Cacheable("labs")
    public Collection<Lab> getLabs(){
        return labRepository.findAll().values();
    }
    
    public Lab getLabById(long labId){
        return labRepository.findById(labId)
                .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lab not found with id: " + labId));
    }
    public Lab updateLab(LabRequest request, long labId){
        Lab lab = getLabById(labId);

        if(request.getTitle() != null){
            lab.setTitle(request.getTitle());
        }
        lab.setGradeFine(request.getGradeFine());

        LocalDate oldDate = (lab.getDeadline() != null) ? lab.getDeadline() : LocalDate.now();

        int year = request.getYear() != null ? request.getYear() : oldDate.getYear();
        int month = request.getMonth() != null ? request.getMonth() : oldDate.getMonthValue();
        int day = request.getDayOfMonth() != null ? request.getDayOfMonth() : oldDate.getDayOfMonth();

        lab.setDeadline(LocalDate.of(year, month, day));

        return labRepository.save(lab);
    }

    public Lab absoluteUpdateLab(LabRequest request, long labId){
        Lab lab = getLabById(labId);

        lab.setTitle(request.getTitle());

        int year = request.getYear() != null ? request.getYear() : LocalDate.now().getYear();
        int month = request.getMonth() != null ? request.getMonth() : LocalDate.now().getMonthValue();
        int day = request.getDayOfMonth() != null ? request.getDayOfMonth() : LocalDate.now().getDayOfMonth();

        lab.setDate(year, month, day);

        return labRepository.save(lab);
    }

    public void deleteLab(long labId){
        getLabById(labId);
        labRepository.deleteLab(labId);
    }
}
