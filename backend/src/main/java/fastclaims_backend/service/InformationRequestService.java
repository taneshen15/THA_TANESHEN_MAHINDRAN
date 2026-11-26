package fastclaims_backend.service;

import fastclaims_backend.kafka.ClaimEventMessage;
import org.springframework.context.ApplicationEventPublisher;
import java.util.UUID;

import fastclaims_backend.dto.*;
import fastclaims_backend.entity.*;
import fastclaims_backend.enums.*;
import fastclaims_backend.exception.ApiException;
import fastclaims_backend.repository.*;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class InformationRequestService {

    private final ClaimRepository claimRepository;
    private final InformationRequestRepository informationRepository;
    private final ApplicationEventPublisher eventPublisher;

    public InformationRequestService(
            ClaimRepository claimRepository,
            InformationRequestRepository informationRepository,
            ApplicationEventPublisher eventPublisher) {

        this.claimRepository = claimRepository;
        this.informationRepository = informationRepository;
        this.eventPublisher = eventPublisher;
    }

    // Officer requests additional information
    public InformationResponse requestInformation(
            Long claimId, RequestInformationDto dto) {

        Claim claim = findClaim(claimId);

        if (claim.getOfficer() == null ||
            !claim.getOfficer().getId().equals(dto.officerId())) {

            throw new ApiException(
                HttpStatus.FORBIDDEN,
                "Only the assigned officer can request information"
            );
        }

        if (claim.getStatus() != ClaimStatus.UNDER_REVIEW) {

            throw new ApiException(
                HttpStatus.CONFLICT,
                "Claim must be under review"
            );
        }

        InformationRequest request = new InformationRequest();

        request.setClaim(claim);
        request.setQuestion(dto.question());
        request.setStatus(InformationRequestStatus.PENDING);

        claim.setStatus(ClaimStatus.INFORMATION_REQUIRED);

        claimRepository.saveAndFlush(claim);

        InformationRequest savedRequest =
                informationRepository.saveAndFlush(request);

        publishEvent(
                claim,
                "INFORMATION_REQUESTED",
                "Claims officer requested additional information."
        );

        return InformationResponse.from(savedRequest);
    }

    // Claimant responds to information request
    public InformationResponse respond(
            Long claimId,
            Long requestId,
            RespondInformationDto dto) {

        Claim claim = findClaim(claimId);

        if (!claim.getClaimant().getId().equals(dto.claimantId())) {

            throw new ApiException(
                HttpStatus.FORBIDDEN,
                "Only the claim owner can respond"
            );
        }

        InformationRequest request = informationRepository
            .findById(requestId)
            .orElseThrow(() -> new ApiException(
                HttpStatus.NOT_FOUND,
                "Information request not found"
            ));

        if (!request.getClaim().getId().equals(claimId)) {

            throw new ApiException(
                HttpStatus.NOT_FOUND,
                "Information request does not belong to this claim"
            );
        }

        if (request.getStatus() != InformationRequestStatus.PENDING ||
            claim.getStatus() != ClaimStatus.INFORMATION_REQUIRED) {

            throw new ApiException(
                HttpStatus.CONFLICT,
                "Information request is no longer pending"
            );
        }

        request.setResponse(dto.response());
        request.setStatus(InformationRequestStatus.RESPONDED);
        request.setRespondedAt(LocalDateTime.now());

        informationRepository.saveAndFlush(request);

        claim.setStatus(ClaimStatus.UNDER_REVIEW);
        claimRepository.saveAndFlush(claim);

        publishEvent(
                claim,
                "INFORMATION_RESPONDED",
                "Claimant provided the requested information."
        );

        return InformationResponse.from(request);
    }

    // Retrieve information request history
    @Transactional(readOnly = true)
    public List<InformationResponse> getRequests(Long claimId) {

        findClaim(claimId);

        return informationRepository.findByClaim_Id(claimId)
            .stream()
            .map(InformationResponse::from)
            .toList();
    }

    private Claim findClaim(Long id) {

        return claimRepository.findById(id)
            .orElseThrow(() -> new ApiException(
                HttpStatus.NOT_FOUND,
                "Claim not found"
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