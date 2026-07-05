package com.campus.recruitment.modules.resume.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "更新简历请求")
public class ResumeUpdateRequest {
    @Schema(description = "简历标题")
    private String title;

    @Schema(description = "自我介绍")
    private String selfIntro;

    @Schema(description = "头像URL")
    private String photoUrl;
}
