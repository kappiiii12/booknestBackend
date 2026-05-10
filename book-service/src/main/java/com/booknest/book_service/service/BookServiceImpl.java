package com.booknest.book_service.service;

import com.booknest.book_service.entity.Book;
import com.booknest.book_service.repository.BookRepository;
import com.booknest.book_service.exception.BookNotFoundException;
import lombok.AllArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
@AllArgsConstructor
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;

    @Override
    @Caching(evict = {
            @CacheEvict(value = "books", allEntries = true),
            @CacheEvict(value = "featuredBooks", allEntries = true)
    })
    public Book addBook(Book book) {
        return bookRepository.save(book);
    }

    @Override
    @Cacheable(value = "books", key = "'all'")
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    @Override
    @Cacheable(value = "book", key = "#bookId")
    public Book getBookById(Long bookId) {
        return bookRepository.findById(bookId)
                .orElseThrow(() -> new BookNotFoundException("Book not found with id: " + bookId));
    }

    @Override
    @Caching(
            put  = { @CachePut(value = "book", key = "#bookId") },
            evict = {
                    @CacheEvict(value = "books", allEntries = true),
                    @CacheEvict(value = "featuredBooks", allEntries = true)
            }
    )
    public Book updateBook(Long bookId, Book updatedBook) {
        Book existing = getBookById(bookId);
        existing.setTitle(updatedBook.getTitle());
        existing.setAuthor(updatedBook.getAuthor());
        existing.setIsbn(updatedBook.getIsbn());
        existing.setGenre(updatedBook.getGenre());
        existing.setPublisher(updatedBook.getPublisher());
        existing.setPrice(updatedBook.getPrice());
        existing.setStock(updatedBook.getStock());
        existing.setRating(updatedBook.getRating());
        existing.setDescription(updatedBook.getDescription());
        existing.setCoverImageUrl(updatedBook.getCoverImageUrl());
        existing.setPublishedDate(updatedBook.getPublishedDate());
        return bookRepository.save(existing);
    }

    @Override
    @Caching(evict = {
            @CacheEvict(value = "book", key = "#bookId"),
            @CacheEvict(value = "books", allEntries = true),
            @CacheEvict(value = "featuredBooks", allEntries = true)
    })
    public void deleteBook(Long bookId) {
        Book existing = getBookById(bookId);
        bookRepository.delete(existing);
    }

    @Override
    @Cacheable(value = "bookSearch", key = "#keyword")
    public List<Book> searchBooks(String keyword) {
        return bookRepository.searchByKeyword(keyword);
    }

    @Override
    @Cacheable(value = "booksByGenre", key = "#genre")
    public List<Book> getByGenre(String genre) {
        return bookRepository.findByGenreIgnoreCase(genre);
    }

    @Override
    @Cacheable(value = "booksByPrice", key = "#minPrice + '-' + #maxPrice")
    public List<Book> filterByPriceRange(Double minPrice, Double maxPrice) {
        return bookRepository.findByPriceBetween(minPrice, maxPrice);
    }

    @Override
    @Cacheable(value = "booksByAuthor", key = "#author")
    public List<Book> getByAuthor(String author) {
        return bookRepository.findByAuthorContainingIgnoreCase(author);
    }

    @Override
    @Cacheable(value = "booksByTitle", key = "#title")
    public List<Book> getByTitle(String title) {
        return bookRepository.findByTitleContainingIgnoreCase(title);
    }

    @Override
    @Cacheable(value = "bookByIsbn", key = "#isbn")
    public Book getByIsbn(String isbn) {
        return bookRepository.findByIsbn(isbn)
                .stream()
                .findFirst()
                .orElseThrow(() -> new BookNotFoundException("Book not found with ISBN: " + isbn));
    }

    @Override
    @Caching(
            put  = { @CachePut(value = "book", key = "#bookId") },
            evict = {
                    @CacheEvict(value = "books", allEntries = true),
                    @CacheEvict(value = "featuredBooks", allEntries = true)
            }
    )
    public Book updateStock(Long bookId, Integer quantity) {
        Book book = getBookById(bookId);
        book.setStock(quantity);
        return bookRepository.save(book);
    }

    @Override
    @Cacheable(value = "featuredBooks", key = "'top10'")
    public List<Book> getFeaturedBooks() {
        // Returns top 10 books sorted by rating descending
        return bookRepository.findAll()
                .stream()
                .filter(b -> b.getRating() != null)
                .sorted(Comparator.comparingDouble(Book::getRating).reversed())
                .limit(10)
                .toList();
    }
}