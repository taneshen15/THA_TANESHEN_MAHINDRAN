package fastclaims_backend.kafka;

import java.time.LocalDateTime;

public record ClaimEventMessage(
        String eventId,
        Long claimId,
        String eventType,
        String description,
        LocalDateTime timestamp
) {}