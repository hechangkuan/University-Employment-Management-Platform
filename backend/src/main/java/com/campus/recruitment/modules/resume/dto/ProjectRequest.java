package com.campus.recruitment.modules.resume.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class ProjectRequest {

    private Long id;
    private Long resumeId;
    private String projectName;
    private String role;
    private LocalDate startDate;
    private LocalDate endDate;
    private String description;
    private String techStack;
    private Integer sortOrder;
}
