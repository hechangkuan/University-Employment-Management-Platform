package com.campus.recruitment.modules.assessment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssessmentResultVO {
    private String assessmentName;
    private LocalDateTime completeDate;
    private List<Map<String, Object>> dimensions;
    private List<String> suggestedCareers;
}
