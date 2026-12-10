
package com.bookhaven.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.bookhaven.model.Book;
import com.bookhaven.model.Review;
import com.bookhaven.model.Users;
import com.bookhaven.repository.BookRepository;
import com.bookhaven.repository.ReviewRepository;
import com.bookhaven.repository.UserRepository;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final BookRepository bookRepository;

    // Constructor injection
    public ReviewService(
            ReviewRepository reviewRepository,
            UserRepository userRepository,
            BookRepository bookRepository) {

        this.reviewRepository = reviewRepository;
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
    }

    // Get all reviews
    public List<Review> getAllReviews() {
        return reviewRepository.findAll();
    }

    // Get reviews for a particular book
    public List<Review> getBookReviews(Long bookId) {

        return reviewRepository.findByBook_Id(bookId);
    }

    // Find a review by ID
    public Review getReviewById(Long id) {

        return reviewRepository.findById(id)
                .orElseThrow(() ->
                    new RuntimeException("Review not found!"));
    }

    // Find a customer's review for a particular book
    public Optional<Review> getCustomerReview(
            Long userId, Long bookId) {

        return reviewRepository
                .findByUser_IdAndBook_Id(userId, bookId);
    }

    // Add a new review
    public Review addReview(
            Long userId,
            Long bookId,
            int rating,
            String comment) {

        // Validate rating
        if (rating < 1 || rating > 5) {
            throw new RuntimeException(
                    "Rating must be between 1 and 5!");
        }

        Users user = userRepository.findById(userId)
                .orElseThrow(() ->
                    new RuntimeException("User not found!"));

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() ->
                    new RuntimeException("Book not found!"));

        // Prevent duplicate reviews
        if (reviewRepository
                .findByUser_IdAndBook_Id(userId, bookId)
                .isPresent()) {

            throw new RuntimeException(
                    "You have already reviewed this book!");
        }

        Review review = new Review();

        review.setUser(user);
        review.setBook(book);
        review.setRating(rating);
        review.setComment(comment);

        return reviewRepository.save(review);
    }

    // Update an existing review
    public Review updateReview(
            Long id, int rating, String comment) {

        if (rating < 1 || rating > 5) {
            throw new RuntimeException(
                    "Rating must be between 1 and 5!");
        }

        Review review = getReviewById(id);

        review.setRating(rating);
        review.setComment(comment);

        return reviewRepository.save(review);
    }

    // Delete a review
    public void deleteReview(Long id) {

        Review review = getReviewById(id);

        reviewRepository.delete(review);
    }
    
    public Double getAverageRating(Long bookId) {
        return reviewRepository.findAverageRatingByBookId(bookId);
    }

    public long getReviewCount(Long bookId) {
        return reviewRepository.countByBook_Id(bookId);
    }
}
