package com.booknest.review_service.service;

import com.booknest.review_service.entity.Review;
import com.booknest.review_service.exception.ResourceNotFoundException;
import com.booknest.review_service.repository.ReviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class ReviewServiceImpl implements ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;


    @Autowired
    private WebClient.Builder webClientBuilder;


    @Override
    public Review addReview(Review review) {
        if (review.getRating() < 1 || review.getRating() > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }

        // Verify the user has actually purchased this book
        try {
            List orders = webClientBuilder.build()
                    .get()
                    .uri("lb://ORDER-SERVICE/orders/user/" + review.getUserId())
                    .retrieve()
                    .bodyToMono(List.class)
                    .block();

            boolean hasPurchased = orders != null && !orders.isEmpty();
            review.setVerified(hasPurchased);
        } catch (Exception e) {
            // If order-service is down, allow review but mark unverified
            review.setVerified(false);
        }

        review.setReviewDate(LocalDateTime.now());
        return reviewRepository.save(review);
    }

    @Override
    public List<Review> getByBook(Long bookId) {
        return reviewRepository.findByBookId(bookId);
    }

    @Override
    public List<Review> getByUser(Long userId) {
        return reviewRepository.findByUserId(userId);
    }

    @Override
    public Review updateReview(Long reviewId, Review updatedReview) {
        Review existing = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Review not found with id: " + reviewId));

        if (updatedReview.getRating() < 1 || updatedReview.getRating() > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }

        existing.setRating(updatedReview.getRating());
        existing.setComment(updatedReview.getComment());
        existing.setVerified(updatedReview.isVerified());
        existing.setReviewDate(LocalDateTime.now());

        return reviewRepository.save(existing);
    }

    @Override
    @Transactional
    public void deleteReview(Long reviewId) {
        reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Review not found with id: " + reviewId));
        reviewRepository.deleteByReviewId(reviewId);
    }

    @Override
    public Double getAvgRating(Long bookId) {
        Double avg = reviewRepository.avgRatingByBookId(bookId);
        return avg != null ? avg : 0.0;
    }

    @Override
    public List<Review> getAllReviews() {
        return reviewRepository.findAll();
    }

    @Override
    public Review getReviewById(Long reviewId) {
        return reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Review not found with id: " + reviewId));
    }
}