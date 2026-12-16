# API Gateway

The Spring Cloud Gateway runs on port `8080`. It forwards requests to the existing backend APIs and returns their response status, headers, and body. Detection, AI Agent, and Remediation keep their native paths behind the public `/api` prefix.

| Gateway endpoint | Method(s) | Backend path |
| --- | --- | --- |
| `/api/logs`, `/api/logs/{id}` | `GET`, `POST` | Monitoring `:8081/api/logs/**` |
| `/api/incidents` | `GET` | Detection `:8082/incidents` |
| `/api/notifications` | `GET` | Notification `:8083/api/notifications` |
| `/api/notifications/{id}` | `GET` | Notification `:8083/api/notifications/{id}` |
| `/api/notifications/{id}/read` | `PATCH` | Notification `:8083/api/notifications/{id}/read` |
| `/api/notifications/unread-count` | `GET` | Notification `:8083/api/notifications/unread-count` |
| `/api/decisions` | `GET` | AI Agent `:8085/decisions` |
| `/api/actions` | `GET` | Remediation `:8084/actions` |
| `/api/actions/{id}/approve` | `POST` | Remediation `:8084/actions/{id}/approve` |
| `/api/actions/{id}/reject` | `POST` | Remediation `:8084/actions/{id}/reject` |
| `/actuator/health` | `GET` | Gateway health |

Notification paging query parameters, request bodies, response formats, and backend status codes pass through unchanged.

## CORS

Global CORS permits `GET`, `POST`, `PUT`, `PATCH`, `DELETE`, and `OPTIONS`, with arbitrary request headers and credentials. Local React origins default to `http://localhost:3000` and `http://localhost:5173`. Set `FRONTEND_CORS_ORIGIN_1` and `FRONTEND_CORS_ORIGIN_2` to the deployed frontend origins when using Compose.

## Run independently

From the repository root, with Java 17 and Maven installed:

```powershell
cd backend/api-gateway
$env:MONITORING_SERVICE_URI = "http://localhost:8081"
$env:DETECTION_SERVICE_URI = "http://localhost:8082"
$env:NOTIFICATION_SERVICE_URI = "http://localhost:8083"
$env:REMEDIATION_SERVICE_URI = "http://localhost:8084"
$env:AI_AGENT_SERVICE_URI = "http://localhost:8085"
mvn.cmd spring-boot:run
```

The target services must already be running at those addresses for proxied requests to succeed. Check the Gateway with `GET http://localhost:8080/actuator/health`.

## Run with Docker Compose

From the repository root:

```powershell
docker compose up -d --build api-gateway
```

Compose uses Docker DNS names such as `monitoring-service:8081`; it starts the required services as dependencies.

Gateway failures use a JSON body with `timestamp`, `status`, `error`, `message`, and `path`. Connection failures return `503`, downstream timeouts return `504`, and explicit `ResponseStatusException` statuses are retained.
