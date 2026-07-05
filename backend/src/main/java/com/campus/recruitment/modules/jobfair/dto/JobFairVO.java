package com.campus.recruitment.modules.jobfair.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobFairVO {

    private Long id;

    private String title;

    private Integer type;

    private String description;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private String location;

    private String onlineUrl;

    private Integer maxEnterprises;

    private Integer currentEnterprises;

    private Integer status;

    private String coverUrl;
}
