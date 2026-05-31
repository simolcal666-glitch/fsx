package com.community.groupbuying.controller;

import com.community.groupbuying.dto.Result;
import com.community.groupbuying.entity.Notification;
import com.community.groupbuying.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notification")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping("/list")
    public Result<List<Notification>> list(
            @RequestParam(required = false) Boolean unreadOnly,
            Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        return Result.success(notificationService.getUserNotifications(userId, unreadOnly));
    }

    @GetMapping("/unread-count")
    public Result<Map<String, Object>> unreadCount(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        Long count = notificationService.getUnreadCount(userId);
        Map<String, Object> data = new HashMap<>();
        data.put("count", count);
        return Result.success(data);
    }

    @PutMapping("/{id}/read")
    public Result<Void> markAsRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
        return Result.success("已标记为已读", null);
    }

    @PutMapping("/read-all")
    public Result<Void> markAllRead(Authentication authentication) {
        Long userId = (Long) authentication.getPrincipal();
        notificationService.markAllRead(userId);
        return Result.success("全部已读", null);
    }
}
