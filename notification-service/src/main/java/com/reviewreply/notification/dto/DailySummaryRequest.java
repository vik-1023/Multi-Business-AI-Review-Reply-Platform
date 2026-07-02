package com.reviewreply.notification.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class DailySummaryRequest {

    @NotNull(message = "User ID is required")
    private Long userId;

    private Long businessId;

    @NotBlank(message = "Recipient email is required")
    @Email(message = "Recipient email must be valid")
    private String recipientEmail;

    @NotBlank(message = "Business name is required")
    private String businessName;

    private int newReviewsCount;

    private int pendingRepliesCount;

    private int approvedRepliesCount;

    private int rejectedRepliesCount;

    @NotBlank(message = "Summary details are required")
    private String summaryDetails;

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

    public int getNewReviewsCount() {
        return newReviewsCount;
    }

    public void setNewReviewsCount(int newReviewsCount) {
        this.newReviewsCount = newReviewsCount;
    }

    public int getPendingRepliesCount() {
        return pendingRepliesCount;
    }

    public void setPendingRepliesCount(int pendingRepliesCount) {
        this.pendingRepliesCount = pendingRepliesCount;
    }

    public int getApprovedRepliesCount() {
        return approvedRepliesCount;
    }

    public void setApprovedRepliesCount(int approvedRepliesCount) {
        this.approvedRepliesCount = approvedRepliesCount;
    }

    public int getRejectedRepliesCount() {
        return rejectedRepliesCount;
    }

    public void setRejectedRepliesCount(int rejectedRepliesCount) {
        this.rejectedRepliesCount = rejectedRepliesCount;
    }

    public String getSummaryDetails() {
        return summaryDetails;
    }

    public void setSummaryDetails(String summaryDetails) {
        this.summaryDetails = summaryDetails;
    }
}
