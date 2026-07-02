package com.reviewreply.aireply.service;

import com.reviewreply.common.enums.BrandTone;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class PromptBuilderServiceTest {

    private PromptBuilderService promptBuilderService;

    @BeforeEach
    void setUp() {
        promptBuilderService = new PromptBuilderService();
    }

    @Test
    void buildPrompt_includesBaseTemplateFields() {
        String prompt = promptBuilderService.buildPrompt(
                "Sunrise Cafe",
                "RESTAURANT",
                BrandTone.FRIENDLY,
                "Always mention our farm-fresh ingredients",
                "Great food and service!",
                5,
                "en"
        );

        assertTrue(prompt.contains("You are a customer support expert."));
        assertTrue(prompt.contains("Business Name: Sunrise Cafe"));
        assertTrue(prompt.contains("Industry: RESTAURANT"));
        assertTrue(prompt.contains("Brand Tone: FRIENDLY"));
        assertTrue(prompt.contains("Business Instructions: Always mention our farm-fresh ingredients"));
        assertTrue(prompt.contains("Customer Review:\nGreat food and service!"));
        assertTrue(prompt.contains("Rating: 5"));
        assertTrue(prompt.contains("Generate a professional reply."));
    }

    @Test
    void buildPrompt_addsPositiveSentimentForHighRating() {
        String prompt = promptBuilderService.buildPrompt(
                "Hotel Lux",
                "HOTEL",
                BrandTone.LUXURY,
                "",
                "Amazing stay",
                5,
                "en"
        );

        assertTrue(prompt.contains(promptBuilderService.resolveSentimentGuidance(5)));
    }

    @Test
    void buildPrompt_addsNegativeSentimentForLowRating() {
        String prompt = promptBuilderService.buildPrompt(
                "City Clinic",
                "CLINIC",
                BrandTone.PROFESSIONAL,
                "",
                "Long wait times",
                1,
                "en"
        );

        assertTrue(prompt.contains(promptBuilderService.resolveSentimentGuidance(1)));
    }

    @Test
    void buildPrompt_addsNeutralSentimentForMidRating() {
        String prompt = promptBuilderService.buildPrompt(
                "Style Salon",
                "SALON",
                BrandTone.CASUAL,
                "",
                "It was okay",
                3,
                "en"
        );

        assertTrue(prompt.contains(promptBuilderService.resolveSentimentGuidance(3)));
    }

    @Test
    void buildPrompt_addsLanguageGuidanceForNonEnglish() {
        String prompt = promptBuilderService.buildPrompt(
                "Boutique",
                "E_COMMERCE",
                BrandTone.FORMAL,
                "",
                "Good product",
                4,
                "es"
        );

        assertTrue(prompt.contains("Write the reply in language code: es."));
    }

    @Test
    void resolveLanguageGuidance_defaultsToEnglish() {
        String guidance = promptBuilderService.resolveLanguageGuidance("en");
        assertTrue(guidance.contains("Write the reply in English."));
    }
}
