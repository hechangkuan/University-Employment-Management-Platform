package com.campus.recruitment.modules.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "发送验证码请求")
public class CaptchaRequest {
    @NotBlank(message = "发送目标不能为空")
    @Schema(description = "发送目标（手机号或邮箱）")
    private String target;

    @NotBlank(message = "验证码类型不能为空")
    @Schema(description = "验证码类型: register/login/reset_password")
    private String type;
}
