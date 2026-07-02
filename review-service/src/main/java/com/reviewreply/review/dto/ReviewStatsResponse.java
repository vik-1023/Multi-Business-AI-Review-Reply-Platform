package com.reviewreply.review.dto;

import java.util.ArrayList;
import java.util.List;

public class ReviewStatsResponse {

    private long totalReviews;
    private long positiveReviews;
    private long negativeReviews;
    private double averageRating;
    private List<MonthlyTrend> monthlyTrends = new ArrayList<>();

    public long getTotalReviews() {
        return totalReviews;
    }

    public void setTotalReviews(long totalReviews) {
        this.totalReviews = totalReviews;
    }

    public long getPositiveReviews() {
        return positiveReviews;
    }

    public void setPositiveReviews(long positiveReviews) {
        this.positiveReviews = positiveReviews;
    }

    public long getNegativeReviews() {
        return negativeReviews;
    }

    public void setNegativeReviews(long negativeReviews) {
        this.negativeReviews = negativeReviews;
    }

    public double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(double averageRating) {
        this.averageRating = averageRating;
    }

    public List<MonthlyTrend> getMonthlyTrends() {
        return monthlyTrends;
    }

    public void setMonthlyTrends(List<MonthlyTrend> monthlyTrends) {
        this.monthlyTrends = monthlyTrends;
    }
}
