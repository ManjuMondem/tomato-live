# Tomato Live - System Architecture

## 1. Architecture Overview

Tomato Live follows a modular monolithic architecture using Spring Boot. Authentication, order management, payment processing, dispatch, tracking and customer support are separated into dedicated modules.

## 2. System Architecture Diagram

```mermaid
flowchart TD
    A[Customer] --> API[Spring Boot REST API]
    B[Restaurant] --> API
    C[Rider] --> API
    API --> JWT[JWT Authentication and Authorization]
    JWT --> OS[Order Service]
    JWT --> RS[Rider Service]
    JWT --> SS[Support Service]
    P[Mock Payment Provider] --> PS[Payment Service]
    PS --> DB[(PostgreSQL)]
    OS --> DB
    OS --> Q[Dispatch Jobs]
    Q --> DW[Async Dispatch Worker]
    DW --> DB
    DW --> R[(Redis)]
    RS --> R
    RS --> DB
    JWT --> TS[Tracking and ETA Service]
    TS --> R
    TS --> DB
    SS --> DB
```

## 3. Technology Stack

| Component | Technology |
|---|---|
| Backend | Java 21, Spring Boot |
| Authentication | Spring Security, JWT |
| Persistent storage | PostgreSQL |
| Rider location storage | Redis |
| Database migrations | Flyway |
| Background processing | Scheduled dispatch worker |
| Local infrastructure | Docker Compose |
| Deployment | Railway |
| API testing | Postman |

## 4. Data Model

| Table | Responsibility |
|---|---|
| users | User identity, credentials and roles |
| restaurants | Restaurant profiles and coordinates |
| riders | Rider capacity and active orders |
| orders | Order lifecycle, payment status and assignment |
| payment_events | Payment event deduplication |
| dispatch_jobs | Persistent background dispatch jobs |
| dispatch_offers | Rider offers, status and expiration |

UUIDs are used for primary identifiers across the main domain entities. Foreign keys maintain relationships between orders, customers, restaurants and riders.

## 5. Order State Machine

```mermaid
flowchart LR
    A[PLACED] --> B[ACCEPTED]
    B --> C[READY]
    C --> D[PICKED_UP]
    D --> E[DELIVERED]
```

Payment must succeed before restaurant acceptance. Service-layer validation controls state transitions and cancellation rules.

## 6. Idempotency

Order creation uses an Idempotency-Key header.

A unique constraint on customer ID and idempotency key prevents duplicate orders. A request hash detects attempts to reuse the same key with a different payload.

Payment event identifiers are stored to prevent repeated processing of the same event.

## 7. Asynchronous Dispatch

Dispatch jobs are persisted in PostgreSQL and processed by a background worker rather than performing the complete dispatch operation inside an HTTP request.

The worker identifies eligible riders using availability, location and capacity information.

Dispatch offers have an expiration timestamp. Expired or rejected offers can be retried.

## 8. Concurrency and Consistency

The design uses database transactions, pessimistic locking and uniqueness constraints to protect shared order and dispatch state.

Partial unique indexes restrict multiple pending or accepted offers for the same order.

Rider capacity constraints prevent active order counts from exceeding configured capacity.

These mechanisms are designed to prevent double assignment. Large-scale concurrent execution still requires dedicated integration and load testing.

## 9. Location Tracking and ETA

Rider coordinates are stored in Redis with expiration to reduce frequent writes to PostgreSQL.

The tracking service combines rider coordinates with delivery coordinates to estimate remaining distance and arrival time.

The current implementation exposes tracking information through a REST endpoint. Continuous SSE or WebSocket delivery is a future improvement.

## 10. Security

- JWT-based authentication
- Role-based authorization
- Password hashing
- Request validation
- Order ownership verification
- Environment-based secret configuration
- Shared-secret authentication for payment webhooks

The required HMAC-signed payment webhook contract remains a future improvement.

## 11. Customer Support

The support endpoint retrieves actual order information to answer customer questions. Responses are grounded in stored order and payment status.

Advanced LLM tool calling and delay classification require further development.

## 12. Deployment Architecture

```mermaid
flowchart TD
    U[API Clients] --> R[Railway Public HTTPS Endpoint]
    R --> S[Spring Boot Application]
    S --> P[(Railway PostgreSQL)]
    S --> C[(Railway Redis)]
```

The application is deployed as a single backend service connected to PostgreSQL and Redis. Database migrations are managed through Flyway.

## 13. Design Trade-offs

| Decision | Benefit | Limitation |
|---|---|---|
| Modular monolith | Simple development and deployment | Modules cannot scale independently |
| PostgreSQL-backed dispatch queue | Durable jobs and transactional consistency | Additional database workload |
| Redis location storage | Fast location updates | Expired location data must be handled |
| Database locking | Protects concurrent state changes | Lock contention under heavy load |
| JWT authentication | Stateless authentication | Token revocation requires additional mechanisms |
| REST tracking | Simple integration and testing | Requires polling instead of server-pushed updates |

## 14. Known Limitations and Future Improvements

- Implement continuous SSE-based tracking.
- Implement HMAC-SHA256 webhook verification.
- Align evaluation endpoint payloads with the required contract.
- Configure 30-second dispatch offer expiration.
- Implement 60-second rider inactivity detection.
- Improve nearest-rider queries using Redis GEO.
- Add automated concurrency tests and load simulation.
- Complete OpenAPI documentation.
- Extend AI support with tool calling and delay classification.

## 15. Verification

The deployed backend has been manually tested through Postman for authentication, order creation, payment processing, rider assignment, pickup, delivery, tracking, duplicate order handling and customer support.

Full automated evaluation and production-scale performance have not yet been verified.
