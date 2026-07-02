package com.reviewreply.aireply.service;

import com.reviewreply.common.enums.BrandTone;
import org.springframework.stereotype.Service;

@Service
public class PromptBuilderService {

    private static final String BASE_TEMPLATE =
            "You are a customer support expert.\n"
                    + "Business Name: {businessName}\n"
                    + "Industry: {industry}\n"
                    + "Brand Tone: {brandTone}\n"
                    + "Business Instructions: {instructions}\n\n"
                    + "Customer Review:\n{reviewText}\n"
                    + "Rating: {rating}\n\n"
                    + "Generate a professional reply.";

    public String buildPrompt(String businessName,
                              String industry,
                              BrandTone brandTone,
                              String instructions,
                              String reviewText,
                              int rating,
                              String language) {
        String prompt = BASE_TEMPLATE
                .replace("{businessName}", safeValue(businessName))
                .replace("{industry}", safeValue(industry))
                .replace("{brandTone}", brandTone != null ? brandTone.name() : BrandTone.PROFESSIONAL.name())
                .replace("{instructions}", safeValue(instructions))
                .replace("{reviewText}", safeValue(reviewText))
                .replace("{rating}", String.valueOf(rating));

        prompt += "\n\n" + resolveSentimentGuidance(rating);
        prompt += "\n" + resolveLanguageGuidance(language);
        return prompt;
    }

    public String resolveSentimentGuidance(int rating) {
        if (rating >= 4) {
            return "This is a positive review. Express gratitude and reinforce the customer's positive experience.";
        }
        if (rating <= 2) {
            return "This is a negative review. Acknowledge concerns empathetically, apologize where appropriate, and offer a constructive resolution.";
        }
        return "This is a neutral review. Thank the customer and invite further feedback to improve their experience.";
    }

    public String resolveLanguageGuidance(String language) {
        if (language == null || language.isBlank() || "en".equalsIgnoreCase(language)) {
            return "Write the reply in English.";
        }
        return "Write the reply in language code: " + language.trim() + ".";
    }

    private String safeValue(String value) {
        return value != null ? value : "";
    }
}
