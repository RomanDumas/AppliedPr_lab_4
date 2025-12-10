package com.roman.myserver.controller;

import com.roman.myserver.dto.CourseRequest;
import com.roman.myserver.entity.Course;
import com.roman.myserver.service.CourseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {
    final CourseService courseService;

    @GetMapping
    public Collection<Course> getAllCourses(){
        return courseService.getCourses();
    }
    @GetMapping("/{courseId}")
    public Course getCourseById(@PathVariable long courseId){
        return courseService.getCourseById(courseId);
    }

    @PatchMapping("/{courseId}/labs/{labId}")
    public Course addLab(@PathVariable long courseId,
                         @PathVariable long labId){
        return courseService.addLab(courseId, labId);
    }

    @PatchMapping("/{courseId}/exams/{examId}")
    public Course addExam(@PathVariable long courseId,
                          @PathVariable long examId){
        return courseService.addExam(courseId, examId);
    }
    @PatchMapping("/{courseId}/students/{studentId}")
    public Course addStudent(@PathVariable long courseId,
                             @PathVariable long studentId){
        return courseService.addStudent(courseId, studentId);
    }
    @PatchMapping("/{courseId}")
    public Course updateCourse(@Valid @RequestBody CourseRequest request,
                               @PathVariable long courseId){
        return courseService.updateCourse(request, courseId);
    }
    @PutMapping("/{courseId}")
    public Course AbsoluteUpdateCourse(@Valid @RequestBody CourseRequest request,
                                       @PathVariable long courseId){
        return courseService.absoluteUpdateCourse(request, courseId);
    }
    @DeleteMapping("/{courseId}")
    public Course deleteCourse(@PathVariable long courseId){
        return courseService.deleteCourse(courseId);
    }

    @PostMapping
    public Course createCourse(@Valid @RequestBody CourseRequest request){
        return courseService.createCourse(request);
    }
}
