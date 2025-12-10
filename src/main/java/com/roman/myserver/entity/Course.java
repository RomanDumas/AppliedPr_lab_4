package com.roman.myserver.entity;


import lombok.Data;

import java.util.*;

@Data
public class Course {
    private String title;
    private double sharedExamGrade;
    private double sharedLabGrade;
    private int amountOfLabs;
    private List<Lab> labs = new ArrayList<>();
    private List<Student> students = new ArrayList<>();
    private Exam exam;
    private Long id;

    public void addLab(Lab lab){
        if (amountOfLabs > 0) {
            lab.setMaxGrade(sharedLabGrade/amountOfLabs);
        }
        else if(amountOfLabs == 0){
            if(sharedLabGrade == 0){
                lab.setMaxGrade(0);
            }
            else{
                throw new IllegalArgumentException("amount of lab equals 0 and shared lab grade bigger then 0");
            }
        }
        else{
            throw new IllegalArgumentException("amount of labs cannot be negative num");
        }

        lab.setCourseId(this.getId());
        this.labs.add(lab);
    }
    public void addExam(Exam exam){
        exam.setMaxGrade(sharedExamGrade);
        exam.setCourseId(this.getId());
        this.exam = exam;
    }
    public void addStudent(Student student){
        student.addCourse(this);
        this.students.add(student);
    }
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Course)) return false;
        Course other = (Course) o;
        return Objects.equals(id, other.id);
    }
}
