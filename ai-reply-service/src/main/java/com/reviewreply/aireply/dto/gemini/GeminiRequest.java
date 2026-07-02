package com.reviewreply.aireply.dto.gemini;

import java.util.List;

public class GeminiRequest {

    private List<GeminiContent> contents;

    public GeminiRequest() {
    }

    public GeminiRequest(List<GeminiContent> contents) {
        this.contents = contents;
    }

    public List<GeminiContent> getContents() {
        return contents;
    }

    public void setContents(List<GeminiContent> contents) {
        this.contents = contents;
    }
}
