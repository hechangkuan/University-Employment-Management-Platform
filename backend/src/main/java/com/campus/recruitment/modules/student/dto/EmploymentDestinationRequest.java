package com.campus.recruitment.modules.student.dto;

import lombok.Data;

@Data
public class EmploymentDestinationRequest {

    private String destinationType;
    private String companyName;
    private String positionName;
    private String salary;
    private String workProvince;
    private String workCity;
    private String furtherSchool;
}
