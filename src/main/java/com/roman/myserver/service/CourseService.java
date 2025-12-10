package com.roman.myserver.service;

import com.roman.myserver.dto.CourseRequest;
import com.roman.myserver.entity.Course;
import com.roman.myserver.entity.Exam;
import com.roman.myserver.entity.Lab;
import com.roman.myserver.entity.Student;
import com.roman.myserver.repository.CourseRepository;
import com.roman.myserver.repository.ExamRepository;
import com.roman.myserver.repository.LabRepository;
import com.roman.myserver.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collection;

@Service
@Slf4j
@RequiredArgsConstructor
public class CourseService {
    final private CourseRepository courseRepository;
    final private LabRepository labRepository;
    final private ExamRepository examRepository;
    final private StudentRepository studentRepository;

    @Scheduled(fixedRate = 10000)
    public void isAlive(){
        log.info("Scheduled task executed. Server is alive.");
    }

    public Course updateCourse(CourseRequest request, long courseId){
        Course course = getCourseById(courseId);

        if(request.getTitle() != null){
            course.setTitle((request.getTitle()));
        }
        if(request.getSharedExamGrade() != null){
            course.setSharedExamGrade(request.getSharedExamGrade());
        }
        if(request.getSharedLabGrade() != null){
            course.setSharedLabGrade(request.getSharedLabGrade());
        }
        if(request.getAmountOfLabs() != null){
            course.setAmountOfLabs(request.getAmountOfLabs());
        }

        return courseRepository.save(course);
    }
    public Course absoluteUpdateCourse(CourseRequest request, long courseId){
        Course course = getCourseById(courseId);

        course.setTitle((request.getTitle()));
        if (request.getSharedExamGrade() != null) course.setSharedExamGrade(request.getSharedExamGrade());
        if (request.getSharedLabGrade() != null) course.setSharedLabGrade(request.getSharedLabGrade());
        if (request.getAmountOfLabs() != null) course.setAmountOfLabs(request.getAmountOfLabs());

        return courseRepository.save(course);
    }

    @CacheEvict(value = "courses", allEntries = true)
    public Course createCourse(CourseRequest request){
        Course course = new Course();

        course.setTitle(request.getTitle());
        course.setAmountOfLabs(request.getAmountOfLabs() != null ? request.getAmountOfLabs() : 0);
        course.setSharedExamGrade(request.getSharedExamGrade() != null ? request.getSharedExamGrade() : 0.0);
        course.setSharedLabGrade(request.getSharedLabGrade() != null ? request.getSharedLabGrade() : 0.0);

        return courseRepository.save(course);
    }
    public Course deleteCourse(long courseId){
        Course course = getCourseById(courseId);
        courseRepository.deleteById(courseId);
        return course;
    }
    @Cacheable("courses")
    public Collection<Course> getCourses(){
        return courseRepository.findAll().values();
    }

    public Course getCourseById(long courseId){
        return courseRepository.findById(courseId)
                .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found with id: " + courseId));
    }

    public Course addLab(long courseId, long labId){
        Course course = getCourseById(courseId);
        Lab lab = labRepository.findById(labId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lab not found with id: " + labId));


        if (course.getAmountOfLabs() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Course 'amountOfLabs' must be greater than 0 to add a lab");
        }

        course.addLab(lab);
        return courseRepository.save(course);
    }

    public Course addExam(long courseId, long examId){
        Course course = getCourseById(courseId);
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Exam not found with id: " + examId));

        course.addExam(exam);
        return courseRepository.save(course);
    }

    public Course addStudent(long courseId, long studentId){
        Course course = getCourseById(courseId);
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found with id: " + studentId));

        course.addStudent(student);
        return courseRepository.save(course);
    }
}
