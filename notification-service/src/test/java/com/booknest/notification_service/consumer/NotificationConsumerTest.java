package com.booknest.notification_service.consumer;

import com.booknest.notification_service.dto.OrderEvent;
import com.booknest.notification_service.entity.Notification;
import com.booknest.notification_service.service.NotificationService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("NotificationConsumer Unit Tests")
class NotificationConsumerTest {

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private NotificationConsumer notificationConsumer;

    @Test
    @DisplayName("consumeOrderEvent: correctly deserializes and saves notification")
    void consumeOrderEvent_success() {
        OrderEvent event = OrderEvent.builder()
                .userId(100L)
                .orderId(50L)
                .type("ORDER_PLACED")
                .message("Order #50 placed successfully")
                .build();

        Notification sampleNotification = new Notification(100L, "ORDER_PLACED", "Order #50 placed successfully");

        when(notificationService.sendNotification(100L, "ORDER_PLACED", "Order #50 placed successfully"))
                .thenReturn(sampleNotification);

        notificationConsumer.consumeOrderEvent(event);

        verify(notificationService).sendNotification(100L, "ORDER_PLACED", "Order #50 placed successfully");
    }

    @Test
    @DisplayName("consumeOrderEvent: gracefully handles exception on service failure")
    void consumeOrderEvent_handlesException() {
        OrderEvent event = OrderEvent.builder()
                .userId(100L)
                .orderId(50L)
                .type("ORDER_PLACED")
                .message("Order #50 placed successfully")
                .build();

        when(notificationService.sendNotification(anyLong(), anyString(), anyString()))
                .thenThrow(new RuntimeException("Database down"));

        // Should not throw exception upwards
        notificationConsumer.consumeOrderEvent(event);

        verify(notificationService).sendNotification(anyLong(), anyString(), anyString());
    }
}
