package com.campus.recruitment.modules.position.dto;

import lombok.Data;

@Data
public class PositionSearchRequest {

    private String keyword;
    private String category;
    private Integer type;
    private String city;
    private Integer salaryMin;
    private Integer salaryMax;
    private String degree;
    private Integer sort;
}
