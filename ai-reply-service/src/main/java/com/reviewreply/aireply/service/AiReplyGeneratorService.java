package com.reviewreply.aireply.service;

import com.reviewreply.aireply.dto.openai.OpenAiChatRequest;
import com.reviewreply.aireply.dto.openai.OpenAiChatResponse;
import com.reviewreply.aireply.dto.openai.OpenAiMessage;
import com.reviewreply.common.exception.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
public class AiReplyGeneratorService implements AiReplyGenerator {

    private static final Logger log = LoggerFactory.getLogger(AiReplyGeneratorService.class);

    private final RestTemplate restTemplate;
    private final GeminiSdkService geminiSdkService;
    private final String provider;
    private final String openAiApiKey;
    private final String openAiModel;
    private final String openAiApiUrl;
    private final String groqApiKey;
    private final String groqModel;
    private final String groqApiUrl;
    private final String geminiApiKey;

    public AiReplyGeneratorService(
            RestTemplate restTemplate,
            GeminiSdkService geminiSdkService,
            @Value("${ai.provider:gemini}") String provider,
            @Value("${openai.api-key:}") String openAiApiKey,
            @Value("${openai.model:gpt-4o-mini}") String openAiModel,
            @Value("${openai.api-url:https://api.openai.com/v1/chat/completions}") String openAiApiUrl,
            @Value("${groq.api-key:}") String groqApiKey,
            @Value("${groq.model:llama-3.3-70b-versatile}") String groqModel,
            @Value("${groq.api-url:https://api.groq.com/openai/v1/chat/completions}") String groqApiUrl,
            @Value("${gemini.api-key:}") String geminiApiKey) {
        this.restTemplate = restTemplate;
        this.geminiSdkService = geminiSdkService;
        this.provider = provider != null ? provider.trim().toLowerCase() : "groq";
        this.openAiApiKey = openAiApiKey;
        this.openAiModel = openAiModel;
        this.openAiApiUrl = openAiApiUrl;
        this.groqApiKey = groqApiKey;
        this.groqModel = groqModel;
        this.groqApiUrl = groqApiUrl;
        this.geminiApiKey = geminiApiKey;
    }

    @Override
    public String generateReply(String prompt) {
        return switch (provider) {
            case "openai" -> callOpenAiCompatible(openAiApiKey, openAiModel, openAiApiUrl, prompt, "OpenAI");
            case "groq" -> callGroqWithFallback(prompt);
            case "mock" -> generateMockReply(prompt);
            case "gemini" -> callGeminiWithFallback(prompt);
            default -> throw new BusinessException("Unsupported AI provider: " + provider
                    + ". Use: gemini, groq, openai, or mock");
        };
    }

    private String callOpenAiCompatible(String apiKey, String model, String apiUrl,
                                        String prompt, String providerName) {
        if (!isConfigured(apiKey)) {
            throw new BusinessException(providerName + " API key is not configured. Set the key in environment variables.");
        }

        OpenAiChatRequest request = new OpenAiChatRequest(
                model,
                List.of(new OpenAiMessage("user", prompt)),
                0.7
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey.trim());

        HttpEntity<OpenAiChatRequest> entity = new HttpEntity<>(request, headers);

        try {
            ResponseEntity<OpenAiChatResponse> response = restTemplate.postForEntity(
                    apiUrl,
                    entity,
                    OpenAiChatResponse.class
            );
            OpenAiChatResponse body = response.getBody();
            if (body == null || body.getChoices() == null || body.getChoices().isEmpty()) {
                throw new BusinessException(providerName + " returned an empty response");
            }
            OpenAiMessage message = body.getChoices().get(0).getMessage();
            if (message == null || message.getContent() == null || message.getContent().isBlank()) {
                throw new BusinessException(providerName + " returned empty reply content");
            }
            return message.getContent().trim();
        } catch (RestClientException ex) {
            throw new BusinessException("Failed to generate reply from " + providerName + ": " + ex.getMessage());
        }
    }

    private String callGroqWithFallback(String prompt) {
        if (!isConfigured(groqApiKey)) {
            log.warn("Groq API key not set. Using mock AI reply. Get a free key at https://console.groq.com/keys");
            return generateMockReply(prompt);
        }
        try {
            return callOpenAiCompatible(groqApiKey.trim(), groqModel, groqApiUrl, prompt, "Groq");
        } catch (BusinessException ex) {
            if (isAuthError(ex)) {
                log.warn("Groq auth failed. Check your gsk_ API key at https://console.groq.com/keys. Using mock reply.");
                return generateMockReply(prompt);
            }
            throw ex;
        }
    }

    private String callGeminiWithFallback(String prompt) {
        try {
            return callGemini(prompt);
        } catch (BusinessException ex) {
            if (!isGeminiAuthError(ex)) {
                throw ex;
            }
            if (isConfigured(groqApiKey)) {
                log.warn("Gemini auth failed (known AQ. key issue). Falling back to Groq.");
                return callOpenAiCompatible(groqApiKey, groqModel, groqApiUrl, prompt, "Groq");
            }
            log.warn("Gemini auth failed. Falling back to mock AI reply. Add a free Groq key for real AI.");
            return generateMockReply(prompt);
        }
    }

    private boolean isGeminiAuthError(BusinessException ex) {
        return isAuthError(ex);
    }

    private boolean isAuthError(BusinessException ex) {
        String message = ex.getMessage() != null ? ex.getMessage().toLowerCase() : "";
        return message.contains("401")
                || message.contains("unauthorized")
                || message.contains("unauthenticated")
                || message.contains("access_token_type_unsupported")
                || message.contains("rejected the api key");
    }

    private String callGemini(String prompt) {
        if (!isConfigured(geminiApiKey)) {
            throw new BusinessException(
                    "Gemini API key is not configured. Get a free key at https://aistudio.google.com/apikey "
                            + "and set GEMINI_API_KEY in .env or application-local.yml.");
        }
        return geminiSdkService.generateReply(prompt);
    }

    private String generateMockReply(String prompt) {
        return "Thank you for sharing your feedback! We truly appreciate you taking the time to let us know "
                + "about your experience. Your comments help us improve, and we hope to serve you even better "
                + "next time. Please feel free to reach out if there is anything else we can do for you.";
    }

    private boolean isConfigured(String apiKey) {
        return apiKey != null
                && !apiKey.isBlank()
                && !apiKey.contains("your-openai-api-key")
                && !apiKey.contains("your-gemini-api-key")
                && !apiKey.contains("your-groq-api-key");
    }
}
