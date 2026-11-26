package fastclaims_backend.service;

import fastclaims_backend.dto.DashboardResponse;
import fastclaims_backend.entity.Claim;
import fastclaims_backend.enums.ClaimStatus;
import fastclaims_backend.repository.ClaimRepository;
import fastclaims_backend.repository.ClaimsOfficerRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final ClaimRepository claimRepository;
    private final ClaimsOfficerRepository officerRepository;

    public DashboardService(
            ClaimRepository claimRepository,
            ClaimsOfficerRepository officerRepository) {

        this.claimRepository = claimRepository;
        this.officerRepository = officerRepository;
    }

    public DashboardResponse getDashboard() {

        List<Claim> claims = claimRepository.findAll();

        long totalClaims = claims.size();

        long activeClaims = claims.stream()
            .filter(this::isActive)
            .count();

        long settledClaims = claims.stream()
            .filter(c -> c.getStatus() == ClaimStatus.SETTLED)
            .count();

        long rejectedClaims = claims.stream()
            .filter(c -> c.getStatus() == ClaimStatus.REJECTED)
            .count();

        long unassignedClaims = claims.stream()
            .filter(this::isActive)
            .filter(c -> c.getOfficer() == null)
            .count();

        long informationRequiredClaims = claims.stream()
            .filter(c -> c.getStatus() ==
                ClaimStatus.INFORMATION_REQUIRED)
            .count();

        // Average resolution time in hours
        double averageResolutionHours = claims.stream()
            .filter(c -> c.getResolvedAt() != null)
            .mapToDouble(c -> Duration.between(
                c.getCreatedAt(),
                c.getResolvedAt()
            ).toMillis() / 3600000.0)
            .average()
            .orElse(0.0);

        averageResolutionHours =
            Math.round(averageResolutionHours * 100.0) / 100.0;

        // Group claims by status
        Map<String, Long> claimsByStatus = claims.stream()
            .collect(Collectors.groupingBy(
                c -> c.getStatus().name(),
                Collectors.counting()
            ));

        // Include statuses with zero claims
        for (ClaimStatus status : ClaimStatus.values()) {
            claimsByStatus.putIfAbsent(status.name(), 0L);
        }

        // Group claims by type
        Map<String, Long> claimsByType = claims.stream()
            .collect(Collectors.groupingBy(
                c -> c.getType().name(),
                Collectors.counting()
            ));

        // Group claims by market
        Map<String, Long> claimsByMarket = claims.stream()
            .collect(Collectors.groupingBy(
                Claim::getMarket,
                Collectors.counting()
            ));

        // Calculate officer workload
        List<DashboardResponse.OfficerWorkload> workload =
            officerRepository.findAll()
                .stream()
                .map(officer -> {

                    List<Claim> assigned = claims.stream()
                        .filter(c -> c.getOfficer() != null)
                        .filter(c -> c.getOfficer().getId()
                            .equals(officer.getId()))
                        .toList();

                    long active = assigned.stream()
                        .filter(this::isActive)
                        .count();

                    return new DashboardResponse.OfficerWorkload(
                        officer.getId(),
                        officer.getName(),
                        officer.getMarket(),
                        active,
                        assigned.size() - active,
                        assigned.size()
                    );
                })
                .toList();

        // Calculate financial exposure by market
        Set<String> markets = new TreeSet<>(
            claimsByMarket.keySet()
        );

        markets.add("Malaysia");
        markets.add("Singapore");

        List<DashboardResponse.MarketLiability> liabilities =
            markets.stream()
                .map(market -> {

                    BigDecimal outstanding = claims.stream()
                        .filter(c -> c.getMarket().equals(market))
                        .filter(this::isActive)
                        .map(Claim::getEstimatedLiability)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                    BigDecimal settled = claims.stream()
                        .filter(c -> c.getMarket().equals(market))
                        .filter(c -> c.getStatus() ==
                            ClaimStatus.SETTLED)
                        .map(Claim::getSettlementAmount)
                        .filter(Objects::nonNull)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                    return new DashboardResponse.MarketLiability(
                        market,
                        getCurrency(market),
                        outstanding,
                        settled
                    );
                })
                .toList();

        return new DashboardResponse(
            totalClaims,
            activeClaims,
            settledClaims,
            rejectedClaims,
            unassignedClaims,
            informationRequiredClaims,
            averageResolutionHours,
            claimsByStatus,
            claimsByType,
            claimsByMarket,
            workload,
            liabilities
        );
    }

    private boolean isActive(Claim claim) {

        return claim.getStatus() != ClaimStatus.SETTLED &&
               claim.getStatus() != ClaimStatus.REJECTED;
    }

    private String getCurrency(String market) {

        return switch (market) {
            case "Malaysia" -> "MYR";
            case "Singapore" -> "SGD";
            default -> "UNKNOWN";
        };
    }
}