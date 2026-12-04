# Intelligent IT Monitoring Platform

Local development stack for network log ingestion, incident detection, and incident notifications. Backend services use Java 17 and Spring Boot 4.2.0, PostgreSQL/pgvector, and Kafka 4.1.2.

## Start the whole stack

Prerequisites: Docker Desktop with Docker Compose v2.20 or newer (the root Compose file uses `include`). On first use, copy `.env.example` to `.env` and set a local PostgreSQL password. Then run the one command from this repository root:

```powershell
Copy-Item .env.example .env # first run only; edit .env before starting
docker compose up -d --build
```

Compose automatically finds root `compose.yaml`, which includes `infrastructure/docker/docker-compose.yml`. The same unified configuration can be run directly with `docker compose -f infrastructure/docker/docker-compose.yml up -d --build`.

If the legacy standalone Kafka stack is already running from `infrastructure/kafka/docker-compose.yml`, stop only those containers before starting the unified stack to free host port 9092: `docker compose -f infrastructure/kafka/docker-compose.yml down`. This retains its volume. The unified stack uses its own named Kafka volume. Do not use `down -v` unless you intend to delete persisted data.

Useful commands:

```powershell
docker compose ps
docker compose logs -f monitoring-service detection-service notification-service
docker compose down
```

## Services and ports

| Service | Host port | Purpose |
| --- | --- | --- |
| Monitoring Service | 8081/TCP, 5140/UDP | REST/syslog ingestion; PostgreSQL and `network-logs` Kafka publishing |
| Detection Service | 8082/TCP | Consumes `network-logs`, persists detected incidents and publishes `incident-notifications` |
| Notification Service | 8083/TCP | Consumes incidents and persists notification history |
| PostgreSQL with pgvector | 5432 | Shared database; Detection owns its `detection` schema and Notification its `notifications` schema |
| Kafka | 9092 | Host clients; backend containers use internal listener `kafka:29092` |

Notification endpoints:

- `GET http://localhost:8083/api/notifications?page=0&size=20&sort=createdAt,desc`
- `GET http://localhost:8083/api/notifications/{id}`
- `PATCH http://localhost:8083/api/notifications/{id}/read`
- `GET http://localhost:8083/api/notifications/unread-count`

## Configuration

Set values in `.env` before startup. `.env.example` is a template and is not loaded automatically. `POSTGRES_PASSWORD` is required. Kafka external clients use `localhost:9092` by default; set `KAFKA_EXTERNAL_HOST` if clients run on another host. Monitoring Syslog UDP ingestion is disabled by default; use `SYSLOG_ENABLED=true` to enable it and `SYSLOG_PORT` to change the port (default 5140). The Monitoring Service REST API remains on port 8081.

The existing Monitoring Service expects its `logs` table to exist because its JPA setting is `ddl-auto=validate`; no new migration is introduced for that existing schema. Keep/reuse the existing PostgreSQL data volume or provision that existing table before using a fresh database volume. Detection and Notification create their service-owned schemas through Flyway.

## Kafka event contracts

The Monitoring Service publishes normalized events to `network-logs`. Detection creates incidents according to its existing rules and publishes `{eventId, incidentId, device, event, severity, message, timestamp}` JSON to `incident-notifications`. Notification validates the contract and stores each event idempotently by event ID and incident ID. See [docs/architecture/event-contract.md](docs/architecture/event-contract.md).

Notification publishing from Detection is best effort to preserve existing incident persistence and event processing behavior. Kafka send failures are logged; the current design does not include an outbox, so a broker outage during publication can leave a persisted incident without a notification.

## Building and testing services

Run from each service directory with Java 17 and Maven:

```powershell
mvn -B test
mvn -B package
```

Dockerfiles build each service in a Maven/Java 17 stage and run the packaged jar in a Java 17 runtime image.

## Repository layout

```text
backend/monitoring-service/     # REST + optional UDP Syslog ingestion
backend/detection-service/      # network event consumer and incident detection
backend/notification-service/   # incident notification history API and consumer
infrastructure/docker/          # unified PostgreSQL, Kafka and service stack
infrastructure/kafka/           # legacy standalone Kafka setup
docs/architecture/              # event and ingestion contracts
```
