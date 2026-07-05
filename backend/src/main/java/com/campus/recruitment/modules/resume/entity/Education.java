package com.campus.recruitment.modules.resume.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.recruitment.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("stu_education")
public class Education extends BaseEntity {

    @TableField("resume_id")
    private Long resumeId;

    @TableField("school_name")
    private String schoolName;

    @TableField("major_name")
    private String majorName;

    @TableField("degree")
    private String degree;

    @TableField("start_date")
    private LocalDate startDate;

    @TableField("end_date")
    private LocalDate endDate;

    @TableField("is_current")
    private Boolean isCurrent;

    @TableField("gpa")
    private String gpa;

    @TableField("description")
    private String description;

    @TableField("sort_order")
    private Integer sortOrder;
}
