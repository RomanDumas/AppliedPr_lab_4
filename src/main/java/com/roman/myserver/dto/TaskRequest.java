package com.roman.myserver.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class TaskRequest {
    @NotBlank(message = "Question cannot be empty")
    private String question;
}
