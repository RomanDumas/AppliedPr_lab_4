package com.roman.myserver.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
public class Lab extends Assessment{
    private Double gradeFine;
    private LocalDate deadline;
    public void setDate(int year, int month, int dayOfMonth){
        this.deadline = LocalDate.of(year, month, dayOfMonth);
    }

}

