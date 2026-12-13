package com.carpool.carpool.dto.review;

public class ReviewOption {

    private final Long rideId;
    private final Long revieweeId;
    private final String revieweeName;
    private final String route;

    public ReviewOption(Long rideId, Long revieweeId, String revieweeName, String route) {
        this.rideId = rideId;
        this.revieweeId = revieweeId;
        this.revieweeName = revieweeName;
        this.route = route;
    }

    public Long getRideId() { return rideId; }
    public Long getRevieweeId() { return revieweeId; }
    public String getRevieweeName() { return revieweeName; }
    public String getRoute() { return route; }
}