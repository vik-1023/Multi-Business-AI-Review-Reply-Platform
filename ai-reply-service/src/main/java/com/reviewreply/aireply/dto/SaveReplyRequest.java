package com.reviewreply.aireply.dto;

import com.reviewreply.common.enums.BrandTone;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class SaveReplyRequest {

    @NotNull(message = "Review ID is required")
    private Long reviewId;

    @NotNull(message = "Business ID is required")
    private Long businessId;

    @NotBlank(message = "Reply text is required")
    private String replyText;

    @NotNull(message = "Tone is required")
    private BrandTone tone;

    @NotBlank(message = "Language is required")
    private String language;

    private boolean isAutoReply;

    public Long getReviewId() {
        return reviewId;
    }

    public void setReviewId(Long reviewId) {
        this.reviewId = reviewId;
    }

    public Long getBusinessId() {
        return businessId;
    }

    public void setBusinessId(Long businessId) {
        this.businessId = businessId;
    }

    public String getReplyText() {
        return replyText;
    }

    public void setReplyText(String replyText) {
        this.replyText = replyText;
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

    public boolean isAutoReply() {
        return isAutoReply;
    }

    public void setAutoReply(boolean autoReply) {
        isAutoReply = autoReply;
    }
}
