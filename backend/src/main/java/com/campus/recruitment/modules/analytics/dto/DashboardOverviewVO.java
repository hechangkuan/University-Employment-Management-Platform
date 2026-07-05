package com.campus.recruitment.modules.analytics.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardOverviewVO {
    private Long totalStudents;
    private Long graduatedStudents;
    private Double employmentRate;
    private Double furtherStudyRate;
    private Double averageSalary;
    private Long activePositions;
    private Long registeredEnterprises;
    private Long totalApplications;
    private Long todayNewPositions;
    private Long todayInterviews;
}
