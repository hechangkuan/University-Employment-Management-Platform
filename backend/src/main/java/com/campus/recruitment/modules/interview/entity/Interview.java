package com.campus.recruitment.modules.interview.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.recruitment.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("int_interview")
public class Interview extends BaseEntity {

    @TableField("application_id")
    private Long applicationId;

    @TableField("position_id")
    private Long positionId;

    @TableField("student_id")
    private Long studentId;

    @TableField("enterprise_id")
    private Long enterpriseId;

    /**
     * 面试类型：1-线上，2-线下
     */
    @TableField("type")
    private Integer type;

    @TableField("start_time")
    private LocalDateTime startTime;

    @TableField("end_time")
    private LocalDateTime endTime;

    @TableField("interviewer")
    private String interviewer;

    @TableField("location")
    private String location;

    @TableField("meeting_url")
    private String meetingUrl;

    /**
     * 状态：0-待确认，1-已确认，2-已完成，3-已取消，4-已过期
     */
    @TableField("status")
    private Integer status;

    /**
     * 面试结果：0-待反馈，1-通过，2-未通过
     */
    @TableField("result")
    private Integer result;

    @TableField("round")
    private Integer round;

    @TableField("feedback")
    private String feedback;

    @TableField("rating")
    private Integer rating;

    @TableField("rating_comment")
    private String ratingComment;

    @TableField("is_anonymous")
    private Boolean isAnonymous;

    @TableField("reject_reason")
    private String rejectReason;

    @TableField("remark")
    private String remark;
}
