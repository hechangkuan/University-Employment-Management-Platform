package com.campus.recruitment.modules.enterprise.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.recruitment.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ent_enterprise")
public class Enterprise extends BaseEntity {

    @TableField("user_id")
    private Long userId;

    @TableField("company_name")
    private String companyName;

    @TableField("credit_code")
    private String creditCode;

    @TableField("company_type")
    private String companyType;

    @TableField("industry")
    private String industry;

    @TableField("company_size")
    private String companySize;

    @TableField("province")
    private String province;

    @TableField("city")
    private String city;

    @TableField("address")
    private String address;

    @TableField("website")
    private String website;

    @TableField("description")
    private String description;

    @TableField("logo")
    private String logo;

    @TableField("contact_name")
    private String contactName;

    @TableField("contact_phone")
    private String contactPhone;

    @TableField("license_url")
    private String licenseUrl;

    /**
     * 审核状态：0-待审核，1-已通过，2-已拒绝
     */
    @TableField("audit_status")
    private Integer auditStatus;
}
