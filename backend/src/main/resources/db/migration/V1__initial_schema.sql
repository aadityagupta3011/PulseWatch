CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE roles (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(64) NOT NULL UNIQUE,
    description VARCHAR(255),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(160) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE user_roles (
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    role_id UUID NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

CREATE TABLE monitored_apis (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(160) NOT NULL,
    url TEXT NOT NULL,
    http_method VARCHAR(16) NOT NULL DEFAULT 'GET',
    headers_json TEXT,
    timeout_ms INTEGER NOT NULL DEFAULT 5000,
    expected_status INTEGER NOT NULL DEFAULT 200,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    check_interval_seconds INTEGER NOT NULL DEFAULT 60,
    environment VARCHAR(32) NOT NULL DEFAULT 'DEV',
    latency_threshold_ms BIGINT NOT NULL DEFAULT 1000,
    last_checked_at TIMESTAMPTZ,
    owner_id UUID REFERENCES users(id),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE api_health_logs (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    monitored_api_id UUID NOT NULL REFERENCES monitored_apis(id) ON DELETE CASCADE,
    status_code INTEGER,
    healthy BOOLEAN NOT NULL,
    availability_status VARCHAR(32) NOT NULL DEFAULT 'UP',
    timeout_event BOOLEAN NOT NULL DEFAULT FALSE,
    failure_type VARCHAR(48),
    latency_ms BIGINT NOT NULL,
    error_message TEXT,
    checked_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_health_logs_api_checked_at ON api_health_logs(monitored_api_id, checked_at DESC);

CREATE TABLE incidents (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    monitored_api_id UUID NOT NULL REFERENCES monitored_apis(id) ON DELETE CASCADE,
    severity VARCHAR(32) NOT NULL,
    status VARCHAR(32) NOT NULL,
    title VARCHAR(180) NOT NULL,
    description TEXT,
    ai_summary TEXT,
    started_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    resolved_at TIMESTAMPTZ
);

CREATE INDEX idx_incidents_status ON incidents(status);

CREATE TABLE alerts (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    incident_id UUID NOT NULL REFERENCES incidents(id) ON DELETE CASCADE,
    channel VARCHAR(32) NOT NULL,
    destination VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    delivered BOOLEAN NOT NULL DEFAULT FALSE,
    delivered_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

INSERT INTO roles (name, description)
VALUES
    ('ROLE_ADMIN', 'Platform administrator'),
    ('ROLE_DEVELOPER', 'API monitoring developer'),
    ('ROLE_VIEWER', 'Read-only user')
ON CONFLICT (name) DO NOTHING;
