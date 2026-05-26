# PulseWatch Authentication and Authorization

## JWT Workflow

1. A user signs up or logs in with email and password.
2. Spring Security authenticates credentials against the BCrypt password hash stored on the `users` table.
3. The API returns a short-lived JWT access token in the response body.
4. The API also issues a high-entropy refresh token in an HTTP-only cookie named `pulsewatch_refresh`.
5. The frontend sends the access token in the `Authorization: Bearer <token>` header for protected API calls.
6. When the access token expires, the frontend calls `/api/auth/refresh`; the backend validates the refresh token, rotates it, and returns a new access token.

## Stateless Authentication

Access-token authentication is stateless. The backend does not store active JWT access tokens. Each request is authenticated by validating the JWT signature, expiration, and subject, then loading the current user through `CustomUserDetailsService`.

Refresh tokens are intentionally stateful. They are hashed in PostgreSQL so logout, compromise response, and rotation can be enforced.

## Refresh Token Lifecycle

- Created during signup and login.
- Stored client-side only as an HTTP-only, same-site cookie.
- Stored server-side as a SHA-256 hash in `refresh_tokens`.
- Rotated on every refresh request.
- Revoked on logout.
- Rejected when expired, missing, revoked, or unknown.

## RBAC

Roles are stored as `ROLE_ADMIN`, `ROLE_DEVELOPER`, and `ROLE_VIEWER`.

- `ADMIN`: full system access.
- `DEVELOPER`: manage monitored APIs, view incidents, view dashboards.
- `VIEWER`: read-only access.

Route protection is implemented in `SecurityConfig` and method protection is available through `@PreAuthorize` with constants in `Permission`.

## Auth API

### `POST /api/auth/register`

Creates a user. Self-service signup assigns `VIEWER`; elevated roles should be granted by an administrator workflow.

```json
{
  "email": "developer@pulsewatch.local",
  "password": "ChangeMe123!",
  "fullName": "PulseWatch Developer"
}
```

### `POST /api/auth/login`

Authenticates a user and returns an access token. Also sets the refresh cookie.

```json
{
  "email": "developer@pulsewatch.local",
  "password": "ChangeMe123!"
}
```

### `POST /api/auth/refresh`

Uses the HTTP-only refresh cookie, or an optional request body fallback, to rotate the refresh token and return a fresh access token.

### `POST /api/auth/logout`

Revokes the active refresh token and clears the refresh cookie.

### `GET /api/auth/me`

Returns the authenticated user's profile and roles.
