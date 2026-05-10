package com.booknest.cart_service.service;

import com.booknest.cart_service.entity.Cart;
import com.booknest.cart_service.entity.CartItem;
import com.booknest.cart_service.repository.CartRepository;
import com.booknest.cart_service.exception.CartNotFoundException;
import lombok.AllArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;

    @Override
    @Cacheable(value = "cart", key = "#userId")
    public Cart getCartByUser(Long userId) {
        return cartRepository.findByUserId(userId)
                .orElseGet(() -> {
                    Cart newCart = Cart.builder()
                            .userId(userId)
                            .totalPrice(0.0)
                            .build();
                    return cartRepository.save(newCart);
                });
    }

    @Override
    @CachePut(value = "cart", key = "#userId")
    public Cart addItem(Long userId, CartItem item) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseGet(() -> {
                    Cart newCart = Cart.builder()
                            .userId(userId)
                            .totalPrice(0.0)
                            .build();
                    return cartRepository.save(newCart);
                });

        // Check if same book already in cart → increase quantity
        cart.getItems().stream()
                .filter(i -> i.getBookId().equals(item.getBookId()))
                .findFirst()
                .ifPresentOrElse(
                        existing -> existing.setQuantity(existing.getQuantity() + item.getQuantity()),
                        () -> {
                            item.setCart(cart);
                            cart.getItems().add(item);
                        }
                );

        recalculateTotal(cart);
        return cartRepository.save(cart);
    }

    @Override
    @CachePut(value = "cart", key = "#userId")
    public Cart removeItem(Long userId, Long itemId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new CartNotFoundException("Cart not found for user: " + userId));
        cart.getItems().removeIf(i -> i.getItemId().equals(itemId));
        recalculateTotal(cart);
        return cartRepository.save(cart);
    }

    @Override
    @CachePut(value = "cart", key = "#userId")
    public Cart updateQuantity(Long userId, Long itemId, Integer quantity) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new CartNotFoundException("Cart not found for user: " + userId));
        cart.getItems().stream()
                .filter(i -> i.getItemId().equals(itemId))
                .findFirst()
                .ifPresent(i -> {
                    if (quantity <= 0) {
                        cart.getItems().remove(i);
                    } else {
                        i.setQuantity(quantity);
                    }
                });
        recalculateTotal(cart);
        return cartRepository.save(cart);
    }

    @Override
    @Transactional
    @CacheEvict(value = "cart", key = "#userId")
    public void clearCart(Long userId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new CartNotFoundException("Cart not found for user: " + userId));
        cart.getItems().clear();
        cart.setTotalPrice(0.0);
        cartRepository.save(cart);
    }

    @Override
    @Cacheable(value = "cartTotal", key = "#userId")
    public Double cartTotal(Long userId) {
        Cart cart = getCartByUser(userId);
        return cart.getTotalPrice();
    }

    @Override
    public List<Cart> getAllCarts() {
        return cartRepository.findAll();
    }

    // ─── Helper ──────────────────────────────────────────────────────────────

    private void recalculateTotal(Cart cart) {
        double total = cart.getItems().stream()
                .mapToDouble(i -> i.getPrice() * i.getQuantity())
                .sum();
        cart.setTotalPrice(total);
    }
}