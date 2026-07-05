package com.campus.recruitment.modules.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "投递简历请求")
public class ApplyRequest {
    @NotNull(message = "职位ID不能为空")
    @Schema(description = "职位ID")
    private Long positionId;

    @NotNull(message = "简历ID不能为空")
    @Schema(description = "简历ID")
    private Long resumeId;

    @Schema(description = "附言")
    private String coverMessage;
}
