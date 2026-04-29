package com.booknest.wishlist_service.service;

import com.booknest.wishlist_service.dto.AddBookRequest;
import com.booknest.wishlist_service.dto.WishlistResponse;

import java.util.List;

public interface WishlistService {

    WishlistResponse getWishlistByUser(Long userId);

    WishlistResponse addBook(Long userId, AddBookRequest request);

    WishlistResponse removeBook(Long userId, Long bookId);

    void clearWishlist(Long userId);

    String moveToCart(Long userId, Long bookId);

    List<WishlistResponse> getAllWishlists();
}