package com.campus.recruitment.modules.enterprise.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class UpdatePlanRequest {

    private String planName;
    private String academicYear;
    private Integer semester;
    private String targetColleges;
    private String targetMajors;
    private Integer planHeadcount;
    private LocalDate startDate;
    private LocalDate endDate;
}
