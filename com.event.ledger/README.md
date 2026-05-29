# Event Ledger API

A robust REST API designed to receive financial transaction events from upstream systems, handling out-of-order arrivals and guaranteeing idempotency.

## Prerequisites
- Java 17 (or higher)
- Maven 3.8+

## Tech Stack
- Java, Spring Boot 3, Spring Data JPA
- H2 In-Memory Database (No external setup required)
- JUnit 5 for Automated Testing

## How to Start the Application
Clone the repository and run the application locally using Maven:
\`\`\`bash
mvn spring-boot:run
\`\`\`
The server will start on `http://localhost:8080`.

## How to Run the Tests
Run the automated test suite covering idempotency and balance computation:
\`\`\`bash
mvn test
\`\`\`

## Engineering Decisions & Bonus Features Implemented
- **Concurrency & Idempotency:** The `EventService` leverages database primary key constraints and catches `DataIntegrityViolationException`. This ensures that even if two identical POST requests hit the server at the exact same millisecond, no duplicate records are created and the application doesn't crash.
- **Pagination:** The `GET /events` endpoint utilizes Spring Data's `Pageable` interface to prevent memory overload when fetching accounts with thousands of transactions.
- **API Documentation:** Integrated Springdoc OpenAPI. After starting the app, visit `http://localhost:8080/swagger-ui.html` to interact with the API via a web UI.
- **Global Error Handling:** Implemented a `@RestControllerAdvice` to intercept `@Valid` failures, ensuring clients receive clear, RFC-compliant JSON error messages rather than HTML stack traces.