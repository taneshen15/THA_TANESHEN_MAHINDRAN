package fastclaims_backend.controller;

import fastclaims_backend.dto.ClaimEventResponse;
import fastclaims_backend.service.ClaimEventService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/claims/{claimId}/events")
public class ClaimEventController {

    private final ClaimEventService claimEventService;

    public ClaimEventController(
            ClaimEventService claimEventService) {

        this.claimEventService = claimEventService;
    }

    @GetMapping
    public List<ClaimEventResponse> getEvents(
            @PathVariable Long claimId) {

        return claimEventService.getEvents(claimId);
    }
}