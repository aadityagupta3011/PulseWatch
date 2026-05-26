# PulseWatch Observability

## Monitoring Architecture

Prometheus scrapes the Spring Boot actuator Prometheus endpoint. Grafana provisions Prometheus and Loki datasources automatically and loads the PulseWatch overview dashboard.

In the production compose stack, Grafana is available through Nginx at `/grafana/` and Prometheus is available at `/prometheus/`.

Tracked backend metrics include:

- JVM memory usage.
- HTTP request latency and throughput.
- HikariCP database pool activity.
- Health indicators for PostgreSQL and Redis.
- Process and system metrics exposed by Spring Boot Actuator.

## Logging Architecture

The backend emits structured JSON logs through Logback. Each request receives an `X-Correlation-ID` that is stored in MDC and returned to clients. Nginx also emits JSON access logs that include request timing and correlation ID.

Promtail collects Nginx and container logs and ships them to Loki. Grafana can query both metrics and logs from one place.

## Request Tracing

`CorrelationIdFilter` accepts an inbound `X-Correlation-ID` or creates one. The ID is added to:

- Response headers.
- Backend structured logs.
- Nginx access logs.

This gives operators a practical trace handle across frontend, edge, and backend calls.

## Production Bottlenecks

- Health log writes are append-heavy and should eventually use partitioning.
- Dashboard aggregation should move toward rollups for large monitor fleets.
- Local STOMP broker is suitable for one backend instance; multi-node deployments need a broker relay.
- PostgreSQL connection pool sizing must match CPU, workload, and database capacity.
- Promtail Docker socket scraping is convenient for Compose but should be replaced with platform-native log collection in managed environments.
