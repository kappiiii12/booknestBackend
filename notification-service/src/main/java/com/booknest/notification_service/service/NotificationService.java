package com.booknest.notification_service.service;

import com.booknest.notification_service.entity.Notification;

import java.util.List;

public interface NotificationService {

    Notification sendNotification(Long userId, String type, String message);

    Notification markAsRead(Long notificationId);

    void markAllRead(Long userId);

    List<Notification> getByUser(Long userId);

    long getUnreadCount(Long userId);

    void deleteNotification(Long notificationId);

    void sendEmailAlert(Long userId, String subject, String body);

    List<Notification> getAll();
}