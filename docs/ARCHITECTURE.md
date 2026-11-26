# FastClaims – System Architecture

## Architecture Overview

```mermaid
flowchart TD
    A[Claimant] --> C[Angular Frontend]
    B[Claims Officer] --> C
    C -->|REST HTTP| D[Spring Boot Controllers]
    D --> E[Business Logic Services]
    E --> F[JPA Repositories]
    F --> G[(H2 Database)]
    E -->|After Transaction Commit| H[Kafka Producer]
    H --> I[Kafka claim-events Topic]
    I --> J[Kafka Consumer]
    J --> F
```

## Entity Relationships

```mermaid
erDiagram
    CLAIMANT ||--o{ CLAIM : submits
    CLAIMS_OFFICER o|--o{ CLAIM : manages
    CLAIM ||--o{ INFORMATION_REQUEST : contains
    CLAIM ||--o{ CLAIM_EVENT : generates
```

## Claim Lifecycle

```mermaid
stateDiagram-v2
    [*] --> SUBMITTED
    SUBMITTED --> ASSIGNED
    ASSIGNED --> UNDER_REVIEW
    UNDER_REVIEW --> UNDER_REVIEW : Update assessment
    UNDER_REVIEW --> INFORMATION_REQUIRED
    INFORMATION_REQUIRED --> UNDER_REVIEW : Claimant responds
    UNDER_REVIEW --> SETTLED
    UNDER_REVIEW --> REJECTED
    SETTLED --> [*]
    REJECTED --> [*]
```

## Event Processing

```mermaid
sequenceDiagram
    participant UI as Angular
    participant API as Spring Boot
    participant DB as H2 Database
    participant K as Kafka
    participant C as Kafka Consumer

    UI->>API: Claim lifecycle request
    API->>API: Validate business rules
    API->>DB: Save claim changes
    DB-->>API: Transaction committed
    API->>K: Publish lifecycle event
    API-->>UI: HTTP response
    K->>C: Deliver event
    C->>DB: Store event history
    UI->>API: Refresh event history
    API->>DB: Retrieve events
    API-->>UI: Event history
```

The HTTP response does not depend on the Kafka consumer completing its work. Event history is eventually consistent.

Events use unique identifiers to support duplicate detection. Claim IDs are used as Kafka message keys to support ordering of events for the same claim.

Events are published after database transaction completion to avoid publishing events for rolled-back claim operations. However, database updates and Kafka publication are not atomic. A transactional outbox would improve reliability.

## Financial Liability

Outstanding liability is calculated from estimated liabilities of unresolved claims.

Settled and rejected claims are excluded from outstanding liability calculations.

Settled amounts are aggregated separately. Malaysia and Singapore use separate currencies to avoid combining incompatible monetary values.

## Scope and Trade-offs

The system uses a modular monolithic backend rather than independently deployed microservices. This reduces infrastructure complexity while maintaining separation of responsibilities.

Authentication, external notifications, document uploads, comprehensive market coverage and production infrastructure were excluded to prioritise a functional claim lifecycle within the assessment time constraint.