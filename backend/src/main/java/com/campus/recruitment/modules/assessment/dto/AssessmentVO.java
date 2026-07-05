package com.campus.recruitment.modules.assessment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssessmentVO {
    private Long id;
    private String name;
    private String type;
    private String description;
    private Integer status;
}
