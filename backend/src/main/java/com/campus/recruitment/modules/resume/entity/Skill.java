package com.campus.recruitment.modules.resume.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.recruitment.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("stu_skill")
public class Skill extends BaseEntity {
    private Long resumeId;
    private String name;
    private Integer level;
}
