package fastclaims_backend.repository;

import fastclaims_backend.entity.ClaimsOfficer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClaimsOfficerRepository
        extends JpaRepository<ClaimsOfficer, Long> {
}