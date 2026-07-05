package com.campus.recruitment.modules.position.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.campus.recruitment.common.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("pos_position_skill")
public class PositionSkill extends BaseEntity {
    private Long positionId;
    private String skillName;
}
