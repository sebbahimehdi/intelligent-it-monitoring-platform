# Event contract: topic `network-logs`

Status: implemented for `network-logs`; incident notification contract implemented as described below.

Every message on the Kafka topic `network-logs` is one JSON object encoded in UTF-8.
The Kafka message key is the device name, so events from one device stay in order.

## Fields

| Field | Type | Required | Example | Notes |
| --- | --- | --- | --- | --- |
| device | string | yes | Router-01 | Device that raised the event |
| event | string | yes | INTERFACE_DOWN | UPPER_SNAKE_CASE event type |
| severity | string | yes | WARNING | INFO, WARNING or CRITICAL |
| eventId | string (UUID) | planned | 3f2b8c1e-... | Unique id of the event |
| timestamp | string (ISO-8601, UTC) | planned | 2026-11-29T18:30:00Z | When the event happened |
| source | string | optional | packet-tracer | Where the event came from |
| message | string | optional | raw syslog line | Original log line, kept for the AI agent |

Fields marked planned may be absent from older `network-logs` producers. Consumers must ignore fields they do not know.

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

An unknown event type is not an error: it is routed to manual review.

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

## Syslog severity mapping (for the future log parser)

| Syslog level | severity |
| --- | --- |
| 0 to 3 | CRITICAL |
| 4 to 5 | WARNING |
| 6 to 7 | INFO |
