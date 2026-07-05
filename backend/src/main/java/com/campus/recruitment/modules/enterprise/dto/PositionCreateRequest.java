package com.campus.recruitment.modules.enterprise.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "创建职位请求")
public class PositionCreateRequest {
    @NotBlank(message = "职位标题不能为空")
    @Schema(description = "职位标题")
    private String title;

    @NotBlank(message = "职位类别不能为空")
    @Schema(description = "职位类别")
    private String category;

    @NotNull(message = "职位类型不能为空")
    @Schema(description = "职位类型 0-全职 1-实习 2-兼职")
    private Integer type;

    @NotNull(message = "招聘人数不能为空")
    @Schema(description = "招聘人数")
    private Integer headcount;

    @Schema(description = "学历要求")
    private String degreeRequired;

    @Schema(description = "专业要求")
    private List<String> majorRequired;

    @NotNull(message = "最低薪资不能为空")
    @Schema(description = "最低薪资")
    private BigDecimal salaryMin;

    @NotNull(message = "最高薪资不能为空")
    @Schema(description = "最高薪资")
    private BigDecimal salaryMax;

    @Schema(description = "薪资详情")
    private String salaryDetail;

    @NotBlank(message = "省份不能为空")
    @Schema(description = "省份")
    private String province;

    @NotBlank(message = "城市不能为空")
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
    private LocalDateTime deadline;

    @Schema(description = "技能标签")
    private List<String> skills;
}
