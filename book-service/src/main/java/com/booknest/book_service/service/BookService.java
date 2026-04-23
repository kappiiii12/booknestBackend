package com.booknest.book_service.service;

import com.booknest.book_service.entity.Book;

import java.util.List;

public interface BookService {

    // CRUD
    Book addBook(Book book);
    List<Book> getAllBooks();
    Book getBookById(Long bookId);
    Book updateBook(Long bookId, Book book);
    void deleteBook(Long bookId);

    // Search & Filter
    List<Book> searchBooks(String keyword);
    List<Book> getByGenre(String genre);
    List<Book> filterByPriceRange(Double minPrice, Double maxPrice);
    List<Book> getByAuthor(String author);
    List<Book> getByTitle(String title);
    Book getByIsbn(String isbn);

    // Stock
    Book updateStock(Long bookId, Integer quantity);

    // Featured
    List<Book> getFeaturedBooks();
}