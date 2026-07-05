package com.campus.recruitment.modules.student.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "学生个人资料更新请求")
public class StudentProfileUpdateRequest {
    @Schema(description = "性别 0-未知 1-男 2-女")
    private Integer gender;

    @Schema(description = "出生日期")
    private LocalDate birthday;

    @Schema(description = "班级")
    private String className;

    @Schema(description = "就业状态")
    private String employmentStatus;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "头像URL")
    private String avatarUrl;
}
