# PulseWatch Advanced Backend Engineering

## Redis Caching Flow

PulseWatch uses Redis through two paths:

- Spring Cache: dashboard summaries, API summaries, and monitor lists use named caches with short TTLs.
- Redis data structures: token-bucket counters use hashes, and temporary alert storage uses a Redis list.

Dashboard data is cached in `dashboardSummary` for a short period because it is read frequently by the UI. Monitoring workers evict dashboard and API summary caches whenever new health data arrives. Monitor create, update, and delete operations also evict related caches.

Temporary alerts are pushed into `alerts:temporary` with a TTL. This gives the platform a low-latency buffer for notification surfaces while durable alert records remain in PostgreSQL.

## Rate Limiting Internals

`RateLimitingFilter` applies two token buckets:

- IP bucket: protects public and anonymous traffic.
- User bucket: protects authenticated accounts and prevents token-sharing abuse.

`RedisTokenBucketRateLimiter` updates each bucket with a Lua script, so token consumption is atomic across multiple backend nodes. Each bucket stores:

- `tokens`: current available burst tokens.
- `lastRefillAt`: last refill timestamp in milliseconds.

On each request, the script refills tokens based on elapsed time, consumes one token if available, and returns remaining capacity. Rejected requests receive HTTP `429` with `Retry-After`.

## Circuit Breaker Workflow

Outbound API probes are protected with Resilience4j:

1. Each monitored API gets its own circuit breaker and retry instance.
2. Healthy or intermittent APIs continue probing normally.
3. When failures exceed the configured threshold, the circuit opens.
4. While open, repeated network requests are stopped quickly.
5. After the cooldown window, the breaker enters half-open and allows a small number of trial calls.
6. Successful trial calls close the circuit; failed trials reopen it.

This prevents repeatedly failing endpoints from exhausting monitoring worker threads.

## WebSocket Communication Architecture

PulseWatch exposes a STOMP endpoint at `/api/ws`.

Frontend clients subscribe to:

- `/topic/health`: API health changes.
- `/topic/incidents`: incident create and resolve events.
- `/topic/alerts`: alert queue events.
- `/topic/latency-spikes`: degraded latency events.

The monitoring worker publishes health events after each probe. Incident and alert services publish their own events as durable records are created or updated. The React dashboard consumes those topics through SockJS and `@stomp/stompjs`, updating tables, charts, and popup notifications without waiting for the next polling interval.

## Performance Strategy

- Pagination endpoints are available for incidents and health logs.
- Health log queries are indexed by API and timestamp.
- Dashboard reads use short-lived Redis caches.
- Cache eviction is tied to monitor mutation and fresh health data.
- Append-heavy health logs should be partitioned or archived in production.
- For multi-node scheduling, add row-level claiming or leader election to avoid duplicate probes.
