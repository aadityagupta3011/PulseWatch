# PulseWatch AI Incident Intelligence

## AI Workflow

1. `IncidentService` opens an incident from the monitoring engine.
2. `AiAnalysisQueueService` creates an `ai_analysis_jobs` record and pushes the job id to Redis.
3. `AiAnalysisJobProcessor` polls pending jobs on a background schedule and submits work to the executor pool.
4. The processor builds an incident context from the incident, monitor metadata, and recent health logs.
5. `PythonAiAnalysisClient` calls the Python anomaly service at `/analyze/incident`.
6. The AI response is persisted as an `ai_incident_insights` record.
7. The incident receives the AI summary and AI severity classification.
8. `/topic/ai-insights` broadcasts a real-time dashboard event.

## Prompt Engineering Strategy

The backend exposes prompt templates from `AiPromptTemplateService` even though the current default engine is the Python anomaly service. The prompt strategy is:

- Force the AI to act like an SRE rather than a generic chatbot.
- Require structured JSON output.
- Ask for evidence-backed summaries only.
- Separate summary, probable root cause, recommendations, optimization suggestions, affected services, suspicious trends, confidence, and severity.
- Keep severity constrained to `LOW`, `MEDIUM`, `HIGH`, and `CRITICAL`.

This makes it straightforward to replace or augment the Python service with an LLM provider later.

## Anomaly Detection Logic

The Python service analyzes recent log signals for:

- Recurring failures and elevated failure rate.
- Timeout clusters.
- Repeated 5xx responses.
- Abnormal maximum and average latency.
- Dominant failure signatures such as `TIMEOUT`, `HTTP_5XX`, `UNREACHABLE`, and `LATENCY_THRESHOLD`.
- Suspicious service names inferred from endpoint paths, incident text, and error messages.

Severity is computed from failure density, timeout frequency, 5xx frequency, max latency, and unreachable status. Confidence increases with log volume, failure consistency, and trend strength.

## Failure Analysis Pipeline

- Raw probe result: `ApiHealthLog`.
- Incident trigger: `IncidentService`.
- Durable queue record: `AiAnalysisJob`.
- AI input model: `AiIncidentAnalysisRequest`.
- Python anomaly response: `AiIncidentAnalysisResponse`.
- Persisted intelligence: `AiIncidentInsight`.
- UI presentation: AI insights panel and real-time notification.

## APIs

- `GET /api/ai/insights`: recent AI insights.
- `GET /api/ai/incidents/{incidentId}/insight`: insight for one incident.
- `GET /api/ai/prompt-templates`: current prompt templates.

## Operations Notes

- Failed AI jobs are retried up to three attempts.
- The Python service has deterministic fallback intelligence and does not require an external API key.
- Redis is used as the fast queue signal, while PostgreSQL remains the durable source of truth.
- For production scale, replace scheduler polling with a dedicated worker deployment or a managed queue.
