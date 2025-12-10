package com.roman.myserver.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
public class Exam extends Assessment{
    LocalDate takingDay;
    public void setDate(int year, int month, int dayOfMonth){
        this.takingDay = LocalDate.of(year, month, dayOfMonth);
    }

}
