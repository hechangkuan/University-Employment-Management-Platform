package com.campus.recruitment.modules.audit.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.recruitment.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_audit_log")
public class AuditLog extends BaseEntity {

    @TableField("target_type")
    private String targetType;

    @TableField("target_id")
    private Long targetId;

    @TableField("action")
    private String action;

    @TableField("operator_id")
    private Long operatorId;

    @TableField("audit_status")
    private Integer auditStatus;

    @TableField("remark")
    private String remark;
}
