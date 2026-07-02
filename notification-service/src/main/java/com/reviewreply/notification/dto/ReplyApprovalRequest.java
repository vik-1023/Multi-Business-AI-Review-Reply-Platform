package com.reviewreply.notification.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ReplyApprovalRequest {

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotNull(message = "Business ID is required")
    private Long businessId;

    @NotBlank(message = "Recipient email is required")
    @Email(message = "Recipient email must be valid")
    private String recipientEmail;

    @NotBlank(message = "Business name is required")
    private String businessName;

    @NotNull(message = "Review ID is required")
    private Long reviewId;

    @NotBlank(message = "Review text is required")
    private String reviewText;

    @NotBlank(message = "Proposed reply is required")
    private String proposedReply;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getBusinessId() {
        return businessId;
    }

    public void setBusinessId(Long businessId) {
        this.businessId = businessId;
    }

    public String getRecipientEmail() {
        return recipientEmail;
    }

    public void setRecipientEmail(String recipientEmail) {
        this.recipientEmail = recipientEmail;
    }

    public String getBusinessName() {
        return businessName;
    }

    public void setBusinessName(String businessName) {
        this.businessName = businessName;
    }

    public Long getReviewId() {
        return reviewId;
    }

    public void setReviewId(Long reviewId) {
        this.reviewId = reviewId;
    }

    public String getReviewText() {
        return reviewText;
    }

    public void setReviewText(String reviewText) {
        this.reviewText = reviewText;
    }

    public String getProposedReply() {
        return proposedReply;
    }

    public void setProposedReply(String proposedReply) {
        this.proposedReply = proposedReply;
    }
}
