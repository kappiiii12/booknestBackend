package com.booknest.review_service.resource;

import com.booknest.review_service.entity.Review;
import com.booknest.review_service.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/reviews")
@Tag(name = "Reviews", description = "Book reviews, ratings and average score aggregation")
public class ReviewResource {

    @Autowired
    private ReviewService reviewService;

    @Operation(summary = "Add a review", description = "Submits a rating (1–5) and comment for a book")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Review added successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid data")
    })
    @PostMapping
    public ResponseEntity<Review> addReview(@RequestBody Review review) {
        return ResponseEntity.ok(reviewService.addReview(review));
    }

    @Operation(summary = "Get all reviews", description = "Returns all reviews across all books — ADMIN only")
    @ApiResponse(responseCode = "200", description = "All reviews returned")
    @GetMapping
    public ResponseEntity<List<Review>> getAllReviews() {
        return ResponseEntity.ok(reviewService.getAllReviews());
    }

    @Operation(summary = "Get review by ID", description = "Returns a single review by its reviewId")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Review found"),
            @ApiResponse(responseCode = "404", description = "Review not found")
    })
    @GetMapping("/{reviewId}")
    public ResponseEntity<Review> getReviewById(@PathVariable Long reviewId) {
        return ResponseEntity.ok(reviewService.getReviewById(reviewId));
    }

    @Operation(summary = "Get reviews for a book", description = "Returns all reviews submitted for a specific book")
    @ApiResponse(responseCode = "200", description = "Reviews for book returned")
    @GetMapping("/book/{bookId}")
    public ResponseEntity<List<Review>> getByBook(@PathVariable Long bookId) {
        return ResponseEntity.ok(reviewService.getByBook(bookId));
    }

    @Operation(summary = "Get reviews by user", description = "Returns all reviews submitted by a specific user")
    @ApiResponse(responseCode = "200", description = "Reviews by user returned")
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Review>> getByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(reviewService.getByUser(userId));
    }

    @Operation(summary = "Get average rating for a book", description = "Returns the average star rating (1.0–5.0) across all reviews for a book")
    @ApiResponse(responseCode = "200", description = "Average rating returned")
    @GetMapping("/book/{bookId}/avg-rating")
    public ResponseEntity<Double> getAvgRating(@PathVariable Long bookId) {
        return ResponseEntity.ok(reviewService.getAvgRating(bookId));
    }

    @Operation(summary = "Update a review", description = "Updates the rating and comment of an existing review")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Review updated"),
            @ApiResponse(responseCode = "404", description = "Review not found")
    })
    @PutMapping("/{reviewId}")
    public ResponseEntity<Review> updateReview(
            @PathVariable Long reviewId,
            @RequestBody Review review) {
        return ResponseEntity.ok(reviewService.updateReview(reviewId, review));
    }

    @Operation(summary = "Delete a review", description = "Permanently removes a review by reviewId")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Review deleted"),
            @ApiResponse(responseCode = "404", description = "Review not found")
    })
    @DeleteMapping("/{reviewId}")
    public ResponseEntity<String> deleteReview(@PathVariable Long reviewId) {
        reviewService.deleteReview(reviewId);
        return ResponseEntity.ok("Review deleted successfully.");
    }
}