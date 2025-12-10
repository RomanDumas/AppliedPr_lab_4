package com.roman.myserver.service;

import com.roman.myserver.dto.CourseRequest;
import com.roman.myserver.entity.Course;
import com.roman.myserver.entity.Lab;
import com.roman.myserver.repository.CourseRepository;
import com.roman.myserver.repository.ExamRepository;
import com.roman.myserver.repository.LabRepository;
import com.roman.myserver.repository.StudentRepository;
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
class CourseServiceTest {

    @Mock
    private CourseRepository courseRepository;
    @Mock
    private LabRepository labRepository;
    @Mock
    private ExamRepository examRepository;
    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private CourseService courseService;

    @Test
    void createCourse_ShouldSaveCourse() {
        CourseRequest request = new CourseRequest();
        request.setTitle("Java Basics");
        request.setAmountOfLabs(5);

        when(courseRepository.save(any(Course.class))).thenAnswer(i -> i.getArgument(0));

        Course created = courseService.createCourse(request);

        assertEquals("Java Basics", created.getTitle());
        assertEquals(5, created.getAmountOfLabs());
    }

    @Test
    void addLab_ShouldAddLab_WhenAmountOfLabsPositive() {
        long courseId = 1L;
        long labId = 10L;

        Course course = new Course();
        course.setAmountOfLabs(5); // Valid amount
        Lab lab = new Lab();

        when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));
        when(labRepository.findById(labId)).thenReturn(Optional.of(lab));
        when(courseRepository.save(any(Course.class))).thenAnswer(i -> i.getArgument(0));

        Course result = courseService.addLab(courseId, labId);

        verify(courseRepository).save(course);
    }

    @Test
    void addLab_ShouldThrowException_WhenAmountOfLabsZero() {
        long courseId = 1L;
        long labId = 10L;

        Course course = new Course();
        course.setAmountOfLabs(0); // Invalid amount
        Lab lab = new Lab();

        when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));
        when(labRepository.findById(labId)).thenReturn(Optional.of(lab));

        assertThrows(ResponseStatusException.class, () -> courseService.addLab(courseId, labId));
        verify(courseRepository, never()).save(any());
    }

    @Test
    void updateCourse_ShouldUpdateFields() {
        Course course = new Course();
        course.setTitle("Old Title");

        CourseRequest request = new CourseRequest();
        request.setTitle("New Title");
        request.setAmountOfLabs(10);

        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));
        when(courseRepository.save(any(Course.class))).thenAnswer(i -> i.getArgument(0));

        Course updated = courseService.updateCourse(request, 1L);

        assertEquals("New Title", updated.getTitle());
        assertEquals(10, updated.getAmountOfLabs());
    }
}