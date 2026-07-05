package com.campus.recruitment.modules.resume.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "创建简历请求")
public class ResumeCreateRequest {
    @Schema(description = "简历标题")
    private String title;

    @Schema(description = "模板ID")
    private Long templateId;
}
