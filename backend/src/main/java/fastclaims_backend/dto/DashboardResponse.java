package fastclaims_backend.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record DashboardResponse(

    long totalClaims,
    long activeClaims,
    long settledClaims,
    long rejectedClaims,
    long unassignedClaims,
    long informationRequiredClaims,

    double averageResolutionHours,

    Map<String, Long> claimsByStatus,
    Map<String, Long> claimsByType,
    Map<String, Long> claimsByMarket,

    List<OfficerWorkload> officerWorkload,
    List<MarketLiability> marketLiabilities

) {

    public record OfficerWorkload(
        Long officerId,
        String officerName,
        String market,
        long activeClaims,
        long resolvedClaims,
        long totalAssignedClaims
    ) {}

    public record MarketLiability(
        String market,
        String currency,
        BigDecimal outstandingLiability,
        BigDecimal totalSettledAmount
    ) {}
}