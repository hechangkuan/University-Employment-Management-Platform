package com.campus.recruitment.modules.resume.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class ExperienceRequest {

    private Long id;
    private Long resumeId;
    private String companyName;
    private String positionName;
    private LocalDate startDate;
    private LocalDate endDate;
    private Boolean isCurrent;
    private String description;
    private Integer sortOrder;
}
