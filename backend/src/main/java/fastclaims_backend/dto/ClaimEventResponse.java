package fastclaims_backend.dto;

import fastclaims_backend.entity.ClaimEvent;
import java.time.LocalDateTime;

public record ClaimEventResponse(
        Long id,
        String eventId,
        Long claimId,
        String eventType,
        String description,
        LocalDateTime timestamp
) {

    public static ClaimEventResponse from(ClaimEvent event) {

        return new ClaimEventResponse(
                event.getId(),
                event.getEventId(),
                event.getClaim().getId(),
                event.getEventType(),
                event.getDescription(),
                event.getTimestamp()
        );
    }
}