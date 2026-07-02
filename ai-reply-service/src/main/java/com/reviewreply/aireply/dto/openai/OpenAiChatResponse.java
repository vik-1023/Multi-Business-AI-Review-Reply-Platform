package com.reviewreply.aireply.dto.openai;

import java.util.List;

public class OpenAiChatResponse {

    private List<OpenAiChoice> choices;

    public List<OpenAiChoice> getChoices() {
        return choices;
    }

    public void setChoices(List<OpenAiChoice> choices) {
        this.choices = choices;
    }
}
