package com.booknest.wishlist_service.repository;

import com.booknest.wishlist_service.entity.Wishlist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WishlistRepository extends JpaRepository<Wishlist, Long> {

    Optional<Wishlist> findByUserId(Long userId);

    boolean existsByUserId(Long userId);

    Optional<Wishlist> findByWishlistId(Long wishlistId);

    void deleteByUserId(Long userId);
}