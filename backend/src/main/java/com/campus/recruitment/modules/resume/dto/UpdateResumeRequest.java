package com.campus.recruitment.modules.resume.dto;

import lombok.Data;

@Data
public class UpdateResumeRequest {

    private String title;
    private String selfIntro;
    private String photoUrl;
}
