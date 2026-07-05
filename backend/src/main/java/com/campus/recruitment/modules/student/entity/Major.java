package com.campus.recruitment.modules.student.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.recruitment.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_major")
public class Major extends BaseEntity {

    @TableField("college_id")
    private Long collegeId;

    @TableField("name")
    private String name;

    @TableField("code")
    private String code;

    @TableField("degree")
    private String degree;

    @TableField("years")
    private Integer years;

    @TableField("status")
    private Integer status;
}
