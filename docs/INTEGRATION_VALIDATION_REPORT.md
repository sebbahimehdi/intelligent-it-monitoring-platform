# INTEL-IT Integration Validation Report

## Scope and current state

This report covers the checked-out `main` branch and the local working tree. `git fetch origin` completed; `main` matched `origin/main` at `a7f95af`. The working tree already contained uncommitted frontend redesign files. They were preserved and not edited during this audit.

During the initial source audit, no Docker containers were started, stopped, rebuilt, or removed. A subsequent live validation was explicitly approved and performed in stages; its current state and evidence are recorded below. The local `.env` was not edited. `SYSLOG_ENABLED=true` was supplied only to the PowerShell process that started Monitoring and then removed from that process.

Status labels below use only `VERIFIED`, `FAILED`, `BLOCKED`, and `NOT TESTED`. “Verified” can mean source/configuration or an isolated test; the evidence column says which. It does not imply that a live dependency was tested.

## The 24 integration steps

| # | Phase / step | Status | Evidence and result |
|---:|---|---|---|
| 1 | Inspect current branch and working tree | VERIFIED | On `main`, matching `origin/main` at `a7f95af`. Six frontend redesign paths were already modified/untracked and left untouched. |
| 2 | Refresh remotes and inspect branch history | VERIFIED | `git fetch origin` completed. `feature/kafka-network-log-producer` is contained in `main`. `feature/api-gateway` diverges (3 commits behind, 2 ahead); its two unique commits add the Gateway POM and application entry point, both present in the current, more complete Gateway. |
| 3 | Choose integration strategy and preserve contributions | VERIFIED | No merge was needed, so no branch was created and no merge/conflict resolution was performed. Existing developer changes remain intact. |
| 4 | Validate the root Compose entry point and service graph | VERIFIED | Root `compose.yaml` includes `infrastructure/docker/docker-compose.yml`. `docker compose config --services` listed ten services; `docker compose config --quiet` succeeded. |
| 5 | Inspect images, port mappings, and Docker configuration | VERIFIED | Compose declares PostgreSQL `pgvector:pg16`, Kafka `apache/kafka:4.1.2`, Ollama, and service ports 8080–8085 plus UDP 5140. Kafka maps host 9092 to container 9093; backend clients use the advertised `kafka:9092` listener. |
| 6 | Inspect actual container state | VERIFIED | Read-only Compose status showed all ten project containers exited. No container action was taken in this audit. |
| 7 | Compare database migrations with entities | VERIFIED | Static mappings align for Monitoring `public.logs` (including JSONB `raw_payload`), Detection `detection.incidents`, Notification `notifications.notifications`, and Remediation `remediation.action_log` / `action_settings`. |
| 8 | Query live PostgreSQL and verify applied Flyway history | VERIFIED | Read-only `information_schema` query found the expected Monitoring, Detection, Notification, and Remediation tables. Read-only Flyway queries returned successful histories: `public` version 1 baseline, `detection` version 1 `create incidents`, `notifications` version 1 `create notifications`, and `remediation` version 1 `remediation`. |
| 9 | Inspect Kafka broker listeners, topics, producers, and consumers | VERIFIED | Static configuration names `network-logs`, `incidents`, `decisions`, and `incident-notifications`, with service group IDs and `kafka:9092`. Kafka auto-topic creation is enabled. The Compose health check references `/opt/kafka/bin/kafka-broker-api-versions.sh`. |
| 10 | Verify topics and inspect live Kafka records/CLI | VERIFIED | Kafka CLI listed `network-logs`, `incidents`, `decisions`, and `incident-notifications`. A uniquely marked Syslog test record was read from `network-logs`; `remediation-group` was assigned `decisions-0` (that topic had log-end offset 0 during inspection). |
| 11 | Inspect service ports, properties, and REST contracts | VERIFIED | Source/config mappings confirm Gateway 8080, Monitoring 8081, Detection 8082, Notification 8083, Remediation 8084, and AI Agent 8085. Controller mappings are recorded below. |
| 12 | Compile and package all backend services | VERIFIED | Maven package builds succeeded for all six services. After the build changes, detailed Docker builds for Remediation and AI Agent also succeeded; Remediation's Maven package step completed in 9:38 and AI Agent's in 2:01. |
| 13 | Run complete Maven test suites | FAILED | Notification passed 4/4 and Gateway passed 8/8. Monitoring, Detection, AI Agent, and Remediation each had one `contextLoads` error because external services were unavailable: PostgreSQL connection refused/unresolvable, or Compose-only `kafka` host unresolved from the host test process. Their isolated tests passed as detailed below. |
| 14 | Verify API Gateway route behavior | VERIFIED | Gateway’s mocked route/error suite passed 8/8. Source routes match Monitoring `/api/logs`, Detection `/api/incidents` → `/incidents`, Notification `/api/notifications`, AI `/api/decisions` → `/decisions`, and Remediation `/api/actions` → `/actions`. |
| 15 | Inspect UDP Syslog receiver registration and configuration | VERIFIED | `UdpSyslogReceiver` is a Spring component, binds configurable UDP port 5140, starts after application readiness, retries bind/receive errors, and is disabled by default. Current `.env` also leaves it disabled. |
| 16 | Test RFC3164/RFC5424 parsing and severity mapping | VERIFIED | Monitoring isolated tests passed: parser 4/4. Handler tests passed 3/3. PRI 0–3 maps CRITICAL, 4–5 WARNING, 6–7 INFO. RFC3164 year/time-zone limitations are documented. |
| 17 | Test malformed-message handling and deduplication | VERIFIED | UDP receiver test passed 1/1, including continuation after a per-message exception. Handler tests cover persistence/publish handling and duplicate suppression. Deduplication is process-local for 60 seconds, capped at 10,000 entries. |
| 18 | Verify live UDP → PostgreSQL → Kafka → Detection flow | VERIFIED | One WARNING datagram (119 bytes) reached Monitoring's UDP receiver. Its marker was persisted as `public.logs` row 17 (`source_service=syslog`, `level=WARNING`, source `172.18.0.1`), published as JSON to `network-logs`, and Detection logged receipt. It did not create an incident; a single WARNING is below the configured three-in-60-seconds threshold. |
| 19 | Verify Cisco Packet Tracer topology and device settings | NOT TESTED | No `.pkt` artifact or captured Router0/Switch0/PC/Server0 configuration is present in the repository. Device IPs and Server0 Syslog settings cannot be confirmed from source. |
| 20 | Validate Packet Tracer transfer/PowerShell forwarder | BLOCKED | No checked-in `.ps1` forwarder or Packet Tracer export file exists. The Syslog documentation contains local PowerShell UDP test-send snippets, not a file-export bridge. Do not claim real-time Packet Tracer delivery. |
| 21 | Verify AI incident/decision contract and confidence propagation | VERIFIED | AI consumes Detection’s incident JSON and publishes `decisions`. Ollama is configured as `http://ollama:11434` with model `qwen3.5:4b`. This audit fixed the dropped confidence field; AI contract tests now pass 5/5 and Remediation’s matching decision contract test passes. |
| 22 | Verify live Ollama analysis and decision durability | BLOCKED | AI Agent is healthy and subscribed to `incidents`, but the WARNING probe did not create an incident. No live model request was made; current Docker usage left about 1.3 GiB of the 3.679 GiB VM available, so model inference was not triggered to avoid risking the running stack. `DecisionStore` remains in-memory and loses records on process restart. |
| 23 | Verify simulated Remediation, approval/rejection, and failure handling | BLOCKED | Remediation is healthy, subscribed to `decisions`, and `GET /actions` returned HTTP 200 with `[]`. Source exposes `GET /actions`, `POST /actions/{id}/approve`, and `POST /actions/{id}/reject`; `SimulatedExecutor` only logs simulated actions. Live action creation and state transitions were not exercised because no decision was produced. Decision contract/listener tests pass 3/3. |
| 24 | Validate frontend-through-Gateway end-to-end chain | BLOCKED | Gateway health plus `/api/logs`, `/api/incidents`, `/api/notifications`, `/api/decisions`, and `/api/actions` all returned HTTP 200. The WARNING event was verified through Detection, but did not create a new incident, notification, AI decision, or simulated action. The frontend was not modified. |

## Configuration and data-flow findings

- **Monitoring:** `POST /api/logs`, `GET /api/logs`, and `GET /api/logs/{id}`. `LogService` saves the row, then calls `NetworkEventProducer`; producer waits up to its configured timeout and reports failures as HTTP 503 with the saved log ID. Syslog emits `SYSLOG_MESSAGE`; Detection classifies matching message text (for example interface-down messages) before applying its rules.
- **Detection:** `GET /incidents` internally, exposed by Gateway as `/api/incidents`. CRITICAL creates an incident immediately; WARNING creates one after three events from the same device in 60 seconds. Detection publishes to both `incidents` and `incident-notifications`.
- **Notification:** `/api/notifications` list/detail/read/unread-count routes. The entity and migration use UUID `event_id`, unique `incident_id`, severity checks, and read timestamps. The consumer rethrows persistence failures and suppresses duplicate IDs.
- **AI Agent:** consumes `incidents`, calls Ollama, and publishes `decisions`. Confidence is now optional and accepted only when finite and in `[0,1]`. `GET /decisions` is still backed by an in-memory list.
- **Remediation:** consumes `decisions`, persists action rows, and uses `SimulatedExecutor`; it does not configure a real device client. Approval/rejection only changes simulated action state. The listener now drops malformed JSON but propagates processing failures for Kafka error handling. Runtime retry/DLT behavior remains unverified.
- **Reliability risk:** Detection’s incident and notification publishers synchronously wait for sends but catch and log send failures without rethrowing. There is no transactional outbox. A broker failure can leave a persisted incident without one or both downstream events. A crash after the database insert but before source-offset commit can replay an event; Detection has no unique source-event constraint.
- **Flyway risk:** Monitoring has `V1__create_logs.sql` and `baseline-on-migrate=true`. A non-empty existing `public` schema may be baselined at version 1 and skip V1; verify `public.logs` exists before using an existing volume. No schema changes were made.
- **Compose invocation:** Root `docker compose up -d --build` loads the root `.env` through `compose.yaml`. Direct invocation of the nested file needs `--project-directory .`; README was corrected accordingly. Root Compose configuration passed validation.
- **Packet Tracer:** The app’s UDP port is host-published as 5140, but Packet Tracer Server0 is not automatically bridged to the host listener. No project bridge script or Packet Tracer artifact was found.

## Tests and build evidence

| Command / suite | Result |
|---|---|
| `mvn.cmd -B -DskipTests package` in each of six backend service directories | Passed for all six. AI Agent and Remediation packages were rebuilt after their changes. |
| Monitoring full `mvn.cmd -B test` | Failed overall: 1 context error because `localhost:5432` refused connection. Parser 4, message handler 3, and UDP receiver 1 tests passed. |
| Detection full `mvn.cmd -B test` | Failed overall: 1 context error because `localhost:5432` refused connection. Listener and incident contract tests passed (2 total). |
| Notification full `mvn.cmd -B test` | Passed: 4 tests, 0 failures/errors. |
| AI Agent full `mvn.cmd -B test` | Failed overall: 1 context error because the host test process could not resolve Docker hostname `kafka`. Incident contract tests passed (5 tests after the confidence change). |
| Remediation full `mvn.cmd -B test` | Failed overall: 1 context error because the host test process could not resolve Docker hostname `postgres`. Decision contract and listener tests passed (3 tests after the listener change). |
| API Gateway full `mvn.cmd -B test` | Passed: 8 tests, including mocked routes and error mapping. |
| Remediation focused `mvn.cmd -B "-Dtest=DecisionContractTest,DecisionListenerTest" test` | Passed: 3 tests, 0 failures/errors. |
| AI Agent focused `mvn.cmd -B "-Dtest=IncidentContractTest" test` | Passed: 5 tests, 0 failures/errors. |
| `docker compose --progress=plain build remediation-service` | Passed after the build fix. Maven showed dependency transfer progress, compiled 12 main and 3 test source files (tests skipped for image packaging), and repackaged the jar. BuildKit completed successfully; image `docker-remediation-service:latest` was produced. |
| `docker compose --progress=plain build ai-agent-service` | Passed with the shared Maven dependency cache. Maven compiled 11 main and 2 test source files (tests skipped for image packaging); image `docker-ai-agent-service:latest` was produced. |
| Remediation live endpoints | `GET http://localhost:8084/actuator/health` returned HTTP 200 with UP status; `GET http://localhost:8084/actions` returned HTTP 200 and `[]`. |
| Gateway live route probes | HTTP 200 for health, logs, incidents, notifications, decisions, and actions. Monitoring's direct `/actuator/health` returned 404; its `/api/logs` route through Gateway returned 200. |
| `docker compose config --quiet` from repository root | Passed; no containers were started. |
| Frontend | Not rerun in this audit to honor the no-edit protection. The previous frontend run recorded 4 tests passing and a successful Vite build, with the Three.js core chunk above 500 kB. |

## Files changed in this audit

- `backend/ai-agent-service/src/main/java/com/itmonitoring/aiagentservice/AgentService.java`
- `backend/ai-agent-service/src/main/java/com/itmonitoring/aiagentservice/Decision.java`
- `backend/ai-agent-service/src/test/java/com/itmonitoring/aiagentservice/IncidentContractTest.java`
- `backend/remediation-service/src/main/java/com/itmonitoring/remediationservice/Decision.java`
- `backend/remediation-service/src/main/java/com/itmonitoring/remediationservice/DecisionListener.java`
- `backend/remediation-service/src/test/java/com/itmonitoring/remediationservice/DecisionContractTest.java`
- `backend/remediation-service/src/test/java/com/itmonitoring/remediationservice/DecisionListenerTest.java` (new)
- `README.md`
- `docs/architecture/event-contract.md`
- `docs/INTEGRATION_VALIDATION_REPORT.md` (this report)

No files under `frontend/` or database migration/schema files were changed. Existing frontend working-tree changes were preserved.

## Approved staged runtime validation (2026-12-21)

The user approved progressive live validation, with an 8 GB host and an observed Docker VM memory limit of 3.679 GiB. No volumes were removed, no destructive SQL was run, and no real network remediation was performed. A temporary `SYSLOG_ENABLED=true` PowerShell override was used for one probe, then Monitoring was recreated with `SYSLOG_ENABLED=false`; `.env` remains unchanged.

| Stage | Status | Actual evidence |
|---|---|---|
| PostgreSQL and Kafka | VERIFIED | `docker compose up -d postgres kafka` started both. PostgreSQL and Kafka remained healthy on host ports 5432 and 9092 (Kafka container port 9093). CLI topic listing confirmed all four expected topics. |
| Ollama and model initializer | VERIFIED | `docker compose up -d ollama-model-init` started Ollama and waited until healthy. The initializer exited 0; its logs ended with `success`. `ollama list` showed `qwen3.5:4b`, size 3.3 GB. |
| Monitoring and Detection | VERIFIED | Monitoring was started with temporary Syslog override and logged its listener on UDP 5140. One uniquely marked WARNING datagram was stored as row 17, published to `network-logs`, and logged as received by Detection. Monitoring was then recreated with `SYSLOG_ENABLED=false`. |
| Notification | VERIFIED | Notification remained running and joined `incident-notifications`. Gateway GET `/api/notifications` returned HTTP 200. No notification was expected from the one WARNING probe because Detection did not create an incident. |
| Remediation build/start | VERIFIED | Root cause was Maven dependency resolution/download with `-ntp` hiding progress, no persistent Maven cache, and an unused Kafka test starter pulling broker/test artifacts. Docker VM memory use was not the cause. Removed the unused test starter and added a BuildKit Maven cache with visible transfer progress. Detailed image build succeeded; 3 focused tests passed. Container is healthy on 8084, Flyway `remediation` v1 is applied, and `remediation-group` is assigned `decisions-0`. `GET /actions` returned HTTP 200 and `[]`. |
| AI Agent | VERIFIED | Removed its unused Kafka test starter and enabled the shared Maven cache. Focused contract tests passed 5/5; image build succeeded. Container is healthy on 8085, subscribed to `incidents`, and `GET /decisions` returned HTTP 200. No live Ollama call was made because the WARNING probe did not create an incident and available Docker memory was insufficient for a safe inference attempt. |
| API Gateway | VERIFIED | Gateway was started after the backend services and is healthy on 8080. Its health endpoint and all five API route probes returned HTTP 200. Compose reconciliation recreated Monitoring once; Monitoring remained up and was finally restored to `SYSLOG_ENABLED=false`. |
| Database, Kafka, and test event | VERIFIED | Read-only SQL showed service tables and successful Flyway history in the `public`, `detection`, `notifications`, and `remediation` schemas. Kafka CLI listed `network-logs`, `incidents`, `decisions`, and `incident-notifications`. The marker was visible in PostgreSQL row 17 and in the `network-logs` JSON record; Detection logged receipt. |
| Full incident-to-remediation event | BLOCKED | The single WARNING event did not meet Detection's three-warning burst threshold. No new incident, notification, Ollama analysis, decision, or action was generated. The full chain is not verified. |

At final inspection, all nine long-running Compose services were running. `ollama-model-init` had exited 0 as expected after model initialization. PostgreSQL, Kafka, Ollama, Remediation, AI Agent, and API Gateway reported healthy; Monitoring, Detection, and Notification were running without a Docker health status. Docker usage was about 2.3 GiB of the 3.679 GiB VM. No containers were stopped.

## Remediation build stall diagnosis

The cancelled build had not reached compilation: Maven debug output showed dependency resolution and downloads, including the transitive `spring-kafka-test` broker stack (`kafka_2.13`, Kafka server/test utilities, and `rocksdbjni`). Maven was invoked with `-ntp`, so the quiet transfer phase appeared stalled. The Remediation tests use JUnit, Spring Boot test, Mockito, and Jackson; none uses Kafka test utilities or an embedded broker. The Docker VM was using about 2 GiB before the new services and BuildKit itself was only using tens of MiB, which does not support memory pressure as the cause.

Changes were limited to:

- `backend/remediation-service/pom.xml`: removed the unused test-scoped `spring-boot-starter-kafka-test`; the production Kafka starter remains.
- `backend/remediation-service/Dockerfile`: added a persistent BuildKit cache mount for `/root/.m2` and removed `-ntp` so Maven transfer progress remains visible.
- `backend/ai-agent-service/pom.xml` and `Dockerfile`: applied the same proven unused-test-dependency removal and Maven cache/progress configuration before its image build.

The corrected Remediation image build completed successfully. A cold build still took 9:38 because dependencies had to be downloaded; the cache mount will retain them for later builds.

## Detection-to-Notification controlled validation attempt (2026-12-21)

**Status: PARTIAL; stopped after Gateway and direct Detection HTTP probes timed out.** One datagram was sent; no additional events were sent and no container was restarted after the user-authorized Monitoring recreation.

| Stage | Actual result |
|---|---|
| Pre-test state | PostgreSQL, Kafka, Monitoring, Detection, and Notification were running. Kafka topics `network-logs` and `incident-notifications` existed. Detection and Notification consumer groups had their respective partitions assigned. Gateway baseline: 5 incidents, 1 notification (ID 3 references incident 5), unread count 0. |
| Monitoring receiver | Recreated only Monitoring with temporary `SYSLOG_ENABLED=true`; it logged `UDP Syslog receiver listening on port 5140`. Other four required containers remained running after recreation. |
| Datagram | Exactly one 121-byte datagram was sent: `<131>Dec 21 20:00:00 Router0 Interface GigabitEthernet0/0, changed state to down INTELIT-E2E-CRITICAL-TEST-20261221T2107Z`. |
| Monitoring persistence | `public.logs` row 18: `source_service=syslog`, `level=CRITICAL`, source `172.18.0.1`, message contains the unique test ID. |
| Kafka `network-logs` | The matching JSON record was read from the topic. It contained device `Router0`, event `SYSLOG_MESSAGE`, severity `CRITICAL`, event ID `d7dedd9d85d578bec5a20314a6b59fdf358e448eae6b749eb2956895aee2a03d`, and the unique message. |
| Detection | Listener log: `Event received: device=Router0 event=INTERFACE_DOWN severity=CRITICAL`. Read-only SQL found `detection.incidents` ID 6, `Router0`, `INTERFACE_DOWN`, `CRITICAL`, reason `Critical event`. Detection logs report incident 6 published to `incidents` and notification event published to `incident-notifications`. |
| Incident Gateway API | **NOT VERIFIED.** `GET http://localhost:8080/api/incidents` timed out after 8 seconds. A subsequent Gateway health probe and direct Detection `/incidents` probe also timed out. |
| Notification topic, persistence, and API | **NOT VERIFIED.** Read-only Kafka/DB checks were started after the timeout but did not return; they were interrupted. No successful Notification consume log, new notification row, notification API result, or unread count for incident 6 was obtained. |

Failure handling stopped the test after the HTTP timeouts. A subsequent read-only `docker compose ps` returned Docker Engine HTTP 500 from the container-list API. The services were not restarted or stopped. The earlier pre-event check confirmed the other four required containers running, but their post-timeout state could not be rechecked. Notification success must not be inferred from Detection’s publisher log alone.

## Runtime timeout diagnosis and Notification follow-up (2026-12-21)

**Status: BLOCKED by Docker Desktop/Engine availability; no recovery was performed.**

| Check | Actual result |
|---|---|
| Docker Engine query | `docker info --format ...` did not return and was interrupted. Earlier `docker compose ps` returned Docker Engine HTTP 500 for the container-list API. |
| Windows Docker service/process | Read-only `Get-Service com.docker.service` returned `Stopped` (Manual start type). No `Docker Desktop`, `com.docker.backend`, or `dockerd` process was returned by `Get-Process`. |
| Host memory and CPU | Latest read-only `Get-CimInstance` result reported 263,655,424 bytes free (about 251 MiB) and average host CPU load 83%. This indicates significant host resource pressure, but does not by itself prove what caused the application timeouts. Docker VM/container metrics could not be obtained while Engine was unavailable. |
| HTTP probes | 4-second direct requests to Gateway health, Detection `/incidents`, Notification `/api/notifications`, and Monitoring `/api/logs` all timed out. These results do not isolate an application process because the Docker Desktop backend was unavailable. |
| Incident 6 | Previously verified by read-only SQL in `detection.incidents`: ID 6, `Router0`, `INTERFACE_DOWN`, `CRITICAL`, reason `Critical event`. Detection logs confirmed publication to `incident-notifications`. |
| Notification verification | **NOT VERIFIED.** The Kafka read-only consumer and PostgreSQL query for incident 6 did not finish while the Engine/API calls were stalled and were interrupted. No new Gateway response or Notification consume log was obtained. |

No containers were restarted, stopped, or recreated in this diagnostic pass. Monitoring had been recreated earlier under the user's explicit authorization for Syslog validation. No database or Kafka data was changed during diagnosis. The evidence confirms Docker Desktop/Engine unavailability as a runtime management failure; it does not prove whether the application containers themselves are healthy or unhealthy while the Engine is down.

**Recovery proposal requiring user action:** Start Docker Desktop and wait until its Engine is available, then permit read-only status/log/data checks to resume. No container restart is currently justified by the available evidence. If the Engine returns but any specific service remains unhealthy, identify that exact container and its evidence before requesting approval for a targeted restart. Do not replay the Syslog event or publish a replacement notification.

## Remaining work

The CRITICAL event successfully produced Monitoring log 18 and Detection incident 6. The Notification stage remains unverified because Docker Desktop/Engine and the application HTTP probes stopped responding during read-only verification. Start Docker Desktop and wait for a healthy Engine, then continue only with read-only status, logs, Kafka, PostgreSQL, and API checks for existing incident 6. Do not resend the event or publish a replacement notification. Request approval before any container restart if targeted evidence later shows one is necessary.

The project is **not yet end-to-end verified**. No destructive SQL, real-device remediation, frontend edit, or database schema change was performed.
