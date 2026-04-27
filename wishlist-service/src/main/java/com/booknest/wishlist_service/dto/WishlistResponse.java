package com.booknest.wishlist_service.dto;

import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WishlistResponse implements Serializable {

    private Long wishlistId;
    private Long userId;
    private LocalDateTime createdAt;
    private List<WishlistItemResponse> items;
}