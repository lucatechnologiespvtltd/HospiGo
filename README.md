# HospiGo

HospiGo is an enterprise-grade healthcare appointment booking platform modeled after travel booking marketplaces, but optimized for hospitals, doctors, real-time slots, payments, notifications, analytics, and administration.

This repository is organized as a production monorepo:

- `backend/` Java 17, Spring Boot 3, Spring Cloud microservices.
- `frontend/mobile/hospigo_patient_app/` Flutter patient mobile app.
- `frontend/web/admin-dashboard/` React dashboard for hospital, doctor, and super admin workspaces.
- `infra/` Docker Compose, Kubernetes, CI/CD, observability, and environment configuration.
- `docs/` Architecture, database schema, API contracts, security, and runbooks.

## 1. High-Level Architecture

Patients use the Flutter app to search hospitals and doctors, reserve real-time slots, pay online, and receive WhatsApp/SMS/email/push confirmations. Hospital admins, doctors, and super admins use the React dashboard. Requests enter through Spring Cloud Gateway, are authenticated with JWT, routed to bounded microservices, and coordinated with PostgreSQL, Redis, and Kafka.

```mermaid
flowchart LR
  Mobile["Flutter Patient App"] --> Gateway["API Gateway"]
  Admin["React Admin / Doctor / Super Admin"] --> Gateway
  Gateway --> Auth["Auth Service"]
  Gateway --> User["User Service"]
  Gateway --> Hospital["Hospital Service"]
  Gateway --> Doctor["Doctor Service"]
  Gateway --> Appointment["Appointment Service"]
  Gateway --> Payment["Payment Service"]
  Gateway --> Reviews["Review & Rating Service"]
  Gateway --> Files["File Service"]
  Gateway --> Analytics["Analytics Service"]
  Gateway --> AI["AI / Voice Service"]

  Appointment --> Redis["Redis Slot Locks / Cache"]
  Auth --> Redis
  Appointment --> Postgres["PostgreSQL"]
  Payment --> Postgres
  Hospital --> Postgres
  Doctor --> Postgres
  User --> Postgres

  Appointment --> Kafka["Kafka Topics"]
  Payment --> Kafka
  Reviews --> Kafka
  Kafka --> Notification["Notification Service"]
  Kafka --> Analytics
  Notification --> Twilio["Twilio WhatsApp/SMS"]
  Notification --> Firebase["Firebase Push"]
  Notification --> SMTP["Email SMTP"]
  Payment --> Razorpay["Razorpay"]
  Payment --> Stripe["Stripe-ready Adapter"]
  AI --> OpenAI["OpenAI APIs"]
  AI --> Speech["Google Cloud Speech"]
  Files --> Storage["AWS S3 / GCP Storage"]
```

## 2. Microservices Breakdown

| Service | Responsibility | Primary Store | Key Integrations |
| --- | --- | --- | --- |
| API Gateway | Routing, JWT validation, rate limiting, CORS, request logging | Redis | Spring Cloud Gateway, Eureka |
| Discovery Server | Service registration and discovery | In-memory registry | Eureka |
| Config Server | Centralized externalized service config | Git/native files | Spring Cloud Config |
| Auth Service | Registration, login, JWT, refresh tokens, OTP, RBAC, OAuth2-ready structure | PostgreSQL, Redis | BCrypt, Spring Security |
| User Service | Patient, doctor, hospital admin profiles, KYC, addresses, emergency contacts | PostgreSQL | File Service |
| Hospital Service | Hospital onboarding, verification, departments, branches, timings, doctor assignment | PostgreSQL | Doctor Service, File Service |
| Doctor Service | Specializations, weekly schedules, leaves, slot templates, fees, certifications | PostgreSQL, Redis | Appointment Service events |
| Appointment Service | Slot availability, Redis locking, booking, reschedule, cancellation, queue, history | PostgreSQL, Redis | Kafka booking events, Payment Service |
| Payment Service | Razorpay integration, Stripe abstraction, verification, refunds, invoices, webhooks | PostgreSQL | Kafka payment events |
| Notification Service | WhatsApp, SMS, email, push notification orchestration | PostgreSQL | Kafka, Twilio, Firebase, SMTP |
| Review & Rating Service | Doctor and hospital ratings, moderation, spam scoring | PostgreSQL | Kafka review events |
| Analytics Service | Revenue, trends, doctor and hospital performance, reports | PostgreSQL/read models | Kafka analytics events |
| AI / Voice Service | Chatbot, voice assistant, FAQ, reminder calls, recommendations | PostgreSQL/vector-ready | OpenAI, Google Speech |
| File Service | Images, reports, documents, prescriptions, cloud storage abstraction | PostgreSQL metadata | AWS S3, GCP Storage |

## 3. Database Schema

Canonical schema and indexes live in [docs/database/schema.sql](docs/database/schema.sql). Each service owns its tables in production; the document models the full logical platform schema for architecture review and local development.

Key design choices:

- UUID primary keys for public-safe identifiers.
- `created_at`, `updated_at`, `created_by`, `updated_by`, `deleted_at`, and `version` audit columns.
- Partial unique indexes for active appointment idempotency and confirmed slot protection.
- Optimistic version columns plus Redis locks for high-concurrency slot booking.
- Append-only audit logs and transaction ledgers.

## 4. API Contracts

OpenAPI contracts and representative request/response bodies live in [docs/api/openapi.yaml](docs/api/openapi.yaml). Each backend service exposes `/v3/api-docs` and Swagger UI through Springdoc.

Core API groups:

- `/api/v1/auth/**`
- `/api/v1/users/**`
- `/api/v1/hospitals/**`
- `/api/v1/doctors/**`
- `/api/v1/appointments/**`
- `/api/v1/payments/**`
- `/api/v1/notifications/**`
- `/api/v1/reviews/**`
- `/api/v1/analytics/**`
- `/api/v1/ai/**`
- `/api/v1/files/**`

## 5. Backend Project Structure

```text
backend/
  pom.xml
  common/
    common-domain/
    common-web/
  platform/
    api-gateway/
    discovery-server/
    config-server/
  services/
    auth-service/
    user-service/
    hospital-service/
    doctor-service/
    appointment-service/
    payment-service/
    notification-service/
    review-rating-service/
    analytics-service/
    ai-voice-service/
    file-service/
```

Every service follows the same layered shape:

```text
src/main/java/com/hospigo/<service>/
  api/                 REST controllers and API DTOs
  application/         use cases, transactions, orchestration
  domain/              entities, value objects, enums, policies
  infrastructure/      JPA, Redis, Kafka, clients, configuration
```

The appointment service is implemented with real Redis slot locks, pessimistic database locking, transaction boundaries, Kafka event publishing, OpenAPI annotations, and tests as the reference implementation for the remaining services.

## 6. Frontend Structure

Flutter patient app:

```text
frontend/mobile/hospigo_patient_app/
  pubspec.yaml
  lib/
    main.dart
    core/
      api_client.dart
      secure_session.dart
      theme.dart
    features/
      auth/
      home/
      booking/
      profile/
```

React dashboard:

```text
frontend/web/admin-dashboard/
  package.json
  vite.config.ts
  src/
    app/
    components/
    features/
      appointments/
      doctors/
      hospitals/
      reports/
      super-admin/
```

## 7. DevOps Setup

Infrastructure is under `infra/`:

- `infra/docker/docker-compose.yml` for local PostgreSQL, Redis, Kafka, Zipkin, Prometheus, Grafana, and services.
- `infra/kubernetes/` for Kubernetes-ready deployment, config, secrets placeholders, services, HPA, and ingress.
- `infra/ci/github-actions.yml` for CI on backend and frontends.
- `infra/jenkins/Jenkinsfile` for enterprise Jenkins deployments.

## 8. Security Implementation

Security controls:

- JWT access tokens and rotating refresh tokens.
- BCrypt password hashing.
- Role-based authorization for patient, doctor, hospital admin, and super admin.
- Redis-backed OTP and rate limiting.
- HTTPS-ready deployment, secure headers, CORS allowlist, input validation, audit logs.
- SQL injection prevention through Spring Data JPA parameter binding.
- XSS protection through output escaping and content security policy.
- CSRF disabled for stateless APIs, enabled at the edge for browser session surfaces if introduced.

See [docs/security/security-model.md](docs/security/security-model.md).

## 9. Sample Production-Ready Code

Reference production code is in:

- `backend/services/appointment-service/src/main/java/com/hospigo/appointment/application/AppointmentBookingService.java`
- `backend/services/appointment-service/src/main/java/com/hospigo/appointment/infrastructure/persistence/DoctorSlotRepository.java`
- `backend/services/appointment-service/src/main/java/com/hospigo/appointment/infrastructure/config/RedisLockConfiguration.java`
- `backend/services/appointment-service/src/test/java/com/hospigo/appointment/AppointmentBookingServiceTest.java`

The booking flow:

1. Validate patient, doctor, hospital, slot, amount, and idempotency key.
2. Acquire Redis `SET NX PX` slot lock.
3. Open a database transaction.
4. Pessimistically lock the slot row.
5. Reserve capacity and create a pending appointment.
6. Publish `appointment.booked.v1` after commit for payment, notification, and analytics consumers.
7. Release the Redis lock with a token-safe Lua script.

## 10. Deployment Steps

Local development:

```powershell
cd C:\Users\Styli\OneDrive\Pictures\文档\HospiGo
docker compose -f infra/docker/docker-compose.yml up -d postgres redis kafka zipkin prometheus grafana
cd backend
mvn clean verify
mvn -pl platform/discovery-server spring-boot:run
mvn -pl platform/config-server spring-boot:run
mvn -pl platform/api-gateway spring-boot:run
mvn -pl services/appointment-service spring-boot:run
```

Kubernetes:

```powershell
kubectl apply -f infra/kubernetes/base/
kubectl apply -f infra/kubernetes/observability/
kubectl apply -f infra/kubernetes/services/
```

Production:

1. Provision managed PostgreSQL, Redis, Kafka, object storage, TLS certificates, and secrets.
2. Build immutable Docker images from CI.
3. Push images to ECR/GCR/Artifact Registry.
4. Deploy config maps, secrets, migrations, and services through GitHub Actions or Jenkins.
5. Enable observability alerts, autoscaling, backups, and disaster recovery runbooks.
