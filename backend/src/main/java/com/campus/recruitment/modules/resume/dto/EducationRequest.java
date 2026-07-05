package com.campus.recruitment.modules.resume.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class EducationRequest {

    private Long id;
    private Long resumeId;
    private String schoolName;
    private String majorName;
    private String degree;
    private LocalDate startDate;
    private LocalDate endDate;
    private Boolean isCurrent;
    private String gpa;
    private String description;
    private Integer sortOrder;
}
