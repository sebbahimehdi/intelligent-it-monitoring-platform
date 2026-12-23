# Intelligent IT Monitoring Platform

Local development stack for network log ingestion, incident detection, and incident notifications. Backend services use Java 17 and Spring Boot 4.2.0, PostgreSQL/pgvector, and Kafka 4.1.2.

## Start the whole stack

Prerequisites: Docker Desktop with Docker Compose v2.20 or newer (the root Compose file uses `include`). On first use, copy `.env.example` to `.env` and set a local PostgreSQL password. Then run the one command from this repository root:

```powershell
Copy-Item .env.example .env # first run only; edit .env before starting
docker compose up -d --build
```

Compose automatically finds root `compose.yaml`, which includes `infrastructure/docker/docker-compose.yml`. Use the root command so Compose loads the root `.env`. If invoking the included file directly, preserve that project directory explicitly: `docker compose --project-directory . -f infrastructure/docker/docker-compose.yml up -d --build`.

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
| API Gateway | 8080/TCP | Routes frontend requests to the backend services |
| Monitoring Service | 8081/TCP, 5140/UDP | REST/syslog ingestion; PostgreSQL and `network-logs` Kafka publishing |
| Detection Service | 8082/TCP | Consumes `network-logs`, persists incidents, and publishes to `incidents` and `incident-notifications` |
| Notification Service | 8083/TCP | Consumes `incident-notifications` and persists notification history |
| Remediation Service | 8084/TCP | Consumes `decisions`, persists simulated actions, and exposes approval/rejection endpoints |
| AI Agent Service | 8085/TCP | Consumes `incidents`, calls Ollama, and publishes decisions; its current decision API store is in memory |
| PostgreSQL with pgvector | 5432 | Shared database; Detection owns its `detection` schema and Notification its `notifications` schema |
| Kafka | 9092 | Host clients use `localhost:9092`; application containers use the advertised `kafka:9092` listener. `kafka:29092` is the inter-broker listener. |
| Ollama | 11434 (container network) | Local model service used by the AI Agent |

Notification endpoints:

- `GET http://localhost:8083/api/notifications?page=0&size=20&sort=createdAt,desc`
- `GET http://localhost:8083/api/notifications/{id}`
- `PATCH http://localhost:8083/api/notifications/{id}/read`
- `GET http://localhost:8083/api/notifications/unread-count`

## Configuration

Set values in `.env` before startup. `.env.example` is a template and is not loaded automatically. `POSTGRES_PASSWORD` is required. Kafka external clients use `localhost:9092` by default; set `KAFKA_EXTERNAL_HOST` if clients run on another host. Monitoring Syslog UDP ingestion is disabled by default; use `SYSLOG_ENABLED=true` to enable it and `SYSLOG_PORT` to change the port (default 5140). The Monitoring Service REST API remains on port 8081.

The Monitoring Service uses `ddl-auto=validate` and has Flyway migration `V1__create_logs.sql` for a fresh database. For an existing non-empty public schema, `baseline-on-migrate=true` may baseline at the configured default version and skip V1; verify that `public.logs` already exists before starting with an existing volume. Detection, Notification, and Remediation create their service-owned schemas through Flyway.

## Kafka event contracts

The Monitoring Service publishes normalized events to `network-logs`. Detection creates incidents according to its existing rules and publishes incident events to both `incidents` and `incident-notifications`. Notification validates the latter contract and stores each event idempotently by event ID and incident ID. See [docs/architecture/event-contract.md](docs/architecture/event-contract.md).

Detection's publishers log and swallow Kafka send failures and there is no transactional outbox. A send failure can therefore leave a persisted incident without its downstream notification or AI event. A process crash after persistence but before the source Kafka offset is committed can also repeat incident persistence because Detection does not persist the source event ID as a uniqueness key.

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
