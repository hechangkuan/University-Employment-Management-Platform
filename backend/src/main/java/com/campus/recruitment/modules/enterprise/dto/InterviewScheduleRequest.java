package com.campus.recruitment.modules.enterprise.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "安排面试请求")
public class InterviewScheduleRequest {
    @NotNull(message = "申请ID不能为空")
    @Schema(description = "申请ID")
    private Long applicationId;

    @NotNull(message = "面试类型不能为空")
    @Schema(description = "面试类型 0-线上 1-线下")
    private Integer type;

    @NotNull(message = "开始时间不能为空")
    @Schema(description = "开始时间")
    private LocalDateTime startTime;

    @NotNull(message = "结束时间不能为空")
    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    @Schema(description = "面试官")
    private String interviewer;

    @Schema(description = "面试地点")
    private String location;

    @Schema(description = "会议链接")
    private String meetingUrl;

    @Schema(description = "备注")
    private String remark;
}
