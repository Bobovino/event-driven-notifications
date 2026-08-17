# Event-Driven Notifications

A notification service that decouples "accept the request" from "deliver the message" using
RabbitMQ, with a scheduled job that retries failed deliveries — plus a fully documented OpenAPI/
Swagger contract.

## Stack

- Java 21, Spring Boot 4, Spring Data JPA, PostgreSQL
- Spring AMQP (RabbitMQ)
- `springdoc-openapi` for OpenAPI 3 + Swagger UI
- `@Scheduled` for the retry loop
- JUnit 5, Mockito, Testcontainers (Postgres + RabbitMQ), Awaitility

## How it works

1. `POST /api/notifications` validates the request, saves a `Notification` as `PENDING`, and
   publishes a `NotificationCreatedEvent` to `notifications.exchange` (routing key
   `notification.created`) — the HTTP response returns immediately, before delivery happens.
2. `NotificationListener` (`@RabbitListener`) consumes the event asynchronously and calls
   `NotificationSender`, which simulates a delivery provider. The notification is marked `SENT` or
   `FAILED` accordingly (addresses containing `"fail"` deterministically bounce, so the retry path
   is testable without randomness).
3. `RetryScheduler` (`@Scheduled`, default every 60s, configurable via
   `notifications.retry-interval-ms`) re-publishes any `FAILED` notification with fewer than 3
   attempts, so transient failures self-heal without another API call.

```
POST /api/notifications ──▶ save PENDING ──▶ publish event ──▶ 201 response
                                                   │
                                                   ▼
                                        RabbitMQ (notifications.exchange)
                                                   │
                                                   ▼
                                  NotificationListener ──▶ NotificationSender ──▶ SENT / FAILED
                                                                                       │
                                                                     RetryScheduler ◀──┘ (re-publish if attempts < 3)
```

## API & docs

Swagger UI: `http://localhost:8080/swagger-ui.html` · OpenAPI JSON: `/v3/api-docs`

| Method | Path                      | Description                          |
|--------|---------------------------|----------------------------------------|
| POST   | `/api/notifications`      | Queue a notification for delivery      |
| GET    | `/api/notifications`      | List all notifications                 |
| GET    | `/api/notifications/{id}` | Check a notification's delivery status |

```bash
curl -X POST localhost:8080/api/notifications \
  -H 'Content-Type: application/json' \
  -d '{"recipientEmail":"ada@example.com","subject":"Welcome","body":"Hi Ada"}'
```

## Running locally

Copy `.env.example` to `.env` and fill in real values (`.env` is gitignored):

```bash
cp .env.example .env
docker compose up --build
```

Starts Postgres, RabbitMQ (management UI at `:15672`, guest/guest), and the app (`:8080`).

## Tests

```bash
./gradlew test
```

- `service/NotificationSenderTest` — unit tests for the deterministic bounce rule
- `service/NotificationServiceTest` — Mockito tests for the create/deliver/retry state machine
- `controller/NotificationControllerTest` — `@WebMvcTest` slice for validation and error mapping
- `integration/NotificationFlowIntegrationTest` — end-to-end: POST a notification against real
  PostgreSQL + RabbitMQ containers, then poll (via Awaitility) until the async listener marks it
  `SENT`; also asserts `/v3/api-docs` is served

## CI

`.github/workflows/ci.yml` runs `./gradlew build` on every push and PR (GitHub's Ubuntu runners
have Docker, so the Testcontainers tests run there).
