package com.roman.myserver.dto;


import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LabRequest {
    @NotBlank(message = "Title cannot be empty")
    private String title;

    private Integer year;

    private Integer month;

    private Integer dayOfMonth;


    private Double gradeFine;
}
