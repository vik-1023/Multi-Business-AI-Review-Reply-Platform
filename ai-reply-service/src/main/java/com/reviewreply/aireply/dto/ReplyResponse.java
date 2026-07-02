package com.reviewreply.aireply.dto;

import com.reviewreply.common.enums.BrandTone;
import com.reviewreply.common.enums.ReplyStatus;
import com.reviewreply.aireply.entity.Reply;

import java.time.LocalDateTime;

public class ReplyResponse {

    private Long id;
    private Long reviewId;
    private Long businessId;
    private String replyText;
    private ReplyStatus status;
    private BrandTone tone;
    private String language;
    private boolean isAutoReply;
    private String generatedBy;
    private String approvedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static ReplyResponse fromEntity(Reply reply) {
        ReplyResponse response = new ReplyResponse();
        response.setId(reply.getId());
        response.setReviewId(reply.getReviewId());
        response.setBusinessId(reply.getBusinessId());
        response.setReplyText(reply.getReplyText());
        response.setStatus(reply.getStatus());
        response.setTone(reply.getTone());
        response.setLanguage(reply.getLanguage());
        response.setAutoReply(reply.isAutoReply());
        response.setGeneratedBy(reply.getGeneratedBy());
        response.setApprovedBy(reply.getApprovedBy());
        response.setCreatedAt(reply.getCreatedAt());
        response.setUpdatedAt(reply.getUpdatedAt());
        return response;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public ReplyStatus getStatus() {
        return status;
    }

    public void setStatus(ReplyStatus status) {
        this.status = status;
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

    public String getGeneratedBy() {
        return generatedBy;
    }

    public void setGeneratedBy(String generatedBy) {
        this.generatedBy = generatedBy;
    }

    public String getApprovedBy() {
        return approvedBy;
    }

    public void setApprovedBy(String approvedBy) {
        this.approvedBy = approvedBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
