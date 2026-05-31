package com.community.groupbuying.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.community.groupbuying.entity.Notification;

import java.util.List;

public interface NotificationService {
    void send(Long userId, String type, String title, String content);
    IPage<Notification> listByUserId(Long userId, int page, int size);
    void markAsRead(Long id);
    Long getUnreadCount(Long userId);

    // 新增方法
    void createNotification(Long userId, String title, String content, Integer type, Long relatedId);
    List<Notification> getUserNotifications(Long userId, Boolean unreadOnly);
    void markAllRead(Long userId);
    void sendOrderNotification(Long userId, Long orderId, String status);
}
