package com.reviewreply.aireply.dto;

import jakarta.validation.constraints.NotNull;

public class AutoReplyRequest {

    @NotNull(message = "Review ID is required")
    private Long reviewId;

    private String language = "en";

    public Long getReviewId() {
        return reviewId;
    }

    public void setReviewId(Long reviewId) {
        this.reviewId = reviewId;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }
}
