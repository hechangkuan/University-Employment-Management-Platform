package com.campus.recruitment.modules.notification.controller;

import com.campus.recruitment.common.domain.ApiResponse;
import com.campus.recruitment.common.domain.PageResult;
import com.campus.recruitment.modules.notification.dto.NotificationPreferencesRequest;
import com.campus.recruitment.modules.notification.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "消息通知")
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    @Operation(summary = "分页查询消息通知列表")
    public ApiResponse<PageResult<?>> getNotifications(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) Boolean isRead) {
        return ApiResponse.success(notificationService.getNotifications(page, size, type, isRead));
    }

    @GetMapping("/unread-count")
    @Operation(summary = "获取未读消息数量")
    public ApiResponse<?> getUnreadCount() {
        return ApiResponse.success(notificationService.getUnreadCount());
    }

    @PutMapping("/{id}/read")
    @Operation(summary = "标记消息为已读")
    public ApiResponse<?> markAsRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
        return ApiResponse.success();
    }

    @PutMapping("/read-all")
    @Operation(summary = "全部标记为已读")
    public ApiResponse<?> markAllAsRead() {
        notificationService.markAllAsRead();
        return ApiResponse.success();
    }

    @PutMapping("/preferences")
    @Operation(summary = "更新消息通知偏好设置")
    public ApiResponse<?> updatePreferences(@Valid @RequestBody NotificationPreferencesRequest request) {
        notificationService.updatePreferences(request);
        return ApiResponse.success();
    }
}
