package fastclaims_backend.repository;

import fastclaims_backend.entity.InformationRequest;
import fastclaims_backend.enums.InformationRequestStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InformationRequestRepository
        extends JpaRepository<InformationRequest, Long> {

    List<InformationRequest> findByClaim_Id(Long claimId);

    boolean existsByClaim_IdAndStatus(
            Long claimId,
            InformationRequestStatus status);
}