package com.campus.recruitment.modules.jobfair.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.recruitment.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("far_fair_registration")
public class JobFairRegistration extends BaseEntity {

    @TableField("fair_id")
    private Long fairId;

    @TableField("student_id")
    private Long studentId;

    /**
     * 状态：0-已报名，1-已签到，2-已取消
     */
    @TableField("status")
    private Integer status;
}
