package com.booknest.order_service.service;

import com.booknest.order_service.entity.Address;
import com.booknest.order_service.entity.Book;
import com.booknest.order_service.entity.Order;
import com.booknest.order_service.repository.AddressRepository;
import com.booknest.order_service.repository.BookRepository;
import com.booknest.order_service.repository.OrderRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import com.booknest.order_service.dto.OrderEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("OrderServiceImpl Unit Tests")
class OrderServiceImplTest {

    @Mock private OrderRepository orderRepository;
    @Mock private BookRepository bookRepository;
    @Mock private AddressRepository addressRepository;
    @Mock private WebClient.Builder webClientBuilder;
    @Mock private RabbitTemplate rabbitTemplate;

    // WebClient fluent chain mocks (unused for notifications but kept for Wallet payments)
    @Mock private WebClient webClient;
    @Mock private WebClient.RequestBodyUriSpec requestBodyUriSpec;
    @Mock private WebClient.RequestBodySpec requestBodySpec;
    @Mock private WebClient.RequestHeadersUriSpec<?> requestHeadersUriSpec;
    @Mock private WebClient.RequestHeadersSpec<?> requestHeadersSpec;
    @Mock private WebClient.ResponseSpec responseSpec;

    @InjectMocks
    private OrderServiceImpl orderService;

    private Order sampleOrder;
    private Book sampleBook;

    @BeforeEach
    void setUp() {
        sampleBook = Book.builder().productId(1L).productName("Clean Code").build();

        sampleOrder = Order.builder()
                .orderId(1L).userId(10L)
                .orderDate(LocalDate.now())
                .amountPaid(45.99)
                .modeOfPayment("COD")
                .orderStatus("PLACED")
                .quantity(1)
                .book(sampleBook)
                .build();
    }

    // ── Get All Orders ────────────────────────────────────────────────────────

    @Test
    @DisplayName("getAllOrders: returns list of all orders")
    void getAllOrders_returnsList() {
        when(orderRepository.findAll()).thenReturn(List.of(sampleOrder));

        List<Order> result = orderService.getAllOrders();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getOrderId()).isEqualTo(1L);
    }

    // ── Place Order ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("placeOrder: saves order with PLACED status and book snapshot (new book)")
    void placeOrder_newBookSnapshot() {
        when(bookRepository.findByProductId(1L)).thenReturn(Optional.empty());
        when(bookRepository.save(any(Book.class))).thenReturn(sampleBook);
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> {
            Order o = inv.getArgument(0);
            o.setOrderId(1L);
            return o;
        });

        Order result = orderService.placeOrder(sampleOrder);

        assertThat(result.getOrderStatus()).isEqualTo("PLACED");
        assertThat(result.getOrderDate()).isNotNull();
        verify(bookRepository).save(any(Book.class));
        verify(orderRepository).save(sampleOrder);
        verify(rabbitTemplate).convertAndSend(eq("order.exchange"), eq("order.notification"), any(OrderEvent.class));
    }

    @Test
    @DisplayName("placeOrder: reuses existing book snapshot when already saved")
    void placeOrder_existingBookSnapshot() {
        when(bookRepository.findByProductId(1L)).thenReturn(Optional.of(sampleBook));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> {
            Order o = inv.getArgument(0);
            o.setOrderId(1L);
            return o;
        });

        Order result = orderService.placeOrder(sampleOrder);

        assertThat(result.getBook().getProductId()).isEqualTo(1L);
        verify(bookRepository, never()).save(any(Book.class));
        verify(rabbitTemplate).convertAndSend(eq("order.exchange"), eq("order.notification"), any(OrderEvent.class));
    }

    // ── Change Status ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("changeStatus: updates order status and saves")
    void changeStatus_updatesStatus() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(sampleOrder));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Order result = orderService.changeStatus(1L, "SHIPPED");

        assertThat(result.getOrderStatus()).isEqualTo("SHIPPED");
        verify(orderRepository).save(sampleOrder);
        verify(rabbitTemplate).convertAndSend(eq("order.exchange"), eq("order.notification"), any(OrderEvent.class));
    }

    @Test
    @DisplayName("changeStatus: throws RuntimeException when order not found")
    void changeStatus_notFound_throws() {
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.changeStatus(99L, "SHIPPED"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("99");
    }

    // ── Delete Order ──────────────────────────────────────────────────────────

    @Test
    @DisplayName("deleteOrder: deletes order by ID")
    void deleteOrder_success() {
        orderService.deleteOrder(1L);
        verify(orderRepository).deleteById(1L);
    }

    // ── Get Orders By User ────────────────────────────────────────────────────

    @Test
    @DisplayName("getOrderByUserId: returns orders for user")
    void getOrderByUserId_returnsList() {
        when(orderRepository.findByUserId(10L)).thenReturn(List.of(sampleOrder));

        List<Order> result = orderService.getOrderByUserId(10L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getUserId()).isEqualTo(10L);
    }

    // ── Get Order By Id ───────────────────────────────────────────────────────

    @Test
    @DisplayName("getOrderById: returns order when found")
    void getOrderById_found() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(sampleOrder));

        Order result = orderService.getOrderById(1L);

        assertThat(result.getOrderId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("getOrderById: throws RuntimeException when not found")
    void getOrderById_notFound_throws() {
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.getOrderById(99L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("99");
    }

    // ── Store Address ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("storeAddress: saves and returns address")
    void storeAddress_success() {
        Address address = new Address();
        when(addressRepository.save(address)).thenReturn(address);

        Address result = orderService.storeAddress(address);

        assertThat(result).isNotNull();
        verify(addressRepository).save(address);
    }
}
