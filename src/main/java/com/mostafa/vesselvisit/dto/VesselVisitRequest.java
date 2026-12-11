package com.mostafa.vesselvisit.dto;

import com.mostafa.vesselvisit.domain.VisitStatus;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * Payload for creating or replacing a vessel visit.
 */
public record VesselVisitRequest(

        @NotBlank(message = "vesselName is required")
        @Size(max = 80, message = "vesselName must be at most 80 characters")
        String vesselName,

        @NotBlank(message = "imoNumber is required")
        @Pattern(regexp = "^IMO\\d{7}$", message = "imoNumber must look like IMO1234567")
        String imoNumber,

        @NotBlank(message = "berthCode is required")
        @Size(max = 10, message = "berthCode must be at most 10 characters")
        String berthCode,

        @NotNull(message = "eta is required")
        LocalDateTime eta,

        @NotNull(message = "etd is required")
        LocalDateTime etd,

        @NotNull(message = "status is required")
        VisitStatus status
) {

    @AssertTrue(message = "etd must be after eta")
    public boolean isEtdAfterEta() {
        return eta == null || etd == null || etd.isAfter(eta);
    }
}
