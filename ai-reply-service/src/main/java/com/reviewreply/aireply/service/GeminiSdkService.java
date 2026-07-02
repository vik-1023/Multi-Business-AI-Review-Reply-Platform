package com.reviewreply.aireply.service;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import com.reviewreply.common.exception.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class GeminiSdkService {

    private final String geminiApiKey;
    private final String geminiModel;
    private volatile Client client;

    public GeminiSdkService(
            @Value("${gemini.api-key:}") String geminiApiKey,
            @Value("${gemini.model:gemini-2.5-flash}") String geminiModel) {
        this.geminiApiKey = geminiApiKey;
        this.geminiModel = geminiModel;
    }

    public String generateReply(String prompt) {
        try {
            GenerateContentResponse response = getClient().models.generateContent(geminiModel, prompt, null);
            String text = response.text();
            if (text == null || text.isBlank()) {
                throw new BusinessException("Gemini returned empty reply content");
            }
            return text.trim();
        } catch (BusinessException ex) {
            throw ex;
        } catch (Exception ex) {
            String message = ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName();
            if (message.contains("401") || message.contains("UNAUTHENTICATED")
                    || message.contains("ACCESS_TOKEN_TYPE_UNSUPPORTED")) {
                throw new BusinessException(buildGeminiAuthErrorMessage());
            }
            throw new BusinessException("Failed to generate reply from Gemini: " + message);
        }
    }

    private Client getClient() {
        if (client == null) {
            synchronized (this) {
                if (client == null) {
                    client = Client.builder().apiKey(geminiApiKey.trim()).build();
                }
            }
        }
        return client;
    }

    private String buildGeminiAuthErrorMessage() {
        String keyHint = geminiApiKey != null && geminiApiKey.startsWith("AQ.")
                ? " AQ. auth keys need the official Google GenAI SDK (now enabled) and Generative Language API enabled on your GCP project."
                : "";
        return "Gemini rejected the API key (401 Unauthorized)." + keyHint
                + " In Google Cloud Console for project 70415540812, enable 'Generative Language API'."
                + " In AI Studio, restrict the key to 'Gemini API only', update application-local.yml,"
                + " restart ai-reply-service, and do not share the key publicly."
                + " If AQ. keys still fail, this is a known Google rollout issue — use AI_PROVIDER=groq (free) or mock.";
    }
}
