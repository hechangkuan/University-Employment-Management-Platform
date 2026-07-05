package com.campus.recruitment.modules.enterprise.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.recruitment.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ent_recruit_plan")
public class RecruitPlan extends BaseEntity {

    @TableField("enterprise_id")
    private Long enterpriseId;

    @TableField("plan_name")
    private String planName;

    @TableField("academic_year")
    private String academicYear;

    @TableField("semester")
    private Integer semester;

    @TableField("target_colleges")
    private String targetColleges;

    @TableField("target_majors")
    private String targetMajors;

    @TableField("plan_headcount")
    private Integer planHeadcount;

    @TableField("start_date")
    private LocalDate startDate;

    @TableField("end_date")
    private LocalDate endDate;

    /**
     * 状态：0-草稿，1-进行中，2-已结束
     */
    @TableField("status")
    private Integer status;
}
