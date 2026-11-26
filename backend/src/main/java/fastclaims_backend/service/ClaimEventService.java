package fastclaims_backend.service;

import fastclaims_backend.dto.ClaimEventResponse;
import fastclaims_backend.repository.ClaimEventRepository;
import fastclaims_backend.repository.ClaimRepository;
import fastclaims_backend.exception.ApiException;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClaimEventService {

    private final ClaimEventRepository claimEventRepository;
    private final ClaimRepository claimRepository;

    public ClaimEventService(
            ClaimEventRepository claimEventRepository,
            ClaimRepository claimRepository) {

        this.claimEventRepository = claimEventRepository;
        this.claimRepository = claimRepository;
    }

    @Transactional(readOnly = true)
    public List<ClaimEventResponse> getEvents(Long claimId) {

        if (!claimRepository.existsById(claimId)) {
            throw new ApiException(
                    HttpStatus.NOT_FOUND,
                    "Claim not found"
            );
        }

        return claimEventRepository
                .findByClaim_IdOrderByTimestampDesc(claimId)
                .stream()
                .map(ClaimEventResponse::from)
                .toList();
    }
}