package com.campus.recruitment.modules.student.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentDashboardVO {

    private Long totalApplications;
    private Long viewedCount;
    private Long interviewCount;
    private Long offerCount;
    private List<Map<String, Object>> recentApplications;
}
