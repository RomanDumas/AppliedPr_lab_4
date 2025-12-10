package com.roman.myserver.service;

import com.roman.myserver.dto.ExamRequest;
import com.roman.myserver.entity.Exam;
import com.roman.myserver.entity.Task;
import com.roman.myserver.repository.ExamRepository;
import com.roman.myserver.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExamService {
    final ExamRepository examRepository;
    final TaskRepository taskRepository;

    @Cacheable("exams")
    public Collection<Exam> getExams(){
        return examRepository.findAll().values();
    }
    public Exam getExamById(long examId){
        return examRepository.findById(examId)
                .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Exam not found with id: " + examId));
    }
    public String printGrades() {
        return examRepository.findAll()
                .values()
                .stream()
                .filter(Objects::nonNull)
                .map(lab -> {
                    String grades = lab.getGrades().entrySet().stream()
                            .map(entry -> "    "
                                    + entry.getKey().getName()
                                    + " - "
                                    + entry.getValue())
                            .collect(Collectors.joining("\n"));

                    return lab.getTitle() + ":\n" + grades;
                })
                .collect(Collectors.joining("\n"));
    }
    @CacheEvict(value = "exams", allEntries = true)
    public Exam createExam(ExamRequest request){
        Exam newExam = new Exam();
        newExam.setTitle(request.getTitle());

        if (request.getYear() != null && request.getMonth() != null && request.getDayOfMonth() != null) {
            newExam.setDate(request.getYear(),
                    request.getMonth(),
                    request.getDayOfMonth());
        } else {
            newExam.setDate(LocalDate.now().getYear(),
                    LocalDate.now().getMonthValue(),
                    LocalDate.now().getDayOfMonth());
        }

        return examRepository.save(newExam);
    }
    public Exam updateExam(ExamRequest request, long examId){
        Exam exam = getExamById(examId);

        if(request.getTitle() != null){
            exam.setTitle(request.getTitle());
        }

        LocalDate oldDate = exam.getTakingDay() != null ? exam.getTakingDay() : LocalDate.now();

        int year = request.getYear() != null ? request.getYear() : oldDate.getYear();
        int month = request.getMonth() != null ? request.getMonth() : oldDate.getMonthValue();
        int day = request.getDayOfMonth() != null ? request.getDayOfMonth() : oldDate.getDayOfMonth();

        exam.setTakingDay(LocalDate.of(year, month, day));

        return examRepository.save(exam);
    }

    public Exam absoluteUpdateExam(ExamRequest request, long examId){
        Exam exam = getExamById(examId);

        exam.setTitle(request.getTitle());

        int year = request.getYear() != null ? request.getYear() : LocalDate.now().getYear();
        int month = request.getMonth() != null ? request.getMonth() : LocalDate.now().getMonthValue();
        int day = request.getDayOfMonth() != null ? request.getDayOfMonth() : LocalDate.now().getDayOfMonth();

        exam.setDate(year, month, day);

        return examRepository.save(exam);
    }

    public void deleteExam(long id){
        getExamById(id);
        examRepository.deleteExam(id);
    }
    public Exam addTask(long examId, long taskId){
        Exam exam = getExamById(examId);

        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Task not found with id: " + taskId));

        exam.addTask(task);
        return examRepository.save(exam);
    }
}

