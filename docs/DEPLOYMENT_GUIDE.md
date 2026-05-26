# PulseWatch Deployment Guide

## Deployment Architecture

PulseWatch production deployment uses Nginx as the public edge. Frontend, backend, PostgreSQL, Redis, AI service, Prometheus, Grafana, Loki, and Promtail run on a private Docker network. Only Nginx publishes an external port.

```mermaid
flowchart LR
  user["Users / Operators"] --> edge["Nginx Edge Proxy"]
  edge --> ui["React Frontend"]
  edge --> api["Spring Boot API"]
  api --> db[("PostgreSQL")]
  api --> redis[("Redis")]
  api --> ai["Python AI Service"]
  prometheus["Prometheus"] --> api
  grafana["Grafana"] --> prometheus
  promtail["Promtail"] --> loki["Loki"]
  grafana --> loki
```

## Production Startup

1. Create environment file:

```bash
cp .env.production.example .env
```

2. Create local Docker secrets:

```bash
mkdir -p secrets
openssl rand -base64 32 > secrets/db_password.txt
openssl rand -base64 64 > secrets/jwt_secret.txt
openssl rand -base64 32 > secrets/grafana_admin_password.txt
```

3. Start production stack:

```bash
docker compose -f docker-compose.prod.yml --env-file .env up -d --build
```

4. Validate:

```bash
curl http://localhost/health
curl http://localhost/api/actuator/health
```

## Public Routes

- Frontend: `http://localhost/`
- Versioned API: `http://localhost/api/v1/`
- Compatibility API: `http://localhost/api/`
- Backend health through edge: `http://localhost/api/actuator/health`
- Grafana: `http://localhost/grafana/`
- Prometheus: `http://localhost/prometheus/`

## Secrets Management

For local Docker Compose, secrets are files under `secrets/`. In Kubernetes, ECS, or Docker Swarm, map these to native secret primitives and keep the same environment contract:

- `DB_PASSWORD_FILE`
- `JWT_SECRET_FILE`
- `GF_SECURITY_ADMIN_PASSWORD__FILE`

Never commit actual secret values.

## Scaling Strategy

- Scale backend horizontally behind Nginx or a cloud load balancer.
- Keep Redis externalized for shared cache, WebSocket coordination, and rate-limit counters.
- Move PostgreSQL to managed Postgres with backups, PITR, and read replicas for reporting.
- Split schedulers and workers when monitoring volume grows.
- Replace local STOMP broker with Redis/RabbitMQ-backed broker relay for multi-node WebSockets.

## Fault Tolerance Strategy

- Health checks gate service startup and restart unhealthy containers.
- Circuit breakers prevent repeated outbound probes from exhausting worker threads.
- Redis-backed token buckets protect the API from abuse.
- PostgreSQL remains the durable source of truth for monitors, logs, incidents, alerts, and AI insights.
- AI analysis jobs are durable and retried; failure does not block incident creation.
