package com.carpool.carpool.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.carpool.carpool.entity.Review;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    boolean existsByRideRideIdAndReviewerUserIdAndRevieweeUserId(Long rideId, Long reviewerId, Long revieweeId);

    List<Review> findByRevieweeUserIdOrderByCreatedAtDesc(Long revieweeId);

    List<Review> findByReviewerUserIdOrderByCreatedAtDesc(Long reviewerId);

    // Returns null when the user has no reviews
    @Query("select avg(r.rating) from Review r where r.reviewee.userId = :userId")
    Double findAverageRating(@Param("userId") Long userId);

    long countByRevieweeUserId(Long revieweeId);
}