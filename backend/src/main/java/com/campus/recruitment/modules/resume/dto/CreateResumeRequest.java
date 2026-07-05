package com.campus.recruitment.modules.resume.dto;

import lombok.Data;

@Data
public class CreateResumeRequest {

    private String title;
    private Long templateId;
}
