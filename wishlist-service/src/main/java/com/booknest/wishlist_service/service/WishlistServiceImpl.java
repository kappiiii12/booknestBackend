package com.booknest.wishlist_service.service;

import com.booknest.wishlist_service.dto.AddBookRequest;
import com.booknest.wishlist_service.dto.WishlistItemResponse;
import com.booknest.wishlist_service.dto.WishlistResponse;
import com.booknest.wishlist_service.entity.Wishlist;
import com.booknest.wishlist_service.entity.WishlistItem;
import com.booknest.wishlist_service.exception.BookAlreadyInWishlistException;
import com.booknest.wishlist_service.exception.BookNotFoundException;
import com.booknest.wishlist_service.exception.WishlistNotFoundException;
import com.booknest.wishlist_service.repository.WishlistItemRepository;
import com.booknest.wishlist_service.repository.WishlistRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import java.util.Map;
import org.springframework.web.reactive.function.client.WebClient;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class WishlistServiceImpl implements WishlistService {

    private final WishlistRepository wishlistRepository;
    private final WishlistItemRepository wishlistItemRepository;
    private final WebClient.Builder webClientBuilder;


    @Override
    @Cacheable(value = "wishlist", key = "#userId")
    public WishlistResponse getWishlistByUser(Long userId) {
        Wishlist wishlist = getOrCreateWishlist(userId);
        return mapToResponse(wishlist);
    }

    @Override
    @CachePut(value = "wishlist", key = "#userId")
    public WishlistResponse addBook(Long userId, AddBookRequest request) {
        Wishlist wishlist = getOrCreateWishlist(userId);

        boolean alreadyExists = wishlist.getItems().stream()
                .anyMatch(item -> item.getBookId().equals(request.getBookId()));

        if (alreadyExists) {
            throw new BookAlreadyInWishlistException(request.getBookId());
        }

        WishlistItem item = WishlistItem.builder()
                .bookId(request.getBookId())
                .bookTitle(request.getBookTitle())
                .bookPrice(request.getBookPrice())
                .wishlist(wishlist)
                .build();

        wishlist.getItems().add(item);
        Wishlist saved = wishlistRepository.save(wishlist);
        log.info("Book {} added to wishlist for user {}", request.getBookId(), userId);
        return mapToResponse(saved);
    }

    @Override
    @CachePut(value = "wishlist", key = "#userId")
    public WishlistResponse removeBook(Long userId, Long bookId) {
        Wishlist wishlist = wishlistRepository.findByUserId(userId)
                .orElseThrow(() -> new WishlistNotFoundException(userId));

        WishlistItem item = wishlist.getItems().stream()
                .filter(i -> i.getBookId().equals(bookId))
                .findFirst()
                .orElseThrow(() -> new BookNotFoundException(bookId));

        wishlist.getItems().remove(item);
        Wishlist saved = wishlistRepository.save(wishlist);
        log.info("Book {} removed from wishlist for user {}", bookId, userId);
        return mapToResponse(saved);
    }

    @Override
    @CacheEvict(value = "wishlist", key = "#userId")
    public void clearWishlist(Long userId) {
        Wishlist wishlist = wishlistRepository.findByUserId(userId)
                .orElseThrow(() -> new WishlistNotFoundException(userId));
        wishlist.getItems().clear();
        wishlistRepository.save(wishlist);
        log.info("Wishlist cleared for user {}", userId);
    }



    @Override
    @CacheEvict(value = "wishlist", key = "#userId")
    public String moveToCart(Long userId, Long bookId) {
        Wishlist wishlist = wishlistRepository.findByUserId(userId)
                .orElseThrow(() -> new WishlistNotFoundException(userId));

        WishlistItem item = wishlist.getItems().stream()
                .filter(i -> i.getBookId().equals(bookId))
                .findFirst()
                .orElseThrow(() -> new BookNotFoundException(bookId));

        // Call cart-service to add the book
        try {
            webClientBuilder.build()
                    .post()
                    .uri("lb://CART-SERVICE/cart/" + userId + "/add")
                    .bodyValue(Map.of(
                            "bookId", item.getBookId(),
                            "bookTitle", item.getBookTitle(),
                            "price", item.getBookPrice(),
                            "quantity", 1
                    ))
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
        } catch (Exception e) {
            throw new RuntimeException("Failed to add item to cart: " + e.getMessage());
        }

        wishlist.getItems().remove(item);
        wishlistRepository.save(wishlist);

        log.info("Book {} moved to cart for user {}", bookId, userId);
        return "Book '" + item.getBookTitle() + "' moved to cart successfully.";
    }

    @Override
    public List<WishlistResponse> getAllWishlists() {
        return wishlistRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ─── Helpers ───────────────────────────────────────────────────────────

    private Wishlist getOrCreateWishlist(Long userId) {
        return wishlistRepository.findByUserId(userId)
                .orElseGet(() -> {
                    log.info("Creating new wishlist for user {}", userId);
                    return wishlistRepository.save(
                            Wishlist.builder().userId(userId).build()
                    );
                });
    }

    private WishlistResponse mapToResponse(Wishlist wishlist) {
        List<WishlistItemResponse> itemResponses = wishlist.getItems().stream()
                .map(item -> WishlistItemResponse.builder()
                        .itemId(item.getItemId())
                        .bookId(item.getBookId())
                        .bookTitle(item.getBookTitle())
                        .bookPrice(item.getBookPrice())
                        .build())
                .collect(Collectors.toList());

        return WishlistResponse.builder()
                .wishlistId(wishlist.getWishlistId())
                .userId(wishlist.getUserId())
                .createdAt(wishlist.getCreatedAt())
                .items(itemResponses)
                .build();
    }
}