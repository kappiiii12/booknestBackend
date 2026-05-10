package com.booknest.cart_service.resource;

import com.booknest.cart_service.entity.Cart;
import com.booknest.cart_service.entity.CartItem;
import com.booknest.cart_service.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/cart")
@AllArgsConstructor
@Tag(name = "Cart", description = "Shopping cart and cart item management")
public class CartResource {

    private final CartService cartService;

    @Operation(summary = "Get all carts", description = "Returns all carts across all users — ADMIN only")
    @ApiResponse(responseCode = "200", description = "All carts returned")
    @GetMapping
    public ResponseEntity<List<Cart>> getAllCarts() {
        return ResponseEntity.ok(cartService.getAllCarts());
    }

    @Operation(summary = "Get cart by user", description = "Returns the cart for a specific user")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cart returned"),
            @ApiResponse(responseCode = "404", description = "User not found")
    })
    @GetMapping("/{userId}")
    public ResponseEntity<Cart> getCartByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(cartService.getCartByUser(userId));
    }

    @Operation(summary = "Get cart total", description = "Returns the total price of all items in the user's cart")
    @ApiResponse(responseCode = "200", description = "Cart total returned")
    @GetMapping("/{userId}/total")
    public ResponseEntity<Double> getCartTotal(@PathVariable Long userId) {
        return ResponseEntity.ok(cartService.cartTotal(userId));
    }

    @Operation(summary = "Add item to cart", description = "Adds a book to the cart. Increments quantity if already present")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Item added, updated cart returned"),
            @ApiResponse(responseCode = "400", description = "Invalid item data")
    })
    @PostMapping("/{userId}/add")
    public ResponseEntity<Cart> addItem(@PathVariable Long userId, @RequestBody CartItem item) {
        return ResponseEntity.ok(cartService.addItem(userId, item));
    }

    @Operation(summary = "Update item quantity", description = "Sets a new quantity for a cart item")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Quantity updated, cart returned"),
            @ApiResponse(responseCode = "404", description = "Cart or item not found")
    })
    @PutMapping("/{userId}/update/{itemId}")
    public ResponseEntity<Cart> updateQuantity(
            @PathVariable Long userId,
            @PathVariable Long itemId,
            @RequestParam Integer quantity) {
        return ResponseEntity.ok(cartService.updateQuantity(userId, itemId, quantity));
    }

    @Operation(summary = "Remove item from cart", description = "Removes a single item from the cart by itemId")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Item removed, updated cart returned"),
            @ApiResponse(responseCode = "404", description = "Cart or item not found")
    })
    @DeleteMapping("/{userId}/remove/{itemId}")
    public ResponseEntity<Cart> removeItem(@PathVariable Long userId, @PathVariable Long itemId) {
        return ResponseEntity.ok(cartService.removeItem(userId, itemId));
    }

    @Operation(summary = "Clear cart", description = "Removes all items from the user's cart")
    @ApiResponse(responseCode = "204", description = "Cart cleared")
    @DeleteMapping("/{userId}/clear")
    public ResponseEntity<Void> clearCart(@PathVariable Long userId) {
        cartService.clearCart(userId);
        return ResponseEntity.noContent().build();
    }
}