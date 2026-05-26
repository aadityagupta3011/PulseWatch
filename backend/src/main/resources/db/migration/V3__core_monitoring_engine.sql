ALTER TABLE monitored_apis
    ADD COLUMN IF NOT EXISTS headers_json TEXT,
    ADD COLUMN IF NOT EXISTS timeout_ms INTEGER NOT NULL DEFAULT 5000,
    ADD COLUMN IF NOT EXISTS environment VARCHAR(32) NOT NULL DEFAULT 'DEV',
    ADD COLUMN IF NOT EXISTS latency_threshold_ms BIGINT NOT NULL DEFAULT 1000,
    ADD COLUMN IF NOT EXISTS last_checked_at TIMESTAMPTZ;

ALTER TABLE api_health_logs
    ADD COLUMN IF NOT EXISTS availability_status VARCHAR(32) NOT NULL DEFAULT 'UP',
    ADD COLUMN IF NOT EXISTS timeout_event BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN IF NOT EXISTS failure_type VARCHAR(48);

CREATE INDEX IF NOT EXISTS idx_monitored_apis_active_last_checked
    ON monitored_apis(active, last_checked_at);

CREATE INDEX IF NOT EXISTS idx_health_logs_api_status_checked
    ON api_health_logs(monitored_api_id, availability_status, checked_at DESC);
