package com.campus.recruitment.modules.student.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.recruitment.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("stu_position_bookmark")
public class PositionBookmark extends BaseEntity {

    @TableField("student_id")
    private Long studentId;

    @TableField("position_id")
    private Long positionId;
}
