package com.campus.recruitment.modules.resume.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.recruitment.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("stu_resume")
public class Resume extends BaseEntity {

    @TableField("user_id")
    private Long userId;

    @TableField("student_id")
    private Long studentId;

    @TableField("title")
    private String title;

    @TableField("template_id")
    private Long templateId;

    @TableField("self_intro")
    private String selfIntro;

    @TableField("photo_url")
    private String photoUrl;

    @TableField("completeness")
    private Integer completeness;

    @TableField("is_default")
    private Boolean isDefault;

    /**
     * 状态：0-草稿，1-已完成
     */
    @TableField("status")
    private Integer status;
}
