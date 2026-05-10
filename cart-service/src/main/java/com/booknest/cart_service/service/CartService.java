package com.booknest.cart_service.service;

import com.booknest.cart_service.entity.Cart;
import com.booknest.cart_service.entity.CartItem;

import java.util.List;

public interface CartService {

    Cart getCartByUser(Long userId);

    Cart addItem(Long userId, CartItem item);

    Cart removeItem(Long userId, Long itemId);

    Cart updateQuantity(Long userId, Long itemId, Integer quantity);

    void clearCart(Long userId);

    Double cartTotal(Long userId);

    List<Cart> getAllCarts();
}