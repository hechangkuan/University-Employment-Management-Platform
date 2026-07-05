package com.campus.recruitment.modules.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Schema(description = "注册请求（学生/企业共用）")
public class RegisterRequest {
    @NotBlank(message = "用户类型不能为空")
    @Schema(description = "用户类型: student/enterprise")
    private String userType;

    // 公共字段
    @NotBlank(message = "用户名不能为空")
    @Schema(description = "用户名")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Schema(description = "密码")
    private String password;

    @NotBlank(message = "确认密码不能为空")
    @Schema(description = "确认密码")
    private String confirmPassword;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "邮箱")
    private String email;

    // 学生字段
    @Schema(description = "真实姓名")
    private String realName;

    @Schema(description = "学号")
    private String studentNo;

    @Schema(description = "学院ID")
    private Long collegeId;

    @Schema(description = "专业ID")
    private Long majorId;

    @Schema(description = "年级")
    private String grade;

    @Schema(description = "入学年份")
    private Integer enrollmentYear;

    // 企业字段
    @Schema(description = "企业名称")
    private String companyName;

    @Schema(description = "统一社会信用代码")
    private String creditCode;

    @Schema(description = "联系人姓名")
    private String contactName;

    @Schema(description = "联系人电话")
    private String contactPhone;

    @Schema(description = "营业执照URL")
    private String licenseUrl;
}
