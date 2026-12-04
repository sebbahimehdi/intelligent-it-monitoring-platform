# UDP Syslog ingestion

The Monitoring Service can receive UDP Syslog on a background thread. The receiver is disabled by default. When enabled, it parses RFC3164 and RFC5424 headers, maps the source IP and hostname into the existing `Log` entity, then calls the existing `LogService`. That keeps PostgreSQL persistence and Kafka publishing in the established pipeline; no database schema or REST endpoint changes are required.

Syslog priority is the PRI value in `<PRI>`, with severity calculated as `PRI % 8`:

| Syslog code | Syslog name | Detection severity |
| --- | --- | --- |
| 0-3 | Emergency, Alert, Critical, Error | CRITICAL |
| 4-5 | Warning, Notice | WARNING |
| 6-7 | Informational, Debug | INFO |

The generated event type is `SYSLOG_MESSAGE`. Hostname is the device name; if the message has no hostname, the UDP sender IP is used. The source IP and parsed message timestamp are saved on the log. An in-memory SHA-256 fingerprint filter suppresses successfully processed identical messages from the same source for 60 seconds, with a bounded cache of 10,000 entries. A failed persistence/publish attempt is not cached, so a retransmission can retry it. The filter is process-local and does not provide cross-restart deduplication. RFC3164 timestamps have no year or time zone, so the parser uses the current UTC year and interprets the time as UTC.

Malformed datagrams are logged and discarded. A persistence or Kafka error is logged per datagram, and the receiver continues with the next message. If binding fails, the receiver retries every three seconds without preventing the REST service from starting.

## Configuration

| Property | Environment variable | Default | Description |
| --- | --- | --- | --- |
| `monitoring.syslog.enabled` | `SYSLOG_ENABLED` | `false` | Enable the UDP receiver |
| `monitoring.syslog.port` | `SYSLOG_PORT` | `5140` | UDP port to bind |

## Test on Windows

In a PowerShell terminal, enable the receiver and start the existing Monitoring Service from `backend/monitoring-service`:

```powershell
$env:SYSLOG_ENABLED = "true"
$env:SYSLOG_PORT = "5140"
mvn spring-boot:run
```

From another PowerShell terminal, send RFC5424 and RFC3164 messages to loopback:

```powershell
$udp = [System.Net.Sockets.UdpClient]::new()
$destination = [System.Net.IPEndPoint]::new([System.Net.IPAddress]::Loopback, 5140)
$culture = [System.Globalization.CultureInfo]::GetCultureInfo('en-US')
$rfc3164Timestamp = [DateTime]::UtcNow.ToString('MMM dd HH:mm:ss', $culture)
$messages = @(
    '<131>1 2026-12-01T12:00:00Z Router-01 net 123 ID47 - Interface GigabitEthernet0/0 changed state to down',
    "<13>$rfc3164Timestamp Router-01 sshd: sample login event"
)
foreach ($message in $messages) {
    $bytes = [System.Text.Encoding]::UTF8.GetBytes($message)
    [void]$udp.Send($bytes, $bytes.Length, $destination)
}
$udp.Dispose()
```

Confirm receipt through the existing API:

```powershell
Invoke-RestMethod -Uri 'http://localhost:8081/api/logs' |
    Where-Object { $_.sourceService -eq 'syslog' } |
    Select-Object id, level, sourceIp, message
```

For Kafka verification, consume `network-logs` with the existing Kafka console consumer and check the Monitoring Service logs for the event acknowledgement. A `CRITICAL` event triggers the Detection Service's existing critical-event rule; `WARNING` events trigger an incident after three warnings from one device within 60 seconds.

## Packet Tracer note

Packet Tracer devices do not necessarily send Syslog directly to a Spring Boot host. Configure a reachable Syslog server/relay in the Packet Tracer topology and set the network device's Syslog destination to that server. Use a relay or a host-only/bridged network path when the simulator cannot route UDP packets to the host. The required Packet Tracer menu/CLI steps vary by device model and simulator version.
