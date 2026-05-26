# PulseWatch API Reference

## API Versioning

Nginx exposes versioned API routing at `/api/v1/*` and forwards to the Spring Boot API. The existing `/api/*` path remains available for compatibility.

## Auth

- `POST /api/v1/auth/register`
- `POST /api/v1/auth/login`
- `POST /api/v1/auth/refresh`
- `POST /api/v1/auth/logout`
- `GET /api/v1/auth/me`

## Monitoring

- `GET /api/v1/monitoring/dashboard`
- `GET /api/v1/monitored-apis`
- `POST /api/v1/monitored-apis`
- `PUT /api/v1/monitored-apis/{id}`
- `DELETE /api/v1/monitored-apis/{id}`
- `GET /api/v1/monitored-apis/{id}/health-logs`
- `GET /api/v1/monitored-apis/{id}/health-logs/page`

## Incidents and AI

- `GET /api/v1/incidents`
- `GET /api/v1/incidents/page`
- `GET /api/v1/ai/insights`
- `GET /api/v1/ai/incidents/{incidentId}/insight`
- `GET /api/v1/ai/prompt-templates`

## Observability

- `GET /api/v1/actuator/health`
- `GET /api/v1/actuator/prometheus`
- `GET /api/v1/swagger-ui.html`
