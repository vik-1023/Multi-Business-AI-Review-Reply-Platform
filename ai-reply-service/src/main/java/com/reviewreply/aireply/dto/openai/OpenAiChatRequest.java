package com.reviewreply.aireply.dto.openai;

import java.util.List;

public class OpenAiChatRequest {

    private String model;
    private List<OpenAiMessage> messages;
    private double temperature;

    public OpenAiChatRequest() {
    }

    public OpenAiChatRequest(String model, List<OpenAiMessage> messages, double temperature) {
        this.model = model;
        this.messages = messages;
        this.temperature = temperature;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public List<OpenAiMessage> getMessages() {
        return messages;
    }

    public void setMessages(List<OpenAiMessage> messages) {
        this.messages = messages;
    }

    public double getTemperature() {
        return temperature;
    }

    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }
}
