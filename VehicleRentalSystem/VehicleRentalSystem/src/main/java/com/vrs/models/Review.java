package com.vrs.models;

import java.time.LocalDateTime;

/**
 * REVIEW - Submitted by Customer after completed booking
 * OOP: Association with Customer and Vehicle
 */
public class Review {
    private String        reviewId;
    private String        customerId;
    private String        vehicleId;
    private int           rating;      // 1–5
    private String        comment;
    private LocalDateTime createdAt;

    public Review(String reviewId, String customerId, String vehicleId,
                  int rating, String comment) {
        if (rating < 1 || rating > 5)
            throw new IllegalArgumentException("Rating must be 1-5");
        this.reviewId   = reviewId;
        this.customerId = customerId;
        this.vehicleId  = vehicleId;
        this.rating     = rating;
        this.comment    = comment;
        this.createdAt  = LocalDateTime.now();
    }

    public void submit() {
        System.out.println("[Review] Submitted for vehicle " + vehicleId
                           + " | Rating: " + rating + "/5 | " + comment);
    }

    public String        getReviewId()   { return reviewId; }
    public String        getCustomerId() { return customerId; }
    public String        getVehicleId()  { return vehicleId; }
    public int           getRating()     { return rating; }
    public String        getComment()    { return comment; }
    public LocalDateTime getCreatedAt()  { return createdAt; }

    @Override
    public String toString() {
        return String.format("Review{vehicle='%s', rating=%d/5, comment='%s'}",
            vehicleId, rating, comment);
    }
}
