package com.campus.recruitment.modules.assessment.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.recruitment.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("asm_assessment")
public class Assessment extends BaseEntity {

    @TableField("name")
    private String name;

    @TableField("type")
    private String type;

    @TableField("description")
    private String description;

    /**
     * 状态：0-草稿，1-已发布，2-已关闭
     */
    @TableField("status")
    private Integer status;
}
