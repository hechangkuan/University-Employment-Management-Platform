package com.campus.recruitment.modules.interview.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Schema(description = "面试记录视图")
public class InterviewVO {
    @Schema(description = "面试ID")
    private Long id;

    @Schema(description = "职位标题")
    private String positionTitle;

    @Schema(description = "企业名称")
    private String enterpriseName;

    @Schema(description = "学生姓名")
    private String studentName;

    @Schema(description = "面试类型 0-线上 1-线下")
    private Integer type;

    @Schema(description = "开始时间")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    @Schema(description = "面试地点")
    private String location;

    @Schema(description = "会议链接")
    private String meetingUrl;

    @Schema(description = "面试状态 0-待面试 1-进行中 2-已完成 3-已取消")
    private Integer status;

    @Schema(description = "面试结果 0-未通过 1-通过 2-待定")
    private Integer result;

    @Schema(description = "面试轮次")
    private Integer round;

    @Schema(description = "面试官")
    private String interviewer;
}
