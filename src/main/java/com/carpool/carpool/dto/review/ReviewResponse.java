package com.carpool.carpool.dto.review;

public class ReviewResponse {

    private final String reviewerName;
    private final String revieweeName;
    private final String route;
    private final int rating;
    private final String comment;
    private final String date;

    public ReviewResponse(String reviewerName, String revieweeName, String route,
                          int rating, String comment, String date) {
        this.reviewerName = reviewerName;
        this.revieweeName = revieweeName;
        this.route = route;
        this.rating = rating;
        this.comment = comment;
        this.date = date;
    }

    public String getReviewerName() { return reviewerName; }
    public String getRevieweeName() { return revieweeName; }
    public String getRoute() { return route; }
    public int getRating() { return rating; }
    public String getComment() { return comment; }
    public String getDate() { return date; }
}