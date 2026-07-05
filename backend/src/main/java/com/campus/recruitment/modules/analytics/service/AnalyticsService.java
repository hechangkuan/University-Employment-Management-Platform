package com.campus.recruitment.modules.analytics.service;

import java.util.Map;

public interface AnalyticsService {

    Map<String, Object> getDashboardOverview();

    Map<String, Object> getEmploymentRate(Long collegeId, Long majorId, String grade);

    Map<String, Object> getDestinationDistribution(String year, String groupBy);

    Map<String, Object> getTrend(Integer startYear, Integer endYear);
}
