CREATE TABLE ai_analysis_jobs (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    incident_id UUID NOT NULL REFERENCES incidents(id) ON DELETE CASCADE,
    status VARCHAR(32) NOT NULL,
    attempts INTEGER NOT NULL DEFAULT 0,
    error_message TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    started_at TIMESTAMPTZ,
    completed_at TIMESTAMPTZ
);

CREATE INDEX idx_ai_jobs_status_created ON ai_analysis_jobs(status, created_at);
CREATE INDEX idx_ai_jobs_incident_id ON ai_analysis_jobs(incident_id);

CREATE TABLE ai_incident_insights (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    incident_id UUID NOT NULL UNIQUE REFERENCES incidents(id) ON DELETE CASCADE,
    summary TEXT NOT NULL,
    probable_root_cause TEXT,
    recommendations_json TEXT,
    optimization_suggestions_json TEXT,
    affected_services_json TEXT,
    suspicious_trends_json TEXT,
    confidence_score NUMERIC(5, 4) NOT NULL,
    severity VARCHAR(32) NOT NULL,
    model_provider VARCHAR(64) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_ai_insights_severity ON ai_incident_insights(severity);
