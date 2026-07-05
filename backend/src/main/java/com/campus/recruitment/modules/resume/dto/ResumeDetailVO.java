package com.campus.recruitment.modules.resume.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResumeDetailVO {

    private Long id;
    private String title;
    private String studentName;
    private String photoUrl;
    private String selfIntro;
    private Integer completeness;
    private Boolean isDefault;
    private List<EducationRequest> educations;
    private List<ExperienceRequest> experiences;
    private List<ProjectRequest> projects;
    private List<String> skills;
}
