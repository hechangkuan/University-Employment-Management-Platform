package com.campus.recruitment.modules.enterprise.dto;

import lombok.Data;

@Data
public class UpdateEnterpriseRequest {

    private String companyName;
    private String companyType;
    private String industry;
    private String companySize;
    private String province;
    private String city;
    private String address;
    private String website;
    private String description;
    private String contactName;
    private String contactPhone;
}
