package com.campus.recruitment.modules.application.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.recruitment.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("app_application")
public class Application extends BaseEntity {

    @TableField("position_id")
    private Long positionId;

    @TableField("student_id")
    private Long studentId;

    @TableField("resume_id")
    private Long resumeId;

    @TableField("cover_message")
    private String coverMessage;

    /**
     * 状态：0-待查看，1-已查看，2-通过筛选，3-面试中，4-已发offer，5-已录用，6-已拒绝，7-已撤回
     */
    @TableField("status")
    private Integer status;

    @TableField("remark")
    private String remark;

    @TableField("match_score")
    private Integer matchScore;
}
