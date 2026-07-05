package com.campus.recruitment.modules.interview.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "批量安排面试请求")
public class BatchInterviewRequest {
    @NotEmpty(message = "申请ID列表不能为空")
    @Schema(description = "申请ID列表")
    private List<Long> applicationIds;

    @NotNull(message = "面试类型不能为空")
    @Schema(description = "面试类型 0-线上 1-线下")
    private Integer type;

    @NotNull(message = "开始时间不能为空")
    @Schema(description = "开始时间")
    private LocalDateTime startTime;

    @NotNull(message = "结束时间不能为空")
    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    @Schema(description = "面试间隔（分钟）")
    private Integer intervalMinutes;

    @Schema(description = "面试官")
    private String interviewer;

    @Schema(description = "会议链接")
    private String meetingUrl;
}
