package com.campus.recruitment.modules.audit.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "审核请求")
public class AuditRequest {
    @NotNull(message = "审核结果不能为空")
    @Schema(description = "审核结果 1-通过 2-驳回")
    private Integer status;

    @Schema(description = "审核备注/驳回原因")
    private String reason;
}
