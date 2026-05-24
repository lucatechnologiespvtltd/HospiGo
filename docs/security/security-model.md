# HospiGo Security Model

## Identity and Access

- Access tokens are short-lived JWTs signed with asymmetric keys.
- Refresh tokens are opaque, hashed at rest, rotated on every refresh, and revocable.
- Roles: `PATIENT`, `DOCTOR`, `HOSPITAL_ADMIN`, `SUPER_ADMIN`.
- Fine-grained permissions should be stored as policy claims or resolved through Auth Service introspection.
- OAuth2 providers can be added by mapping external identities to internal users and roles.

## API Security

- API Gateway validates JWT issuer, audience, expiry, signature, and required scopes before routing.
- Service-to-service calls use mTLS or workload identity in Kubernetes.
- All DTOs are validated using Bean Validation.
- Database access uses Spring Data JPA parameter binding and migrations, never raw concatenated SQL.
- Stateless API CSRF is disabled; browser session flows must enable CSRF and same-site cookies.
- Secure headers are set at the gateway: HSTS, CSP, X-Frame-Options, Referrer-Policy, Permissions-Policy.

## Rate Limiting and Abuse Control

- Redis token buckets by IP, user ID, and route group.
- OTP issuance has strict cooldowns and daily caps.
- Login failures are audited and throttled.
- Review spam is scored before publication.

## Data Protection

- TLS is required for all external traffic.
- Sensitive configuration is delivered through Kubernetes Secrets or cloud secret managers.
- PII access is audited.
- File uploads are scanned, content-type checked, size-limited, and stored outside public buckets.
- Webhook payloads are verified using provider signatures.

## Observability and Audit

- Every request receives a correlation ID.
- Security-sensitive actions emit audit logs.
- Traces are exported to Zipkin/OpenTelemetry.
- Logs are structured JSON and exclude secrets, OTPs, full tokens, card data, and raw medical records.
