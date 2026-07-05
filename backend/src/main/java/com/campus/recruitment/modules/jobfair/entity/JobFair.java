package com.campus.recruitment.modules.jobfair.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.recruitment.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("far_job_fair")
public class JobFair extends BaseEntity {

    @TableField("title")
    private String title;

    /**
     * 类型：1-线下，2-线上，3-混合
     */
    @TableField("type")
    private Integer type;

    @TableField("description")
    private String description;

    @TableField("start_time")
    private LocalDateTime startTime;

    @TableField("end_time")
    private LocalDateTime endTime;

    @TableField("location")
    private String location;

    @TableField("online_url")
    private String onlineUrl;

    @TableField(value = "max_enterprises")
    private Integer maxEnterprises;

    @TableField(exist = false)
    private Integer currentEnterprises;

    @TableField(value = "max_students")
    private Integer maxStudents;

    @TableField(exist = false)
    private Integer currentStudents;

    /**
     * 状态：0-草稿，1-进行中，2-已结束，3-已取消
     */
    @TableField("status")
    private Integer status;

    @TableField("cover_url")
    private String coverUrl;
}
