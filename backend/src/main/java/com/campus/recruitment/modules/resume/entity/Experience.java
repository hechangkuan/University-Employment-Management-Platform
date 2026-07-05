package com.campus.recruitment.modules.resume.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.recruitment.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("stu_experience")
public class Experience extends BaseEntity {

    @TableField("resume_id")
    private Long resumeId;

    @TableField("company_name")
    private String companyName;

    @TableField("position_name")
    private String positionName;

    @TableField("start_date")
    private LocalDate startDate;

    @TableField("end_date")
    private LocalDate endDate;

    @TableField("is_current")
    private Boolean isCurrent;

    @TableField("description")
    private String description;

    @TableField("sort_order")
    private Integer sortOrder;
}
