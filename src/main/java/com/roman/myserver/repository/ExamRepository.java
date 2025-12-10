package com.roman.myserver.repository;

import com.roman.myserver.entity.Exam;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Repository
public class ExamRepository {
    Map<Long, Exam> exams = new HashMap<>();
    private long nextId = 1;

    public Optional<Exam> findById(long id){
        Optional<Exam> exam = Optional.ofNullable(exams.get(id));
        return exam;
    }

    public Map<Long, Exam> findAll() {
        return exams;
    }
    public Exam save(Exam exam){
        if(exam.getId() == null){
            exam.setId(nextId++);
        }
        exams.put(exam.getId(), exam);
        return exam;
    }
    public void deleteExam(long id){
        exams.remove(id);
    }
}
