package com.campus.recruitment.modules.assessment.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.recruitment.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("asm_assessment_result")
public class AssessmentResult extends BaseEntity {

    @TableField("user_id")
    private Long userId;

    @TableField("assessment_id")
    private Long assessmentId;

    @TableField("answers")
    private String answers;

    @TableField("score")
    private Integer score;

    @TableField("result")
    private String result;

    @TableField("complete_date")
    private LocalDateTime completeDate;
}
