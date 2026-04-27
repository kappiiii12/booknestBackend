package com.booknest.wishlist_service.repository;

import com.booknest.wishlist_service.entity.WishlistItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WishlistItemRepository extends JpaRepository<WishlistItem, Long> {

    Optional<WishlistItem> findByWishlist_WishlistIdAndBookId(Long wishlistId, Long bookId);

    void deleteByWishlist_WishlistIdAndBookId(Long wishlistId, Long bookId);
}