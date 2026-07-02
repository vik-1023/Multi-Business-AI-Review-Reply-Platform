package com.reviewreply.review.dto;

public class MonthlyTrend {

    private String month;
    private long count;
    private double avgRating;

    public MonthlyTrend() {
    }

    public MonthlyTrend(String month, long count, double avgRating) {
        this.month = month;
        this.count = count;
        this.avgRating = avgRating;
    }

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public long getCount() {
        return count;
    }

    public void setCount(long count) {
        this.count = count;
    }

    public double getAvgRating() {
        return avgRating;
    }

    public void setAvgRating(double avgRating) {
        this.avgRating = avgRating;
    }
}
