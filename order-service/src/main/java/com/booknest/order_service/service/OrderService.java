package com.booknest.order_service.service;

import com.booknest.order_service.entity.Address;
import com.booknest.order_service.entity.Order;

import java.util.List;

public interface OrderService {

    List<Order> getAllOrders();

    Order placeOrder(Order order);

    Order onlinePayment(Long orderId);

    Order changeStatus(Long orderId, String status);

    void deleteOrder(Long orderId);

    List<Order> getOrderByUserId(Long userId);

    Address storeAddress(Address address);

    Order getOrderById(Long orderId);
}