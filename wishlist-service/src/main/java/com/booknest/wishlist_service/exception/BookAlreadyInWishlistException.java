package com.booknest.wishlist_service.exception;

public class BookAlreadyInWishlistException extends RuntimeException {
    public BookAlreadyInWishlistException(Long bookId) {
        super("Book with id " + bookId + " is already in the wishlist.");
    }
}