package fastclaims_backend.repository;

import fastclaims_backend.entity.Claim;
import fastclaims_backend.enums.ClaimStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ClaimRepository
        extends JpaRepository<Claim, Long> {

    List<Claim> findByClaimant_Id(Long claimantId);

    List<Claim> findByOfficer_Id(Long officerId);

    List<Claim> findByStatus(ClaimStatus status);

    List<Claim> findByOfficerIsNull();

    long countByStatus(ClaimStatus status);
}