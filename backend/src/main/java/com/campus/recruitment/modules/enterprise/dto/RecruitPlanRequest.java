package com.campus.recruitment.modules.enterprise.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "招聘计划请求")
public class RecruitPlanRequest {
    @Schema(description = "计划名称")
    private String planName;

    @Schema(description = "学年")
    private String academicYear;

    @Schema(description = "学期")
    private Integer semester;

    @Schema(description = "目标院校")
    private String targetColleges;

    @Schema(description = "目标专业")
    private String targetMajors;

    @Schema(description = "计划招聘人数")
    private Integer planHeadcount;

    @Schema(description = "开始日期")
    private LocalDate startDate;

    @Schema(description = "结束日期")
    private LocalDate endDate;
}
