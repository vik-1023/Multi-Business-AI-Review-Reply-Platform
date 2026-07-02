package com.reviewreply.aireply.client.dto;

import com.reviewreply.common.enums.BrandTone;
import com.reviewreply.common.enums.IndustryType;

public class BusinessDetailsDto {

    private Long id;
    private String businessName;
    private IndustryType industryType;
    private BrandTone brandTone;
    private String aiInstructions;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getBusinessName() {
        return businessName;
    }

    public void setBusinessName(String businessName) {
        this.businessName = businessName;
    }

    public IndustryType getIndustryType() {
        return industryType;
    }

    public void setIndustryType(IndustryType industryType) {
        this.industryType = industryType;
    }

    public BrandTone getBrandTone() {
        return brandTone;
    }

    public void setBrandTone(BrandTone brandTone) {
        this.brandTone = brandTone;
    }

    public String getAiInstructions() {
        return aiInstructions;
    }

    public void setAiInstructions(String aiInstructions) {
        this.aiInstructions = aiInstructions;
    }
}
