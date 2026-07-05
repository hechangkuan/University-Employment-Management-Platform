package com.campus.recruitment.modules.auth.dto;

import lombok.Data;

@Data
public class RegisterStudentRequest {
    private String username;
    private String password;
    private String confirmPassword;
    private String realName;
    private String phone;
    private String email;
    private String studentNo;
    private Long collegeId;
    private Long majorId;
    private String grade;
    private Integer enrollmentYear;
}
