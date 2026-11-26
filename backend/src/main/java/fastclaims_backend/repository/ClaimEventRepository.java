package fastclaims_backend.repository;

import fastclaims_backend.entity.ClaimEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClaimEventRepository
        extends JpaRepository<ClaimEvent, Long> {

    List<ClaimEvent> findByClaim_IdOrderByTimestampDesc(
            Long claimId);

    boolean existsByEventId(String eventId);
}