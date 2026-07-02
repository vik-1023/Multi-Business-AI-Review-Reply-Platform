package com.reviewreply.aireply.dto;

import com.reviewreply.common.enums.BrandTone;
import jakarta.validation.constraints.NotNull;

public class AdjustToneRequest {

    @NotNull(message = "Tone is required")
    private BrandTone tone;

    public BrandTone getTone() {
        return tone;
    }

    public void setTone(BrandTone tone) {
        this.tone = tone;
    }
}
