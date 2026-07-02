package com.reviewreply.business.dto;

public class AiReplyStatsDto {

    private long totalRepliesGenerated;
    private long approvedReplies;
    private long pendingApproval;
    private long rejectedReplies;

    public long getTotalRepliesGenerated() {
        return totalRepliesGenerated;
    }

    public void setTotalRepliesGenerated(long totalRepliesGenerated) {
        this.totalRepliesGenerated = totalRepliesGenerated;
    }

    public long getApprovedReplies() {
        return approvedReplies;
    }

    public void setApprovedReplies(long approvedReplies) {
        this.approvedReplies = approvedReplies;
    }

    public long getPendingApproval() {
        return pendingApproval;
    }

    public void setPendingApproval(long pendingApproval) {
        this.pendingApproval = pendingApproval;
    }

    public long getRejectedReplies() {
        return rejectedReplies;
    }

    public void setRejectedReplies(long rejectedReplies) {
        this.rejectedReplies = rejectedReplies;
    }
}
