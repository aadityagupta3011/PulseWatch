from collections import Counter
from statistics import mean
from typing import Literal

from fastapi import FastAPI
from pydantic import BaseModel, Field


Severity = Literal["LOW", "MEDIUM", "HIGH", "CRITICAL"]


class LogSignal(BaseModel):
    checkedAt: str | None = None
    statusCode: int | None = None
    healthy: bool
    availabilityStatus: str
    failureType: str | None = None
    timeoutEvent: bool = False
    latencyMs: int = 0
    errorMessage: str | None = None


class IncidentAnalysisRequest(BaseModel):
    incidentId: str
    monitoredApiId: str
    apiName: str
    endpointUrl: str
    environment: str
    currentSeverity: Severity
    incidentTitle: str
    incidentDescription: str | None = None
    startedAt: str | None = None
    recentLogs: list[LogSignal] = Field(default_factory=list)


class IncidentAnalysisResponse(BaseModel):
    summary: str
    probableRootCause: str
    debuggingRecommendations: list[str]
    optimizationSuggestions: list[str]
    affectedServices: list[str]
    suspiciousTrends: list[str]
    confidenceScore: float
    severity: Severity
    modelProvider: str = "python-anomaly-service"


app = FastAPI(title="PulseWatch AI Incident Intelligence", version="0.1.0")


@app.get("/health")
def health() -> dict[str, str]:
    return {"status": "UP"}


@app.post("/analyze/incident", response_model=IncidentAnalysisResponse)
def analyze_incident(payload: IncidentAnalysisRequest) -> IncidentAnalysisResponse:
    logs = payload.recentLogs
    total = max(len(logs), 1)
    failures = [log for log in logs if not log.healthy]
    timeouts = [log for log in logs if log.timeoutEvent or log.failureType == "TIMEOUT"]
    five_xx = [log for log in logs if log.statusCode is not None and log.statusCode >= 500]
    latency_values = [log.latencyMs for log in logs if log.latencyMs > 0]
    avg_latency = mean(latency_values) if latency_values else 0
    max_latency = max(latency_values) if latency_values else 0
    failure_types = Counter(log.failureType for log in failures if log.failureType)
    dominant_failure = failure_types.most_common(1)[0][0] if failure_types else "UNKNOWN"

    affected_services = infer_services(payload, logs)
    suspicious_trends = build_trends(total, failures, timeouts, five_xx, avg_latency, max_latency, dominant_failure)
    severity = classify_severity(total, failures, timeouts, five_xx, max_latency, dominant_failure, payload.currentSeverity)
    confidence = confidence_score(total, failures, dominant_failure, suspicious_trends)
    root_cause = root_cause_text(payload, dominant_failure, timeouts, five_xx, max_latency, affected_services)
    summary = summary_text(payload, dominant_failure, timeouts, five_xx, max_latency, affected_services)

    return IncidentAnalysisResponse(
        summary=summary,
        probableRootCause=root_cause,
        debuggingRecommendations=debugging_recommendations(dominant_failure, affected_services),
        optimizationSuggestions=optimization_suggestions(dominant_failure, max_latency),
        affectedServices=affected_services,
        suspiciousTrends=suspicious_trends,
        confidenceScore=confidence,
        severity=severity,
    )


def infer_services(payload: IncidentAnalysisRequest, logs: list[LogSignal]) -> list[str]:
    candidates: set[str] = {payload.apiName}
    text = " ".join(filter(None, [payload.endpointUrl, payload.incidentTitle, payload.incidentDescription or ""]))
    for token in text.replace("/", " ").replace(".", " ").replace("-", " ").split():
        lowered = token.lower()
        if lowered.endswith("service") or lowered in {"payment", "auth", "orders", "billing", "inventory"}:
            candidates.add(f"{lowered}-service" if not lowered.endswith("service") else lowered)
    for log in logs:
        if log.errorMessage and "timeout" in log.errorMessage.lower():
            candidates.add("upstream-dependency")
    return sorted(candidates)[:5]


def build_trends(total: int, failures: list[LogSignal], timeouts: list[LogSignal], five_xx: list[LogSignal],
                 avg_latency: float, max_latency: int, dominant_failure: str) -> list[str]:
    trends: list[str] = []
    failure_rate = len(failures) / total
    if failure_rate >= 0.5:
        trends.append(f"Failure rate is elevated at {failure_rate:.0%} across the recent log window.")
    if len(timeouts) >= 3:
        trends.append("Timeout events are recurring and indicate dependency saturation or network instability.")
    if len(five_xx) >= 3:
        trends.append("Repeated 5xx responses suggest server-side errors rather than client misuse.")
    if max_latency > 3000:
        trends.append(f"Latency spike detected: max latency reached {max_latency} ms with average {avg_latency:.0f} ms.")
    if dominant_failure != "UNKNOWN":
        trends.append(f"Dominant failure signature is {dominant_failure}.")
    return trends or ["No strong recurring trend detected; current incident may be intermittent."]


def classify_severity(total: int, failures: list[LogSignal], timeouts: list[LogSignal], five_xx: list[LogSignal],
                      max_latency: int, dominant_failure: str, current: Severity) -> Severity:
    failure_rate = len(failures) / max(total, 1)
    if dominant_failure == "UNREACHABLE" or len(timeouts) >= 5 or failure_rate >= 0.8:
        return "CRITICAL"
    if len(five_xx) >= 3 or len(timeouts) >= 3 or max_latency > 5000:
        return "HIGH"
    if failure_rate >= 0.3 or max_latency > 1500:
        return "MEDIUM"
    return current if current in {"LOW", "MEDIUM", "HIGH", "CRITICAL"} else "LOW"


def confidence_score(total: int, failures: list[LogSignal], dominant_failure: str, trends: list[str]) -> float:
    score = 0.35
    score += min(total, 10) * 0.035
    score += min(len(failures), 8) * 0.035
    if dominant_failure != "UNKNOWN":
        score += 0.15
    if len(trends) >= 2:
        score += 0.10
    return round(min(score, 0.97), 2)


def root_cause_text(payload: IncidentAnalysisRequest, dominant_failure: str, timeouts: list[LogSignal],
                    five_xx: list[LogSignal], max_latency: int, services: list[str]) -> str:
    service_text = ", ".join(services[:3])
    if timeouts:
        return f"Probable upstream timeout or resource saturation affecting {service_text}."
    if five_xx:
        return f"Server-side exception or failed dependency path in {service_text}."
    if dominant_failure == "LATENCY_THRESHOLD" or max_latency > 3000:
        return f"Latency degradation likely caused by slow downstream dependency, database contention, or queue buildup near {service_text}."
    if dominant_failure == "UNREACHABLE":
        return f"Endpoint is unreachable; likely network routing, DNS, deployment, or service availability issue for {payload.apiName}."
    return f"Incident pattern is inconclusive; start with recent deployments and dependency health for {payload.apiName}."


def summary_text(payload: IncidentAnalysisRequest, dominant_failure: str, timeouts: list[LogSignal],
                 five_xx: list[LogSignal], max_latency: int, services: list[str]) -> str:
    service = services[0] if services else payload.apiName
    if timeouts:
        return f"Most failures are caused by {service} timeout spikes."
    if five_xx:
        return f"Most failures are caused by recurring 5xx responses from {service}."
    if max_latency > 3000:
        return f"The incident is dominated by abnormal latency spikes affecting {service}."
    return f"PulseWatch detected suspicious {dominant_failure.lower()} trends affecting {service}."


def debugging_recommendations(dominant_failure: str, services: list[str]) -> list[str]:
    target = services[0] if services else "the affected service"
    recommendations = [
        f"Inspect recent deployments and runtime logs for {target}.",
        "Compare latency, error rate, and saturation metrics for the same time window.",
        "Validate DNS, network path, and upstream dependency health."
    ]
    if dominant_failure == "HTTP_5XX":
        recommendations.append("Trace failing 5xx requests and inspect exception stack traces.")
    if dominant_failure == "TIMEOUT":
        recommendations.append("Check connection pools, thread pools, queue depth, and downstream timeout settings.")
    return recommendations


def optimization_suggestions(dominant_failure: str, max_latency: int) -> list[str]:
    suggestions = ["Add tighter dependency timeouts and expose dependency-level health metrics."]
    if dominant_failure == "LATENCY_THRESHOLD" or max_latency > 3000:
        suggestions.extend([
            "Review slow database queries and add indexes for high-cardinality lookup paths.",
            "Introduce caching or request coalescing for expensive read endpoints."
        ])
    if dominant_failure == "TIMEOUT":
        suggestions.append("Tune retry budgets to avoid cascading retries during dependency degradation.")
    return suggestions
