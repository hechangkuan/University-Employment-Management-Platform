package com.campus.recruitment.modules.auth.controller;

import com.campus.recruitment.common.domain.ApiResponse;
import com.campus.recruitment.modules.auth.dto.*;
import com.campus.recruitment.modules.auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "认证管理")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @Operation(summary = "用户注册（区分学生/企业）")
    public ApiResponse<?> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.success(authService.register(request));
    }

    @PostMapping("/login")
    @Operation(summary = "用户登录")
    public ApiResponse<?> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.success(authService.login(request));
    }

    @PostMapping("/refresh")
    @Operation(summary = "刷新令牌")
    public ApiResponse<?> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ApiResponse.success(authService.refresh(request));
    }

    @PostMapping("/logout")
    @Operation(summary = "退出登录")
    public ApiResponse<?> logout() {
        authService.logout();
        return ApiResponse.success();
    }

    @PostMapping("/captcha/send")
    @Operation(summary = "发送验证码")
    public ApiResponse<?> sendCaptcha(@Valid @RequestBody CaptchaRequest request) {
        authService.sendCaptcha(request);
        return ApiResponse.success();
    }

    @PostMapping("/forgot-password")
    @Operation(summary = "忘记密码/重置密码")
    public ApiResponse<?> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        authService.forgotPassword(request);
        return ApiResponse.success();
    }

    @PutMapping("/password")
    @Operation(summary = "修改密码（需登录）")
    public ApiResponse<?> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        authService.changePassword(request);
        return ApiResponse.success();
    }
}
