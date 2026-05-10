package com.booknest.wishlist_service.exception;

public class BookNotFoundException extends RuntimeException {
    public BookNotFoundException(Long bookId) {
        super("Book not found in wishlist with id: " + bookId);
    }
}