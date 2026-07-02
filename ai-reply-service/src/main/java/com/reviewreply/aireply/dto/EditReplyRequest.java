package com.reviewreply.aireply.dto;

import jakarta.validation.constraints.NotBlank;

public class EditReplyRequest {

    @NotBlank(message = "Reply text is required")
    private String replyText;

    public String getReplyText() {
        return replyText;
    }

    public void setReplyText(String replyText) {
        this.replyText = replyText;
    }
}
