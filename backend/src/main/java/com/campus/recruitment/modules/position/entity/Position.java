package com.campus.recruitment.modules.position.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.recruitment.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pos_position")
public class Position extends BaseEntity {

    @TableField("enterprise_id")
    private Long enterpriseId;

    @TableField("title")
    private String title;

    @TableField("category")
    private String category;

    /**
     * 类型：1-全职，2-兼职，3-实习
     */
    @TableField("type")
    private Integer type;

    @TableField("headcount")
    private Integer headcount;

    @TableField("degree_required")
    private String degreeRequired;

    @TableField("major_required")
    private String majorRequired;

    @TableField("salary_min")
    private Integer salaryMin;

    @TableField("salary_max")
    private Integer salaryMax;

    @TableField("salary_detail")
    private String salaryDetail;

    @TableField("province")
    private String province;

    @TableField("city")
    private String city;

    @TableField("district")
    private String district;

    @TableField("address")
    private String address;

    @TableField("description")
    private String description;

    @TableField("requirement")
    private String requirement;

    @TableField("benefit")
    private String benefit;

    @TableField("deadline")
    private LocalDate deadline;

    @TableField("view_count")
    private Integer viewCount;

    @TableField("apply_count")
    private Integer applyCount;

    /**
     * 状态：0-待审核，1-招聘中，2-已下线，3-已关闭
     */
    @TableField("status")
    private Integer status;

    @TableField("publish_time")
    private LocalDateTime publishTime;

    @TableField("recruit_plan_id")
    private Long recruitPlanId;
}
