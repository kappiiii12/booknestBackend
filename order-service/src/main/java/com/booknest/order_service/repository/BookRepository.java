package com.booknest.order_service.repository;

import com.booknest.order_service.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

// BookRepository.java
@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
    Optional<Book> findByProductId(Long productId);
}