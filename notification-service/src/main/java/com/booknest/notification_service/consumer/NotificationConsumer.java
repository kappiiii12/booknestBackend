package com.booknest.notification_service.consumer;

import com.booknest.notification_service.dto.OrderEvent;
import com.booknest.notification_service.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationConsumer {

    private final NotificationService notificationService;

    @RabbitListener(queues = "order.notification.queue")
    public void consumeOrderEvent(OrderEvent event) {
        log.info("📥 Received RabbitMQ Order Event: {}", event);
        try {
            notificationService.sendNotification(
                    event.getUserId(),
                    event.getType(),
                    event.getMessage()
            );
            log.info("✅ Successfully recorded notification for userId: {}", event.getUserId());
        } catch (Exception e) {
            log.error("❌ Failed to process order notification event: {}", e.getMessage(), e);
        }
    }
}
