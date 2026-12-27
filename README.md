# Tomato Live 🍅

A food delivery backend that manages orders, payments, rider assignment, location tracking and customer support.

## Live Deployment

https://tomato-live-production-20432023.up.railway.app

## Tech Stack

- Java 21
- Spring Boot
- Spring Security and JWT
- PostgreSQL
- Redis
- Flyway
- Docker Compose
- Maven
- Railway

## Features

- JWT authentication and role-based authorization
- Order state machine and idempotent order creation
- Asynchronous rider dispatch
- Rider capacity management
- Rider location storage using Redis
- Order tracking and ETA calculation
- Idempotent payment webhook processing
- Order-data-based customer support

## Local Setup

Prerequisites: Java 21, Docker and Git.

```bash
git clone https://github.com/ManjuMondem/tomato-live.git
cd tomato-live
docker compose up -d
```

Configure database, Redis, JWT, payment webhook and evaluation environment variables according to the application configuration.

Example secret variables (replace placeholders locally):

```env
JWT_SECRET=<base64-encoded-secret>
PAYMENT_WEBHOOK_SECRET=<webhook-secret>
```

Start the application on Windows:

```bash
mvnw.cmd spring-boot:run
```

Local server: http://localhost:8081

## API Endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| POST | /api/auth/register | Registration |
| POST | /api/auth/login | Authentication |
| GET | /api/auth/me | User profile |
| POST | /api/orders | Create order |
| GET | /api/orders/{id} | Order details |
| POST | /api/orders/{id}/status | Update order status |
| PUT | /api/rider/location | Update location |
| GET | /api/rider/profile | Rider profile |
| GET | /api/riders/{id}/offers | Dispatch offers |
| POST | /api/riders/{id}/offers/{offerId}/accept | Accept offer |
| GET | /api/orders/{id}/track | Tracking and ETA |
| POST | /api/payments/webhook | Payment processing |
| POST | /api/support/ask | Customer support |
| POST | /api/eval/actors | Evaluation actors |
| GET | /actuator/health | Health check |

## Test Accounts

Use the evaluation actor endpoint, when enabled and authorized, to generate customer, restaurant and rider accounts with JWT tokens.

## Testing

Manually tested using Postman against the Railway deployment, including order creation, payment processing, rider assignment, pickup, delivery, tracking and duplicate request handling.

## Known Limitations

- Tracking currently uses JSON responses rather than continuous SSE.
- Payment webhook signature format requires further alignment with the evaluation contract.
- Rider expiry and dispatch timeout require adjustment.
- Large-scale concurrency testing remains pending.
- OpenAPI documentation and automated test contract compatibility require further verification.

## AI Usage

ChatGPT was used for implementation guidance, code generation, debugging, API testing assistance and documentation.

## Future Improvements

- SSE-based live tracking
- HMAC-signed payment webhooks
- Redis GEO-based rider discovery
- Automated concurrency and integration tests
- Improved support and delay classification
