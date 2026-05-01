package com.booknest.order_service.service;

import com.booknest.order_service.entity.Address;
import com.booknest.order_service.entity.Book;
import com.booknest.order_service.entity.Order;
import com.booknest.order_service.repository.AddressRepository;
import com.booknest.order_service.exception.OrderNotFoundException;
import com.booknest.order_service.repository.BookRepository;
import com.booknest.order_service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import com.booknest.order_service.dto.OrderEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final BookRepository bookRepository;
    private final AddressRepository addressRepository;
    private final WebClient.Builder webClientBuilder;
    private final RabbitTemplate rabbitTemplate;

    @Override
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    @Override
    @CacheEvict(value = "ordersByUser", key = "#order.userId")
    public Order placeOrder(Order order) {
        order.setOrderDate(LocalDate.now());
        order.setOrderStatus("PLACED");

        // Save the book snapshot in our DB first
        if (order.getBook() != null && order.getBook().getProductId() != null) {
            Book existing = bookRepository.findByProductId(order.getBook().getProductId())
                    .orElse(null);
            if (existing == null) {
                existing = bookRepository.save(order.getBook());
            }
            order.setBook(existing);
        }

        Order saved = orderRepository.save(order);

        // Fire-and-forget: notify user via RabbitMQ event
        try {
            OrderEvent event = OrderEvent.builder()
                    .userId(saved.getUserId())
                    .orderId(saved.getOrderId())
                    .type("ORDER_PLACED")
                    .message("Your order #" + saved.getOrderId() + " has been placed successfully.")
                    .build();
            rabbitTemplate.convertAndSend("order.exchange", "order.notification", event);
        } catch (Exception e) {
            System.err.println("Notification publish failed: " + e.getMessage());
        }

        return saved;
    }

    @Override
    @Caching(
            put  = { @CachePut(value = "order", key = "#orderId") },
            evict = { @CacheEvict(value = "ordersByUser", allEntries = true) }
    )
    public Order onlinePayment(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderId));

        // Step 1: Get walletId from userId using GET /wallet/user/{userId}
        Map walletData = webClientBuilder.build()
                .get()
                .uri("lb://WALLET-SERVICE/wallet/user/" + order.getUserId())
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        Long walletId = Long.valueOf(walletData.get("walletId").toString());

        // Step 2: Deduct from wallet using PUT /wallet/{walletId}/pay
        try {
            webClientBuilder.build()
                    .put()
                    .uri("lb://WALLET-SERVICE/wallet/" + walletId + "/pay")
                    .bodyValue(Map.of(
                            "amount", order.getAmountPaid(),
                            "orderId", String.valueOf(order.getOrderId()),
                            "remarks", "Payment for Order #" + order.getOrderId()
                    ))
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
        } catch (Exception e) {
            throw new RuntimeException("Wallet payment failed: " + e.getMessage());
        }

        order.setModeOfPayment("ONLINE");
        order.setOrderStatus("PAID");
        return orderRepository.save(order);
    }

    @Override
    @Caching(
            put  = { @CachePut(value = "order", key = "#orderId") },
            evict = { @CacheEvict(value = "ordersByUser", allEntries = true) }
    )
    public Order changeStatus(Long orderId, String status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderId));

        order.setOrderStatus(status);

        // Refund if cancelled and paid online
        if ("CANCELLED".equals(status) && "ONLINE".equals(order.getModeOfPayment())) {
            try {
                Map walletData = webClientBuilder.build()
                        .get()
                        .uri("lb://WALLET-SERVICE/wallet/user/" + order.getUserId())
                        .retrieve()
                        .bodyToMono(Map.class)
                        .block();

                Long walletId = Long.valueOf(walletData.get("walletId").toString());

                webClientBuilder.build()
                        .put()
                        .uri("lb://WALLET-SERVICE/wallet/" + walletId + "/add-money")
                        .bodyValue(Map.of(
                                "amount", order.getAmountPaid(),
                                "remarks", "Refund for cancelled Order #" + orderId
                        ))
                        .retrieve()
                        .bodyToMono(String.class)
                        .block();
            } catch (Exception e) {
                System.err.println("Refund failed: " + e.getMessage());
            }
        }

        // Notify user of status change via RabbitMQ event
        try {
            OrderEvent event = OrderEvent.builder()
                    .userId(order.getUserId())
                    .orderId(orderId)
                    .type("ORDER_STATUS_UPDATE")
                    .message("Your order #" + orderId + " status updated to: " + status)
                    .build();
            rabbitTemplate.convertAndSend("order.exchange", "order.notification", event);
        } catch (Exception e) {
            System.err.println("Notification publish failed: " + e.getMessage());
        }

        return orderRepository.save(order);
    }

    @Override
    @Caching(evict = {
            @CacheEvict(value = "order", key = "#orderId"),
            @CacheEvict(value = "ordersByUser", allEntries = true)
    })
    public void deleteOrder(Long orderId) {
        orderRepository.deleteById(orderId);
    }

    @Override
    @Cacheable(value = "ordersByUser", key = "#userId")
    public List<Order> getOrderByUserId(Long userId) {
        return orderRepository.findByUserId(userId);
    }

    @Override
    public Address storeAddress(Address address) {
        return addressRepository.save(address);
    }

    @Override
    @Cacheable(value = "order", key = "#orderId")
    public Order getOrderById(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found: " + orderId));
    }
}