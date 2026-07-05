package com.campus.recruitment.modules.notification.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.recruitment.common.domain.PageResult;
import com.campus.recruitment.common.enums.ResultCode;
import com.campus.recruitment.common.exception.BusinessException;
import com.campus.recruitment.modules.notification.dto.NotificationPreferencesRequest;
import com.campus.recruitment.modules.notification.entity.Notification;
import com.campus.recruitment.modules.notification.mapper.NotificationMapper;
import com.campus.recruitment.modules.notification.service.NotificationService;
import com.campus.recruitment.security.auth.UserContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RequiredArgsConstructor
@Service
public class NotificationServiceImpl implements NotificationService {

    private final NotificationMapper notificationMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<Notification> listNotifications(Long userId, String type, Boolean isRead, Page<Notification> page) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getUserId, userId);
        if (type != null && !type.isEmpty()) {
            wrapper.eq(Notification::getType, type);
        }
        if (isRead != null) {
            wrapper.eq(Notification::getIsRead, isRead);
        }
        wrapper.orderByDesc(Notification::getCreateTime);
        return notificationMapper.selectPage(page, wrapper);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getUnreadCount(Long userId) {
        LambdaQueryWrapper<Notification> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Notification::getUserId, userId)
                .eq(Notification::getIsRead, false);
        List<Notification> unreadList = notificationMapper.selectList(queryWrapper);

        long total = unreadList.size();

        Map<String, Long> byType = unreadList.stream()
                .collect(Collectors.groupingBy(
                        n -> n.getType() != null ? n.getType() : "unknown",
                        Collectors.counting()));

        Map<String, Object> result = new HashMap<>();
        result.put("total", total);
        result.put("byType", byType);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAsRead(Long notificationId, Long userId) {
        Notification notification = notificationMapper.selectById(notificationId);
        if (notification == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "notification not found");
        }
        if (!notification.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.PERMISSION_DENIED);
        }
        notification.setIsRead(true);
        notificationMapper.updateById(notification);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAllAsRead(Long userId) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getUserId, userId)
                .eq(Notification::getIsRead, false);

        List<Notification> unreadList = notificationMapper.selectList(wrapper);
        for (Notification notification : unreadList) {
            notification.setIsRead(true);
            notificationMapper.updateById(notification);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createNotification(Long userId, String title, String content, String type, Long refId) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setType(type);
        notification.setRefId(refId);
        notification.setIsRead(false);
        notificationMapper.insert(notification);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<?> getNotifications(int page, int size, Integer type, Boolean isRead) {
        Long userId = UserContextHolder.getUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        String typeStr = type != null ? String.valueOf(type) : null;
        Page<Notification> pageRequest = new Page<>(page, size);
        Page<Notification> result = listNotifications(userId, typeStr, isRead, pageRequest);
        return PageResult.of(result);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getUnreadCount() {
        Long userId = UserContextHolder.getUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        return getUnreadCount(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAsRead(Long id) {
        Long userId = UserContextHolder.getUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        markAsRead(id, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void markAllAsRead() {
        Long userId = UserContextHolder.getUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        markAllAsRead(userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePreferences(NotificationPreferencesRequest request) {
        Long userId = UserContextHolder.getUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        log.info("Updating notification preferences for user {}: {}", userId, request);
    }
}
