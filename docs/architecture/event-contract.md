# Event contract: topic `network-logs`

Status: draft v0.1 (to be agreed by both developers)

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

Fields marked planned are not sent by the prototype yet. Consumers must ignore fields they do not know.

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

## Syslog severity mapping (for the future log parser)

| Syslog level | severity |
| --- | --- |
| 0 to 3 | CRITICAL |
| 4 to 5 | WARNING |
| 6 to 7 | INFO |