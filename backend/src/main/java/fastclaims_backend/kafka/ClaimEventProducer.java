package fastclaims_backend.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.event.TransactionPhase;
import tools.jackson.databind.ObjectMapper;

@Component
public class ClaimEventProducer {

    private static final Logger log =
            LoggerFactory.getLogger(ClaimEventProducer.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Value("${app.kafka.topic}")
    private String topic;

    public ClaimEventProducer(
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper) {

        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publishEvent(ClaimEventMessage event) {

        try {
            String message = objectMapper.writeValueAsString(event);

            kafkaTemplate.send(
                    topic,
                    event.claimId().toString(),
                    message
            ).whenComplete((result, exception) -> {

                if (exception == null) {
                    log.info("Kafka event published: {} for claim {}",
                            event.eventType(), event.claimId());
                } else {
                    log.error("Failed to publish Kafka event",
                            exception);
                }
            });

        } catch (Exception exception) {
            log.error("Failed to serialize claim event", exception);
        }
    }
}