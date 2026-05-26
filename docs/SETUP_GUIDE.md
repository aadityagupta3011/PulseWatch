# PulseWatch Setup Guide

## Local Development

```bash
docker compose up postgres redis ai-service
cd backend
mvn spring-boot:run
```

```bash
cd frontend
npm ci
npm run dev
```

## Production-Like Local Run

```bash
cp .env.production.example .env
mkdir -p secrets
openssl rand -base64 32 > secrets/db_password.txt
openssl rand -base64 64 > secrets/jwt_secret.txt
openssl rand -base64 32 > secrets/grafana_admin_password.txt
docker compose -f docker-compose.prod.yml --env-file .env up -d --build
```

## Required Tooling

- Java 21
- Maven 3.9+
- Node.js 22+
- Python 3.12+
- Docker and Docker Compose

## Health Checks

- Edge: `/health`
- Backend liveness/readiness: `/api/actuator/health/liveness`, `/api/actuator/health/readiness`
- Prometheus metrics: `/api/actuator/prometheus`
- AI service: `/health`
- Grafana through edge: `/grafana/`
- Prometheus through edge: `/prometheus/`
