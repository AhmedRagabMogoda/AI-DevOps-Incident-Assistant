# AI DevOps Incident Assistant

An AI-powered incident management platform that detects application errors, classifies severity, uses AI to identify root causes and suggest fixes, alerts the team by email, and visualizes everything in a real-time dashboard.

Built as a hackathon project by **Ahmed**, targeting a DevOps + AI competition.

---

## The problem

Modern software teams generate thousands of logs and alerts a day. Finding the root cause of an incident is usually a manual, time-consuming process — developers dig through logs, correlate events, and decide what to do, all while the system stays down. Most monitoring tools show *what* broke; very few explain *why* or *what to do about it*.

## The solution

**AI DevOps Incident Assistant** combines DevOps monitoring with AI-driven analysis:

1. Application logs are ingested and run through a rule-based anomaly detection pipeline.
2. Detected anomalies automatically become tracked incidents, classified by severity.
3. Each incident is sent to an LLM for root-cause analysis, a plain-English summary, and a suggested fix.
4. Critical incidents trigger an automatic email alert with the AI's findings.
5. A dashboard shows live system health, incident trends, and history — so the team can see what's happening at a glance.

The goal: reduce **Mean Time to Detect (MTTD)** and **Mean Time to Resolve (MTTR)**.

---

## Tech stack

| Layer | Technology |
|---|---|
| Backend | Java 21, Spring Boot 3.3, Spring Security (JWT), Spring Data JPA, Spring Mail, Flyway |
| Database | PostgreSQL 15 |
| AI | OpenAI API (Chat Completions, JSON mode) via a vendor-agnostic adapter interface |
| Frontend | Angular 17 (standalone components), Chart.js, custom dark-theme design system |
| Monitoring | Prometheus, Grafana, Micrometer |
| DevOps | Docker, Docker Compose, GitHub Actions |
| Docs | springdoc-openapi / Swagger UI |
| Testing | JUnit 5, Mockito, Testcontainers (Java) · Jasmine/Karma (Angular) |

---

## Architecture at a glance

```
Log source --> anomaly detection chain --> Incident created
                                                |
                                    (async) AI analysis (OpenAI)
                                                |
                                  CRITICAL? --> Email alert (Gmail SMTP)
                                                |
                        Angular dashboard <-- REST API <-- PostgreSQL
                                                |
                        Prometheus <-- /actuator/prometheus <-- Micrometer
                                                |
                                            Grafana
```

Key design decisions:
- **Modular monolith**, not microservices — right-sized for this project's scope; internal module boundaries (`auth`, `incident`, `ai`, `notification`, `logingestion`, `dashboard`) keep it easy to split later if needed.
- **Async, event-driven pipeline**: incident creation publishes `IncidentCreatedEvent`; AI analysis and notifications run on a background thread pool via `@TransactionalEventListener(AFTER_COMMIT)`, so a slow AI call or SMTP hiccup never blocks the API response or crashes incident creation.
- **Vendor-agnostic AI layer**: `AiAnalysisService` is an interface; `OpenAiAnalysisServiceImpl` is one implementation. Swapping providers means adding a class, not rewriting callers.
- **Graceful degradation everywhere**: no AI key configured → incidents still get created, just marked `FAILED` with a fallback message. No SMTP configured → the same, for notifications.

Full requirements, ER diagrams, and phase-by-phase design rationale are in [`docs/SRS.md`](docs/SRS.md) *(carry the original architecture doc here if you want it in-repo)*.

---

## Quick start

Requires Docker and Docker Compose.

```bash
cd infra
cp .env.example .env
# edit .env if you want real OpenAI/Gmail credentials (optional — see below)
docker compose up --build
```

Then open:

| Service | URL |
|---|---|
| Frontend | http://localhost:4200 |
| Backend API / Swagger UI | http://localhost:8080/swagger-ui.html |
| Grafana | http://localhost:3001 (admin / admin unless changed) |
| Prometheus | http://localhost:9090 |

1. Register an account at `http://localhost:4200/register`.
2. To create monitored services and see the full AI/email pipeline, promote your user to `ADMIN` in Postgres:
   ```sql
   UPDATE users SET role = 'ADMIN' WHERE email = 'you@example.com';
   ```
3. Register a service and post a log event to trigger detection — see [`docs/DEMO.md`](#demo-walkthrough) below.

**Everything works with zero external credentials.** Without `OPENAI_API_KEY`, incidents still get created and analyzed (marked `FAILED` with a clear fallback message instead of a crash). Without Gmail credentials, the same applies to email alerts.

### Demo walkthrough

```bash
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"you@example.com","password":"yourpassword"}' | jq -r '.data.accessToken')

curl -X POST http://localhost:8080/api/v1/services \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"name":"checkout-api","environment":"production"}'

curl -X POST http://localhost:8080/api/v1/logs/ingest \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{
        "serviceName": "checkout-api",
        "level": "ERROR",
        "message": "java.lang.OutOfMemoryError: Java heap space at checkout.process",
        "exceptionType": "OutOfMemoryError"
      }'
```

Refresh the frontend — you'll see a new CRITICAL incident, AI analysis populating within a few seconds, and (if Gmail is configured) an alert email.

---

## Features

- **JWT authentication** with role-based access (`ADMIN`, `DEVOPS_ENGINEER`)
- **Incident lifecycle**: detected → acknowledged → resolved, with a full audit timeline
- **Search, filter, and paginate** incidents by severity, status, service, date range, free text
- **AI root cause analysis**: root cause, summary, suggested fix, confidence score, classification
- **Anomaly detection chain**: exception pattern matching, repeated-failure tracking, latency thresholds
- **Critical incident email alerts** with full AI context, HTML-templated
- **Live dashboard**: incident stats, 14-day trend, severity breakdown, recent incidents, system health
- **Full observability**: Prometheus metrics (JVM, HTTP, and custom business metrics), a pre-provisioned Grafana dashboard
- **Email delivery history** page
- **API docs** via Swagger UI, auto-generated from the code

---

## Project structure

```
ai-devops-incident-assistant/
├── backend/          Spring Boot API (see backend/src/main/java/.../module/*)
├── frontend/          Angular 17 SPA
├── infra/            docker-compose.yml, Prometheus/Grafana provisioning
├── .github/workflows/ CI (backend-ci.yml, frontend-ci.yml, cd-deploy.yml)
├── DEPLOYMENT.md      Environment variables, deployment options, prod hardening
└── README.md          This file
```

---

## Running tests

```bash
# Backend: unit tests (Mockito) + integration tests (Testcontainers, needs Docker)
cd backend && mvn test

# Frontend: unit tests (Jasmine/Karma, needs Chrome)
cd frontend && npm test -- --watch=false --browsers=ChromeHeadless
```

Both run automatically in CI on every push/PR touching their respective directory — see `.github/workflows/`.

---

## Known limitations / honest trade-offs

Documented here rather than hidden, since a "we know exactly what we didn't do and why" section is more credible than pretending there are none:

- **Repeated-failure detection is in-memory**, not Redis-backed — correct for a single-instance deployment, would need a shared store for horizontal scaling (see `FailureOccurrenceTracker`).
- **Dashboard trend aggregation groups by day in the application layer**, not via a DB-specific date-truncation query — simpler and portable, would move to a native query or materialized view at real scale.
- **JWT is stored in `localStorage`** on the frontend, not an httpOnly cookie — standard for a SPA + separate API, but more XSS-exposed than a cookie-based session.
- **The log ingestion endpoint uses the same JWT auth as everything else** — a real deployment would want a separate service-account/API-key path for machine-to-machine log shipping.
- **`/actuator/prometheus` is unauthenticated** — fine within the private Docker network used here, would need restricting (network policy, mTLS, or basic auth) for an internet-facing deployment.

## License

Not specified — add one if you plan to publish this publicly.
