package fastclaims_backend.controller;

import fastclaims_backend.repository.ClaimantRepository;
import fastclaims_backend.repository.ClaimsOfficerRepository;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class UserController {

    private final ClaimantRepository claimantRepository;
    private final ClaimsOfficerRepository officerRepository;

    public UserController(
            ClaimantRepository claimantRepository,
            ClaimsOfficerRepository officerRepository) {

        this.claimantRepository = claimantRepository;
        this.officerRepository = officerRepository;
    }

    public record UserSummary(
        Long id,
        String name,
        String market
    ) {}

    @GetMapping("/claimants")
    public List<UserSummary> getClaimants() {

        return claimantRepository.findAll()
            .stream()
            .map(c -> new UserSummary(
                c.getId(),
                c.getName(),
                c.getMarket()
            ))
            .toList();
    }

    @GetMapping("/officers")
    public List<UserSummary> getOfficers() {

        return officerRepository.findAll()
            .stream()
            .map(o -> new UserSummary(
                o.getId(),
                o.getName(),
                o.getMarket()
            ))
            .toList();
    }
}