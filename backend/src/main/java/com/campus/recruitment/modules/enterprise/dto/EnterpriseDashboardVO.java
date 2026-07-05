package com.campus.recruitment.modules.enterprise.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "企业仪表盘视图")
public class EnterpriseDashboardVO {
    @Schema(description = "总职位数")
    private Long totalPositions;

    @Schema(description = "在招职位数")
    private Long activePositions;

    @Schema(description = "总申请数")
    private Long totalApplications;

    @Schema(description = "面试数")
    private Long interviewCount;

    @Schema(description = "Offer数")
    private Long offerCount;

    @Schema(description = "录用数")
    private Long hireCount;

    @Schema(description = "漏斗数据")
    private Map<String, Object> funnelData;
}
