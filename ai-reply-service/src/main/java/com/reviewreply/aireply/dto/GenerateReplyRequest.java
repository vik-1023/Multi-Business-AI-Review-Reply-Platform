package com.reviewreply.aireply.dto;

import com.reviewreply.common.enums.BrandTone;
import jakarta.validation.constraints.NotNull;

public class GenerateReplyRequest {

    @NotNull(message = "Review ID is required")
    private Long reviewId;

    private BrandTone tone;

    private String language = "en";

    public Long getReviewId() {
        return reviewId;
    }

    public void setReviewId(Long reviewId) {
        this.reviewId = reviewId;
    }

    public BrandTone getTone() {
        return tone;
    }

    public void setTone(BrandTone tone) {
        this.tone = tone;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }
}
