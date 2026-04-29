package com.booknest.wishlist_service.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddBookRequest {

    @NotNull(message = "Book ID is required")
    private Long bookId;

    @NotBlank(message = "Book title is required")
    private String bookTitle;

    @NotNull(message = "Book price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Book price must be greater than 0")
    private BigDecimal bookPrice;
}