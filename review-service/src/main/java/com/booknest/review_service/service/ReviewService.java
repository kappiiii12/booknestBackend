package com.booknest.review_service.service;

import com.booknest.review_service.entity.Review;

import java.util.List;

public interface ReviewService {

    Review addReview(Review review);

    List<Review> getByBook(Long bookId);

    List<Review> getByUser(Long userId);

    Review updateReview(Long reviewId, Review review);

    void deleteReview(Long reviewId);

    Double getAvgRating(Long bookId);

    List<Review> getAllReviews();

    Review getReviewById(Long reviewId);
}