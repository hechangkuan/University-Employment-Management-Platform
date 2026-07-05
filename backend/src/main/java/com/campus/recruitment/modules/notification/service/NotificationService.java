package com.campus.recruitment.modules.notification.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.recruitment.common.domain.PageResult;
import com.campus.recruitment.modules.notification.dto.NotificationPreferencesRequest;
import com.campus.recruitment.modules.notification.entity.Notification;

import java.util.Map;

public interface NotificationService {

    Page<Notification> listNotifications(Long userId, String type, Boolean isRead, Page<Notification> page);

    Map<String, Object> getUnreadCount(Long userId);

    void markAsRead(Long notificationId, Long userId);

    void markAllAsRead(Long userId);

    void createNotification(Long userId, String title, String content, String type, Long refId);

    PageResult<?> getNotifications(int page, int size, Integer type, Boolean isRead);

    Map<String, Object> getUnreadCount();

    void markAsRead(Long id);

    void markAllAsRead();

    void updatePreferences(NotificationPreferencesRequest request);
}
