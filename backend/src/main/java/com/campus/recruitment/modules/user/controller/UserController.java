package com.campus.recruitment.modules.user.controller;

import com.campus.recruitment.common.domain.ApiResponse;
import com.campus.recruitment.modules.user.dto.UserProfileUpdateRequest;
import com.campus.recruitment.modules.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "用户管理")
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    @Operation(summary = "获取当前登录用户信息")
    public ApiResponse<?> getCurrentUser() {
        return ApiResponse.success(userService.getCurrentUser());
    }

    @PutMapping("/profile")
    @Operation(summary = "更新个人资料")
    public ApiResponse<?> updateProfile(@Valid @RequestBody UserProfileUpdateRequest request) {
        userService.updateProfile(request);
        return ApiResponse.success();
    }

    @PostMapping(value = "/avatar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "上传头像")
    public ApiResponse<?> uploadAvatar(@RequestParam("file") MultipartFile file) {
        return ApiResponse.success(userService.uploadAvatar(file));
    }
}
