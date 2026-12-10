
package com.bookhaven.controller;

import java.security.Principal;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.bookhaven.model.Users;
import com.bookhaven.model.Review;
import com.bookhaven.repository.UserRepository;
import com.bookhaven.service.ReviewService;

@Controller
@RequestMapping("/reviews")
public class ReviewController {

    private final ReviewService reviewService;
    private final UserRepository userRepository;

    public ReviewController(
            ReviewService reviewService,
            UserRepository userRepository) {

        this.reviewService = reviewService;
        this.userRepository = userRepository;
    }

    // Add a review
    @PostMapping("/add")
    public String addReview(
            @RequestParam Long bookId,
            @RequestParam int rating,
            @RequestParam String comment,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        try {
            Users user = userRepository.findByEmail(principal.getName())
                    .orElseThrow(() ->
                            new RuntimeException("User not found!"));

            reviewService.addReview(
                    user.getId(), bookId, rating, comment);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Your review was submitted successfully!");

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());
        }

        return "redirect:/books/" + bookId;
    }

    // Update an existing review
    @PostMapping("/update")
    public String updateReview(
            @RequestParam Long reviewId,
            @RequestParam Long bookId,
            @RequestParam int rating,
            @RequestParam String comment,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        try {
            Users user = userRepository.findByEmail(principal.getName())
                    .orElseThrow(() ->
                            new RuntimeException("User not found!"));

            Review review = reviewService.getReviewById(reviewId);

            // Check review ownership
            if (!review.getUser().getId().equals(user.getId())) {
                throw new RuntimeException(
                        "You cannot edit another customer's review!");
            }

            reviewService.updateReview(reviewId, rating, comment);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Your review was updated successfully!");

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());
        }

        return "redirect:/books/" + bookId;
    }

    // Delete an existing review
    @PostMapping("/delete")
    public String deleteReview(
            @RequestParam Long reviewId,
            @RequestParam Long bookId,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        try {
            Users user = userRepository.findByEmail(principal.getName())
                    .orElseThrow(() ->
                            new RuntimeException("User not found!"));

            Review review = reviewService.getReviewById(reviewId);

            // Check review ownership
            if (!review.getUser().getId().equals(user.getId())) {
                throw new RuntimeException(
                        "You cannot delete another customer's review!");
            }

            reviewService.deleteReview(reviewId);

            redirectAttributes.addFlashAttribute(
                    "successMessage",
                    "Your review was deleted successfully!");

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", e.getMessage());
        }

        return "redirect:/books/" + bookId;
    }
}
