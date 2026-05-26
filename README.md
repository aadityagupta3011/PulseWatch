# PulseWatch

PulseWatch is an enterprise-grade, AI-powered API monitoring and incident intelligence platform. It continuously monitors registered APIs, tracks uptime and latency, detects incidents, sends alerts, and generates AI-assisted debugging summaries with root-cause recommendations.

## Highlights

- JWT auth with refresh tokens, BCrypt, stateless Spring Security, and RBAC.
- API monitoring engine with async workers, retries, health logs, incident detection, and alert generation.
- Redis caching, Redis-backed token bucket rate limiting, and temporary alert buffering.
- Real-time dashboard using WebSockets/STOMP.
- AI incident intelligence using a Python FastAPI anomaly service.
- Production DevOps stack with Docker, Nginx, PostgreSQL, Redis, Prometheus, Grafana, Loki, and Promtail.
- GitHub Actions CI/CD for build, test, audit, Docker image creation, and deployment readiness.

## Tech Stack

| Layer | Technology |
| --- | --- |
| Backend | Java 21, Spring Boot 3, Spring Security, Spring Data JPA, Hibernate, Maven |
| Database | PostgreSQL, Flyway |
| Cache / Counters | Redis |
| Frontend | React, Vite, Tailwind CSS, Axios, Recharts, STOMP |
| AI | Python, FastAPI |
| Observability | Spring Actuator, Prometheus, Grafana, Loki, Promtail |
| DevOps | Docker, Docker Compose, Nginx, GitHub Actions |

## Architecture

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

## Run Locally With Docker

Install Docker Desktop first. Then run:

```bash
cp .env.example .env
docker compose up --build
```

Open:

- Frontend: `http://localhost:5173`
- Backend health: `http://localhost:8080/api/actuator/health`
- Swagger UI: `http://localhost:8080/api/swagger-ui.html`
- PostgreSQL: `localhost:5432`
- Redis: `localhost:6379`
- AI service: `http://localhost:8090/health`

## Run Locally Without Docker

Install Java 21, Maven, Node.js 22, Python 3.11+, PostgreSQL, and Redis.

Backend:

```bash
cd backend
mvn spring-boot:run
```

Frontend:

```bash
cd frontend
npm ci
npm run dev
```

AI service:

```bash
cd ai-service
pip install -r requirements.txt
uvicorn app.main:app --host 0.0.0.0 --port 8090
```

## Production-Like Deployment

Create production env and secrets:

```bash
cp .env.production.example .env
mkdir -p secrets
openssl rand -base64 32 > secrets/db_password.txt
openssl rand -base64 64 > secrets/jwt_secret.txt
openssl rand -base64 32 > secrets/grafana_admin_password.txt
```

Start the production stack:

```bash
docker compose -f docker-compose.prod.yml --env-file .env up -d --build
```

Production routes:

- Application: `http://localhost/`
- Versioned API: `http://localhost/api/v1/`
- Health: `http://localhost/health`
- Grafana: `http://localhost/grafana/`
- Prometheus: `http://localhost/prometheus/`

## API Bootstrap

Create a user:

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"viewer@pulsewatch.local","password":"ChangeMe123!","fullName":"PulseWatch Viewer"}'
```

Use the returned `accessToken` as `Authorization: Bearer <token>`.

Create a monitored API:

```bash
curl -X POST http://localhost:8080/api/monitored-apis \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"name":"Example API","url":"https://example.com","httpMethod":"GET","headers":{},"timeoutMs":5000,"expectedStatus":200,"checkIntervalSeconds":60,"environment":"PROD","latencyThresholdMs":1000,"active":true}'
```

## GitHub Push

If this folder is not already a Git repository:

```bash
git init
git add .
git commit -m "Initial PulseWatch enterprise platform"
git branch -M main
git remote add origin https://github.com/<your-username>/<your-repo>.git
git push -u origin main
```

If the repository already exists, only set the remote and push.

## Documentation

- [Architecture](docs/ARCHITECTURE.md)
- [Authentication](docs/AUTHENTICATION.md)
- [Monitoring Engine](docs/MONITORING_ENGINE.md)
- [Advanced Backend Engineering](docs/ADVANCED_BACKEND_ENGINEERING.md)
- [AI Incident Intelligence](docs/AI_INCIDENT_INTELLIGENCE.md)
- [Deployment Guide](docs/DEPLOYMENT_GUIDE.md)
- [Setup Guide](docs/SETUP_GUIDE.md)
- [API Reference](docs/API_REFERENCE.md)
- [Observability](docs/OBSERVABILITY.md)
- [Roadmap](docs/ROADMAP.md)

## Final Local Verification

Commands used during final check:

```bash
cd frontend
npm run build
npm audit --audit-level=moderate

cd ../ai-service
python -m py_compile app/main.py
```

Docker and Maven must be installed to run:

```bash
docker compose -f docker-compose.prod.yml config
cd backend && mvn test
```
