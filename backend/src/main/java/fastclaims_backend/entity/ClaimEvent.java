package fastclaims_backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "claim_events")
public class ClaimEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String eventId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "claim_id", nullable = false)
    private Claim claim;

    @Column(nullable = false)
    private String eventType;

    @Column(nullable = false, length = 2000)
    private String description;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    public ClaimEvent() {}

    public ClaimEvent(String eventId, Claim claim,
                      String eventType, String description,
                      LocalDateTime timestamp) {
        this.eventId = eventId;
        this.claim = claim;
        this.eventType = eventType;
        this.description = description;
        this.timestamp = timestamp;
    }

    public Long getId() { return id; }
    public String getEventId() { return eventId; }
    public Claim getClaim() { return claim; }
    public String getEventType() { return eventType; }
    public String getDescription() { return description; }
    public LocalDateTime getTimestamp() { return timestamp; }
}