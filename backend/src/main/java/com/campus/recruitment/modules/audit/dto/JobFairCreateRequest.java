package com.campus.recruitment.modules.audit.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "创建招聘会请求")
public class JobFairCreateRequest {
    @Schema(description = "招聘会标题")
    private String title;

    @Schema(description = "招聘会类型 0-线下 1-线上")
    private Integer type;

    @Schema(description = "招聘会描述")
    private String description;

    @Schema(description = "开始时间")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    @Schema(description = "举办地点")
    private String location;

    @Schema(description = "线上链接")
    private String onlineUrl;

    @Schema(description = "最大参会企业数")
    private Integer maxEnterprises;

    @Schema(description = "最大参会学生数")
    private Integer maxStudents;
}
