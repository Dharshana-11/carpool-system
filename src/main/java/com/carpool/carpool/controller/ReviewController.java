package com.carpool.carpool.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.carpool.carpool.dto.review.ReviewCreateRequest;
import com.carpool.carpool.exception.BusinessRuleException;
import com.carpool.carpool.security.CustomUserDetails;
import com.carpool.carpool.service.ReviewService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping
    public String mine(@AuthenticationPrincipal CustomUserDetails currentUser, Model model) {
        Long userId = currentUser.getUserId();
        model.addAttribute("ownPage", true);
        model.addAttribute("pending", reviewService.getPendingReviews(userId));
        model.addAttribute("received", reviewService.getReviewsForUser(userId));
        model.addAttribute("given", reviewService.getReviewsByUser(userId));
        model.addAttribute("ratingSummary", reviewService.getRatingSummary(userId));
        return "bookings/reviews";
    }

    @GetMapping("/user/{userId}")
    public String forUser(@PathVariable("userId") Long userId, Model model) {
        model.addAttribute("ownPage", false);
        model.addAttribute("userName", reviewService.getUserName(userId));
        model.addAttribute("received", reviewService.getReviewsForUser(userId));
        model.addAttribute("ratingSummary", reviewService.getRatingSummary(userId));
        return "bookings/reviews";
    }

    @PostMapping
    public String submit(@AuthenticationPrincipal CustomUserDetails currentUser,
                         @Valid @ModelAttribute("reviewCreateRequest") ReviewCreateRequest request,
                         BindingResult bindingResult, RedirectAttributes redirect) {
        if (bindingResult.hasErrors()) {
            redirect.addFlashAttribute("errorMessage",
                    "Choose a rating from 1 to 5 and keep the comment under 500 characters.");
            return "redirect:/reviews";
        }
        try {
            reviewService.submitReview(currentUser.getUserId(), request);
            redirect.addFlashAttribute("successMessage", "Review submitted.");
        } catch (BusinessRuleException ex) {
            redirect.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/reviews";
    }
}