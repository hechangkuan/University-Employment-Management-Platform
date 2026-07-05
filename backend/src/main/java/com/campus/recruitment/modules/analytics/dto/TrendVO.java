package com.campus.recruitment.modules.analytics.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrendVO {
    private List<Integer> years;
    private List<Double> employmentRates;
    private List<Double> avgSalaries;
}
