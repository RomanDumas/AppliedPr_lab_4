package com.roman.myserver.service;

import com.roman.myserver.dto.StudentRequest;
import com.roman.myserver.entity.Course;
import com.roman.myserver.entity.Lab;
import com.roman.myserver.entity.Student;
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

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;
    @Mock
    private CourseRepository courseRepository;
    @Mock
    private LabRepository labRepository;
    @Mock
    private ExamRepository examRepository;

    @InjectMocks
    private StudentService studentService;

    @Test
    void createStudent_ShouldSaveStudent() {
        StudentRequest request = new StudentRequest();
        request.setName("John");
        request.setSurname("Doe");
        request.setEmail("john@example.com");

        when(studentRepository.save(any(Student.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Student created = studentService.createStudent(request);

        assertNotNull(created);
        assertEquals("John", created.getName());
        assertEquals("john@example.com", created.getEmail());
        verify(studentRepository).save(any(Student.class));
    }

    @Test
    void getStudentById_ShouldReturnStudent_WhenExists() {
        Student student = new Student();
        student.setId(1L);
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));

        Student result = studentService.getStudentById(1L);

        assertEquals(1L, result.getId());
    }

    @Test
    void getStudentById_ShouldThrowException_WhenNotFound() {
        when(studentRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> studentService.getStudentById(1L));
    }


    @Test
    void doLab_ShouldThrowException_WhenStudentNot_enrolled() {
        long courseId = 1L;
        long labId = 2L;
        long studentId = 3L;

        Course course = new Course();
        Lab lab = new Lab();
        course.setLabs(Collections.singletonList(lab)); // Lab belongs to course

        Student student = new Student();
        student.setCourses(Collections.emptyList()); // Student NOT in course

        when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));
        when(labRepository.findById(labId)).thenReturn(Optional.of(lab));
        when(studentRepository.findById(studentId)).thenReturn(Optional.of(student));

        assertThrows(ResponseStatusException.class,
                () -> studentService.doLab(courseId, labId, studentId),
                "Should throw BadRequest if student not in course");
    }

    @Test
    void updateStudent_ShouldUpdateOnlyNonNullFields() {
        long id = 1L;
        Student existing = new Student();
        existing.setName("OldName");
        existing.setEmail("old@test.com");

        StudentRequest request = new StudentRequest();
        request.setName("NewName");

        when(studentRepository.findById(id)).thenReturn(Optional.of(existing));
        when(studentRepository.save(any(Student.class))).thenAnswer(i -> i.getArgument(0));

        Student updated = studentService.updateStudent(request, id);

        assertEquals("NewName", updated.getName());
        assertEquals("old@test.com", updated.getEmail()); // Should remain unchanged
    }

    @Test
    void deleteStudent_ShouldCallRepository() {
        Student student = new Student();
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));

        studentService.deleteStudent(1L);

        verify(studentRepository).deleteStudent(1L);
    }
}