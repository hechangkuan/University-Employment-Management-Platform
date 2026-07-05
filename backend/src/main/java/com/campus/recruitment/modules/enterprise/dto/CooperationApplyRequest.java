package com.campus.recruitment.modules.enterprise.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "校企合作申请请求")
public class CooperationApplyRequest {
    @Schema(description = "院校ID")
    private Long collegeId;

    @Schema(description = "合作类型")
    private String coopType;

    @Schema(description = "合作描述")
    private String description;

    @Schema(description = "联系人")
    private String contactName;
}
