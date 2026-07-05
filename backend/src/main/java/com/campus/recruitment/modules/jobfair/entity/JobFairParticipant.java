package com.campus.recruitment.modules.jobfair.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.recruitment.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("far_fair_participant")
public class JobFairParticipant extends BaseEntity {

    @TableField("fair_id")
    private Long fairId;

    @TableField("enterprise_id")
    private Long enterpriseId;

    /**
     * 审核状态：0-待审核，1-已通过，2-已拒绝
     */
    @TableField("audit_status")
    private Integer auditStatus;
}
