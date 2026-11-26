package fastclaims_backend.service;

import fastclaims_backend.kafka.ClaimEventMessage;
import org.springframework.context.ApplicationEventPublisher;
import java.util.UUID;

import fastclaims_backend.dto.*;
import fastclaims_backend.entity.*;
import fastclaims_backend.enums.ClaimStatus;
import fastclaims_backend.exception.ApiException;
import fastclaims_backend.repository.*;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class ClaimService {

    private final ClaimRepository claimRepository;
    private final ClaimantRepository claimantRepository;
    private final ClaimsOfficerRepository officerRepository;
    private final ApplicationEventPublisher eventPublisher;

    public ClaimService(
            ClaimRepository claimRepository,
            ClaimantRepository claimantRepository,
            ClaimsOfficerRepository claimsOfficerRepository,
            ApplicationEventPublisher eventPublisher) {

        this.claimRepository = claimRepository;
        this.claimantRepository = claimantRepository;
        this.officerRepository = claimsOfficerRepository;
        this.eventPublisher = eventPublisher;
    }

    // Submit a new claim
    public ClaimResponse submitClaim(SubmitClaimRequest request) {

        Claimant claimant = claimantRepository
            .findById(request.claimantId())
            .orElseThrow(() -> new ApiException(
                HttpStatus.NOT_FOUND,
                "Claimant not found"
            ));

        Claim claim = new Claim();

        claim.setClaimant(claimant);
        claim.setType(request.type());
        claim.setMarket(claimant.getMarket());
        claim.setIncidentDate(request.incidentDate());
        claim.setDescription(request.description());
        claim.setClaimedAmount(request.claimedAmount());

        claim.setEstimatedLiability(request.claimedAmount());
        claim.setStatus(ClaimStatus.SUBMITTED);

        Claim savedClaim = claimRepository.saveAndFlush(claim);

        publishEvent(
                savedClaim,
                "CLAIM_SUBMITTED",
                "A new insurance claim has been submitted."
        );

        return ClaimResponse.from(savedClaim);
    }

    // Retrieve a claim by ID
    @Transactional(readOnly = true)
    public ClaimResponse getClaim(Long id) {

        return ClaimResponse.from(findClaim(id));
    }

    // Retrieve and filter claims
    @Transactional(readOnly = true)
    public List<ClaimResponse> getClaims(
            Long claimantId,
            Long officerId,
            ClaimStatus status,
            Boolean unassigned) {

        return claimRepository.findAll()
            .stream()

            .filter(c -> claimantId == null ||
                c.getClaimant().getId().equals(claimantId))

            .filter(c -> officerId == null ||
                (c.getOfficer() != null &&
                 c.getOfficer().getId().equals(officerId)))

            .filter(c -> status == null ||
                c.getStatus() == status)

            .filter(c -> !Boolean.TRUE.equals(unassigned) ||
                c.getOfficer() == null)

            .map(ClaimResponse::from)
            .toList();
    }

    // Assign an officer to a claim
    public ClaimResponse assignClaim(
            Long id, AssignClaimRequest request) {

        Claim claim = findClaim(id);

        if (claim.getStatus() != ClaimStatus.SUBMITTED ||
                claim.getOfficer() != null) {

            throw new ApiException(
                HttpStatus.CONFLICT,
                "Claim is not available for assignment"
            );
        }

        ClaimsOfficer officer = officerRepository
            .findById(request.officerId())
            .orElseThrow(() -> new ApiException(
                HttpStatus.NOT_FOUND,
                "Claims officer not found"
            ));

        if (!officer.getMarket().equals(claim.getMarket())) {

            throw new ApiException(
                HttpStatus.FORBIDDEN,
                "Officer must belong to the claim's market"
            );
        }

        claim.setOfficer(officer);
        claim.setStatus(ClaimStatus.ASSIGNED);

        Claim savedClaim = claimRepository.saveAndFlush(claim);

        publishEvent(
                savedClaim,
                "CLAIM_ASSIGNED",
                "Claim assigned to a claims officer."
        );

        return ClaimResponse.from(savedClaim);
    }

    // Update claim status and assessment
    public ClaimResponse updateStatus(
            Long id, UpdateClaimStatusRequest request) {

        Claim claim = findClaim(id);

        if (claim.getOfficer() == null ||
            !claim.getOfficer().getId()
                .equals(request.officerId())) {

            throw new ApiException(
                HttpStatus.FORBIDDEN,
                "Only the assigned officer can update this claim"
            );
        }

        ClaimStatus current = claim.getStatus();
        ClaimStatus next = request.status();

        boolean validTransition = switch (current) {

            case ASSIGNED ->
                next == ClaimStatus.UNDER_REVIEW;

            case UNDER_REVIEW ->
                next == ClaimStatus.UNDER_REVIEW ||
                next == ClaimStatus.SETTLED ||
                next == ClaimStatus.REJECTED;

            default -> false;
        };

        if (!validTransition) {

            throw new ApiException(
                HttpStatus.CONFLICT,
                "Invalid status transition from "
                    + current + " to " + next
            );
        }

        if (request.assessmentNotes() != null) {
            claim.setAssessmentNotes(
                request.assessmentNotes()
            );
        }

        if (request.estimatedLiability() != null) {
            claim.setEstimatedLiability(
                request.estimatedLiability()
            );
        }

        if (next == ClaimStatus.SETTLED) {

            if (request.settlementAmount() == null ||
                request.settlementAmount().signum() <= 0) {

                throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "A positive settlement amount is required"
                );
            }

            if (request.settlementAmount()
                    .compareTo(claim.getClaimedAmount()) > 0) {

                throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Settlement cannot exceed the claimed amount"
                );
            }

            claim.setSettlementAmount(
                request.settlementAmount()
            );

            claim.setResolvedAt(LocalDateTime.now());
        }

        if (next == ClaimStatus.REJECTED) {

            if (request.decisionReason() == null ||
                request.decisionReason().isBlank()) {

                throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Rejection reason is required"
                );
            }

            claim.setResolvedAt(LocalDateTime.now());
        }

        if (request.decisionReason() != null) {
            claim.setDecisionReason(
                request.decisionReason()
            );
        }

        claim.setStatus(next);

        Claim savedClaim = claimRepository.saveAndFlush(claim);

        publishEvent(
                savedClaim,
                "CLAIM_" + savedClaim.getStatus().name(),
                "Claim status updated to " + savedClaim.getStatus().name()
        );

        return ClaimResponse.from(savedClaim);
    }

    // Internal helper method
    private Claim findClaim(Long id) {

        return claimRepository.findById(id)
            .orElseThrow(() -> new ApiException(
                HttpStatus.NOT_FOUND,
                "Claim not found: " + id
            ));
    }

    private void publishEvent(
            Claim claim,
            String eventType,
            String description) {

        eventPublisher.publishEvent(new ClaimEventMessage(
                UUID.randomUUID().toString(),
                claim.getId(),
                eventType,
                description,
                LocalDateTime.now()
        ));
    }
}