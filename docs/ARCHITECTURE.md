# PulseWatch Architecture

PulseWatch uses a layered enterprise backend and a separate operator console.

## Backend Layers

- `controller`: HTTP entry points, validation, response wrapping.
- `service`: business workflows such as registration, probing, incident detection, alerting, and dashboard aggregation.
- `repository`: Spring Data JPA persistence boundaries.
- `entity`: Hibernate domain model mapped to PostgreSQL tables.
- `dto`: external API contracts with validation annotations.
- `mapper`: translation between entities and DTOs.
- `security`: stateless JWT authentication and authorization.
- `scheduler`: background health check orchestration.
- `exception`: centralized error handling and standard error payloads.
- `config`: OpenAPI, Redis, JPA auditing, and environment-driven properties.
- `util`: focused helpers shared by business services.

## Incident Detection Flow

1. `ApiMonitoringScheduler` loads active `MonitoredApi` records.
2. Due monitors are submitted to the monitoring executor service.
3. `MonitoringWorkerService` performs each monitor transactionally.
4. `ApiProbeService` performs an HTTP probe and records an `ApiHealthLog`.
5. `IncidentService` opens an incident on repeated or critical failures, or resolves an open incident when health recovers.
6. `AiIncidentSummaryService` creates the debugging narrative for responders.
7. `AlertService` queues in-app, email, Slack, and webhook alert records.

## Production Notes

- Flyway owns schema evolution. Hibernate validates the schema at startup.
- Redis caching is configured for monitor list reads and can be extended to dashboard aggregates.
- The AI summary service is intentionally isolated behind a service boundary so a real provider can replace the stub without changing controllers or persistence.
- Secrets and runtime behavior are driven by environment variables surfaced in `application.yml`.
- Access tokens are stateless JWTs. Refresh tokens are persisted as hashes so logout and rotation are enforceable.
