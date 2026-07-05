package com.campus.recruitment.modules.cooperation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CooperationVO {
    private Long id;
    private String enterpriseName;
    private String collegeName;
    private String coopType;
    private String description;
    private Integer status;
    private LocalDateTime createTime;
}
