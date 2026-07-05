package com.campus.recruitment.modules.position.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class UpdatePositionRequest {

    private String title;
    private String category;
    private Integer type;
    private Integer headcount;
    private String degreeRequired;
    private String majorRequired;
    private Integer salaryMin;
    private Integer salaryMax;
    private String salaryDetail;
    private String province;
    private String city;
    private String district;
    private String address;
    private String description;
    private String requirement;
    private String benefit;
    private LocalDate deadline;
    private Long recruitPlanId;
    private List<String> skills;
}
