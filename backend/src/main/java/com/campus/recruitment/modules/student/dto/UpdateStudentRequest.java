package com.campus.recruitment.modules.student.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class UpdateStudentRequest {

    private Integer gender;
    private LocalDate birthday;
    private String className;
    private String employmentStatus;
}
