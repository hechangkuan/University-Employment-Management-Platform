package com.campus.recruitment.modules.resume.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.recruitment.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("stu_project")
public class Project extends BaseEntity {

    @TableField("resume_id")
    private Long resumeId;

    @TableField("project_name")
    private String projectName;

    @TableField("role")
    private String role;

    @TableField("start_date")
    private LocalDate startDate;

    @TableField("end_date")
    private LocalDate endDate;

    @TableField("description")
    private String description;

    @TableField("tech_stack")
    private String techStack;

    @TableField("sort_order")
    private Integer sortOrder;
}
