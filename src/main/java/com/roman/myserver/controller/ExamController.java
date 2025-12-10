package com.roman.myserver.controller;

import com.roman.myserver.dto.ExamRequest;
import com.roman.myserver.entity.Exam;
import com.roman.myserver.service.ExamService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

@RestController
@RequestMapping("/api/exams")
@RequiredArgsConstructor
public class ExamController {
    final ExamService examService;

    @GetMapping
    public Collection<Exam> getAllExams(){
        return examService.getExams();
    }
    @GetMapping("/{examId}")
    public Exam getExamById(@PathVariable long examId){
        return examService.getExamById(examId);
    }
    @GetMapping("/grades")
    public String getGradesInfo(){
        return examService.printGrades();
    }
    @PatchMapping("/{examId}/tasks/{taskId}")
    public Exam addTask(@PathVariable long examId,
                        @PathVariable long taskId){
        return examService.addTask(examId, taskId);
    }
    @PatchMapping("/{examId}")
    public Exam updateExam(@Valid @RequestBody ExamRequest request,
                           @PathVariable long examId){
        return examService.updateExam(request, examId);
    }
    @PutMapping("/{examId}")
    public Exam AbsoluteUpdateExam(@Valid @RequestBody ExamRequest request,
                                   @PathVariable long examId){
        return examService.absoluteUpdateExam(request, examId);
    }
    @PostMapping
    public Exam createExam(@Valid @RequestBody ExamRequest request){
        return examService.createExam(request);
    }
    @DeleteMapping("/{examId}")
    public ResponseEntity<String> deleteExam(@PathVariable long examId){
        examService.deleteExam(examId);
        return ResponseEntity.ok("Exam with id: " + examId + " deleted");
    }
    


}

