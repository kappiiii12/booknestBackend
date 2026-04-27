package com.booknest.wishlist_service.service;

import com.booknest.wishlist_service.dto.AddBookRequest;
import com.booknest.wishlist_service.dto.WishlistResponse;
import com.booknest.wishlist_service.entity.Wishlist;
import com.booknest.wishlist_service.entity.WishlistItem;
import com.booknest.wishlist_service.exception.BookAlreadyInWishlistException;
import com.booknest.wishlist_service.exception.BookNotFoundException;
import com.booknest.wishlist_service.exception.WishlistNotFoundException;
import com.booknest.wishlist_service.repository.WishlistItemRepository;
import com.booknest.wishlist_service.repository.WishlistRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("WishlistServiceImpl Unit Tests")
class WishlistServiceImplTest {

    @Mock private WishlistRepository wishlistRepository;
    @Mock private WishlistItemRepository wishlistItemRepository;
    @Mock private WebClient.Builder webClientBuilder;

    // WebClient fluent chain mocks
    @Mock private WebClient webClient;
    @Mock private WebClient.RequestBodyUriSpec requestBodyUriSpec;
    @Mock private WebClient.RequestBodySpec requestBodySpec;
    @Mock private WebClient.RequestHeadersSpec<?> requestHeadersSpec;
    @Mock private WebClient.ResponseSpec responseSpec;

    @InjectMocks
    private WishlistServiceImpl wishlistService;

    private Wishlist sampleWishlist;
    private WishlistItem sampleItem;

    @BeforeEach
    void setUp() {
        sampleItem = WishlistItem.builder()
                .itemId(1L).bookId(100L)
                .bookTitle("Clean Code")
                .bookPrice(new BigDecimal("45.99"))
                .build();

        sampleWishlist = new Wishlist();
        sampleWishlist.setWishlistId(1L);
        sampleWishlist.setUserId(10L);
        sampleWishlist.setCreatedAt(LocalDateTime.now());
        sampleWishlist.setItems(new ArrayList<>(List.of(sampleItem)));
        sampleItem.setWishlist(sampleWishlist);
    }

    // Helper: stub the POST cart WebClient chain
    @SuppressWarnings("unchecked")
    private void stubPostToCart() {
        when(webClientBuilder.build()).thenReturn(webClient);
        when(webClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri(anyString())).thenReturn(requestBodySpec);
        doReturn(requestHeadersSpec).when(requestBodySpec).bodyValue(any());
        doReturn(responseSpec).when(requestHeadersSpec).retrieve();
        when(responseSpec.bodyToMono(String.class)).thenReturn(Mono.just("OK"));
    }

    // ── Get Wishlist By User ───────────────────────────────────────────────────

    @Test
    @DisplayName("getWishlistByUser: returns existing wishlist")
    void getWishlistByUser_existingWishlist() {
        when(wishlistRepository.findByUserId(10L)).thenReturn(Optional.of(sampleWishlist));

        WishlistResponse result = wishlistService.getWishlistByUser(10L);

        assertThat(result.getUserId()).isEqualTo(10L);
        assertThat(result.getItems()).hasSize(1);
        assertThat(result.getItems().get(0).getBookTitle()).isEqualTo("Clean Code");
    }

    @Test
    @DisplayName("getWishlistByUser: creates and returns new wishlist when none exists")
    void getWishlistByUser_createsNew() {
        Wishlist newWishlist = new Wishlist();
        newWishlist.setWishlistId(2L);
        newWishlist.setUserId(20L);
        newWishlist.setCreatedAt(LocalDateTime.now());
        newWishlist.setItems(new ArrayList<>());

        when(wishlistRepository.findByUserId(20L)).thenReturn(Optional.empty());
        when(wishlistRepository.save(any(Wishlist.class))).thenReturn(newWishlist);

        WishlistResponse result = wishlistService.getWishlistByUser(20L);

        assertThat(result.getUserId()).isEqualTo(20L);
        assertThat(result.getItems()).isEmpty();
        verify(wishlistRepository).save(any(Wishlist.class));
    }

    // ── Add Book ──────────────────────────────────────────────────────────────

    @Test
    @DisplayName("addBook: adds new book to wishlist and returns updated response")
    void addBook_success() {
        AddBookRequest request = AddBookRequest.builder()
                .bookId(200L).bookTitle("Refactoring")
                .bookPrice(new BigDecimal("39.99")).build();

        Wishlist emptyWishlist = new Wishlist();
        emptyWishlist.setWishlistId(3L);
        emptyWishlist.setUserId(30L);
        emptyWishlist.setCreatedAt(LocalDateTime.now());
        emptyWishlist.setItems(new ArrayList<>());

        when(wishlistRepository.findByUserId(30L)).thenReturn(Optional.of(emptyWishlist));
        when(wishlistRepository.save(any(Wishlist.class))).thenAnswer(inv -> inv.getArgument(0));

        WishlistResponse result = wishlistService.addBook(30L, request);

        assertThat(result.getItems()).hasSize(1);
        assertThat(result.getItems().get(0).getBookTitle()).isEqualTo("Refactoring");
    }

    @Test
    @DisplayName("addBook: throws BookAlreadyInWishlistException when book already present")
    void addBook_alreadyExists_throws() {
        AddBookRequest request = AddBookRequest.builder()
                .bookId(100L).bookTitle("Clean Code")
                .bookPrice(new BigDecimal("45.99")).build();

        when(wishlistRepository.findByUserId(10L)).thenReturn(Optional.of(sampleWishlist));

        assertThatThrownBy(() -> wishlistService.addBook(10L, request))
                .isInstanceOf(BookAlreadyInWishlistException.class);
    }

    // ── Remove Book ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("removeBook: removes existing book from wishlist")
    void removeBook_success() {
        when(wishlistRepository.findByUserId(10L)).thenReturn(Optional.of(sampleWishlist));
        when(wishlistRepository.save(any(Wishlist.class))).thenAnswer(inv -> inv.getArgument(0));

        WishlistResponse result = wishlistService.removeBook(10L, 100L);

        assertThat(result.getItems()).isEmpty();
    }

    @Test
    @DisplayName("removeBook: throws WishlistNotFoundException when wishlist not found")
    void removeBook_wishlistNotFound_throws() {
        when(wishlistRepository.findByUserId(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> wishlistService.removeBook(99L, 100L))
                .isInstanceOf(WishlistNotFoundException.class);
    }

    @Test
    @DisplayName("removeBook: throws BookNotFoundException when book not in wishlist")
    void removeBook_bookNotFound_throws() {
        when(wishlistRepository.findByUserId(10L)).thenReturn(Optional.of(sampleWishlist));

        assertThatThrownBy(() -> wishlistService.removeBook(10L, 999L))
                .isInstanceOf(BookNotFoundException.class);
    }

    // ── Clear Wishlist ────────────────────────────────────────────────────────

    @Test
    @DisplayName("clearWishlist: clears all items from wishlist")
    void clearWishlist_success() {
        when(wishlistRepository.findByUserId(10L)).thenReturn(Optional.of(sampleWishlist));
        when(wishlistRepository.save(any(Wishlist.class))).thenAnswer(inv -> inv.getArgument(0));

        wishlistService.clearWishlist(10L);

        assertThat(sampleWishlist.getItems()).isEmpty();
        verify(wishlistRepository).save(sampleWishlist);
    }

    @Test
    @DisplayName("clearWishlist: throws WishlistNotFoundException when not found")
    void clearWishlist_notFound_throws() {
        when(wishlistRepository.findByUserId(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> wishlistService.clearWishlist(99L))
                .isInstanceOf(WishlistNotFoundException.class);
    }

    // ── Move To Cart ──────────────────────────────────────────────────────────

    @Test
    @DisplayName("moveToCart: moves book to cart and removes from wishlist")
    void moveToCart_success() {
        stubPostToCart();
        when(wishlistRepository.findByUserId(10L)).thenReturn(Optional.of(sampleWishlist));
        when(wishlistRepository.save(any(Wishlist.class))).thenAnswer(inv -> inv.getArgument(0));

        String result = wishlistService.moveToCart(10L, 100L);

        assertThat(result).contains("moved to cart");
        assertThat(sampleWishlist.getItems()).isEmpty();
    }

    @Test
    @DisplayName("moveToCart: throws WishlistNotFoundException when wishlist not found")
    void moveToCart_wishlistNotFound_throws() {
        when(wishlistRepository.findByUserId(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> wishlistService.moveToCart(99L, 100L))
                .isInstanceOf(WishlistNotFoundException.class);
    }

    @Test
    @DisplayName("moveToCart: throws BookNotFoundException when book not in wishlist")
    void moveToCart_bookNotFound_throws() {
        when(wishlistRepository.findByUserId(10L)).thenReturn(Optional.of(sampleWishlist));

        assertThatThrownBy(() -> wishlistService.moveToCart(10L, 999L))
                .isInstanceOf(BookNotFoundException.class);
    }

    // ── Get All Wishlists ──────────────────────────────────────────────────────

    @Test
    @DisplayName("getAllWishlists: returns list of all wishlists as responses")
    void getAllWishlists_returnsList() {
        when(wishlistRepository.findAll()).thenReturn(List.of(sampleWishlist));

        List<WishlistResponse> result = wishlistService.getAllWishlists();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getUserId()).isEqualTo(10L);
    }
}
