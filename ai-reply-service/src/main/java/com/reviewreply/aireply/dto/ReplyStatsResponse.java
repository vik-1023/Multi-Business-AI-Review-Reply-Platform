package com.reviewreply.aireply.dto;

public class ReplyStatsResponse {

    private long totalRepliesGenerated;

    public ReplyStatsResponse() {
    }

    public ReplyStatsResponse(long totalRepliesGenerated) {
        this.totalRepliesGenerated = totalRepliesGenerated;
    }

    public long getTotalRepliesGenerated() {
        return totalRepliesGenerated;
    }

    public void setTotalRepliesGenerated(long totalRepliesGenerated) {
        this.totalRepliesGenerated = totalRepliesGenerated;
    }
}
