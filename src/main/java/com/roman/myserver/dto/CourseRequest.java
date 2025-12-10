package com.roman.myserver.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CourseRequest {
    @NotBlank(message = "Title cannot be empty")
    private String title;

    private Double sharedExamGrade;

    private Double sharedLabGrade;

    private Integer amountOfLabs;
}
