package com.roman.myserver.service;

import com.roman.myserver.dto.StudentRequest;
import com.roman.myserver.entity.*;
import com.roman.myserver.repository.CourseRepository;
import com.roman.myserver.repository.ExamRepository;
import com.roman.myserver.repository.LabRepository;
import com.roman.myserver.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class StudentService {
    final private StudentRepository studentRepository;
    final private CourseRepository courseRepository;
    final private LabRepository labRepository;
    final private ExamRepository examRepository;

    @CacheEvict(value = "students", allEntries = true)
    public Student createStudent(StudentRequest request){
        Student student = new Student();

        student.setName(request.getName());
        student.setSurname(request.getSurname());
        student.setEmail(request.getEmail());

        return studentRepository.save(student);
    }

    @Cacheable("students")
    public Collection<Student> getStudents(){
        return studentRepository.findAll().values();
    }
    public Student getStudentById(long studentId){
        return studentRepository.findById(studentId)
                .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found with id: " + studentId));
    }
    public String doLab(long courseId, long labId, long studentId){
        Course course = courseRepository.findById(courseId)
                .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found with id: " + courseId));
        Lab lab = labRepository.findById(labId)
                .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lab not found with id: " + labId));
        Student student = getStudentById(studentId);

        validateRelationWithLab(course, lab, student);

        // Генерація оцінки
        lab.addGrade(student, generateGrade(lab.getMaxGrade()));

        return student.getFullName() + " got " + lab.getGrade(student) + " for lab \"" + lab.getTitle() + "\"";
    }

    public String doExam(long courseId, long examId, long studentId){
        Course course = courseRepository.findById(courseId)
                .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found with id: " + courseId));
        Exam exam = examRepository.findById(examId)
                .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Exam not found with id: " + examId));
        Student student = getStudentById(studentId);

        validateRelationWithExam(course, exam, student);

        exam.addGrade(student, generateGrade(exam.getMaxGrade()));

        return student.getFullName() + " got " + exam.getGrade(student) + " for exam \"" + exam.getTitle() + "\"";
    }


    private void validateRelationWithLab(Course course, Lab lab, Student student){
        if (!isCourseHasLab(course, lab)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Course does not contain this lab");
        }
        if (!isStudentHasCourse(course, student)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Student is not enrolled in this course");
        }
    }
    private void validateRelationWithExam(Course course, Exam exam, Student student){
        if (!isCourseHasExam(course, exam)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Course does not contain this exam");
        }
        if (!isStudentHasCourse(course, student)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Student is not enrolled in this course");
        }
    }

    private boolean isCourseHasLab(Course course, Lab lab){
        return course.getLabs().contains(lab);
    }

    private boolean isCourseHasExam(Course course, Exam exam){
        return Objects.equals(course.getExam(), exam);
    }

    private boolean isStudentHasCourse(Course course, Student student){
        return getCoursesStudentHas(student).contains(course);
    }
    private List<Course> getCoursesStudentHas(Student student){
        List<Course> courses = new ArrayList<>();
        for(Long id : student.getCoursesId()){
            courses.add(courseRepository.findById(id).orElseThrow(() -> new NullPointerException("course is not found")));
        }
        return courses;
    }

    private double generateGrade(double maxValue){
        return Math.random() * (maxValue + 1);
    }

    public Student absoluteUpdateStudent(StudentRequest request, long studentId){
        Student student = getStudentById(studentId);

        student.setEmail(request.getEmail());
        student.setName(request.getName());
        student.setSurname(request.getSurname());

        return studentRepository.save(student);
    }
    public Student updateStudent(StudentRequest request, long studentId){
        Student student = getStudentById(studentId);

        if(request.getEmail() != null) student.setEmail(request.getEmail());
        if(request.getName() != null) student.setName(request.getName());
        if(request.getSurname() != null) student.setSurname(request.getSurname());

        return studentRepository.save(student);
    }
    public void deleteStudent(long studentId){
        getStudentById(studentId);
        studentRepository.deleteStudent(studentId);
    }
}
