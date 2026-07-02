package com.reviewreply.business.dto;

public class ReviewStatsDto {

    private long totalReviews;
    private long pendingReviews;
    private long repliedReviews;
    private double averageRating;

    public long getTotalReviews() {
        return totalReviews;
    }

    public void setTotalReviews(long totalReviews) {
        this.totalReviews = totalReviews;
    }

    public long getPendingReviews() {
        return pendingReviews;
    }

    public void setPendingReviews(long pendingReviews) {
        this.pendingReviews = pendingReviews;
    }

    public long getRepliedReviews() {
        return repliedReviews;
    }

    public void setRepliedReviews(long repliedReviews) {
        this.repliedReviews = repliedReviews;
    }

    public double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(double averageRating) {
        this.averageRating = averageRating;
    }
}
