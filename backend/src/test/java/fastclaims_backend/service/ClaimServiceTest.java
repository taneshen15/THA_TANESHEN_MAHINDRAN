package fastclaims_backend.service;

import fastclaims_backend.dto.AssignClaimRequest;
import fastclaims_backend.entity.Claim;
import fastclaims_backend.exception.ApiException;
import fastclaims_backend.repository.ClaimRepository;
import fastclaims_backend.repository.ClaimantRepository;
import fastclaims_backend.repository.ClaimsOfficerRepository;
import fastclaims_backend.enums.ClaimStatus;
import fastclaims_backend.entity.Claimant;
import fastclaims_backend.entity.ClaimsOfficer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ClaimServiceTest {

    private ClaimRepository claimRepository;
    private ClaimantRepository claimantRepository;
    private ClaimsOfficerRepository officerRepository;
    private ApplicationEventPublisher eventPublisher;
    private ClaimService claimService;

    @BeforeEach
    void setUp() {

        claimRepository = mock(ClaimRepository.class);
        claimantRepository = mock(ClaimantRepository.class);
        officerRepository = mock(ClaimsOfficerRepository.class);
        eventPublisher = mock(ApplicationEventPublisher.class);

        claimService = new ClaimService(
                claimRepository,
                claimantRepository,
                officerRepository,
                eventPublisher
        );
    }

    @Test
    void shouldRejectNonExistingClaim() {

        when(claimRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(ApiException.class,
                () -> claimService.getClaim(999L));
    }

    @Test
    void shouldRejectAssignmentForNonExistingClaim() {

        when(claimRepository.findById(999L))
                .thenReturn(Optional.empty());

        AssignClaimRequest request =
                new AssignClaimRequest(1L);

        assertThrows(ApiException.class,
                () -> claimService.assignClaim(999L, request));

        verifyNoInteractions(eventPublisher);
    }

    @Test
    void shouldNotPublishEventWhenRetrievingClaimFails() {

        when(claimRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(ApiException.class,
                () -> claimService.getClaim(999L));

        verifyNoInteractions(eventPublisher);

        verify(claimRepository, never())
                .saveAndFlush(any(Claim.class));
    }

    @Test
    void shouldRejectAssignmentOfSettledClaim() {

        Claim claim = mock(Claim.class);

        when(claim.getStatus())
                .thenReturn(ClaimStatus.SETTLED);

        when(claimRepository.findById(1L))
                .thenReturn(Optional.of(claim));

        assertThrows(ApiException.class,
                () -> claimService.assignClaim(
                        1L, new AssignClaimRequest(1L)));

        verifyNoInteractions(eventPublisher);
    }

    @Test
    void shouldRejectAssignmentToNonExistingOfficer() {

        Claim claim = mock(Claim.class);

        when(claim.getStatus())
                .thenReturn(ClaimStatus.SUBMITTED);

        when(claimRepository.findById(1L))
                .thenReturn(Optional.of(claim));

        when(officerRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(ApiException.class,
                () -> claimService.assignClaim(
                        1L, new AssignClaimRequest(999L)));

        verifyNoInteractions(eventPublisher);
    }

    @Test
    void shouldRejectCrossMarketAssignment() {

        Claim claim = mock(Claim.class);
        ClaimsOfficer officer = mock(ClaimsOfficer.class);

        when(claim.getStatus())
                .thenReturn(ClaimStatus.SUBMITTED);

        when(claim.getMarket()).thenReturn("Malaysia");
        when(officer.getMarket()).thenReturn("Singapore");

        when(claimRepository.findById(1L))
                .thenReturn(Optional.of(claim));

        when(officerRepository.findById(1L))
                .thenReturn(Optional.of(officer));

        assertThrows(ApiException.class,
                () -> claimService.assignClaim(
                        1L, new AssignClaimRequest(1L)));

        verifyNoInteractions(eventPublisher);

        verify(claimRepository, never())
                .saveAndFlush(any(Claim.class));
    }
}