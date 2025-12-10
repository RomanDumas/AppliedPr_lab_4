package com.roman.myserver.controller;

import com.roman.myserver.dto.StudentRequest;
import com.roman.myserver.entity.Student;
import com.roman.myserver.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {
    final private StudentService studentService;

    @GetMapping
    public Collection<Student> getAllStudents(){
        return studentService.getStudents();
    }
    @GetMapping("/{studentId}")
    public Student getStudentById(@PathVariable long studentId){
        return studentService.getStudentById(studentId);
    }

    @PostMapping
    public Student createStudent(@Valid @RequestBody StudentRequest request){
        return studentService.createStudent(request);
    }

    @PatchMapping("/{studentId}/courses/{courseId}/labs/{labId}")
    public String setLabGrade(@PathVariable long studentId,
                             @PathVariable long courseId,
                             @PathVariable long labId){
        return studentService.doLab(courseId, labId, studentId);
    }

    @PatchMapping("/{studentId}/courses/{courseId}/exams/{examId}")
    public String setExamGrade(@PathVariable long studentId,
                               @PathVariable long courseId,
                               @PathVariable long examId){
        return studentService.doExam(courseId, examId, studentId);
    }
    @PatchMapping("/{studentId}")
    public Student updateStudent(@Valid @RequestBody StudentRequest request,
                                 @PathVariable long studentId){
        return studentService.updateStudent(request, studentId);
    }
    @PutMapping("/{studentId}")
    public Student absoluteUpdateStudent(@Valid @RequestBody StudentRequest request,
                                        @PathVariable long studentId){
        return studentService.absoluteUpdateStudent(request, studentId);
    }
    @DeleteMapping("/{studentId}")
    public ResponseEntity<String> deleteStudent(@PathVariable long studentId){
        studentService.deleteStudent(studentId);
        return ResponseEntity.ok("Task with id: " + studentId + " deleted");
    }
}
