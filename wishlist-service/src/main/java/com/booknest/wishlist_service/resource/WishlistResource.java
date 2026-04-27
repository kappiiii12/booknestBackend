package com.booknest.wishlist_service.resource;

import com.booknest.wishlist_service.dto.AddBookRequest;
import com.booknest.wishlist_service.dto.WishlistResponse;
import com.booknest.wishlist_service.service.WishlistService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/wishlist")
@RequiredArgsConstructor
@Tag(name = "Wishlist", description = "Customer wishlist management and cart transfer")
public class WishlistResource {

    private final WishlistService wishlistService;

    @Operation(summary = "Get all wishlists", description = "Returns all wishlists across all users — ADMIN only")
    @ApiResponse(responseCode = "200", description = "All wishlists returned")
    @GetMapping("/all")
    public ResponseEntity<List<WishlistResponse>> getAll() {
        return ResponseEntity.ok(wishlistService.getAllWishlists());
    }

    @Operation(summary = "Get wishlist by user", description = "Returns the wishlist for a specific user")
    @ApiResponse(responseCode = "200", description = "User wishlist returned")
    @GetMapping("/user/{userId}")
    public ResponseEntity<WishlistResponse> getWishlist(@PathVariable Long userId) {
        return ResponseEntity.ok(wishlistService.getWishlistByUser(userId));
    }

    @Operation(summary = "Add book to wishlist", description = "Adds a book to the user's wishlist")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Book added to wishlist"),
            @ApiResponse(responseCode = "409", description = "Book already in wishlist"),
            @ApiResponse(responseCode = "400", description = "Invalid request data")
    })
    @PostMapping("/user/{userId}/add")
    public ResponseEntity<WishlistResponse> addBook(
            @PathVariable Long userId,
            @Valid @RequestBody AddBookRequest request) {
        return ResponseEntity.ok(wishlistService.addBook(userId, request));
    }

    @Operation(summary = "Remove book from wishlist", description = "Removes a specific book from the user's wishlist")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Book removed, updated wishlist returned"),
            @ApiResponse(responseCode = "404", description = "Book not found in wishlist")
    })
    @DeleteMapping("/user/{userId}/remove/{bookId}")
    public ResponseEntity<WishlistResponse> removeBook(
            @PathVariable Long userId,
            @PathVariable Long bookId) {
        return ResponseEntity.ok(wishlistService.removeBook(userId, bookId));
    }

    @Operation(summary = "Clear wishlist", description = "Removes all books from the user's wishlist")
    @ApiResponse(responseCode = "204", description = "Wishlist cleared")
    @DeleteMapping("/user/{userId}/clear")
    public ResponseEntity<Void> clearWishlist(@PathVariable Long userId) {
        wishlistService.clearWishlist(userId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Move book to cart", description = "Transfers a book from the wishlist to the shopping cart")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Book moved to cart successfully"),
            @ApiResponse(responseCode = "404", description = "Book not found in wishlist")
    })
    @PutMapping("/user/{userId}/move-to-cart/{bookId}")
    public ResponseEntity<String> moveToCart(
            @PathVariable Long userId,
            @PathVariable Long bookId) {
        return ResponseEntity.ok(wishlistService.moveToCart(userId, bookId));
    }
}