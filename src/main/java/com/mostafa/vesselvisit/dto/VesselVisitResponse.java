package com.mostafa.vesselvisit.dto;

import com.mostafa.vesselvisit.domain.VesselVisit;
import com.mostafa.vesselvisit.domain.VisitStatus;

import java.time.LocalDateTime;

/**
 * What the API returns for a vessel visit. Kept separate from the entity so the
 * database shape can change without breaking clients.
 */
public record VesselVisitResponse(
        Long id,
        String vesselName,
        String imoNumber,
        String berthCode,
        LocalDateTime eta,
        LocalDateTime etd,
        VisitStatus status
) {

    public static VesselVisitResponse from(VesselVisit visit) {
        return new VesselVisitResponse(
                visit.getId(),
                visit.getVesselName(),
                visit.getImoNumber(),
                visit.getBerthCode(),
                visit.getEta(),
                visit.getEtd(),
                visit.getStatus()
        );
    }
}
