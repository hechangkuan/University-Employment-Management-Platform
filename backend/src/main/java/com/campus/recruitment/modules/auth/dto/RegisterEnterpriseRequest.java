package com.campus.recruitment.modules.auth.dto;

import lombok.Data;

@Data
public class RegisterEnterpriseRequest {
    private String username;
    private String password;
    private String confirmPassword;
    private String realName;
    private String companyName;
    private String creditCode;
    private String contactName;
    private String contactPhone;
    private String licenseUrl;
}
