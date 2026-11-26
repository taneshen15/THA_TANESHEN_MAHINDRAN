# FastClaims – Insurance Claims Management System

## 1. Project Overview

FastClaims is a full-stack insurance claims management application designed to simplify claim submission, assessment, tracking and resolution.

The platform allows claimants to submit insurance claims and provide additional information, while claims officers can manage assignments, assess claims and make settlement or rejection decisions. A central dashboard provides visibility into claim statistics, officer workload and outstanding financial liabilities.

The application is a locally hosted proof of concept developed within a time-constrained assessment.

## 2. Technology Stack

| Technology | Purpose |
|---|---|
| Angular 21 | Frontend application |
| Java 21 | Backend programming language |
| Spring Boot | REST API and business logic |
| Spring Data JPA | Database operations |
| H2 Database | Local relational database |
| Apache Kafka | Asynchronous event processing |
| Docker | Kafka container management |
| Maven | Backend dependency and build management |
| JUnit and Mockito | Automated unit testing |
| Postman | Manual API testing |
| Git | Version control |

## 3. Key Features

### Claimant Features

- Submit motor and property insurance claims.
- View and track claim status.
- Provide additional information when requested.
- View settlement and rejection decisions.
- View claim event history.

### Claims Officer Features

- View and filter insurance claims.
- Assign claims to officers within the same market.
- Review and assess claims.
- Update estimated financial liabilities.
- Request additional information.
- Settle or reject claims.
- View claim processing history.

### Management Dashboard

- Total, active, settled and rejected claims.
- Unassigned claims.
- Claims awaiting additional information.
- Average claim resolution time.
- Claims grouped by status, type and market.
- Individual officer workload.
- Outstanding liabilities and settled amounts by market and currency.

## 4. System Architecture

FastClaims uses a layered monolithic backend with event-driven processing.

The Angular frontend communicates with Spring Boot through REST APIs. Spring Boot handles business rules, validation and database transactions using Spring Data JPA and H2.

After successful claim transactions, lifecycle events are published to Apache Kafka. A Kafka consumer processes these events and stores them in the database for claim history tracking.

### Architecture Decisions

**Monolithic Backend**

A single backend service was selected to reduce deployment complexity and prioritise business functionality within the assessment time constraint. Internal responsibilities are separated into controllers, services, repositories, entities, DTOs and Kafka components.

**REST Communication**

REST APIs are used for operations requiring immediate confirmation, including claim submission, assignment, assessment and settlement.

**Kafka Communication**

Kafka is used for asynchronous claim lifecycle events. This separates event history processing from the main claim transaction and provides a foundation for future notification and analytics services.

**H2 Database**

A file-based H2 database was selected to simplify local setup while retaining relational data modelling and persistent storage.

**Frontend Architecture**

A shared Angular application was implemented for claimants and claims officers. A centralised API service manages communication with the backend.

## 5. Core Data Model

| Entity | Responsibility |
|---|---|
| Claimant | Stores claimant identity and market |
| ClaimsOfficer | Stores officer identity and market |
| Claim | Stores claim details, status, assessment and financial information |
| InformationRequest | Stores additional information requests and responses |
| ClaimEvent | Stores processed claim lifecycle events |

A claimant can submit multiple claims. A claims officer can manage multiple claims. Each claim can contain multiple information requests and lifecycle events.

## 6. Claim Lifecycle

The standard claim lifecycle is:

SUBMITTED → ASSIGNED → UNDER_REVIEW

From UNDER_REVIEW, a claim may:

- Remain UNDER_REVIEW while assessment details are updated.
- Move to INFORMATION_REQUIRED when further information is needed.
- Move to SETTLED when approved.
- Move to REJECTED when declined.

Once the claimant responds to an information request, the claim returns to UNDER_REVIEW.

Settled and rejected claims are treated as resolved claims.

## 7. Local Setup Instructions

### Prerequisites

- Java 21
- Node.js 22
- npm
- Docker Desktop
- Git

### Step 1 – Start Apache Kafka

From the project root:

```powershell
docker compose up -d
```

Create the Kafka topic if it does not already exist:

```powershell
docker exec fastclaims-kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --create --if-not-exists --topic claim-events --partitions 1 --replication-factor 1
```

### Step 2 – Start the Backend

Open a terminal from the project root:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Backend URL:

http://localhost:8080

### Step 3 – Start the Frontend

Open another terminal from the project root:

```powershell
cd frontend
npm.cmd ci
npm.cmd start -- --proxy-config proxy.conf.json
```

Frontend URL:

http://localhost:4200

Keep Kafka, Spring Boot and Angular running while using the application.

## 8. REST API Endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| GET | /api/claimants | Retrieve claimants |
| GET | /api/officers | Retrieve claims officers |
| GET | /api/claims | Retrieve claims |
| GET | /api/claims/{id} | Retrieve claim details |
| POST | /api/claims | Submit a claim |
| POST | /api/claims/{id}/assign | Assign an officer |
| PATCH | /api/claims/{id}/status | Update claim status and assessment |
| GET | /api/claims/{id}/information-requests | Retrieve information requests |
| POST | /api/claims/{id}/information-requests | Request additional information |
| POST | /api/claims/{id}/information-requests/{requestId}/respond | Respond to an information request |
| GET | /api/claims/{id}/events | Retrieve claim event history |
| GET | /api/dashboard | Retrieve dashboard statistics |

## 9. Demonstration Users

### Claimants

| ID | Name | Market |
|---|---|---|
| 1 | Adam Tan | Malaysia |
| 2 | Sarah Lim | Malaysia |
| 3 | Daniel Lee | Singapore |

### Claims Officers

| ID | Name | Market |
|---|---|---|
| 1 | James Wong | Malaysia |
| 2 | Priya Kumar | Malaysia |
| 3 | Michelle Chen | Singapore |

These are fictional demonstration users. Authentication is not implemented.

## 10. Business Rules

- Claims must contain valid submission details.
- Claimed amounts must be positive.
- Claims can only be assigned to officers within the same market.
- Only the assigned officer ID can perform assessment operations.
- Additional information requests must follow the permitted claim lifecycle.
- Only the associated claimant ID can respond to an information request.
- Settlement amounts cannot exceed the original claimed amount.
- Rejected claims require a decision reason.
- Resolved claims cannot be reassigned.
- Financial liabilities are reported separately by market and currency.

Identity-based business rules are demonstrated using supplied user IDs rather than authenticated sessions.

## 11. Testing

### Automated Backend Tests

Run from the backend directory:

```powershell
.\mvnw.cmd "-Dtest=ClaimServiceTest" test
```

Six automated unit tests were implemented using JUnit and Mockito. All six passed.

### Manual Testing

- REST API testing using Postman.
- Ten successful frontend integration checks.
- Nine successful final system checks.
- Complete claim submission, assessment and settlement workflow.
- Claim rejection workflow.
- Additional information request and response workflow.
- Invalid settlement and form validation.
- Kafka event processing.
- Dashboard statistics verification.

### Build Verification

Backend:

```powershell
.\mvnw.cmd clean package "-DskipTests"
```

Frontend:

```powershell
npm.cmd run build
```

Both builds completed successfully during development.

## 12. Known Limitations and Future Enhancements

- Implement authentication and role-based access control.
- Separate claimant and officer workspaces.
- Extend market coverage beyond the two demonstration markets.
- Implement automated email or in-app notifications.
- Support document and evidence attachments.
- Replace H2 with a production database such as PostgreSQL.
- Implement a transactional outbox for reliable event publishing.
- Configure persistent Kafka storage and production-level broker redundancy.
- Improve frontend modularity and TypeScript response interfaces.
- Expand automated integration and frontend test coverage.
- Introduce pagination and database-level dashboard aggregation.
- Improve real-time frontend updates using WebSockets or Server-Sent Events.

## 13. Development Approach

Backend functionality was prioritised before frontend development. The core claim lifecycle, validation rules, database operations and Kafka integration were implemented and tested before building the Angular interface.

The development process is documented in AI_WORKING_JOURNAL.md, including AI assistance, implementation decisions, troubleshooting and testing results.

Git commits document the incremental development of the application.

## 14. Usage

FastClaims is intended for local demonstration and assessment purposes only. It is not a production-ready insurance platform and is not intended for public hosting.