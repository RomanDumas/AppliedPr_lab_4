package com.roman.myserver.service;

import com.roman.myserver.dto.LabRequest;
import com.roman.myserver.entity.Lab;
import com.roman.myserver.entity.Student;
import com.roman.myserver.entity.Task;
import com.roman.myserver.repository.LabRepository;
import com.roman.myserver.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LabServiceTest {

    @Mock
    private LabRepository labRepository;

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private LabService labService;

    @Test
    void createLab_ShouldSaveLab_WithBasicFields() {
        LabRequest request = new LabRequest();
        request.setTitle("Physics Lab");
        request.setGradeFine(0.9);

        when(labRepository.save(any(Lab.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Lab created = labService.createLab(request);

        assertEquals("Physics Lab", created.getTitle());
        assertEquals(0.9, created.getGradeFine());
        assertNull(created.getDeadline()); // Дата не була встановлена
        verify(labRepository).save(any(Lab.class));
    }

    @Test
    void createLab_ShouldSaveLab_WithDate() {
        LabRequest request = new LabRequest();
        request.setTitle("Date Lab");
        request.setYear(2024);
        request.setMonth(12);
        request.setDayOfMonth(25);

        when(labRepository.save(any(Lab.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Lab created = labService.createLab(request);

        assertNotNull(created.getDeadline());
        assertEquals(LocalDate.of(2024, 12, 25), created.getDeadline());
    }

    @Test
    void getLabById_ShouldReturnLab_WhenExists() {
        Lab lab = new Lab();
        lab.setId(1L);
        when(labRepository.findById(1L)).thenReturn(Optional.of(lab));

        Lab result = labService.getLabById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void getLabById_ShouldThrowException_WhenNotFound() {
        when(labRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> labService.getLabById(99L));
    }

    @Test
    void addTask_ShouldAdd_WhenBothExist() {
        Lab lab = new Lab();
        Task task = new Task();

        when(labRepository.findById(1L)).thenReturn(Optional.of(lab));
        when(taskRepository.findById(2L)).thenReturn(Optional.of(task));
        when(labRepository.save(any(Lab.class))).thenAnswer(i -> i.getArgument(0));

        labService.addTask(1L, 2L);

        verify(labRepository).save(lab);
    }

    @Test
    void addTask_ShouldThrow_WhenTaskNotFound() {
        when(labRepository.findById(1L)).thenReturn(Optional.of(new Lab()));
        when(taskRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> labService.addTask(1L, 2L));
    }

    @Test
    void updateLab_ShouldUpdateTitleAndKeepDate() {
        Lab existingLab = new Lab();
        existingLab.setTitle("Old Title");
        LocalDate oldDate = LocalDate.of(2023, 1, 1);
        existingLab.setDeadline(oldDate);

        LabRequest request = new LabRequest();
        request.setTitle("New Title");

        when(labRepository.findById(1L)).thenReturn(Optional.of(existingLab));
        when(labRepository.save(any(Lab.class))).thenAnswer(i -> i.getArgument(0));

        Lab updated = labService.updateLab(request, 1L);

        assertEquals("New Title", updated.getTitle());
        assertEquals(oldDate, updated.getDeadline());
    }

    @Test
    void updateLab_ShouldUpdateDateParts() {
        Lab existingLab = new Lab();
        existingLab.setTitle("Title");
        existingLab.setDeadline(LocalDate.of(2023, 5, 10));

        LabRequest request = new LabRequest();
        request.setYear(2025);

        when(labRepository.findById(1L)).thenReturn(Optional.of(existingLab));
        when(labRepository.save(any(Lab.class))).thenAnswer(i -> i.getArgument(0));

        Lab updated = labService.updateLab(request, 1L);
        assertEquals(LocalDate.of(2025, 5, 10), updated.getDeadline());
    }

    @Test
    void deleteLab_ShouldCallDelete() {
        when(labRepository.findById(1L)).thenReturn(Optional.of(new Lab()));

        labService.deleteLab(1L);

        verify(labRepository).deleteLab(1L);
    }

    @Test
    void printGrades_ShouldCalculateCorrectly() {
        Lab lateLab = new Lab();
        lateLab.setTitle("Late Lab");
        lateLab.setDeadline(LocalDate.now().minusDays(1));
        lateLab.setGradeFine(0.5);

        Student s1 = new Student();
        s1.setName("John"); s1.setSurname("Doe");

        Map<Student, Double> grades = new HashMap<>();
        grades.put(s1, 100.0);
        lateLab.setGrades(grades);

        Lab onTimeLab = new Lab();
        onTimeLab.setTitle("Future Lab");
        onTimeLab.setDeadline(LocalDate.now().plusDays(1));
        onTimeLab.setGradeFine(0.5);

        Student s2 = new Student();
        s2.setName("Jane"); s2.setSurname("Smith");

        Map<Student, Double> grades2 = new HashMap<>();
        grades2.put(s2, 100.0);
        onTimeLab.setGrades(grades2);

        Map<Long, Lab> repoMap = new HashMap<>();
        repoMap.put(1L, lateLab);
        repoMap.put(2L, onTimeLab);

        when(labRepository.findAll()).thenReturn(repoMap);

        String result = labService.printGrades();

        assertTrue(result.contains("Late Lab"));
        assertTrue(result.contains("Future Lab"));

        assertTrue(result.contains("100.0"));

        assertTrue(result.contains("50.0"));
    }
}