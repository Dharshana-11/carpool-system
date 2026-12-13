package com.carpool.carpool.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import com.carpool.carpool.dto.review.ReviewCreateRequest;
import com.carpool.carpool.dto.review.ReviewOption;
import com.carpool.carpool.dto.review.ReviewResponse;
import com.carpool.carpool.entity.Booking;
import com.carpool.carpool.entity.Review;
import com.carpool.carpool.entity.Ride;
import com.carpool.carpool.entity.User;
import com.carpool.carpool.enums.BookingStatus;
import com.carpool.carpool.exception.BusinessRuleException;
import com.carpool.carpool.exception.ResourceNotFoundException;
import com.carpool.carpool.repository.BookingRepository;
import com.carpool.carpool.repository.ReviewRepository;
import com.carpool.carpool.repository.RideRepository;
import com.carpool.carpool.repository.UserRepository;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final RideRepository rideRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;

    public ReviewService(ReviewRepository reviewRepository, RideRepository rideRepository,
                         BookingRepository bookingRepository, UserRepository userRepository) {
        this.reviewRepository = reviewRepository;
        this.rideRepository = rideRepository;
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
    }

    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void submitReview(Long reviewerId, ReviewCreateRequest request) {
        Ride ride = rideRepository.findByIdForUpdate(request.getRideId())
                .orElseThrow(() -> new ResourceNotFoundException("Ride not found"));
        Long revieweeId = request.getRevieweeId();
        if (!"COMPLETED".equals(ride.getStatus())) {
            throw new BusinessRuleException(null, "You can review only after the ride is completed.");
        }
        if (reviewerId.equals(revieweeId)) {
            throw new BusinessRuleException(null, "You cannot review yourself.");
        }
        Long driverId = ride.getDriver().getUserId();
        boolean allowed = (reviewerId.equals(driverId) && rode(ride, revieweeId))
                || (revieweeId.equals(driverId) && rode(ride, reviewerId));
        if (!allowed) {
            throw new BusinessRuleException(null, "Only the driver and passengers of this ride can review each other.");
        }
        if (request.getRating() == null || request.getRating() < 1 || request.getRating() > 5) {
            throw new BusinessRuleException("rating", "Rating must be from 1 to 5.");
        }
        if (exists(ride.getRideId(), reviewerId, revieweeId)) {
            throw new BusinessRuleException(null, "You have already submitted this review.");
        }
        Review review = new Review();
        review.setRide(ride);
        review.setReviewer(findUser(reviewerId));
        review.setReviewee(findUser(revieweeId));
        review.setRating(request.getRating());
        String comment = request.getComment();
        review.setComment(comment == null || comment.isBlank() ? null : comment.trim());
        reviewRepository.save(review);
    }

    @Transactional(readOnly = true)
    public List<ReviewOption> getPendingReviews(Long userId) {
        List<ReviewOption> options = new ArrayList<>();
        // As a passenger: review the driver
        for (Booking b : bookingRepository.findByPassengerUserIdOrderByBookingDateDesc(userId)) {
            if (isCompleted(b)) {
                addOption(options, b.getRide(), userId, b.getRide().getDriver());
            }
        }
        // As a driver: review each passenger
        for (Booking b : bookingRepository.findByRideDriverUserIdOrderByBookingDateDesc(userId)) {
            if (isCompleted(b)) {
                addOption(options, b.getRide(), userId, b.getPassenger());
            }
        }
        return options;
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getReviewsForUser(Long userId) {
        return reviewRepository.findByRevieweeUserIdOrderByCreatedAtDesc(userId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getReviewsByUser(Long userId) {
        return reviewRepository.findByReviewerUserIdOrderByCreatedAtDesc(userId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public String getRatingSummary(Long userId) {
        Double average = reviewRepository.findAverageRating(userId);
        if (average == null) {
            return "No ratings yet";
        }
        return String.format(Locale.ENGLISH, "%.1f / 5 (%d review(s))",
                average, reviewRepository.countByRevieweeUserId(userId));
    }

    @Transactional(readOnly = true)
    public String getUserName(Long userId) {
        return findUser(userId).getFullName();
    }

    private void addOption(List<ReviewOption> options, Ride ride, Long reviewerId, User reviewee) {
        if ("COMPLETED".equals(ride.getStatus())
                && !exists(ride.getRideId(), reviewerId, reviewee.getUserId())) {
            options.add(new ReviewOption(ride.getRideId(), reviewee.getUserId(),
                    reviewee.getFullName(), RideFormats.route(ride)));
        }
    }

    private boolean exists(Long rideId, Long reviewerId, Long revieweeId) {
        return reviewRepository.existsByRideRideIdAndReviewerUserIdAndRevieweeUserId(rideId, reviewerId, revieweeId);
    }

    private boolean rode(Ride ride, Long passengerId) {
        return bookingRepository.findByRideRideIdAndPassengerUserId(ride.getRideId(), passengerId)
                .filter(this::isCompleted).isPresent();
    }

    private boolean isCompleted(Booking booking) {
        return BookingStatus.COMPLETED.name().equals(booking.getBookingStatus());
    }

    private User findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private ReviewResponse toResponse(Review r) {
        return new ReviewResponse(r.getReviewer().getFullName(), r.getReviewee().getFullName(),
                RideFormats.route(r.getRide()), r.getRating(), r.getComment(),
                r.getCreatedAt().format(RideFormats.DATE_TIME));
    }
}