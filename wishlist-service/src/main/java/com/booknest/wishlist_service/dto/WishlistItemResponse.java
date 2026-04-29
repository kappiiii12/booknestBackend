package com.booknest.wishlist_service.dto;

import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WishlistItemResponse implements Serializable {

    private Long itemId;
    private Long bookId;
    private String bookTitle;
    private BigDecimal bookPrice;
}