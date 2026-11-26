package fastclaims_backend.dto;

import fastclaims_backend.entity.Claim;
import fastclaims_backend.enums.ClaimStatus;
import fastclaims_backend.enums.ClaimType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record ClaimResponse(

    Long id,
    Long claimantId,
    String claimantName,
    Long officerId,
    String officerName,
    ClaimType type,
    ClaimStatus status,
    String market,
    LocalDate incidentDate,
    String description,
    BigDecimal claimedAmount,
    BigDecimal estimatedLiability,
    BigDecimal settlementAmount,
    String assessmentNotes,
    String decisionReason,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    LocalDateTime resolvedAt

) {

    public static ClaimResponse from(Claim claim) {

        return new ClaimResponse(
            claim.getId(),
            claim.getClaimant().getId(),
            claim.getClaimant().getName(),

            claim.getOfficer() == null
                ? null : claim.getOfficer().getId(),

            claim.getOfficer() == null
                ? null : claim.getOfficer().getName(),

            claim.getType(),
            claim.getStatus(),
            claim.getMarket(),
            claim.getIncidentDate(),
            claim.getDescription(),
            claim.getClaimedAmount(),
            claim.getEstimatedLiability(),
            claim.getSettlementAmount(),
            claim.getAssessmentNotes(),
            claim.getDecisionReason(),
            claim.getCreatedAt(),
            claim.getUpdatedAt(),
            claim.getResolvedAt()
        );
    }
}