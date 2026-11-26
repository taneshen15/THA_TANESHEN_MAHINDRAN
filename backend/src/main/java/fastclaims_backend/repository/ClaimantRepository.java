package fastclaims_backend.repository;

import fastclaims_backend.entity.Claimant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClaimantRepository
        extends JpaRepository<Claimant, Long> {
}