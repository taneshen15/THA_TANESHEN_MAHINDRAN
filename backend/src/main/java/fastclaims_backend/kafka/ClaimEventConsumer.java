package fastclaims_backend.kafka;

import fastclaims_backend.entity.Claim;
import fastclaims_backend.entity.ClaimEvent;
import fastclaims_backend.repository.ClaimRepository;
import fastclaims_backend.repository.ClaimEventRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.ObjectMapper;

@Component
public class ClaimEventConsumer {

    private static final Logger log =
            LoggerFactory.getLogger(ClaimEventConsumer.class);

    private final ClaimRepository claimRepository;
    private final ClaimEventRepository claimEventRepository;
    private final ObjectMapper objectMapper;

    public ClaimEventConsumer(
            ClaimRepository claimRepository,
            ClaimEventRepository claimEventRepository,
            ObjectMapper objectMapper) {

        this.claimRepository = claimRepository;
        this.claimEventRepository = claimEventRepository;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(
            topics = "${app.kafka.topic}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    @Transactional
    public void consumeEvent(String message) {

        ClaimEventMessage event = objectMapper.readValue(
                message, ClaimEventMessage.class);

        if (claimEventRepository.existsByEventId(event.eventId())) {
            log.info("Duplicate event ignored: {}", event.eventId());
            return;
        }

        Claim claim = claimRepository.findById(event.claimId())
                .orElseThrow(() -> new IllegalStateException(
                        "Claim not found: " + event.claimId()));

        ClaimEvent claimEvent = new ClaimEvent(
                event.eventId(),
                claim,
                event.eventType(),
                event.description(),
                event.timestamp()
        );

        claimEventRepository.saveAndFlush(claimEvent);

        log.info("Kafka event processed: {} for claim {}",
                event.eventType(), event.claimId());
    }
}