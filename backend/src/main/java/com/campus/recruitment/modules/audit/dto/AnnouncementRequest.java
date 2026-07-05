package com.campus.recruitment.modules.audit.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "公告请求")
public class AnnouncementRequest {
    @NotBlank(message = "公告标题不能为空")
    @Schema(description = "公告标题")
    private String title;

    @NotBlank(message = "公告内容不能为空")
    @Schema(description = "公告内容")
    private String content;

    @Schema(description = "公告类型")
    private String type;

    @Schema(description = "是否置顶")
    private Boolean isTop;

    @Schema(description = "附件URLs")
    private String attachmentUrls;
}
