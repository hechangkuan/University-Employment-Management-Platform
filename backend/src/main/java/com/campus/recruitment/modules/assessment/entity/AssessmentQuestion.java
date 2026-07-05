package com.campus.recruitment.modules.assessment.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.recruitment.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("asm_question")
public class AssessmentQuestion extends BaseEntity {

    @TableField("assessment_id")
    private Long assessmentId;

    @TableField("question_content")
    private String questionContent;

    @TableField("question_type")
    private String questionType;

    @TableField("options")
    private String options;

    @TableField("sort_order")
    private Integer sortOrder;

    @TableField("score")
    private Integer score;
}
