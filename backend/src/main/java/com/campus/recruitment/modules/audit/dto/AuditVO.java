package com.campus.recruitment.modules.audit.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Schema(description = "审核记录视图")
public class AuditVO {
    @Schema(description = "审核ID")
    private Long id;

    @Schema(description = "审核目标类型")
    private String targetType;

    @Schema(description = "审核目标ID")
    private Long targetId;

    @Schema(description = "操作")
    private String action;

    @Schema(description = "操作人")
    private String operatorName;

    @Schema(description = "审核结果 0-待审核 1-通过 2-驳回")
    private Integer result;

    @Schema(description = "审核备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
