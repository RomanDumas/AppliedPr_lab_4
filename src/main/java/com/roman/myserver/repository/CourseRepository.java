package com.roman.myserver.repository;

import com.roman.myserver.entity.Course;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Data
@RequiredArgsConstructor
@Repository
public class CourseRepository {
    final private Map<Long, Course> courses = new HashMap<>();
    private long nextId = 1;

    public Course save(Course course){
        if(course.getId() == null){
            course.setId(nextId++);
        }
        courses.put(course.getId(), course);
        return course;
    }

    public Optional<Course> findById(long id){
        Optional<Course> course = Optional.ofNullable(courses.get(id));
        return course;
    }

    public Map<Long, Course> findAll(){
        return courses;
    }

    public void deleteById(long id){
        courses.remove(id);
    }

}
