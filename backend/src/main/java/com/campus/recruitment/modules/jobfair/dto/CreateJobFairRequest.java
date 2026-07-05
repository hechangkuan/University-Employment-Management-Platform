package com.campus.recruitment.modules.jobfair.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CreateJobFairRequest {

    private String title;

    private Integer type;

    private String description;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private String location;

    private String onlineUrl;

    private Integer maxEnterprises;

    private Integer maxStudents;
}
