package com.campus.recruitment.modules.offer.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.recruitment.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("off_offer")
public class Offer extends BaseEntity {

    @TableField("application_id")
    private Long applicationId;

    @TableField("student_id")
    private Long studentId;

    @TableField("enterprise_id")
    private Long enterpriseId;

    @TableField("position_id")
    private Long positionId;

    @TableField("offer_code")
    private String offerCode;

    @TableField("salary")
    private String salary;

    @TableField("entry_date")
    private LocalDate entryDate;

    @TableField("entry_location")
    private String entryLocation;

    @TableField("contract_years")
    private Integer contractYears;

    @TableField("probation_months")
    private Integer probationMonths;

    @TableField("description")
    private String description;

    /**
     * 状态：0-待处理，1-已接受，2-已拒绝，3-已过期
     */
    @TableField("status")
    private Integer status;

    @TableField("expire_time")
    private LocalDateTime expireTime;

    @TableField("reject_reason")
    private String rejectReason;
}
