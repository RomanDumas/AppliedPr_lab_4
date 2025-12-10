package com.roman.myserver.repository;


import com.roman.myserver.entity.Student;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;


@RequiredArgsConstructor
@Repository
public class StudentRepository {
    final private Map<Long, Student> students = new HashMap();

    private long nextId = 1;

    public Student save(Student student){
        if(student.getId() == null){
            student.setId(nextId++);
        }
        students.put(student.getId(), student);
        return student;
    }

    public Optional<Student> findById(long id){
        Optional<Student> lab = Optional.ofNullable(students.get(id));
        return lab;
    }
    public Map<Long, Student> findAll() {
        return students;
    }
    public void deleteStudent(long studentId){
        students.remove(studentId);
    }
}
