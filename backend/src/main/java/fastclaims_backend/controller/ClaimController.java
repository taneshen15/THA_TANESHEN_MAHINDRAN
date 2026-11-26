package fastclaims_backend.controller;

import fastclaims_backend.dto.*;
import fastclaims_backend.enums.ClaimStatus;
import fastclaims_backend.service.ClaimService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    private final ClaimService claimService;

    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClaimResponse submitClaim(
            @Valid @RequestBody SubmitClaimRequest request) {

        return claimService.submitClaim(request);
    }

    @GetMapping
    public List<ClaimResponse> getClaims(

            @RequestParam(required = false) Long claimantId,
            @RequestParam(required = false) Long officerId,
            @RequestParam(required = false) ClaimStatus status,
            @RequestParam(required = false) Boolean unassigned) {

        return claimService.getClaims(
            claimantId,
            officerId,
            status,
            unassigned
        );
    }

    @GetMapping("/{id}")
    public ClaimResponse getClaim(@PathVariable Long id) {

        return claimService.getClaim(id);
    }

    @PostMapping("/{id}/assign")
    public ClaimResponse assignClaim(

            @PathVariable Long id,
            @Valid @RequestBody AssignClaimRequest request) {

        return claimService.assignClaim(id, request);
    }

    @PatchMapping("/{id}/status")
    public ClaimResponse updateStatus(

            @PathVariable Long id,
            @Valid @RequestBody UpdateClaimStatusRequest request) {

        return claimService.updateStatus(id, request);
    }
}