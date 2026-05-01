package com.booknest.cart_service.service;

import com.booknest.cart_service.entity.Cart;
import com.booknest.cart_service.entity.CartItem;
import com.booknest.cart_service.repository.CartRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CartServiceImpl Unit Tests")
class CartServiceImplTest {

    @Mock private CartRepository cartRepository;
    @InjectMocks private CartServiceImpl cartService;

    private Cart sampleCart;
    private CartItem sampleItem;

    @BeforeEach
    void setUp() {
        sampleItem = CartItem.builder()
                .itemId(10L).bookId(100L).bookTitle("Clean Code")
                .price(45.99).quantity(2).build();

        List<CartItem> items = new ArrayList<>();
        items.add(sampleItem);

        sampleCart = Cart.builder()
                .cartId(1L).userId(1L).totalPrice(91.98)
                .items(items)
                .build();
        sampleItem.setCart(sampleCart);
    }

    // ── Get Cart By User ──────────────────────────────────────────────────────

    @Test
    @DisplayName("getCartByUser: returns existing cart")
    void getCartByUser_existingCart() {
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(sampleCart));

        Cart result = cartService.getCartByUser(1L);

        assertThat(result.getUserId()).isEqualTo(1L);
        assertThat(result.getItems()).hasSize(1);
    }

    @Test
    @DisplayName("getCartByUser: creates and returns new cart when none exists")
    void getCartByUser_createsNewCart() {
        Cart newCart = Cart.builder().cartId(2L).userId(2L).totalPrice(0.0).build();
        when(cartRepository.findByUserId(2L)).thenReturn(Optional.empty());
        when(cartRepository.save(any(Cart.class))).thenReturn(newCart);

        Cart result = cartService.getCartByUser(2L);

        assertThat(result.getUserId()).isEqualTo(2L);
        assertThat(result.getTotalPrice()).isEqualTo(0.0);
        verify(cartRepository).save(any(Cart.class));
    }

    // ── Add Item ──────────────────────────────────────────────────────────────

    @Test
    @DisplayName("addItem: adds new item to cart when book not already present")
    void addItem_newItem_addsToCart() {
        Cart emptyCart = Cart.builder().cartId(3L).userId(3L).totalPrice(0.0)
                .items(new ArrayList<>()).build();
        CartItem newItem = CartItem.builder().bookId(200L).bookTitle("Refactoring")
                .price(39.99).quantity(1).build();

        when(cartRepository.findByUserId(3L)).thenReturn(Optional.of(emptyCart));
        when(cartRepository.save(any(Cart.class))).thenAnswer(inv -> inv.getArgument(0));

        Cart result = cartService.addItem(3L, newItem);

        assertThat(result.getItems()).hasSize(1);
        assertThat(result.getTotalPrice()).isEqualTo(39.99);
    }

    @Test
    @DisplayName("addItem: increases quantity when same bookId already in cart")
    void addItem_existingBookId_increasesQuantity() {
        CartItem duplicateItem = CartItem.builder()
                .bookId(100L).bookTitle("Clean Code").price(45.99).quantity(3).build();

        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(sampleCart));
        when(cartRepository.save(any(Cart.class))).thenAnswer(inv -> inv.getArgument(0));

        Cart result = cartService.addItem(1L, duplicateItem);

        assertThat(sampleItem.getQuantity()).isEqualTo(5); // 2 + 3
    }

    @Test
    @DisplayName("addItem: creates new cart if none exists")
    void addItem_createsCartIfNotExists() {
        Cart newCart = Cart.builder().cartId(5L).userId(5L).totalPrice(0.0)
                .items(new ArrayList<>()).build();
        CartItem item = CartItem.builder().bookId(300L).bookTitle("Book").price(20.0).quantity(1).build();

        when(cartRepository.findByUserId(5L)).thenReturn(Optional.empty());
        when(cartRepository.save(any(Cart.class))).thenReturn(newCart);

        cartService.addItem(5L, item);

        verify(cartRepository, atLeastOnce()).save(any(Cart.class));
    }

    // ── Remove Item ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("removeItem: removes item and recalculates total")
    void removeItem_success() {
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(sampleCart));
        when(cartRepository.save(any(Cart.class))).thenAnswer(inv -> inv.getArgument(0));

        Cart result = cartService.removeItem(1L, 10L);

        assertThat(result.getItems()).isEmpty();
        assertThat(result.getTotalPrice()).isEqualTo(0.0);
    }

    @Test
    @DisplayName("removeItem: throws RuntimeException when cart not found")
    void removeItem_cartNotFound_throws() {
        when(cartRepository.findByUserId(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cartService.removeItem(99L, 10L))
                .isInstanceOf(RuntimeException.class).hasMessageContaining("99");
    }

    // ── Update Quantity ───────────────────────────────────────────────────────

    @Test
    @DisplayName("updateQuantity: updates item quantity and recalculates total")
    void updateQuantity_success() {
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(sampleCart));
        when(cartRepository.save(any(Cart.class))).thenAnswer(inv -> inv.getArgument(0));

        Cart result = cartService.updateQuantity(1L, 10L, 5);

        assertThat(sampleItem.getQuantity()).isEqualTo(5);
        assertThat(result.getTotalPrice()).isEqualTo(45.99 * 5);
    }

    @Test
    @DisplayName("updateQuantity: removes item when quantity is zero or negative")
    void updateQuantity_zeroOrNeg_removesItem() {
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(sampleCart));
        when(cartRepository.save(any(Cart.class))).thenAnswer(inv -> inv.getArgument(0));

        Cart result = cartService.updateQuantity(1L, 10L, 0);

        assertThat(result.getItems()).isEmpty();
    }

    // ── Clear Cart ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("clearCart: clears all items and sets total to 0")
    void clearCart_success() {
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(sampleCart));
        when(cartRepository.save(any(Cart.class))).thenAnswer(inv -> inv.getArgument(0));

        cartService.clearCart(1L);

        assertThat(sampleCart.getItems()).isEmpty();
        assertThat(sampleCart.getTotalPrice()).isEqualTo(0.0);
    }

    @Test
    @DisplayName("clearCart: throws RuntimeException when cart not found")
    void clearCart_notFound_throws() {
        when(cartRepository.findByUserId(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cartService.clearCart(99L))
                .isInstanceOf(RuntimeException.class).hasMessageContaining("99");
    }

    // ── Cart Total ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("cartTotal: returns total price from cart")
    void cartTotal_returnsTotal() {
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(sampleCart));

        Double total = cartService.cartTotal(1L);

        assertThat(total).isEqualTo(sampleCart.getTotalPrice());
    }

    // ── Get All Carts ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("getAllCarts: returns list of all carts")
    void getAllCarts_returnsList() {
        when(cartRepository.findAll()).thenReturn(List.of(sampleCart));

        List<Cart> carts = cartService.getAllCarts();

        assertThat(carts).hasSize(1);
    }
}
