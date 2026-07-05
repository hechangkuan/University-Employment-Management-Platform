package com.campus.recruitment.modules.cooperation.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.recruitment.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("coop_cooperation")
public class Cooperation extends BaseEntity {

    @TableField("enterprise_id")
    private Long enterpriseId;

    @TableField("college_id")
    private Long collegeId;

    @TableField("coop_type")
    private String coopType;

    @TableField("description")
    private String description;

    @TableField("contact_name")
    private String contactName;

    /**
     * 状态：0-待审核，1-已通过，2-已拒绝
     */
    @TableField("status")
    private Integer status;

    @TableField("remark")
    private String remark;
}
