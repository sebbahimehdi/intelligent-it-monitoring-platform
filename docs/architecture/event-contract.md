# Event contract: topic `network-logs`

Status: Monitoring publishes this contract to `network-logs`; Detection classifies Syslog messages and emits incident contracts to `incidents` and `incident-notifications`.

Every message on the Kafka topic `network-logs` is one JSON object encoded in UTF-8.
The Kafka message key is the device name, so events from one device stay in order.

## Fields

| Field | Type | Required | Example | Notes |
| --- | --- | --- | --- | --- |
| device | string | yes | Router-01 | Device that raised the event |
| event | string | yes | INTERFACE_DOWN | UPPER_SNAKE_CASE event type |
| severity | string | yes | WARNING | INFO, WARNING or CRITICAL |
| eventId | string | yes | 3f2b8c1e-... | REST-generated events use a UUID; Syslog events use the duplicate-filter SHA-256 fingerprint |
| timestamp | string (ISO-8601, UTC) | yes | 2026-11-29T18:30:00Z | Event time, or ingestion time when absent |
| source | string | yes | 192.168.1.1 | Source IP when available, otherwise source service |
| message | string | yes | raw syslog line | Original or normalized log message |

Consumers should ignore fields they do not know. For UDP Syslog input, Monitoring initially emits `event: SYSLOG_MESSAGE`; Detection classifies matching message text into its supported event names.

## Example

{"device":"Router-01","event":"INTERFACE_DOWN","severity":"WARNING"}

## Known event types

| event | Usual severity |
| --- | --- |
| INTERFACE_DOWN | WARNING |
| PORT_DOWN | CRITICAL |
| LINK_FLAP | WARNING |
| HIGH_CPU | WARNING |
| PACKET_LOSS | WARNING |
| AUTH_FAILURE_BURST | CRITICAL |
| HEARTBEAT_OK | INFO |

Unmatched Syslog messages remain `SYSLOG_MESSAGE`. Detection creates incidents immediately for `CRITICAL` events, or after three `WARNING` events from the same device within 60 seconds. `INFO` events do not create incidents under the current rules; there is no separate manual-review queue in Detection.

## Incident notification contract: `incident-notifications`

When Detection persists a new incident, it publishes one UTF-8 JSON message to `incident-notifications`, keyed by device. The Notification Service validates and stores it. `eventId` is a UUID generated for the notification event; `incidentId` identifies the persisted Detection incident. The Notification Service enforces uniqueness on both IDs so Kafka redelivery does not create repeated notification history.

| Field | Type | Required | Notes |
| --- | --- | --- | --- |
| eventId | string (UUID) | yes | Unique notification-event ID |
| incidentId | integer | yes | Detection incident identifier |
| device | string | yes | Device associated with the incident |
| event | string | yes | Incident event type |
| severity | string | yes | INFO, WARNING or CRITICAL |
| message | string | yes | Human-readable incident reason |
| timestamp | string (ISO-8601) | yes | Incident opened time |

Example:

```json
{"eventId":"123e4567-e89b-12d3-a456-426614174000","incidentId":42,"device":"Router-01","event":"INTERFACE_DOWN","severity":"CRITICAL","message":"Interface Gi0/1 is down","timestamp":"2026-12-04T10:15:30Z"}
```

## AI decision contract: `decisions`

AI Agent consumes Detection incident JSON (`id`, `device`, `event`, `severity`, `reason`, `openedAt`) from `incidents`. It publishes the decision record below to `decisions`, keyed by device. `confidence` is optional and is included only when Ollama returns a finite value in the range 0 through 1.

```json
{"incidentId":42,"device":"Router-01","event":"INTERFACE_DOWN","diagnosis":"Interface is down","action":"RESTART_INTERFACE","status":"PENDING_APPROVAL","confidence":0.8}
```

The AI Agent's `GET /decisions` backing store is currently in memory and is cleared on process restart. Remediation consumes the same decision JSON and persists an action record; its current action schema does not store confidence.

## Syslog severity mapping

| Syslog level | severity |
| --- | --- |
| 0 to 3 | CRITICAL |
| 4 to 5 | WARNING |
| 6 to 7 | INFO |
