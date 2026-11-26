package fastclaims_backend.controller;

import fastclaims_backend.dto.*;
import fastclaims_backend.service.InformationRequestService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/claims/{claimId}/information-requests")
public class InformationRequestController {

    private final InformationRequestService informationService;

    public InformationRequestController(
            InformationRequestService informationService) {

        this.informationService = informationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InformationResponse requestInformation(

            @PathVariable Long claimId,
            @Valid @RequestBody RequestInformationDto request) {

        return informationService.requestInformation(
            claimId, request
        );
    }

    @PostMapping("/{requestId}/respond")
    public InformationResponse respond(

            @PathVariable Long claimId,
            @PathVariable Long requestId,
            @Valid @RequestBody RespondInformationDto request) {

        return informationService.respond(
            claimId, requestId, request
        );
    }

    @GetMapping
    public List<InformationResponse> getRequests(
            @PathVariable Long claimId) {

        return informationService.getRequests(claimId);
    }
}