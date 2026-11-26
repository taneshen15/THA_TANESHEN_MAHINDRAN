package fastclaims_backend.entity;

import fastclaims_backend.enums.InformationRequestStatus;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "information_requests")
public class InformationRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "claim_id", nullable = false)
    private Claim claim;

    @Column(nullable = false, length = 2000)
    private String question;

    @Column(length = 4000)
    private String response;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private InformationRequestStatus status =
            InformationRequestStatus.PENDING;

    @Column(nullable = false)
    private LocalDateTime requestedAt;

    private LocalDateTime respondedAt;

    @PrePersist
    public void onCreate() {
        requestedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }

    public Claim getClaim() { return claim; }
    public void setClaim(Claim claim) {
        this.claim = claim;
    }

    public String getQuestion() { return question; }
    public void setQuestion(String question) {
        this.question = question;
    }

    public String getResponse() { return response; }
    public void setResponse(String response) {
        this.response = response;
    }

    public InformationRequestStatus getStatus() {
        return status;
    }

    public void setStatus(InformationRequestStatus status) {
        this.status = status;
    }

    public LocalDateTime getRequestedAt() {
        return requestedAt;
    }

    public LocalDateTime getRespondedAt() {
        return respondedAt;
    }

    public void setRespondedAt(LocalDateTime respondedAt) {
        this.respondedAt = respondedAt;
    }
}