package com.booknest.notification_service.service;

import com.booknest.notification_service.entity.Notification;
import com.booknest.notification_service.repository.NotificationRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;

    @Autowired
    public NotificationServiceImpl(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Override
    public Notification sendNotification(Long userId, String type, String message) {
        Notification notification = new Notification(userId, type, message);
        return notificationRepository.save(notification);
    }

    @Override
    public Notification markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found with id: " + notificationId));
        notification.setRead(true);
        return notificationRepository.save(notification);
    }

    @Override
    public void markAllRead(Long userId) {
        List<Notification> unread = notificationRepository.findByUserIdAndIsRead(userId, false);
        unread.forEach(n -> n.setRead(true));
        notificationRepository.saveAll(unread);
    }

    @Override
    public List<Notification> getByUser(Long userId) {
        return notificationRepository.findByUserId(userId);
    }

    @Override
    public long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndIsRead(userId, false);
    }

    @Override
    public void deleteNotification(Long notificationId) {
        notificationRepository.deleteByNotificationId(notificationId);
    }

    @Override
    public void sendEmailAlert(Long userId, String subject, String body) {
        // TODO: Integrate with email provider (e.g. JavaMailSender or SendGrid)
        System.out.println("Email Alert -> UserId: " + userId
                + " | Subject: " + subject
                + " | Body: " + body);
    }

    @Override
    public List<Notification> getAll() {
        return notificationRepository.findAll();
    }
}