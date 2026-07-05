package com.campus.recruitment.modules.enterprise.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@Schema(description = "更新职位请求")
public class PositionUpdateRequest {
    @Schema(description = "职位标题")
    private String title;

    @Schema(description = "职位类别")
    private String category;

    @Schema(description = "职位类型")
    private Integer type;

    @Schema(description = "招聘人数")
    private Integer headcount;

    @Schema(description = "学历要求")
    private String degreeRequired;

    @Schema(description = "专业要求")
    private String majorRequired;

    @Schema(description = "最低薪资")
    private Integer salaryMin;

    @Schema(description = "最高薪资")
    private Integer salaryMax;

    @Schema(description = "薪资详情")
    private String salaryDetail;

    @Schema(description = "省份")
    private String province;

    @Schema(description = "城市")
    private String city;

    @Schema(description = "区县")
    private String district;

    @Schema(description = "详细地址")
    private String address;

    @Schema(description = "职位描述")
    private String description;

    @Schema(description = "任职要求")
    private String requirement;

    @Schema(description = "福利待遇")
    private String benefit;

    @Schema(description = "截止时间")
    private LocalDate deadline;

    @Schema(description = "招聘计划ID")
    private Long recruitPlanId;

    @Schema(description = "技能标签")
    private List<String> skills;
}
