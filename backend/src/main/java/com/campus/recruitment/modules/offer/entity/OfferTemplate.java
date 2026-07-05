package com.campus.recruitment.modules.offer.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.recruitment.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("off_offer_template")
public class OfferTemplate extends BaseEntity {

    @TableField("enterprise_id")
    private Long enterpriseId;

    @TableField("name")
    private String name;

    @TableField("content")
    private String content;

    @TableField("salary")
    private String salary;

    @TableField("entry_location")
    private String entryLocation;

    @TableField("contract_years")
    private Integer contractYears;

    @TableField("probation_months")
    private Integer probationMonths;
}
