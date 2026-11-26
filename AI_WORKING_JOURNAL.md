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

## Phase 7 – Apache Kafka Integration

**Start Time:** Approximately 01:17:20  
**Completion Time:** 02:07:20  
**Duration:** Approximately 50 minutes

### Objective

Implement event-driven communication using Apache Kafka to track claim lifecycle activities and maintain a persistent event history.

### AI Assistance

- Assisted in configuring Apache Kafka using Docker Compose.
- Generated the Kafka event message structure, producer and consumer.
- Assisted in integrating event publishing into the existing claim and information request services.
- Generated the event history API.
- Provided troubleshooting guidance and Postman testing instructions.

### Implementation

- Configured Apache Kafka and created the `claim-events` topic.
- Implemented JSON serialization and deserialization for Kafka messages.
- Configured event publishing after successful database transactions.
- Implemented unique event identifiers and duplicate event detection.
- Integrated seven claim lifecycle event types.
- Implemented persistent event storage in the H2 database.
- Created the event history REST API.

### Issues Encountered and Resolved

- Kafka initially failed to start due to a Docker volume permission issue. The custom storage configuration was removed to resolve the issue.
- A repository variable naming mismatch occurred in ClaimService.java. The constructor was corrected to match the existing repository declaration.
- An unused method warning appeared because the event publishing method had not been called. The relevant claim lifecycle methods were updated.
- VS Code displayed an unknown property warning for `app.kafka.topic`. This was identified as an intentional custom configuration property.

### Design Decisions

- Used the claim ID as the Kafka message key to support event ordering for individual claims.
- Used UUIDs to uniquely identify events and prevent duplicate database records.
- Published events after database transactions were committed to avoid generating events for unsuccessful operations.
- Kept event descriptions generic to minimise unnecessary exposure of claimant information.
- Returned event history in reverse chronological order.

### Testing and Verification

Successfully tested the following operations using Postman:

- Claim submission.
- Claim assignment.
- Claim status update.
- Additional information request.
- Claimant response.
- Claim settlement.
- Event history retrieval.

Verified successful Kafka producer and consumer operations through Spring Boot terminal logs. The event history API returned all six expected events for the tested claim.

### Known Limitations

- Kafka uses a single broker suitable for local development.
- Kafka messages may be lost when the container is recreated.
- Guaranteed event delivery is not implemented through a transactional outbox.
- Rejection event publishing and duplicate-message handling have not been independently tested.
- Claims created before Kafka integration do not have historical events automatically generated.

### Outcome

Successfully implemented and functionally verified asynchronous claim event processing using Apache Kafka, with persistent event history available through a REST API.

## Phase 8 – Automated Backend Testing

**Start Time:** Approximately 02:07:20  
**Completion Time:** 02:15:52  
**Duration:** Approximately 8 minutes and 32 seconds

### Objective

Implement automated unit tests to verify backend business rules, exception handling and event publishing behaviour.

### AI Assistance

- Assisted in developing automated unit tests using JUnit and Mockito.
- Provided guidance on mocking repository dependencies.
- Suggested test scenarios for claim validation and business rules.
- Provided Maven commands for executing automated tests.

### Implementation

Created ClaimServiceTest.java with six automated unit tests covering:

- Retrieval of nonexistent claims.
- Assignment of nonexistent claims.
- Prevention of event publishing during failed operations.
- Prevention of assignment for settled claims.
- Assignment to nonexistent claims officers.
- Prevention of cross-market claim assignments.

### Issues Encountered and Resolved

- An incorrect package import for ClaimStatus was identified.
- The developer corrected the import and successfully executed the tests again.

### Design Decisions

- Used Mockito to isolate service logic from external dependencies.
- Avoided modifying existing H2 database records during automated testing.
- Prioritised essential business rules and failure scenarios due to the assessment time constraint.

### Testing Results

- Total tests: 6
- Passed: 6
- Failures: 0
- Errors: 0
- Skipped: 0
- Maven build result: BUILD SUCCESS

### Known Limitations

- Automated testing primarily covers validation and failure scenarios.
- Successful claim lifecycle operations were verified through manual Postman testing.
- Comprehensive automated integration and frontend tests have not yet been implemented.

### Outcome

Successfully implemented and executed six automated backend unit tests, providing additional confidence in the application's business rules and exception handling.

## Phase 9 – Angular Frontend Development

**Start Time:** Approximately 02:15:52  
**Completion Time:** 02:26:52  
**Duration:** Approximately 11 minutes

### Objective

Develop a functional and visually presentable frontend for the FastClaims insurance claims management system.

### AI Assistance

- Provided Angular project initialisation commands.
- Assisted in configuring the Angular development proxy and HTTP client.
- Generated the API service for communication with Spring Boot.
- Assisted in developing the TypeScript logic, HTML templates and CSS styling.

### Implementation

- Initialised the Angular application.
- Created a custom dark-themed dashboard inspired by Creative Tim's Black Dashboard.
- Implemented navigation between dashboard, claim listing, claim submission and claim details.
- Implemented dashboard statistics, status charts, market liabilities and officer workload.
- Developed claim assessment forms, information request interfaces and event history displays.
- Configured responsive styling for different screen sizes.

### Design Decisions

- Used a custom dashboard rather than an external template to reduce development time.
- Used a single Angular component to simplify implementation within the assessment time constraint.
- Configured an Angular development proxy to communicate with the backend without introducing additional CORS configuration.
- Used a centralised API service to organise HTTP requests.

### Testing Results

- Angular application compiled successfully.
- Dashboard displayed actual backend statistics.
- Navigation between pages worked successfully.
- Frontend successfully connected to Spring Boot.

### Known Limitations

- TypeScript API response interfaces were not fully defined.
- Frontend components could be separated further for improved maintainability.
- Automated frontend tests were not implemented.

### Outcome

Successfully developed a functional Angular frontend for FastClaims.

---

## Phase 10 – Frontend and Backend Integration

**Start Time:** 02:26:52  
**Completion Time:** [Insert stopwatch time]  
**Duration:** [Insert duration]

### Objective

Verify communication between the Angular frontend, Spring Boot backend, H2 database and Apache Kafka.

### AI Assistance

- Provided structured end-to-end testing scenarios.
- Suggested expected results for each claim lifecycle operation.
- Assisted in verifying dashboard statistics and asynchronous Kafka event processing.

### Testing Results

All ten integration checks passed:

- Claim submission.
- Officer assignment.
- Market-specific officer selection.
- Starting claim review.
- Saving claim assessment.
- Requesting additional information.
- Submitting claimant responses.
- Claim settlement.
- Kafka event history display.
- Dashboard statistics updates.

### Design Decisions

- Displayed backend validation errors through the frontend.
- Implemented delayed event history refresh to accommodate asynchronous Kafka processing.
- Restricted available officer selections according to the claim's market.
- Used simulated claimant and officer identities for demonstration purposes.

### Known Limitations

- Authentication and production-level access control are not implemented.
- Kafka events may not appear immediately due to asynchronous processing.
- Integration testing was performed manually.

### Outcome

Successfully verified the complete claim lifecycle through the Angular frontend, including database updates, Kafka event processing and dashboard statistics.

## Phase 11 – Final System Testing

**Start Time:** Immediately after Phase 10 (exact time not recorded)  
**Completion Time:** 02:38:30  
**Combined Duration of Phases 10 and 11:** 11 minutes and 38 seconds

### Objective

Verify the reliability, validation, functionality and build readiness of the FastClaims application.

### AI Assistance

- Suggested additional testing scenarios for claim rejection and invalid settlements.
- Provided expected results for frontend validation.
- Provided commands for generating frontend and backend production builds.
- Assisted in establishing the final system testing checklist.

### Testing Results

All nine final system checks passed:

- Claim rejection.
- Kafka rejection event recording.
- Dashboard rejection statistics.
- Invalid settlement handling.
- Required field validation.
- Negative claim amount validation.
- Data retrieval after browser refresh.
- Angular production build.
- Spring Boot application packaging.

### Overall Testing Summary

- Automated backend unit tests: 6/6 passed.
- Frontend integration checks: 10/10 passed.
- Final system checks: 9/9 passed.
- Additional manual REST API testing was completed during earlier development phases.

### Known Limitations

- Automated frontend and comprehensive integration tests were not implemented.
- User identities are simulated rather than authenticated.
- Kafka operates using a single local broker.
- Database persistence across a backend restart was not independently tested during this phase.
- Spring Boot packaging was performed with tests skipped after the targeted unit tests had passed.

### Outcome

Successfully verified the implemented claim lifecycle, frontend integration, validation rules, dashboard statistics, Kafka event history and application build readiness.

## Phase 12 – Final Documentation and Submission Preparation

**Start Time:** 02:38:30  
**Documentation Completion Time:** 02:41:15  
**Documentation Duration:** 2 minutes and 45 seconds  
**Final Project Completion Time:** [Insert final stopwatch time]

### Objective

Complete the project documentation, review the assessment requirements and prepare the Git repository for submission.

### AI Assistance

- Assisted in preparing the README documentation.
- Generated architecture diagrams using Mermaid.
- Reviewed the original assessment requirements against the implemented functionality.
- Provided Git verification commands.
- Assisted in identifying technical limitations and future improvements.

### Implementation

- Completed README.md with project features, technology stack, setup instructions, API endpoints, testing results and known limitations.
- Created ARCHITECTURE.md with system architecture, entity relationships, claim lifecycle and Kafka event processing diagrams.
- Reviewed the AI working journal.
- Verified the nine existing incremental Git commits.
- Confirmed that no remote repository was configured.
- Checked that common generated files and local database files were excluded from Git.

### Prioritisation and Trade-offs

The backend was prioritised before frontend development. Core business functionality, database operations, validation and asynchronous event processing were implemented before the user interface.

A monolithic backend, file-based H2 database and shared Angular interface were selected to reduce implementation complexity within the three-hour target.

Production authentication, external notifications, document uploads and comprehensive market coverage were deferred to prioritise a functional and tested claim lifecycle.

### Final Testing Summary

- Automated backend unit tests: 6/6 passed.
- Frontend integration checks: 10/10 passed.
- Final system checks: 9/9 passed.
- Additional manual REST API tests completed successfully.
- Angular production build completed successfully.
- Spring Boot application packaging completed successfully.

### Final Reflection

AI was used extensively throughout development to assist with planning, code generation, troubleshooting, testing and documentation.

I directed the development process, selected implementation priorities, reviewed generated solutions, corrected implementation issues and manually verified application functionality.

The resulting application demonstrates full-stack development, REST API design, relational database modelling, asynchronous event processing and insurance claims management within a time-constrained development sprint.

FastClaims is a functional proof of concept rather than a production-ready insurance platform.