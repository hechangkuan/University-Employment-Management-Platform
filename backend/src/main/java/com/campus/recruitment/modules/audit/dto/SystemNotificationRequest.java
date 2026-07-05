package com.campus.recruitment.modules.audit.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "系统通知发送请求")
public class SystemNotificationRequest {
    @Schema(description = "目标用户ID列表（为空则发送给全体用户）")
    private List<Long> userIds;

    @Schema(description = "目标角色: student/enterprise/all")
    private String targetRole;

    @NotBlank(message = "通知标题不能为空")
    @Schema(description = "通知标题")
    private String title;

    @NotBlank(message = "通知内容不能为空")
    @Schema(description = "通知内容")
    private String content;

    @Schema(description = "通知类型")
    private String type;
}
