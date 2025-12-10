package com.roman.myserver.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Student {
    private String name;
    private String surname;
    private String email;
    private List<Long> coursesId = new ArrayList<>();
    private Long id;

    public void addCourse(Course course){
        coursesId.add(course.getId());
    }
    public void doLab(Lab lab, int actualGrade){
        lab.addGrade(this, actualGrade);
    }
    public void doExam(Exam exam, int actualGrade){
        exam.addGrade(this, actualGrade);
    }

    public void setCourses(List<Course> courses) {
        coursesId = new ArrayList<>();
        for(Course course : courses){
            coursesId.add(course.getId());
        }
    }

    public String getFullName(){
        return name + " " + surname;
    }
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Student)) return false;
        Student other = (Student) o;
        return Objects.equals(id, other.id);
    }
}
