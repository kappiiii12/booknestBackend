package com.booknest.book_service.resource;

import com.booknest.book_service.entity.Book;
import com.booknest.book_service.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/books")
@AllArgsConstructor
@Tag(name = "Books", description = "Book catalog, search, filtering and stock management")
public class BookResource {

    BookService service;

    @Operation(summary = "Add a new book", description = "Creates a new book listing in the catalog — ADMIN only")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Book added successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid book data")
    })
    @PostMapping("/addbook")
    public ResponseEntity<Book> addBook(@RequestBody Book book) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addBook(book));
    }

    @Operation(summary = "Get all books", description = "Returns the full book catalog")
    @ApiResponse(responseCode = "200", description = "Book list returned")
    @GetMapping
    public ResponseEntity<List<Book>> getAllBooks() {
        return ResponseEntity.ok(service.getAllBooks());
    }

    @Operation(summary = "Get book by ID", description = "Returns a single book by its bookId")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Book found"),
            @ApiResponse(responseCode = "404", description = "Book not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<Book> getBookById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getBookById(id));
    }

    @Operation(summary = "Search books by keyword", description = "Full-text search across title, author and description")
    @ApiResponse(responseCode = "200", description = "Matching books returned")
    @GetMapping("/search")
    public ResponseEntity<List<Book>> searchBooks(@RequestParam String keyword) {
        return ResponseEntity.ok(service.searchBooks(keyword));
    }

    @Operation(summary = "Filter books by genre", description = "Returns all books in the specified genre")
    @ApiResponse(responseCode = "200", description = "Books filtered by genre returned")
    @GetMapping("/genre")
    public ResponseEntity<List<Book>> getByGenre(@RequestParam String genre) {
        return ResponseEntity.ok(service.getByGenre(genre));
    }

    @Operation(summary = "Filter books by price range", description = "Returns books with price between min and max")
    @ApiResponse(responseCode = "200", description = "Books filtered by price returned")
    @GetMapping("/filter/price")
    public ResponseEntity<List<Book>> filterByPrice(
            @RequestParam Double min,
            @RequestParam Double max) {
        return ResponseEntity.ok(service.filterByPriceRange(min, max));
    }

    @Operation(summary = "Get books by author", description = "Returns all books by a given author name")
    @ApiResponse(responseCode = "200", description = "Books by author returned")
    @GetMapping("/author")
    public ResponseEntity<List<Book>> getByAuthor(@RequestParam String author) {
        return ResponseEntity.ok(service.getByAuthor(author));
    }

    @Operation(summary = "Get books by title", description = "Returns books matching the given title")
    @ApiResponse(responseCode = "200", description = "Books by title returned")
    @GetMapping("/title")
    public ResponseEntity<List<Book>> getByTitle(@RequestParam String title) {
        return ResponseEntity.ok(service.getByTitle(title));
    }

    @Operation(summary = "Get book by ISBN", description = "Returns a book matching the given ISBN")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Book found"),
            @ApiResponse(responseCode = "404", description = "Book not found")
    })
    @GetMapping("/isbn")
    public ResponseEntity<Book> getByIsbn(@RequestParam String isbn) {
        return ResponseEntity.ok(service.getByIsbn(isbn));
    }

    @Operation(summary = "Get featured books", description = "Returns curated list of featured books")
    @ApiResponse(responseCode = "200", description = "Featured books returned")
    @GetMapping("/featured")
    public ResponseEntity<List<Book>> getFeaturedBooks() {
        return ResponseEntity.ok(service.getFeaturedBooks());
    }

    @Operation(summary = "Update book details", description = "Updates book info such as price, description and cover — ADMIN only")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Book updated"),
            @ApiResponse(responseCode = "404", description = "Book not found")
    })
    @PutMapping("/{id}")
    public ResponseEntity<Book> updateBook(@PathVariable Long id, @RequestBody Book book) {
        return ResponseEntity.ok(service.updateBook(id, book));
    }

    @Operation(summary = "Update book stock", description = "Updates the stock count for a book — ADMIN only")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Stock updated"),
            @ApiResponse(responseCode = "404", description = "Book not found")
    })
    @PutMapping("/{id}/stock")
    public ResponseEntity<Book> updateStock(@PathVariable Long id, @RequestParam Integer quantity) {
        return ResponseEntity.ok(service.updateStock(id, quantity));
    }

    @Operation(summary = "Delete book", description = "Permanently removes a book from the catalog — ADMIN only")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Book deleted"),
            @ApiResponse(responseCode = "404", description = "Book not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        service.deleteBook(id);
        return ResponseEntity.noContent().build();
    }
}