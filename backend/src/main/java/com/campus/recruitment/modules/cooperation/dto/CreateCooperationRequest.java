package com.campus.recruitment.modules.cooperation.dto;

import lombok.Data;

@Data
public class CreateCooperationRequest {
    private Long collegeId;
    private String coopType;
    private String description;
    private String contactName;
}
