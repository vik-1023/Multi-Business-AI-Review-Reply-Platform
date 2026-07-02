package com.reviewreply.business.dto;

public class DashboardStatsResponse {

    private Long businessId;
    private String businessName;
    private ReviewStatsDto reviewStats;
    private AiReplyStatsDto aiReplyStats;

    public Long getBusinessId() {
        return businessId;
    }

    public void setBusinessId(Long businessId) {
        this.businessId = businessId;
    }

    public String getBusinessName() {
        return businessName;
    }

    public void setBusinessName(String businessName) {
        this.businessName = businessName;
    }

    public ReviewStatsDto getReviewStats() {
        return reviewStats;
    }

    public void setReviewStats(ReviewStatsDto reviewStats) {
        this.reviewStats = reviewStats;
    }

    public AiReplyStatsDto getAiReplyStats() {
        return aiReplyStats;
    }

    public void setAiReplyStats(AiReplyStatsDto aiReplyStats) {
        this.aiReplyStats = aiReplyStats;
    }
}
