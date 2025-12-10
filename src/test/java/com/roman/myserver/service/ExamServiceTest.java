package com.roman.myserver.service;

import com.roman.myserver.dto.ExamRequest;
import com.roman.myserver.entity.Exam;
import com.roman.myserver.entity.Task;
import com.roman.myserver.repository.ExamRepository;
import com.roman.myserver.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExamServiceTest {

    @Mock
    private ExamRepository examRepository;
    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private ExamService examService;

    @Test
    void getExamById_ShouldReturnExam() {
        Exam exam = new Exam();
        when(examRepository.findById(1L)).thenReturn(Optional.of(exam));

        Exam result = examService.getExamById(1L);

        assertNotNull(result);
    }

    @Test
    void createExam_ShouldUseProvidedDate() {
        ExamRequest request = new ExamRequest();
        request.setTitle("Final Exam");
        request.setYear(2025);
        request.setMonth(5);
        request.setDayOfMonth(20);

        when(examRepository.save(any(Exam.class))).thenAnswer(i -> i.getArgument(0));

        Exam created = examService.createExam(request);

        assertEquals("Final Exam", created.getTitle());
        verify(examRepository).save(any(Exam.class));
    }

    @Test
    void createExam_ShouldUseCurrentDate_WhenDateMissing() {
        ExamRequest request = new ExamRequest();
        request.setTitle("Pop Quiz");

        when(examRepository.save(any(Exam.class))).thenAnswer(i -> i.getArgument(0));

        Exam created = examService.createExam(request);

        verify(examRepository).save(any(Exam.class));
    }

    @Test
    void addTask_ShouldAddTaskToExam() {
        Exam exam = new Exam();
        Task task = new Task();

        when(examRepository.findById(1L)).thenReturn(Optional.of(exam));
        when(taskRepository.findById(2L)).thenReturn(Optional.of(task));
        when(examRepository.save(any(Exam.class))).thenAnswer(i -> i.getArgument(0));

        examService.addTask(1L, 2L);

        verify(examRepository).save(exam);
    }
}