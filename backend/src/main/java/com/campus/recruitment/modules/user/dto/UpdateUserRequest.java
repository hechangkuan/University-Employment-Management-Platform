package com.campus.recruitment.modules.user.dto;

import lombok.Data;

@Data
public class UpdateUserRequest {
    private String realName;
    private String phone;
    private String email;
}
