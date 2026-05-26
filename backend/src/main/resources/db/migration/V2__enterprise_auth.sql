CREATE TABLE refresh_tokens (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token_hash VARCHAR(128) NOT NULL UNIQUE,
    expires_at TIMESTAMPTZ NOT NULL,
    revoked BOOLEAN NOT NULL DEFAULT FALSE,
    revoked_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_refresh_tokens_user_id ON refresh_tokens(user_id);
CREATE INDEX idx_refresh_tokens_token_hash ON refresh_tokens(token_hash);

INSERT INTO roles (name, description)
VALUES
    ('ROLE_ADMIN', 'Full system access'),
    ('ROLE_DEVELOPER', 'Manage monitored APIs and view operational data'),
    ('ROLE_VIEWER', 'Read-only access')
ON CONFLICT (name) DO UPDATE SET description = EXCLUDED.description;

DELETE FROM roles WHERE name = 'ROLE_OPERATOR';
