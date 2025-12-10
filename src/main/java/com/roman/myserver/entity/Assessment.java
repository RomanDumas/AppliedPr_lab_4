package com.roman.myserver.entity;

import lombok.Data;

import java.util.*;

@Data
public abstract class Assessment {
    private Long id;
    private String title;
    private double maxGrade;
    private List<Task> tasks = new ArrayList<>();
    private Map<Student, Double> grades = new HashMap<>();
    private Long courseId;

    public void addTask(Task task){
        if(task == null){
            throw new NullPointerException("task is not exist");
        }
        tasks.add(task);
    }
    public Double getGrade(Student student){
        return grades.getOrDefault(student, 0.0);
    }
    public void addCourse(Course course){
        if(course == null){
            throw new NullPointerException("course is not exist");
        }
        this.courseId = course.getId();
    }
    public void addGrade(Student student, double grade){
        grade = Math.round(grade * 10.0) / 10.0;
        grades.put(student, grade);
    }
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Assessment)) return false;
        Assessment other = (Assessment) o;
        return Objects.equals(id, other.id);
    }
}
