package com.booknest.book_service.entity;

import jakarta.persistence.*;
import lombok.*;
import java.io.Serializable;
import java.time.LocalDate;

@Entity
@Table(name = "books")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Book implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long bookId;

    private String title;
    private String author;

    @Column(unique = true)
    private String isbn;

    private String genre;
    private String publisher;
    private Double price;
    private Integer stock;
    private Double rating;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String coverImageUrl;
    private LocalDate publishedDate;
}