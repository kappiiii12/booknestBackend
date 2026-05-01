package com.booknest.order_service.resource;

import com.booknest.order_service.entity.Address;
import com.booknest.order_service.entity.Order;
import com.booknest.order_service.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Order placement, status management and delivery addresses")
public class OrderResource {

    private final OrderService orderService;

    @Operation(summary = "Get all orders", description = "Returns all orders across all users — ADMIN only")
    @ApiResponse(responseCode = "200", description = "All orders returned")
    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    @Operation(summary = "Get orders by user", description = "Returns the full order history for a specific user")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Order list returned"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Order>> getOrdersByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(orderService.getOrderByUserId(userId));
    }

    @Operation(summary = "Get order by ID", description = "Returns a single order by its orderId")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Order found"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    @GetMapping("/{orderId}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long orderId) {
        return ResponseEntity.ok(orderService.getOrderById(orderId));
    }

    @Operation(summary = "Place order (COD)", description = "Places a Cash on Delivery order. Status set to PLACED automatically")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Order placed successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid order data"),
            @ApiResponse(responseCode = "404", description = "Book not found")
    })
    @PostMapping("/place")
    public ResponseEntity<Order> placeOrder(@RequestBody Order order) {
        return ResponseEntity.ok(orderService.placeOrder(order));
    }

    @Operation(summary = "Online payment", description = "Marks an order as PAID via wallet. Call after wallet deduction succeeds")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Order marked as PAID"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    @PostMapping("/online/{orderId}")
    public ResponseEntity<Order> onlinePayment(@PathVariable Long orderId) {
        return ResponseEntity.ok(orderService.onlinePayment(orderId));
    }

    @Operation(summary = "Update order status", description = "Valid values: PLACED, CONFIRMED, DISPATCHED, DELIVERED, CANCELLED")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Status updated"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    @PutMapping("/{orderId}/status")
    public ResponseEntity<Order> changeStatus(
            @PathVariable Long orderId,
            @RequestParam String status) {
        return ResponseEntity.ok(orderService.changeStatus(orderId, status));
    }

    @Operation(summary = "Delete order", description = "Permanently deletes an order by orderId")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Order deleted"),
            @ApiResponse(responseCode = "404", description = "Order not found")
    })
    @DeleteMapping("/{orderId}")
    public ResponseEntity<String> deleteOrder(@PathVariable Long orderId) {
        orderService.deleteOrder(orderId);
        return ResponseEntity.ok("Order deleted successfully");
    }

    @Operation(summary = "Store delivery address", description = "Saves a delivery address linked to a customer")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Address saved"),
            @ApiResponse(responseCode = "400", description = "Invalid address data")
    })
    @PostMapping("/address")
    public ResponseEntity<Address> storeAddress(@RequestBody Address address) {
        return ResponseEntity.ok(orderService.storeAddress(address));
    }
}