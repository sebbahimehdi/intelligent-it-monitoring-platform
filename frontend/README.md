# INTEL-IT Monitoring Console

React 18 and Vite frontend for the Intelligent IT Monitoring Platform. The console uses the existing API Gateway at `http://localhost:8080` by default and does not start backend services.

## Run locally

```powershell
cd frontend
Copy-Item .env.example .env
npm install
npm run dev
```

Set `VITE_API_BASE_URL` in `.env` if the Gateway is at a different URL. Open the Vite URL printed in the terminal (normally `http://localhost:5173`).

## Pages

| Page | Route | Gateway data |
| --- | --- | --- |
| Overview | `/` | Logs, incidents, AI decisions, remediation actions |
| Incidents | `/incidents` | Detection incident list |
| Incident details | `/incidents/:id` | Client-side join of incidents and related records |
| Topology | `/topology` | Static Packet Tracer reference with signal overlays from logs/incidents |
| Logs & evidence | `/logs` | Monitoring log records |
| AI analysis | `/ai-analysis` | AI decisions |
| Remediation | `/remediation` | Actions, approval, and rejection |
| Notifications | `/notifications` | Notifications and mark-read operation |
| Reports | `/reports` | Charts and CSV export from returned API records |
| Settings | `/settings` | Gateway health and service endpoint reachability |

## API boundary

The UI uses only routes configured on the current Gateway: `/api/logs`, `/api/incidents`, `/api/decisions`, `/api/actions`, `/api/notifications`, and `/actuator/health`. The topology is a supplied reference diagram, not live network discovery. Incident lifecycle, live interface/IP telemetry, AI confidence, and direct PostgreSQL/Kafka/Ollama health are not exposed by the Gateway and are shown as unavailable.

Run `npm test` for the formatting tests and `npm run build` for a production bundle.
