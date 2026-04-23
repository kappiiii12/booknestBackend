package com.booknest.book_service.service;

import com.booknest.book_service.entity.Book;
import com.booknest.book_service.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("BookServiceImpl Unit Tests")
class BookServiceImplTest {

    @Mock private BookRepository bookRepository;
    @InjectMocks private BookServiceImpl bookService;

    private Book sampleBook;

    @BeforeEach
    void setUp() {
        sampleBook = Book.builder()
                .bookId(1L).title("Clean Code").author("Robert C. Martin")
                .isbn("978-0132350884").genre("Programming").publisher("Prentice Hall")
                .price(45.99).stock(100).rating(4.8)
                .description("A handbook of agile software craftsmanship")
                .coverImageUrl("https://example.com/cover.jpg")
                .publishedDate(LocalDate.of(2008, 8, 1))
                .build();
    }

    @Test
    @DisplayName("addBook: saves and returns the book")
    void addBook_success() {
        when(bookRepository.save(sampleBook)).thenReturn(sampleBook);
        Book result = bookService.addBook(sampleBook);
        assertThat(result.getTitle()).isEqualTo("Clean Code");
        verify(bookRepository).save(sampleBook);
    }

    @Test
    @DisplayName("getAllBooks: returns list of all books")
    void getAllBooks_returnsList() {
        when(bookRepository.findAll()).thenReturn(List.of(sampleBook));
        assertThat(bookService.getAllBooks()).hasSize(1);
    }

    @Test
    @DisplayName("getBookById: returns book when found")
    void getBookById_found() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(sampleBook));
        assertThat(bookService.getBookById(1L).getBookId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("getBookById: throws RuntimeException when not found")
    void getBookById_notFound_throws() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> bookService.getBookById(99L))
                .isInstanceOf(RuntimeException.class).hasMessageContaining("99");
    }

    @Test
    @DisplayName("updateBook: updates all fields and saves")
    void updateBook_success() {
        Book updated = Book.builder()
                .title("Updated Title").author("New Author").isbn("111").genre("Fiction")
                .publisher("Pub").price(29.99).stock(50).rating(3.5)
                .description("New desc").coverImageUrl("url2")
                .publishedDate(LocalDate.of(2022, 1, 1)).build();

        when(bookRepository.findById(1L)).thenReturn(Optional.of(sampleBook));
        when(bookRepository.save(any(Book.class))).thenAnswer(inv -> inv.getArgument(0));

        Book result = bookService.updateBook(1L, updated);
        assertThat(result.getTitle()).isEqualTo("Updated Title");
        assertThat(result.getPrice()).isEqualTo(29.99);
    }

    @Test
    @DisplayName("deleteBook: finds and deletes book")
    void deleteBook_success() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(sampleBook));
        bookService.deleteBook(1L);
        verify(bookRepository).delete(sampleBook);
    }

    @Test
    @DisplayName("deleteBook: throws RuntimeException when not found")
    void deleteBook_notFound_throws() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> bookService.deleteBook(99L))
                .isInstanceOf(RuntimeException.class).hasMessageContaining("99");
    }

    @Test
    @DisplayName("searchBooks: returns matching books")
    void searchBooks_returnsList() {
        when(bookRepository.searchByKeyword("Clean")).thenReturn(List.of(sampleBook));
        assertThat(bookService.searchBooks("Clean")).hasSize(1);
    }

    @Test
    @DisplayName("getByGenre: returns books by genre")
    void getByGenre_returnsList() {
        when(bookRepository.findByGenreIgnoreCase("Programming")).thenReturn(List.of(sampleBook));
        assertThat(bookService.getByGenre("Programming")).hasSize(1);
    }

    @Test
    @DisplayName("filterByPriceRange: returns books within range")
    void filterByPriceRange_returnsList() {
        when(bookRepository.findByPriceBetween(10.0, 100.0)).thenReturn(List.of(sampleBook));
        assertThat(bookService.filterByPriceRange(10.0, 100.0)).hasSize(1);
    }

    @Test
    @DisplayName("getByAuthor: returns books matching author")
    void getByAuthor_returnsList() {
        when(bookRepository.findByAuthorContainingIgnoreCase("Martin")).thenReturn(List.of(sampleBook));
        assertThat(bookService.getByAuthor("Martin")).hasSize(1);
    }

    @Test
    @DisplayName("getByTitle: returns books matching title")
    void getByTitle_returnsList() {
        when(bookRepository.findByTitleContainingIgnoreCase("Clean")).thenReturn(List.of(sampleBook));
        assertThat(bookService.getByTitle("Clean")).hasSize(1);
    }

    @Test
    @DisplayName("getByIsbn: returns book when ISBN found")
    void getByIsbn_found() {
        when(bookRepository.findByIsbn("978-0132350884")).thenReturn(List.of(sampleBook));
        assertThat(bookService.getByIsbn("978-0132350884").getIsbn()).isEqualTo("978-0132350884");
    }

    @Test
    @DisplayName("getByIsbn: throws RuntimeException when ISBN not found")
    void getByIsbn_notFound_throws() {
        when(bookRepository.findByIsbn("000")).thenReturn(List.of());
        assertThatThrownBy(() -> bookService.getByIsbn("000"))
                .isInstanceOf(RuntimeException.class).hasMessageContaining("000");
    }

    @Test
    @DisplayName("updateStock: sets stock quantity and saves")
    void updateStock_success() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(sampleBook));
        when(bookRepository.save(any(Book.class))).thenAnswer(inv -> inv.getArgument(0));
        Book result = bookService.updateStock(1L, 200);
        assertThat(result.getStock()).isEqualTo(200);
    }

    @Test
    @DisplayName("getFeaturedBooks: returns books sorted by rating descending")
    void getFeaturedBooks_returnsTop10ByRating() {
        List<Book> books = List.of(
                Book.builder().bookId(1L).title("Book A").rating(4.5).build(),
                Book.builder().bookId(2L).title("Book B").rating(4.8).build(),
                Book.builder().bookId(3L).title("Book C").rating(3.9).build()
        );
        when(bookRepository.findAll()).thenReturn(books);
        List<Book> featured = bookService.getFeaturedBooks();
        assertThat(featured.get(0).getTitle()).isEqualTo("Book B");
        assertThat(featured.get(1).getTitle()).isEqualTo("Book A");
    }

    @Test
    @DisplayName("getFeaturedBooks: excludes books with null rating")
    void getFeaturedBooks_excludesBooksWithNullRating() {
        List<Book> books = List.of(
                Book.builder().bookId(1L).title("Rated Book").rating(4.5).build(),
                Book.builder().bookId(2L).title("Unrated Book").rating(null).build()
        );
        when(bookRepository.findAll()).thenReturn(books);
        assertThat(bookService.getFeaturedBooks()).hasSize(1);
        assertThat(bookService.getFeaturedBooks().get(0).getTitle()).isEqualTo("Rated Book");
    }
}
