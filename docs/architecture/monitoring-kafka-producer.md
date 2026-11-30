# Monitoring Service Kafka publishing

`POST /api/logs` requires the existing log fields `sourceService`, `level`, and `message`. To produce a detection event without changing the database schema, include `device` and `event` in the log's `rawPayload` JSON object. `severity` can also be supplied there; otherwise it is derived from `level` (`0-3` = `CRITICAL`, `4-5` = `WARNING`, `6-7` = `INFO`; `ERROR`/`FATAL` = `CRITICAL`; `WARN` = `WARNING`; `DEBUG`/`TRACE` = `INFO`).

Example request:

```json
{
  "sourceService": "network-monitor",
  "level": "WARNING",
  "message": "Interface GigabitEthernet0/0 changed state to down",
  "sourceIp": "192.168.1.1",
  "rawPayload": "{\"device\":\"Router-01\",\"event\":\"INTERFACE_DOWN\"}"
}
```

The service validates and converts the request, saves it to PostgreSQL, then synchronously waits for Kafka's send acknowledgement. The Kafka key is the event's `device`. Event ID uses `externalEventId` when provided and otherwise a generated UUID; timestamp uses `eventTimestamp` or the current UTC time. Source uses `sourceIp`, falling back to `sourceService`, and message is copied from the saved log input.

If PostgreSQL save fails, nothing is published. If Kafka publishing fails after the database save, the API returns HTTP 503 with the saved log ID in the response detail, and the error is logged. The database row remains saved; retrying the request may create a duplicate. This prototype does not implement a transaction spanning PostgreSQL and Kafka. Consider an outbox pattern if reliable eventual delivery and deduplication become requirements.

Kafka settings are externalizable with `KAFKA_BOOTSTRAP_SERVERS` (default `localhost:9092`), `KAFKA_TOPIC` (default `network-logs`), `KAFKA_SEND_TIMEOUT` (default `10s`), and `KAFKA_MAX_BLOCK_MS` (default `10000`).
