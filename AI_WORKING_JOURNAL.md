# AI Working Journal — FastClaims

## Development Environment

The development environment was prepared before application development began.

| Software | Version | Purpose |
|---|---|---|
| Visual Studio Code | 1.148.0 | Code development |
| Java JDK | 21.0.13.1 | Backend development |
| Node.js | 22.23.5 | Frontend development environment |
| npm | 10.9.9 | Frontend dependency management |
| Angular CLI | 21.2.31 | Angular application development |
| Git | 2.56.1 | Version control |
| WSL | 2 | Linux environment for Docker |
| Docker | 29.9.3 | Container management |
| Docker Compose | 5.7.1 | Container configuration |
| Apache Kafka | 4.1.0 | Event-driven communication |
| Postman Web and Desktop Agent | — | API testing |

## Selected Technologies

- Spring Boot for backend development and REST APIs.
- Angular for frontend development.
- H2 for local database storage.
- Maven Wrapper for Java dependency management and builds.
- Apache Kafka for asynchronous event processing.

## Phase 1 — Project Structure and Git Initialisation

**Date:** 26 November 2026

**Task:** Establish the initial project structure and version control.

**Prompt:** Begin development using the agreed implementation plan and three-hour development target.

**AI Assistance:** AI suggested separating the frontend, backend and documentation into dedicated directories within a single Git repository.

**Proposed Approach:** Use a single repository to simplify development, version control and submission.

**Reasoning:** This reduces unnecessary complexity and makes the project easier to maintain and reproduce within the assessment time limit.

**Override:** Changed the AI-proposed application name from ClaimFlow to FastClaims based on personal preference.

**Verification:** Confirmed the Git repository was initialised and the README, AI working journal and .gitignore files were created.

## Phase 2 — Spring Boot Backend Setup

**Task:** Initialise the Spring Boot backend, configure H2 and establish REST API connectivity.

**Prompt:** Guide the setup of the backend using the selected technology stack.

**AI Assistance:** AI recommended the Spring Boot dependencies, generated the H2 database configuration and provided a REST health controller.

**Decision:** Used Spring Boot 4.x instead of the initially proposed Spring Boot 3.5.x due to version availability in Spring Initializr.

**Design Decision:** Selected file-based H2 storage to preserve data between application restarts.

**Correction:** The initial health controller encountered a startup error. AI identified a likely package declaration mismatch. The package declaration was corrected to match the generated project structure, and the application was rebuilt.

**Verification:** Spring Boot started successfully on port 8080. The health endpoint returned the expected JSON response through the browser and HTTP 200 OK through Postman.

## Phase 3 — Database Entities and Repositories

**Task:** Design and implement the database structure for FastClaims.

**Prompt:** Create the database entities, enums and repositories required for insurance claims management.

**AI Assistance:** AI generated five JPA entities, three enums and five repositories. AI also provided a data initialiser to populate the database with fictional claimants and claims officers.

**Decision:** Use a relational database model with separate entities for claims, claimants, claims officers, information requests and claim events.

**Reasoning:** Separating these entities reduces data duplication and supports relationships between claims, users and historical activities.

**Design Decisions:**

- Used BigDecimal for monetary values to avoid floating-point precision issues.
- Used enums to restrict claim types and statuses.
- Added optimistic locking to help prevent conflicting claim updates.
- Separated information requests from claims to preserve communication history.
- Added unique event identifiers to support duplicate-event protection during Kafka processing.
- Used conditional sample data initialisation to prevent duplicate users.

**Verification:** Spring Boot started successfully, Hibernate initialised the database schema, and the H2 console confirmed that the application tables and sample user records were created.

## Phase 4 — REST APIs and Claim Business Logic

**Task:** Implement REST APIs and business logic for the insurance claim lifecycle.

**Prompt:** Develop the DTOs, service layer, REST controllers and exception handling required for claim submission, assignment, assessment, settlement and rejection.

**AI Assistance:** AI generated the Java classes and provided Postman requests for functional testing.

**Design Decisions:**

- Used a layered architecture to separate controllers, business logic and database operations.
- Used Java records as DTOs to reduce boilerplate code.
- Implemented input validation and centralised exception handling.
- Restricted claim updates to the assigned officer.
- Implemented same-market officer assignment as a prototype business rule.
- Restricted status transitions to maintain a consistent claim lifecycle.
- Prevented settlement amounts from exceeding the claimed amount.
- Required a reason when rejecting claims.

**Correction:** A package declaration error occurred because a Java file was created in the incorrect folder. The developer independently corrected the file location.

**Verification:** Manual Postman testing confirmed successful claim submission, assignment, assessment, settlement and rejection. Invalid claim amounts returned HTTP 400, while invalid status transitions returned HTTP 409. SQL queries through the H2 console confirmed one settled claim and one rejected claim, both with assigned officers and resolution timestamps.

**Limitations:** User identities are simulated using user IDs rather than authentication. Claim filtering is performed in the service layer. Automated testing, information requests and Kafka integration remain pending.

## Phase 5 — Additional Information Requests
**TIME:** 1:10:08

**Task:** Implement communication between claimants and claims officers during claim assessment.

**Prompt:** Develop the DTOs, service layer and REST controller for requesting and responding to additional information.

**AI Assistance:** AI generated five Java classes and provided Postman requests for functional testing.

**Design Decisions:**

- Restricted information requests to the assigned claims officer.
- Restricted responses to the owner of the claim.
- Allowed one outstanding information request per claim at a time.
- Automatically changed the claim status to INFORMATION_REQUIRED when additional information was requested.
- Automatically restored the claim status to UNDER_REVIEW after the claimant responded.
- Preserved previous questions and responses in a separate database table.
- Used database transactions to maintain consistency between claim and information request records.

**Verification:** All manual Postman requests returned the expected responses. SQL queries through the H2 console confirmed that the question and claimant response were stored successfully, the information request status changed to RESPONDED, and the claim returned to UNDER_REVIEW.

**Limitations:** User identities remain simulated. Authentication, negative-path testing for information requests and Kafka event integration are pending.

## Phase 6 — Dashboard Statistics

**Stopwatch Start:** 01:10:00  
**Stopwatch Completion:** 01:17:20  
**Duration:** 7 minutes and 20 seconds

**Task:** Implement a dashboard API that calculates real-time statistics from the existing claims database.

**Prompt:** Develop the DTO, service and REST controller for dashboard statistics, officer workload, average resolution time and outstanding financial liability.

**AI Assistance:** AI generated three Java classes and provided instructions for API testing and database verification.

**Design Decisions:**

- Calculated dashboard statistics dynamically rather than using hardcoded values.
- Used Java Streams to filter, group and aggregate claim records.
- Calculated average resolution time using claim creation and resolution timestamps.
- Excluded settled and rejected claims from outstanding liability calculations.
- Separated financial amounts by market to avoid combining different currencies.
- Provided a single REST endpoint to retrieve all dashboard statistics.

**Correction:** An import error occurred while implementing DashboardController.java. The developer independently identified and corrected the issue.

**Verification:** Postman returned the expected dashboard statistics. An SQL query through the H2 console independently confirmed an outstanding liability of SGD 3,200 for the Singapore market.

**Limitations:** Dashboard calculations are performed in the service layer rather than through optimised database aggregation queries. Currency is inferred from the claim market instead of being stored explicitly.